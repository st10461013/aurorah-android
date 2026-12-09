package za.org.aurorah.hub

import android.app.Application
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import za.org.aurorah.hub.data.*

private const val TAG = "AppViewModel"

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = Repository(app)
    private val settings = SettingsStore(app)

    val darkMode = settings.darkMode.stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val notifications = settings.notifications.stateIn(viewModelScope, SharingStarted.Eagerly, true)
    val lowData = settings.lowData.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    var signedIn by mutableStateOf(repo.isSignedIn); private set
    var busy by mutableStateOf(false); private set
    var message by mutableStateOf<String?>(null)
    var profile by mutableStateOf<UserProfile?>(null); private set
    var news by mutableStateOf<List<NewsItem>>(emptyList()); private set
    var needs by mutableStateOf<List<Need>>(emptyList()); private set
    var volunteers by mutableStateOf<List<Volunteer>>(emptyList()); private set
    var donations by mutableStateOf<List<Donation>>(emptyList()); private set

    val isAdmin get() = profile?.role == "admin"

    /** ApiException messages come from the server and are already user friendly. */
    private fun friendly(e: Throwable?): String = when (e) {
        is ApiException -> e.message ?: "Something went wrong"
        else -> "Could not complete that. Please check your details and try again."
    }

    private fun run(block: suspend () -> Result<Unit>, onOk: () -> Unit = {}) = viewModelScope.launch {
        busy = true
        val r = block()
        busy = false
        if (r.isSuccess) onOk() else message = friendly(r.exceptionOrNull())
    }

    fun login(email: String, pw: String) = run({ repo.login(email, pw) }) { afterAuth() }
    fun register(name: String, email: String, pw: String) = run({ repo.register(name, email, pw) }) { afterAuth() }
    fun googleSignIn(token: String) = run({ repo.signInWithGoogle(token) }) { afterAuth() }

    private fun afterAuth() { signedIn = true; refresh() }

    fun signOut() {
        repo.signOut(); signedIn = false; profile = null
        needs = emptyList(); volunteers = emptyList(); donations = emptyList()
    }

    fun refresh() = viewModelScope.launch {
        Log.d(TAG, "refresh data")
        profile = repo.profile()
        if (profile == null && !repo.isSignedIn) { signOut(); return@launch }   // token expired
        news = repo.news()
        if (isAdmin) { needs = repo.needs(); volunteers = repo.volunteers(); donations = repo.donations() }
    }

    fun submitVolunteer(v: Volunteer, onOk: () -> Unit) = run({ repo.addVolunteer(v) }) {
        message = "Thank you! Your volunteer registration was received."; onOk(); refresh()
    }
    fun submitNeed(n: Need, onOk: () -> Unit) = run({ repo.addNeed(n) }) {
        message = "Request submitted. Status: Open."; onOk(); refresh()
    }
    fun submitDonation(d: Donation, onOk: () -> Unit) = run({ repo.addDonation(d) }) {
        message = "Donation pledge recorded. Thank you!"; onOk(); refresh()
    }
    fun updateName(name: String) = run({ repo.updateName(name) }) {
        message = "Name updated"; refresh()
    }

    fun setDark(v: Boolean) = viewModelScope.launch { settings.setDarkMode(v) }
    fun setNotifications(v: Boolean) = viewModelScope.launch { settings.setNotifications(v) }
    fun setLowData(v: Boolean) = viewModelScope.launch { settings.setLowData(v) }
}
