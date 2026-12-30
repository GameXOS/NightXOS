package org.gamexos.nightchat

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.lang.reflect.InvocationTargetException

@RunWith(AndroidJUnit4::class)
class NightApiSessionTest {
    private val first = "00000000-0000-0000-0000-000000000001"
    private val second = "00000000-0000-0000-0000-000000000002"

    private fun response(id: String = first) = JSONObject()
        .put("user", JSONObject().put("id", id))
        .put("access_token", "test-access")
        .put("refresh_token", "test-refresh")
        .put("expires_in", 3600)

    // Exercise the real response acceptance path without contacting production.
    private fun accept(api: NightApi, response: JSONObject) {
        val method = NightApi::class.java.getDeclaredMethod("acceptSession", JSONObject::class.java)
        method.isAccessible = true
        try {
            method.invoke(api, response)
        } catch (e: InvocationTargetException) {
            throw e.targetException
        }
    }

    private fun field(api: NightApi, name: String): Any? =
        NightApi::class.java.getDeclaredField(name).apply { isAccessible = true }.get(api)

    private fun assertCleared(api: NightApi) {
        assertNull(api.userId)
        assertNull(field(api, "token"))
        assertNull(field(api, "refreshToken"))
        assertEquals(0L, field(api, "expiresAt"))
    }

    private fun assertRejected(api: NightApi, invalid: JSONObject) {
        accept(api, response())
        assertEquals(first, api.userId)
        assertEquals("test-access", field(api, "token"))
        try {
            accept(api, invalid)
            fail("Invalid session was accepted")
        } catch (_: IllegalStateException) {
            assertCleared(api)
        }
    }

    @Test fun accountMismatchClearsExistingSession() {
        assertRejected(NightApi(), response(second))
    }

    @Test fun malformedIdentityClearsExistingSession() {
        assertRejected(NightApi(), response("invalid"))
    }

    @Test fun invalidCredentialsClearExistingSession() {
        for (invalid in listOf(
            response().put("access_token", ""),
            response().put("refresh_token", ""),
            response().put("expires_in", 0),
            response().put("expires_in", "3600"),
            response().put("expires_in", 604801)
        )) {
            assertRejected(NightApi(), invalid)
        }
    }

    @Test fun signOutClearsExistingSession() {
        val api = NightApi()
        accept(api, response())
        api.signOut()
        assertCleared(api)
    }
}
