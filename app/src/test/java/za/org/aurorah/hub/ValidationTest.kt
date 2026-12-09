package za.org.aurorah.hub

import org.junit.Assert.*
import org.junit.Test
import za.org.aurorah.hub.data.*

class ValidationTest {
    @Test fun validEmailAccepted() = assertTrue(Validation.isValidEmail("a@b.co.za"))
    @Test fun invalidEmailRejected() = assertFalse(Validation.isValidEmail("not-an-email"))
    @Test fun shortPasswordRejected() = assertNotNull(Validation.passwordError("Ab1"))
    @Test fun passwordNeedsDigitAndUpper() {
        assertNotNull(Validation.passwordError("abcdefgh"))
        assertNotNull(Validation.passwordError("Abcdefgh"))
        assertNull(Validation.passwordError("Abcdefg1"))
    }
    @Test fun saPhoneFormats() {
        assertTrue(Validation.isValidPhone("0821234567"))
        assertTrue(Validation.isValidPhone("+27 82 123 4567"))
        assertFalse(Validation.isValidPhone("12345"))
    }
    @Test fun amountParsing() {
        assertEquals(150.5, Validation.parseAmount("150,5")!!, 0.001)
        assertNull(Validation.parseAmount("-5"))
        assertNull(Validation.parseAmount("abc"))
        assertNull(Validation.parseAmount("0"))
    }
    @Test fun householdRange() {
        assertEquals(4, Validation.parseHousehold("4"))
        assertNull(Validation.parseHousehold("0"))
        assertNull(Validation.parseHousehold("x"))
    }
}
