package za.org.aurorah.hub

import org.junit.Assert.*
import org.junit.Test
import za.org.aurorah.hub.data.*

class MatchingTest {
    private val need = Need(category = "Logistics", suburb = "Kuils River")

    @Test fun skillMatchScoresHigherThanNoMatch() {
        val good = Volunteer(skills = "cooking, logistics", suburb = "Kuils River", availability = "Weekends")
        val bad = Volunteer(skills = "gardening", suburb = "Kuils River", availability = "Weekends")
        assertTrue(Matching.score(need, good) > Matching.score(need, bad))
    }

    @Test fun suggestExcludesNonMatchesAndInactive() {
        val vols = listOf(
            Volunteer(fullName = "A", skills = "logistics"),
            Volunteer(fullName = "B", skills = "gardening"),
            Volunteer(fullName = "C", skills = "logistics", status = "Inactive")
        )
        assertEquals(listOf("A"), Matching.suggest(need, vols).map { it.fullName })
    }

    @Test fun suburbBreaksTies() {
        val near = Volunteer(fullName = "Near", skills = "logistics", suburb = "Kuils River")
        val far = Volunteer(fullName = "Far", skills = "logistics", suburb = "Delft")
        assertEquals("Near", Matching.suggest(need, listOf(far, near)).first().fullName)
    }
}
