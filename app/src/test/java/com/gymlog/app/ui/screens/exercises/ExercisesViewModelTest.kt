package com.gymlog.app.ui.screens.exercises

import com.gymlog.app.data.local.dao.ExerciseDao
import com.gymlog.app.data.local.entities.ExerciseEntity
import com.gymlog.app.data.repository.ExerciseRepository
import com.gymlog.app.domain.model.MuscleGroup
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExercisesViewModelTest {

    private val testDispatcher: TestDispatcher = StandardTestDispatcher()

    private val fakeExercises = listOf(
        ExerciseEntity(id = 1, name = "Cable Lateral Raise", muscleGroup = MuscleGroup.SHOULDERS.name, equipment = "CABLE", primaryMuscles = "side_delts", secondaryMuscles = "traps"),
        ExerciseEntity(id = 2, name = "Dumbbell Lateral Raise", muscleGroup = MuscleGroup.SHOULDERS.name, equipment = "DUMBBELL", primaryMuscles = "side_delts", secondaryMuscles = "traps"),
        ExerciseEntity(id = 3, name = "Machine Lateral Raise", muscleGroup = MuscleGroup.SHOULDERS.name, equipment = "MACHINE", primaryMuscles = "side_delts", secondaryMuscles = "traps"),
        ExerciseEntity(id = 4, name = "Cable Front Raise", muscleGroup = MuscleGroup.SHOULDERS.name, equipment = "CABLE", primaryMuscles = "front_delts", secondaryMuscles = "side_delts"),
        ExerciseEntity(id = 5, name = "Triceps Rope Pushdown", muscleGroup = MuscleGroup.ARMS.name, equipment = "CABLE", primaryMuscles = "triceps", secondaryMuscles = ""),
        ExerciseEntity(id = 6, name = "Straight-Bar Tricep Pushdown", muscleGroup = MuscleGroup.ARMS.name, equipment = "CABLE", primaryMuscles = "triceps", secondaryMuscles = "forearms"),
        ExerciseEntity(id = 7, name = "V-Bar Tricep Pushdown", muscleGroup = MuscleGroup.ARMS.name, equipment = "CABLE", primaryMuscles = "triceps", secondaryMuscles = "forearms"),
        ExerciseEntity(id = 8, name = "Barbell Bench Press", muscleGroup = MuscleGroup.CHEST.name, equipment = "BARBELL", primaryMuscles = "chest", secondaryMuscles = "front_delts,triceps")
    )

    private val exercisesFlow = MutableStateFlow(fakeExercises)

    private val fakeDao = object : ExerciseDao {
        override fun getAllActive(): Flow<List<ExerciseEntity>> = exercisesFlow
        override fun getAll(): Flow<List<ExerciseEntity>> = exercisesFlow
        override suspend fun getById(id: Long): ExerciseEntity? = fakeExercises.find { it.id == id }
        override fun getByIdFlow(id: Long): Flow<ExerciseEntity?> = MutableStateFlow(fakeExercises.find { it.id == id })
        override suspend fun count(): Int = fakeExercises.size
        override suspend fun insert(exercise: ExerciseEntity): Long = 0
        override suspend fun insertAll(exercises: List<ExerciseEntity>): List<Long> = emptyList()
        override suspend fun update(exercise: ExerciseEntity) {}
        override suspend fun setArchived(id: Long, archived: Boolean) {}
        override suspend fun deleteCustom(id: Long) {}
    }

    private lateinit var viewModel: ExercisesViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        val repository = ExerciseRepository(fakeDao)
        viewModel = ExercisesViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `search with lat raise matches lateral raise variants`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.onSearchQueryChange("lat raise")
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(3, state.exercises.size)
        assertTrue(state.exercises.all { it.name.contains("Lateral Raise") })
        assertEquals(0, state.fallbackMatchCount)
    }

    @Test
    fun `search with cable raise matches Cable Lateral Raise and Cable Front Raise`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.onSearchQueryChange("cable raise")
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(2, state.exercises.size)
        assertTrue(state.exercises.any { it.name == "Cable Lateral Raise" })
        assertTrue(state.exercises.any { it.name == "Cable Front Raise" })
        assertEquals(0, state.fallbackMatchCount)
    }

    @Test
    fun `search with tricep pushdown matches all 3 pushdown variants with singular and plural`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }
        testDispatcher.scheduler.advanceUntilIdle()

        // Singular
        viewModel.onSearchQueryChange("tricep pushdown")
        testDispatcher.scheduler.advanceUntilIdle()
        var state = viewModel.uiState.value
        assertEquals(3, state.exercises.size)

        // Plural
        viewModel.onSearchQueryChange("triceps pushdown")
        testDispatcher.scheduler.advanceUntilIdle()
        state = viewModel.uiState.value
        assertEquals(3, state.exercises.size)
    }

    @Test
    fun `ARMS category with lat raise search shows 0 results and fallbackMatchCount of 3`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.onMuscleGroupSelect(MuscleGroup.ARMS)
        viewModel.onSearchQueryChange("lat raise")
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(0, state.exercises.size)
        assertEquals(3, state.fallbackMatchCount)
        assertEquals(MuscleGroup.ARMS, state.selectedMuscleGroup)
    }

    @Test
    fun `ARMS category with nonsense search shows 0 results and fallbackMatchCount 0`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.onMuscleGroupSelect(MuscleGroup.ARMS)
        viewModel.onSearchQueryChange("xyzxyz")
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(0, state.exercises.size)
        assertEquals(0, state.fallbackMatchCount)
    }

    @Test
    fun `clearing category after fallback restores the matching exercises`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.onMuscleGroupSelect(MuscleGroup.ARMS)
        viewModel.onSearchQueryChange("lat raise")
        testDispatcher.scheduler.advanceUntilIdle()

        // Fallback active
        assertEquals(3, viewModel.uiState.value.fallbackMatchCount)

        // Reset category to null (Show All)
        viewModel.onMuscleGroupSelect(null)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(3, state.exercises.size)
        assertEquals(0, state.fallbackMatchCount)
        assertEquals("lat raise", state.searchQuery)
    }

    @Test
    fun `empty search query with category filter displays category exercises without fallback banner`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.onMuscleGroupSelect(MuscleGroup.ARMS)
        viewModel.onSearchQueryChange("")
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(3, state.exercises.size) // 3 arm exercises
        assertTrue(state.exercises.all { it.muscleGroup == MuscleGroup.ARMS.name })
        assertEquals(0, state.fallbackMatchCount)
    }
}
