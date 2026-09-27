package com.gymlog.app.ui.screens.bodymetrics

import com.gymlog.app.data.local.dao.BodyMetricDao
import com.gymlog.app.data.local.dao.SettingsDao
import com.gymlog.app.data.local.entities.BodyMetricEntity
import com.gymlog.app.data.local.entities.SettingsEntity
import com.gymlog.app.data.repository.BodyMetricRepository
import com.gymlog.app.data.repository.SettingsRepository
import com.gymlog.app.domain.calculations.UnitConverter
import com.gymlog.app.domain.model.WeightUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BodyMetricsViewModelTest {

    private val testDispatcher: TestDispatcher = StandardTestDispatcher()

    private val metricsList = mutableListOf<BodyMetricEntity>()
    private val metricsFlow = MutableStateFlow<List<BodyMetricEntity>>(emptyList())
    private val settingsFlow = MutableStateFlow(SettingsEntity(weightUnit = "KG"))

    private var nextId = 1L

    private val fakeBodyMetricDao = object : BodyMetricDao {
        override fun getAll(): Flow<List<BodyMetricEntity>> = metricsFlow.map { list ->
            list.sortedWith(compareByDescending<BodyMetricEntity> { it.dateEpochMillis }.thenByDescending { it.id })
        }

        override suspend fun getById(id: Long): BodyMetricEntity? = metricsList.find { it.id == id }

        override fun getWeightHistory(): Flow<List<BodyMetricEntity>> = metricsFlow.map { list ->
            list.filter { it.weightKg != null }.sortedWith(compareBy<BodyMetricEntity> { it.dateEpochMillis }.thenBy { it.id })
        }

        override fun getLatestWeightMetric(): Flow<BodyMetricEntity?> = metricsFlow.map { list ->
            list.filter { it.weightKg != null }.maxByOrNull { it.dateEpochMillis }
        }

        override fun getLatestHeightMetric(): Flow<BodyMetricEntity?> = metricsFlow.map { list ->
            list.filter { it.heightCm != null }.maxByOrNull { it.dateEpochMillis }
        }

        override suspend fun insert(metric: BodyMetricEntity): Long {
            val assignedId = if (metric.id == 0L) nextId++ else metric.id
            val saved = metric.copy(id = assignedId)
            metricsList.removeAll { it.id == assignedId }
            metricsList.add(saved)
            metricsFlow.value = ArrayList(metricsList)
            return assignedId
        }

        override suspend fun update(metric: BodyMetricEntity) {
            metricsList.removeAll { it.id == metric.id }
            metricsList.add(metric)
            metricsFlow.value = ArrayList(metricsList)
        }

        override suspend fun delete(metric: BodyMetricEntity) {
            metricsList.removeAll { it.id == metric.id }
            metricsFlow.value = ArrayList(metricsList)
        }

        override suspend fun deleteById(id: Long) {
            metricsList.removeAll { it.id == id }
            metricsFlow.value = ArrayList(metricsList)
        }
    }

    private val fakeSettingsDao = object : SettingsDao {
        override fun getSettingsFlow(): Flow<SettingsEntity?> = settingsFlow
        override suspend fun getSettingsSync(): SettingsEntity? = settingsFlow.value
        override suspend fun insertInitial(settings: SettingsEntity) { settingsFlow.value = settings }
        override suspend fun updateSettings(settings: SettingsEntity) { settingsFlow.value = settings }
        override suspend fun updateWeightUnit(unit: String) {
            settingsFlow.value = settingsFlow.value.copy(weightUnit = unit)
        }
        override suspend fun updateDefaultRestSeconds(seconds: Int) {}
        override suspend fun updateThemeMode(mode: String) {}
        override suspend fun updateKeepScreenOn(keepOn: Boolean) {}
        override suspend fun updateBarWeight(barWeightKg: Double) {}
        override suspend fun updateAvailablePlates(platesCsv: String) {}
    }

    private lateinit var viewModel: BodyMetricsViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        metricsList.clear()
        metricsFlow.value = emptyList()
        settingsFlow.value = SettingsEntity(weightUnit = "KG")
        nextId = 1L

        val metricRepo = BodyMetricRepository(fakeBodyMetricDao)
        val settingsRepo = SettingsRepository(fakeSettingsDao)
        viewModel = BodyMetricsViewModel(metricRepo, settingsRepo)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is empty with no crashes`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.metrics.isEmpty())
        assertTrue(state.chartPoints.isEmpty())
        assertNull(state.latestWeightKg)
        assertNull(state.latestHeightCm)
        assertEquals(WeightUnit.KG, state.weightUnit)
    }

    @Test
    fun `log first body weight entry in kg updates state and creates single chart point`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }
        testDispatcher.scheduler.advanceUntilIdle()

        val now = 1727450000000L
        viewModel.addMetric(dateEpochMillis = now, weightDisplay = 75.0, heightCm = 180.0, note = "First log")
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(1, state.metrics.size)
        assertEquals(1, state.chartPoints.size)
        assertEquals(75.0, state.latestWeightKg!!, 0.001)
        assertEquals(180.0, state.latestHeightCm!!, 0.001)

        val pt = state.chartPoints.first()
        assertEquals(now, pt.timestamp)
        assertEquals(75.0, pt.value, 0.001)
    }

    @Test
    fun `log several entries across different dates renders chronological trend points`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }
        testDispatcher.scheduler.advanceUntilIdle()

        val day = 24 * 60 * 60 * 1000L
        val t1 = 1727400000000L
        val t2 = t1 + day
        val t3 = t1 + (2 * day)

        // Log out of chronological order
        viewModel.addMetric(dateEpochMillis = t2, weightDisplay = 75.5, heightCm = null, note = null)
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.addMetric(dateEpochMillis = t1, weightDisplay = 76.0, heightCm = 180.0, note = null)
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.addMetric(dateEpochMillis = t3, weightDisplay = 74.8, heightCm = null, note = null)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(3, state.metrics.size)
        assertEquals(3, state.chartPoints.size)

        // Chart points MUST be chronologically ASC: t1, t2, t3
        assertEquals(t1, state.chartPoints[0].timestamp)
        assertEquals(76.0, state.chartPoints[0].value, 0.001)
        assertEquals(t2, state.chartPoints[1].timestamp)
        assertEquals(75.5, state.chartPoints[1].value, 0.001)
        assertEquals(t3, state.chartPoints[2].timestamp)
        assertEquals(74.8, state.chartPoints[2].value, 0.001)

        // Latest weight is the one from t3 (most recent)
        assertEquals(74.8, state.latestWeightKg!!, 0.001)
        // Latest height is the one from t1 (the only height logged)
        assertEquals(180.0, state.latestHeightCm!!, 0.001)
    }

    @Test
    fun `edit past entry weight updates chart and list correctly`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }
        testDispatcher.scheduler.advanceUntilIdle()

        val t1 = 1727400000000L
        viewModel.addMetric(dateEpochMillis = t1, weightDisplay = 75.0, heightCm = 180.0, note = "Old note")
        testDispatcher.scheduler.advanceUntilIdle()

        val savedMetric = viewModel.uiState.value.metrics.first()
        viewModel.updateMetric(savedMetric, newDate = t1, newWeightDisplay = 77.5, newHeightCm = 181.0, newNote = "Updated note")
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(1, state.metrics.size)
        assertEquals(77.5, state.latestWeightKg!!, 0.001)
        assertEquals(181.0, state.latestHeightCm!!, 0.001)
        assertEquals(77.5, state.chartPoints.first().value, 0.001)
        assertEquals("Updated note", state.metrics.first().note)
    }

    @Test
    fun `delete entry removes it cleanly from list and chart`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }
        testDispatcher.scheduler.advanceUntilIdle()

        val t1 = 1727400000000L
        val t2 = t1 + 86400000L
        viewModel.addMetric(dateEpochMillis = t1, weightDisplay = 75.0, heightCm = 180.0, note = null)
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.addMetric(dateEpochMillis = t2, weightDisplay = 74.5, heightCm = null, note = null)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(2, viewModel.uiState.value.metrics.size)
        val metricToDelete = viewModel.uiState.value.metrics.first { it.dateEpochMillis == t1 }

        viewModel.deleteMetric(metricToDelete.id)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(1, state.metrics.size)
        assertEquals(1, state.chartPoints.size)
        assertEquals(t2, state.chartPoints.first().timestamp)
        assertEquals(74.5, state.chartPoints.first().value, 0.001)
    }

    @Test
    fun `switch unit setting to LB converts chart points without corrupting stored kg`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }
        testDispatcher.scheduler.advanceUntilIdle()

        val t1 = 1727400000000L
        // Log 80 kg internally
        viewModel.addMetric(dateEpochMillis = t1, weightDisplay = 80.0, heightCm = null, note = null)
        testDispatcher.scheduler.advanceUntilIdle()

        // 80 kg in KG mode
        assertEquals(80.0, viewModel.uiState.value.chartPoints.first().value, 0.001)

        // Switch to LB mode
        settingsFlow.value = settingsFlow.value.copy(weightUnit = "LB")
        testDispatcher.scheduler.advanceUntilIdle()

        val stateInLb = viewModel.uiState.value
        assertEquals(WeightUnit.LB, stateInLb.weightUnit)
        // 80 kg * 2.20462 = ~176.4 lb
        val expectedLb = UnitConverter.kgToDisplay(80.0, WeightUnit.LB)
        assertEquals(expectedLb, stateInLb.chartPoints.first().value, 0.01)

        // Internally stored value in DB must still be 80.0 kg (not mutated to lb!)
        assertEquals(80.0, fakeBodyMetricDao.getById(stateInLb.metrics.first().id)!!.weightKg!!, 0.001)

        // Now log a NEW entry while in LB mode: user types 176.4 lb
        val t2 = t1 + 86400000L
        viewModel.addMetric(dateEpochMillis = t2, weightDisplay = 176.4, heightCm = null, note = null)
        testDispatcher.scheduler.advanceUntilIdle()

        // Internally stored in DB should be converted to ~80.01 kg (displayToKg)
        val secondMetricInDb = fakeBodyMetricDao.getById(viewModel.uiState.value.metrics.first { it.dateEpochMillis == t2 }.id)!!
        assertEquals(80.01, secondMetricInDb.weightKg!!, 0.05)
    }

    @Test
    fun `height-only entry with null weight updates latestHeight without weight crash`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }
        testDispatcher.scheduler.advanceUntilIdle()

        val t1 = 1727400000000L
        viewModel.addMetric(dateEpochMillis = t1, weightDisplay = null, heightCm = 182.5, note = "Height only")
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(1, state.metrics.size)
        // No weight points in chart
        assertTrue(state.chartPoints.isEmpty())
        assertNull(state.latestWeightKg)
        // Latest height successfully updated
        assertEquals(182.5, state.latestHeightCm!!, 0.001)
    }
}
