package tj.shahrvand.app

import java.io.IOException
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthSessionFailurePolicyTest {
    @Test
    fun clearsSessionOnlyForMissingOrTerminalRefreshCredentials() {
        assertTrue(AuthSessionFailurePolicy.shouldClearSession(MissingAuthSessionException("missing")))
        assertTrue(AuthSessionFailurePolicy.shouldClearSession(AuthHttpException(401, "invalid_grant", "invalid refresh token")))
        assertTrue(AuthSessionFailurePolicy.shouldClearSession(AuthHttpException(400, "invalid_grant", "expired")))
        assertTrue(AuthSessionFailurePolicy.shouldClearSession(AuthHttpException(400, "refresh_token_not_found", "missing")))
        assertTrue(AuthSessionFailurePolicy.shouldClearSession(AuthHttpException(401, "refresh_token_already_used", "rotated token")))

        assertTrue(AuthSessionFailurePolicy.shouldClearSession(AuthHttpException(403, "session_not_found", "")))
        assertFalse(AuthSessionFailurePolicy.shouldClearSession(AuthHttpException(401, "", "unauthorized without a token error code")))
        assertFalse(AuthSessionFailurePolicy.shouldClearSession(AuthHttpException(401, "invalid_api_key", "project configuration error")))
        assertFalse(AuthSessionFailurePolicy.shouldClearSession(AuthHttpException(400, "invalid_request", "bad request")))
        assertFalse(AuthSessionFailurePolicy.shouldClearSession(AuthHttpException(429, "rate_limited", "slow down")))
        assertFalse(AuthSessionFailurePolicy.shouldClearSession(AuthHttpException(503, "service_unavailable", "offline")))
        assertFalse(AuthSessionFailurePolicy.shouldClearSession(IOException("network unavailable")))
    }
}
