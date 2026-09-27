package com.gymlog.app.data.backup

import androidx.room.withTransaction
import com.gymlog.app.data.local.AppDatabase
import com.gymlog.app.data.local.entities.ExerciseEntity
import com.gymlog.app.data.local.entities.RoutineEntity
import com.gymlog.app.data.local.entities.RoutineExerciseEntity
import com.gymlog.app.data.local.entities.ScheduleEntryEntity
import com.gymlog.app.data.local.entities.SessionExerciseEntity
import com.gymlog.app.data.local.entities.SetLogEntity
import com.gymlog.app.data.local.entities.SettingsEntity
import com.gymlog.app.data.local.entities.WorkoutSessionEntity
import org.json.JSONArray
import org.json.JSONObject

data class ImportStats(
    val exercisesCount: Int,
    val routinesCount: Int,
    val sessionsCount: Int
)

object JsonBackupManager {

    suspend fun exportToJson(database: AppDatabase): String {
        val root = JSONObject()
        root.put("version", 1)
        root.put("exportedAt", System.currentTimeMillis())

        // 1. Settings
        val settings = database.settingsDao().getSettingsSync() ?: SettingsEntity()
        val settingsObj = JSONObject().apply {
            put("weightUnit", settings.weightUnit)
            put("defaultRestSeconds", settings.defaultRestSeconds)
            put("themeMode", settings.themeMode)
            put("keepScreenOn", settings.keepScreenOn)
        }
        root.put("settings", settingsObj)

        // 2. Exercises
        val exercisesArray = JSONArray()
        val exercisesInDb = database.query("SELECT id, name, muscleGroup, equipment, isCustom, isArchived, defaultRestSeconds FROM exercises", null)
        val exerciseIdToName = mutableMapOf<Long, String>()
        if (exercisesInDb.moveToFirst()) {
            do {
                val id = exercisesInDb.getLong(0)
                val name = exercisesInDb.getString(1)
                exerciseIdToName[id] = name
                val obj = JSONObject().apply {
                    put("name", name)
                    put("muscleGroup", exercisesInDb.getString(2))
                    put("equipment", exercisesInDb.getString(3))
                    put("isCustom", exercisesInDb.getInt(4) == 1)
                    put("isArchived", exercisesInDb.getInt(5) == 1)
                    put("defaultRestSeconds", exercisesInDb.getInt(6))
                }
                exercisesArray.put(obj)
            } while (exercisesInDb.moveToNext())
        }
        exercisesInDb.close()
        root.put("exercises", exercisesArray)

        // 3. Routines & Routine Exercises
        val routinesArray = JSONArray()
        val allRoutines = database.routineDao().getAllRoutinesSync()
        val routineIdToName = mutableMapOf<Long, String>()
        for (r in allRoutines) {
            routineIdToName[r.id] = r.name
            val rObj = JSONObject().apply {
                put("name", r.name)
                put("description", r.description)
                put("createdAt", r.createdAt)

                val exercisesList = database.routineDao().getRoutineExercisesSync(r.id)
                val rExArray = JSONArray()
                for (re in exercisesList) {
                    val item = JSONObject().apply {
                        put("exerciseName", re.exerciseName)
                        put("orderIndex", re.orderIndex)
                        put("targetSets", re.targetSets)
                        put("targetRepMin", re.targetRepMin)
                        put("targetRepMax", re.targetRepMax)
                        put("defaultRestSeconds", re.defaultRestSeconds)
                    }
                    rExArray.put(item)
                }
                put("routineExercises", rExArray)
            }
            routinesArray.put(rObj)
        }
        root.put("routines", routinesArray)

        // 4. Workout Sessions, Session Exercises, Sets
        val sessionsArray = JSONArray()
        val sessionsCursor = database.query("SELECT id, routineId, name, startTimeMillis, endTimeMillis, note, status FROM workout_sessions", null)
        if (sessionsCursor.moveToFirst()) {
            do {
                val sessionId = sessionsCursor.getLong(0)
                val routineId = if (sessionsCursor.isNull(1)) null else sessionsCursor.getLong(1)
                val sObj = JSONObject().apply {
                    put("name", sessionsCursor.getString(2))
                    put("routineName", routineId?.let { routineIdToName[it] } ?: JSONObject.NULL)
                    put("startTimeMillis", sessionsCursor.getLong(3))
                    if (sessionsCursor.isNull(4)) put("endTimeMillis", JSONObject.NULL) else put("endTimeMillis", sessionsCursor.getLong(4))
                    put("note", sessionsCursor.getString(5))
                    put("status", sessionsCursor.getString(6))

                    val exList = database.workoutDao().getSessionExercisesSync(sessionId)
                    val sExArray = JSONArray()
                    for (se in exList) {
                        val seObj = JSONObject().apply {
                            put("exerciseName", se.exerciseName)
                            put("orderIndex", se.orderIndex)
                            put("note", se.note)

                            val setsList = database.workoutDao().getSetLogsSync(se.sessionExerciseId)
                            val setsArray = JSONArray()
                            for (st in setsList) {
                                val stObj = JSONObject().apply {
                                    put("setOrder", st.setOrder)
                                    put("weightKg", st.weightKg)
                                    put("reps", st.reps)
                                    if (st.rpe != null) put("rpe", st.rpe) else put("rpe", JSONObject.NULL)
                                    put("isDone", st.isDone)
                                    put("setType", st.setType)
                                }
                                setsArray.put(stObj)
                            }
                            put("sets", setsArray)
                        }
                        sExArray.put(seObj)
                    }
                    put("sessionExercises", sExArray)
                }
                sessionsArray.put(sObj)
            } while (sessionsCursor.moveToNext())
        }
        sessionsCursor.close()
        root.put("workoutSessions", sessionsArray)

        // 5. Schedule
        val scheduleArray = JSONArray()
        val schedCursor = database.query("SELECT dayOfWeek, routineId FROM schedule_entries", null)
        if (schedCursor.moveToFirst()) {
            do {
                val day = schedCursor.getInt(0)
                val routineId = if (schedCursor.isNull(1)) null else schedCursor.getLong(1)
                val scObj = JSONObject().apply {
                    put("dayOfWeek", day)
                    put("routineName", routineId?.let { routineIdToName[it] } ?: JSONObject.NULL)
                }
                scheduleArray.put(scObj)
            } while (schedCursor.moveToNext())
        }
        schedCursor.close()
        root.put("schedule", scheduleArray)

        return root.toString(2)
    }

