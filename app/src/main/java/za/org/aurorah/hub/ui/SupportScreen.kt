package za.org.aurorah.hub.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private val faqs = listOf(
    "How do I create an account?" to "On the login screen tap 'New here? Create an account'. Enter your name, email and a password with at least 8 characters, one number and one capital letter.",
    "Can I sign in with Google?" to "Yes. Tap 'Continue with Google' on the login screen and pick your Google account (single sign-on).",
    "How do I volunteer?" to "Open the Volunteer tab, fill in your contact details, skills and availability, then tap 'Register as volunteer'.",
    "How do I ask for help?" to "Open the Get help tab, choose what you need and how urgent it is, describe the need and submit. Your request starts as 'Open'.",
    "How do I donate?" to "Open the Donate tab, choose Money, Food or Clothing. For money enter an amount in rand. Your pledge is recorded; no card is charged in this version.",
    "How do I change my settings?" to "Open the Settings tab. You can change your display name, switch dark mode, notifications and low-data mode on or off.",
    "Why do I see an error under a field?" to "The app checks your input before saving. Fix the highlighted field and try again.",
    "Is my information safe?" to "Passwords are encrypted by the sign-in service and never stored by the app. Personal details can only be read by Aurorah administrators (POPIA).",
    "How do I log out?" to "Open Settings and tap 'Log out'."
)

/** In-app help system: expandable FAQ plus contact details. Full guide: USER_GUIDE.md in the repository. */
@Composable
fun SupportScreen() {
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Text("Help and user guide", style = MaterialTheme.typography.headlineSmall) }
        items(faqs) { (q, a) ->
            var open by remember { mutableStateOf(false) }
            Card(Modifier.fillMaxWidth().clickable { open = !open }) {
                Column(Modifier.padding(12.dp)) {
                    Text(q, style = MaterialTheme.typography.titleSmall)
                    if (open) Text(a, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        item { Text("Still stuck? Contact Aurorah Kuils River CAN through the website or Facebook page.", style = MaterialTheme.typography.bodySmall) }
    }
}
