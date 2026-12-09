package za.org.aurorah.hub.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import za.org.aurorah.hub.AppViewModel
import za.org.aurorah.hub.data.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun fmt(ms: Long) = SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(ms))

/** Home: news feed for everyone, plus the impact dashboard and match suggestions for admins. */
@Composable
fun HomeScreen(vm: AppViewModel) {
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Welcome, ${vm.profile?.fullName?.substringBefore(" ") ?: "friend"}", style = MaterialTheme.typography.headlineSmall) }
        if (vm.isAdmin) {
            item {
                Text("Impact dashboard", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatCard("Volunteers", vm.volunteers.size.toString(), Modifier.weight(1f))
                    StatCard("Open needs", vm.needs.count { it.status == "Open" }.toString(), Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                StatCard("Donations received (R)", "%.0f".format(vm.donations.sumOf { it.amount }), Modifier.fillMaxWidth())
            }
            val open = vm.needs.filter { it.status == "Open" }.sortedByDescending { it.urgency == "High" }.take(5)
            if (open.isNotEmpty()) {
                item { Text("Suggested matches", style = MaterialTheme.typography.titleMedium) }
                items(open) { n ->
                    val m = Matching.suggest(n, vm.volunteers)
                    ElevatedCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp)) {
                            Text("${n.category} - ${n.suburb} (${n.urgency})", style = MaterialTheme.typography.titleSmall)
                            Text(if (m.isEmpty()) "No matching volunteer yet" else "Try: " + m.joinToString { it.fullName }, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
        item { Text("Latest news", style = MaterialTheme.typography.titleMedium) }
        if (vm.news.isEmpty()) item { Text("No news yet. Check back soon.", style = MaterialTheme.typography.bodySmall) }
        items(vm.news) { n ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text(n.title, style = MaterialTheme.typography.titleSmall)
                    Text(fmt(n.date), style = MaterialTheme.typography.labelSmall)
                    Text(n.body, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
fun VolunteerScreen(vm: AppViewModel) {
    var name by remember { mutableStateOf(vm.profile?.fullName ?: "") }
    var email by remember { mutableStateOf(vm.profile?.email ?: "") }
    var phone by remember { mutableStateOf("") }
    var skills by remember { mutableStateOf("") }
    var suburb by remember { mutableStateOf("") }
    var avail by remember { mutableStateOf("Weekends") }
    var errs by remember { mutableStateOf(mapOf<String, String>()) }

    Column(Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Volunteer with us", style = MaterialTheme.typography.headlineSmall)
        Field("Full name", name, { name = it }, errs["name"])
        Field("Email", email, { email = it }, errs["email"], KeyboardType.Email)
        Field("Phone (e.g. 082 123 4567)", phone, { phone = it }, errs["phone"], KeyboardType.Phone)
        Field("Skills (comma separated)", skills, { skills = it }, errs["skills"])
        Field("Suburb", suburb, { suburb = it }, errs["suburb"])
        ChoiceRow("Availability", listOf("Weekends", "Weekday evenings", "Saturdays", "Flexible"), avail) { avail = it }
        Button(
            onClick = {
                val e = mutableMapOf<String, String>()
                Validation.nameError(name)?.let { e["name"] = it }
                if (!Validation.isValidEmail(email)) e["email"] = "Enter a valid email"
                if (!Validation.isValidPhone(phone)) e["phone"] = "Enter a valid SA phone number"
                if (skills.isBlank()) e["skills"] = "List at least one skill"
                if (suburb.isBlank()) e["suburb"] = "Enter your suburb"
                errs = e
                if (e.isEmpty()) vm.submitVolunteer(Volunteer(fullName = name.trim(), email = email.trim(), phone = phone.trim(),
                    skills = skills.trim(), availability = avail, suburb = suburb.trim())) { skills = ""; phone = "" }
            },
            enabled = !vm.busy, modifier = Modifier.fillMaxWidth()
        ) { Text("Register as volunteer") }
    }
}

@Composable
fun HelpScreen(vm: AppViewModel) {
    var name by remember { mutableStateOf(vm.profile?.fullName ?: "") }
    var phone by remember { mutableStateOf("") }
    var suburb by remember { mutableStateOf("") }
    var household by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var cat by remember { mutableStateOf("Food parcel") }
    var urgency by remember { mutableStateOf("Medium") }
    var errs by remember { mutableStateOf(mapOf<String, String>()) }

    Column(Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Request assistance", style = MaterialTheme.typography.headlineSmall)
        Text("Your details are used only to arrange help (POPIA).", style = MaterialTheme.typography.bodySmall)
        Field("Full name", name, { name = it }, errs["name"])
        Field("Phone", phone, { phone = it }, errs["phone"], KeyboardType.Phone)
        Field("Suburb", suburb, { suburb = it }, errs["suburb"])
        Field("Household size", household, { household = it }, errs["household"], KeyboardType.Number)
        ChoiceRow("What do you need?", listOf("Food parcel", "Clothing", "Education", "Logistics", "Household items"), cat) { cat = it }
        ChoiceRow("Urgency", listOf("Low", "Medium", "High"), urgency) { urgency = it }
        Field("Describe the need", desc, { desc = it }, errs["desc"], singleLine = false)
        Button(
            onClick = {
                val e = mutableMapOf<String, String>()
                Validation.nameError(name)?.let { e["name"] = it }
                if (!Validation.isValidPhone(phone)) e["phone"] = "Enter a valid SA phone number"
                if (suburb.isBlank()) e["suburb"] = "Enter your suburb"
                if (Validation.parseHousehold(household) == null) e["household"] = "Enter a number between 1 and 30"
                if (desc.trim().length < 10) e["desc"] = "Please describe the need (at least 10 characters)"
                errs = e
                if (e.isEmpty()) vm.submitNeed(Need(fullName = name.trim(), phone = phone.trim(), suburb = suburb.trim(),
                    category = cat, description = desc.trim(), urgency = urgency,
                    householdSize = Validation.parseHousehold(household)!!)) { desc = ""; household = "" }
            },
            enabled = !vm.busy, modifier = Modifier.fillMaxWidth()
        ) { Text("Submit request") }
    }
}

@Composable
fun DonateScreen(vm: AppViewModel) {
    var name by remember { mutableStateOf(vm.profile?.fullName ?: "") }
    var amount by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("Money") }
    var method by remember { mutableStateOf("EFT") }
    var errs by remember { mutableStateOf(mapOf<String, String>()) }

    Column(Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Donate", style = MaterialTheme.typography.headlineSmall)
        Text("This records your pledge. Card payments are not processed in this version.", style = MaterialTheme.typography.bodySmall)
        Field("Donor name", name, { name = it }, errs["name"])
        ChoiceRow("Donation type", listOf("Money", "Food", "Clothing"), type) { type = it }
        if (type == "Money") {
            Field("Amount (R)", amount, { amount = it }, errs["amount"], KeyboardType.Decimal)
            ChoiceRow("Payment method", listOf("EFT", "Card", "Cash"), method) { method = it }
        }
        Button(
            onClick = {
                val e = mutableMapOf<String, String>()
                Validation.nameError(name)?.let { e["name"] = it }
                val amt = if (type == "Money") Validation.parseAmount(amount) else 0.0
                if (amt == null) e["amount"] = "Enter an amount greater than 0"
                errs = e
                if (e.isEmpty()) vm.submitDonation(Donation(donorName = name.trim(), type = type, amount = amt ?: 0.0,
                    paymentMethod = if (type == "Money") method else "In kind", status = "Pledged")) { amount = "" }
            },
            enabled = !vm.busy, modifier = Modifier.fillMaxWidth()
        ) { Text("Submit donation") }
    }
}

@Composable
fun SettingsScreen(vm: AppViewModel, onHelp: () -> Unit) {
    val dark by vm.darkMode.collectAsState()
    val notif by vm.notifications.collectAsState()
    val low by vm.lowData.collectAsState()
    var name by remember(vm.profile) { mutableStateOf(vm.profile?.fullName ?: "") }
    var err by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Settings", style = MaterialTheme.typography.headlineSmall)
        Text(vm.profile?.email ?: "", style = MaterialTheme.typography.bodySmall)
        Field("Display name", name, { name = it; err = null }, err)
        Button(onClick = {
            err = Validation.nameError(name)
            if (err == null) vm.updateName(name)
        }, enabled = !vm.busy) { Text("Save name") }
        HorizontalDivider()
        SettingRow("Dark mode", dark) { vm.setDark(it) }
        SettingRow("News notifications", notif) { vm.setNotifications(it) }
        SettingRow("Low-data mode", low) { vm.setLowData(it) }
        HorizontalDivider()
        OutlinedButton(onClick = onHelp, modifier = Modifier.fillMaxWidth()) { Text("Help and user guide") }
        OutlinedButton(onClick = { vm.signOut() }, modifier = Modifier.fillMaxWidth()) { Text("Log out") }
    }
}

@Composable
private fun SettingRow(label: String, value: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
        Text(label)
        Switch(checked = value, onCheckedChange = onChange)
    }
}
