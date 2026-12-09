package za.org.aurorah.hub

import org.junit.Assert.assertEquals
import org.junit.Test
import za.org.aurorah.hub.data.parseApiError

class ApiErrorTest {
    @Test fun readsServerMessage() =
        assertEquals("That email is already registered", parseApiError("""{"error":"That email is already registered"}"""))
    @Test fun fallsBackOnEmptyBody() =
        assertEquals("Something went wrong. Please try again.", parseApiError(null))
    @Test fun fallsBackOnHtmlOrGarbage() =
        assertEquals("Something went wrong. Please try again.", parseApiError("<html>502 Bad Gateway</html>"))
    @Test fun fallsBackWhenKeyMissing() =
        assertEquals("Something went wrong. Please try again.", parseApiError("""{"ok":true}"""))
}
