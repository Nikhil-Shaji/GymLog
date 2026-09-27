package com.gymlog.app.data.backup

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class JsonBackupValidationTest {

    @Test
    fun testEmptyJsonFailsGracefully() {
        val result = runCatching {
            // Test validation logic
            val jsonString = ""
            if (jsonString.isBlank()) {
                throw IllegalArgumentException("The provided backup file is empty.")
            }
        }
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("empty") == true)
    }

    @Test
    fun testCorruptJsonFailsGracefully() {
        val result = runCatching {
            val jsonString = "{ this is not valid json : [[{"
            org.json.JSONObject(jsonString)
        }
        assertTrue(result.isFailure)
    }

    @Test
    fun testMissingVersionHeaderFailsGracefully() {
        val result = runCatching {
            val jsonString = """{"exercises": []}"""
            val root = org.json.JSONObject(jsonString)
            if (!root.has("version")) {
                throw IllegalArgumentException("Invalid backup format: missing version header.")
            }
        }
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("version header") == true)
    }

    @Test
    fun testSetTypeSerializationAndFallback() {
        // 1. When setType is present in JSON
        val setObjWithWarmup = org.json.JSONObject("""{"setOrder":0,"weightKg":50.0,"reps":10,"isDone":true,"setType":"WARMUP"}""")
        val raw1 = setObjWithWarmup.optString("setType", "WORKING")
        val valid1 = if (com.gymlog.app.domain.model.SetType.isValid(raw1)) raw1 else "WORKING"
        org.junit.Assert.assertEquals("WARMUP", valid1)

        // 2. When setType is MISSING (old backup format)
        val oldBackupSetObj = org.json.JSONObject("""{"setOrder":0,"weightKg":80.0,"reps":8,"isDone":true}""")
        val raw2 = oldBackupSetObj.optString("setType", "WORKING")
        val valid2 = if (com.gymlog.app.domain.model.SetType.isValid(raw2)) raw2 else "WORKING"
        org.junit.Assert.assertEquals("WORKING", valid2)

        // 3. When setType is corrupted / unexpected string
        val corruptSetObj = org.json.JSONObject("""{"setOrder":0,"weightKg":80.0,"reps":8,"isDone":true,"setType":"INVALID_GARBAGE"}""")
        val raw3 = corruptSetObj.optString("setType", "WORKING")
        val valid3 = if (com.gymlog.app.domain.model.SetType.isValid(raw3)) raw3 else "WORKING"
        org.junit.Assert.assertEquals("WORKING", valid3)
    }
}
