package tj.shahrvand.app

import org.junit.Assert.assertEquals
import org.junit.Test

class AuthErrorCodeParserTest {
    @Test
    fun prefersSpecificSupabaseErrorCodeOverGenericFields() {
        assertEquals(
            "refresh_token_not_found",
            AuthErrorCodeParser.from("refresh_token_not_found", "bad_request", "400")
        )
    }

    @Test
    fun prefersSpecificCodeOverGenericErrorField() {
        assertEquals(
            "refresh_token_not_found",
            AuthErrorCodeParser.from(null, "bad_request", "refresh_token_not_found")
        )
    }

    @Test
    fun fallsBackToErrorOrNonNumericCode() {
        assertEquals("invalid_grant", AuthErrorCodeParser.from(null, "invalid_grant", "400"))
        assertEquals("invalid_grant", AuthErrorCodeParser.from(null, null, "invalid_grant"))
    }

    @Test
    fun ignoresNumericHttpStatusAndBlankValues() {
        assertEquals("", AuthErrorCodeParser.from(null, null, "400"))
        assertEquals("", AuthErrorCodeParser.from("null", " ", null))
    }
}
