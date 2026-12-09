package za.org.aurorah.hub.data

/** Pure input-validation helpers. Kept free of Android classes so they can be unit tested on the JVM. */
object Validation {
    private val EMAIL = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val SA_PHONE = Regex("^(\\+27|0)[0-9]{9}$")

    fun isValidEmail(s: String) = EMAIL.matches(s.trim())

    /** Returns a user-friendly error or null when the password is acceptable. */
    fun passwordError(p: String): String? = when {
        p.length < 8 -> "Password must be at least 8 characters"
        p.none { it.isDigit() } -> "Password must contain a number"
        p.none { it.isUpperCase() } -> "Password must contain an uppercase letter"
        else -> null
    }

    fun isValidPhone(s: String) = SA_PHONE.matches(s.replace(" ", ""))

    fun nameError(s: String): String? =
        if (s.trim().length < 2) "Please enter your full name" else null

    /** Parses a rand amount; null when invalid, zero, negative or unrealistically large. */
    fun parseAmount(s: String): Double? {
        val v = s.trim().replace(",", ".").toDoubleOrNull() ?: return null
        return if (v > 0 && v <= 1_000_000) v else null
    }

    fun parseHousehold(s: String): Int? {
        val v = s.trim().toIntOrNull() ?: return null
        return if (v in 1..30) v else null
    }
}