    suspend fun importFromJson(database: AppDatabase, jsonString: String): Result<ImportStats> {
        if (jsonString.isBlank()) {
            return Result.failure(IllegalArgumentException("The provided backup file is empty."))
        }

        return try {
            val root = JSONObject(jsonString)

            if (!root.has("version")) {
                return Result.failure(IllegalArgumentException("Invalid backup format: missing version header."))
            }

            val version = root.getInt("version")
            if (version > 1) {
                return Result.failure(IllegalArgumentException("Unsupported backup version: $version."))
            }

            var exercisesCount = 0
            var routinesCount = 0
            var sessionsCount = 0

            database.withTransaction {
                // Wipe existing data safely
                database.compileStatement("DELETE FROM set_logs").executeUpdateDelete()
                database.compileStatement("DELETE FROM session_exercises").executeUpdateDelete()
                database.compileStatement("DELETE FROM workout_sessions").executeUpdateDelete()
                database.compileStatement("DELETE FROM routine_exercises").executeUpdateDelete()
                database.compileStatement("DELETE FROM routines").executeUpdateDelete()
                database.compileStatement("DELETE FROM schedule_entries").executeUpdateDelete()
                database.compileStatement("DELETE FROM exercises").executeUpdateDelete()

                // 1. Settings
                if (root.has("settings")) {
                    val sObj = root.getJSONObject("settings")
                    database.settingsDao().insertInitial(
                        SettingsEntity(
                            id = 1,
                            weightUnit = sObj.optString("weightUnit", "KG"),
                            defaultRestSeconds = sObj.optInt("defaultRestSeconds", 90),
                            themeMode = sObj.optString("themeMode", "SYSTEM"),
                            keepScreenOn = sObj.optBoolean("keepScreenOn", true)
                        )
                    )
                }

                // 2. Exercises
                val exerciseNameToId = mutableMapOf<String, Long>()
                if (root.has("exercises")) {
                    val exArray = root.getJSONArray("exercises")
                    exercisesCount = exArray.length()
                    for (i in 0 until exArray.length()) {
                        val obj = exArray.getJSONObject(i)
                        val name = obj.getString("name")
                        val id = database.exerciseDao().insert(
                            ExerciseEntity(
                                name = name,
                                muscleGroup = obj.optString("muscleGroup", "FULL_BODY"),
                                equipment = obj.optString("equipment", "OTHER"),
                                isCustom = obj.optBoolean("isCustom", false),
                                isArchived = obj.optBoolean("isArchived", false),
                                defaultRestSeconds = obj.optInt("defaultRestSeconds", 90)
                            )
                        )
                        exerciseNameToId[name] = id
                    }
                }

                // 3. Routines
                val routineNameToId = mutableMapOf<String, Long>()
                if (root.has("routines")) {
                    val rArray = root.getJSONArray("routines")
                    routinesCount = rArray.length()
                    for (i in 0 until rArray.length()) {
                        val obj = rArray.getJSONObject(i)
                        val name = obj.getString("name")
                        val rId = database.routineDao().insertRoutine(
                            RoutineEntity(
                                name = name,
                                description = obj.optString("description", ""),
                                createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                            )
                        )
                        routineNameToId[name] = rId

                        if (obj.has("routineExercises")) {
                            val reArray = obj.getJSONArray("routineExercises")
                            val reList = mutableListOf<RoutineExerciseEntity>()
                            for (j in 0 until reArray.length()) {
                                val reObj = reArray.getJSONObject(j)
                                val exName = reObj.getString("exerciseName")
                                val exId = exerciseNameToId[exName] ?: continue
                                reList.add(
                                    RoutineExerciseEntity(
                                        routineId = rId,
                                        exerciseId = exId,
                                        orderIndex = reObj.optInt("orderIndex", j),
                                        targetSets = reObj.optInt("targetSets", 3),
                                        targetRepMin = reObj.optInt("targetRepMin", 8),
                                        targetRepMax = reObj.optInt("targetRepMax", 12),
                                        defaultRestSeconds = reObj.optInt("defaultRestSeconds", 90)
                                    )
                                )
                            }
                            if (reList.isNotEmpty()) {
                                database.routineDao().insertRoutineExercises(reList)
                            }
                        }
                    }
                }

                // 4. Workout Sessions
                if (root.has("workoutSessions")) {
                    val wsArray = root.getJSONArray("workoutSessions")
                    sessionsCount = wsArray.length()
                    for (i in 0 until wsArray.length()) {
                        val sObj = wsArray.getJSONObject(i)
                        val routineName = if (sObj.isNull("routineName")) null else sObj.getString("routineName")
                        val routineId = routineName?.let { routineNameToId[it] }

                        val sessionId = database.workoutDao().insertSession(
                            WorkoutSessionEntity(
                                routineId = routineId,
                                name = sObj.optString("name", "Workout"),
                                startTimeMillis = sObj.optLong("startTimeMillis", System.currentTimeMillis()),
                                endTimeMillis = if (sObj.isNull("endTimeMillis")) null else sObj.getLong("endTimeMillis"),
                                note = sObj.optString("note", ""),
                                status = sObj.optString("status", "COMPLETED")
                            )
                        )

                        if (sObj.has("sessionExercises")) {
                            val seArray = sObj.getJSONArray("sessionExercises")
                            for (j in 0 until seArray.length()) {
                                val seObj = seArray.getJSONObject(j)
                                val exName = seObj.getString("exerciseName")
                                val exId = exerciseNameToId[exName] ?: continue
                                val seId = database.workoutDao().insertSessionExercise(
                                    SessionExerciseEntity(
                                        sessionId = sessionId,
                                        exerciseId = exId,
                                        orderIndex = seObj.optInt("orderIndex", j),
                                        note = seObj.optString("note", "")
                                    )
                                )

                                if (seObj.has("sets")) {
                                    val stArray = seObj.getJSONArray("sets")
                                    val stList = mutableListOf<SetLogEntity>()
                                    for (k in 0 until stArray.length()) {
                                        val stObj = stArray.getJSONObject(k)
                                        val rawSetType = stObj.optString("setType", "WORKING")
                                        val validSetType = if (com.gymlog.app.domain.model.SetType.isValid(rawSetType)) rawSetType else "WORKING"
                                        stList.add(
                                            SetLogEntity(
                                                sessionExerciseId = seId,
                                                setOrder = stObj.optInt("setOrder", k),
                                                weightKg = stObj.optDouble("weightKg", 0.0),
                                                reps = stObj.optInt("reps", 0),
                                                rpe = if (stObj.isNull("rpe")) null else stObj.getDouble("rpe"),
                                                isDone = stObj.optBoolean("isDone", true),
                                                setType = validSetType
                                            )
                                        )
                                    }
                                    if (stList.isNotEmpty()) {
                                        database.workoutDao().insertSetLogs(stList)
                                    }
                                }
                            }
                        }
                    }
                }

                // 5. Schedule
                if (root.has("schedule")) {
                    val scArray = root.getJSONArray("schedule")
                    for (i in 0 until scArray.length()) {
                        val scObj = scArray.getJSONObject(i)
                        val day = scObj.getInt("dayOfWeek")
                        val rName = if (scObj.isNull("routineName")) null else scObj.getString("routineName")
                        val rId = rName?.let { routineNameToId[it] }
                        database.scheduleDao().insertOrUpdateSchedule(
                            ScheduleEntryEntity(
                                dayOfWeek = day,
                                routineId = rId
                            )
                        )
                    }
                }
            }

            Result.success(ImportStats(exercisesCount, routinesCount, sessionsCount))
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException("Failed to restore backup: ${e.localizedMessage ?: "corrupt or invalid file"}", e))
        }
    }
}
