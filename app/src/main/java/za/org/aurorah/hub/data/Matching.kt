package za.org.aurorah.hub.data

/**
 * Resource-matching logic from Task 1 ("Facilitate resource match").
 * Scores a volunteer against an open need: skill match is worth most, same suburb adds a bonus.
 */
object Matching {
    fun score(need: Need, v: Volunteer): Int {
        val skills = v.skills.split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }
        val cat = need.category.trim().lowercase()
        var s = 0
        if (cat.isNotEmpty() && skills.any { it == cat || it.contains(cat) || cat.contains(it) }) s += 10
        if (v.suburb.isNotBlank() && v.suburb.equals(need.suburb, ignoreCase = true)) s += 3
        if (v.availability.isNotBlank()) s += 1
        return s
    }

    /** Top volunteers whose skills actually match (score >= 10), best first. */
    fun suggest(need: Need, volunteers: List<Volunteer>, limit: Int = 3): List<Volunteer> =
        volunteers.filter { it.status == "Active" }
            .map { it to score(need, it) }
            .filter { it.second >= 10 }
            .sortedByDescending { it.second }
            .take(limit)
            .map { it.first }
}
