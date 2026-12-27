package org.gamexos.nightchat

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NightHttpExceptionTest {
    private val rejectionCodes = listOf(
        "refresh_token_not_found", "refresh_token_already_used",
        "session_not_found", "session_expired"
    )

    @Test fun definitiveRefreshRejectionsInvalidateSession() {
        for (status in listOf(400, 401)) {
            for (code in rejectionCodes) {
                assertTrue("$status / $code", NightHttpException(status, code).invalidRefreshSession)
            }
        }
    }

    @Test fun transientAndUnrelatedErrorsPreserveSession() {
        for (status in listOf(403, 408, 429, 500, 502, 503, 504)) {
            for (code in rejectionCodes + listOf(null, "unexpected_failure")) {
                assertFalse("$status / $code", NightHttpException(status, code).invalidRefreshSession)
            }
        }
    }

    @Test fun ambiguousClientErrorsPreserveSession() {
        for (status in listOf(400, 401)) {
            for (code in listOf(null, "", "invalid_credentials", "unexpected_failure")) {
                assertFalse("$status / $code", NightHttpException(status, code).invalidRefreshSession)
            }
        }
    }
}
