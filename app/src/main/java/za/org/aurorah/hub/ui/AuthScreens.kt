package za.org.aurorah.hub.ui

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.launch
import za.org.aurorah.hub.AppViewModel
import za.org.aurorah.hub.R
import za.org.aurorah.hub.data.Validation

@Composable
fun LoginScreen(vm: AppViewModel, onRegister: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var pw by remember { mutableStateOf("") }
    var emailErr by remember { mutableStateOf<String?>(null) }
    var pwErr by remember { mutableStateOf<String?>(null) }
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()

    Column(
        Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
    ) {
        Text("Aurorah Hub", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.primary)
        Text("Kuils River Community Action Network", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(8.dp))
        Field("Email", email, { email = it; emailErr = null }, emailErr, KeyboardType.Email)
        Field("Password", pw, { pw = it; pwErr = null }, pwErr, password = true)
        Button(
            onClick = {
                emailErr = if (Validation.isValidEmail(email)) null else "Enter a valid email address"
                pwErr = if (pw.isEmpty()) "Enter your password" else null
                if (emailErr == null && pwErr == null) vm.login(email, pw)
            },
            enabled = !vm.busy, modifier = Modifier.fillMaxWidth()
        ) { Text(if (vm.busy) "Please wait..." else "Log in") }

        // Single sign-on (Google) through Android Credential Manager -> server verifies the token (POST auth/google)
        OutlinedButton(
            onClick = {
                scope.launch {
                    try {
                        val option = GetSignInWithGoogleOption.Builder(ctx.getString(R.string.google_web_client_id)).build()
                        val req = GetCredentialRequest.Builder().addCredentialOption(option).build()
                        val cred = CredentialManager.create(ctx).getCredential(ctx, req).credential
                        if (cred is CustomCredential && cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                            vm.googleSignIn(GoogleIdTokenCredential.createFrom(cred.data).idToken)
                        } else Log.w("LoginScreen", "Unexpected credential type")
                    } catch (e: GetCredentialException) {
                        Log.e("LoginScreen", "Google SSO cancelled/failed", e)
                        vm.message = "Google sign-in was cancelled or is unavailable"
                    }
                }
            },
            enabled = !vm.busy, modifier = Modifier.fillMaxWidth()
        ) { Text("Continue with Google") }

        TextButton(onClick = onRegister, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("New here? Create an account")
        }
    }
}

@Composable
fun RegisterScreen(vm: AppViewModel, onBack: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var pw by remember { mutableStateOf("") }
    var pw2 by remember { mutableStateOf("") }
    var errs by remember { mutableStateOf(mapOf<String, String>()) }

    Column(
        Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Create account", style = MaterialTheme.typography.headlineMedium)
        Text("Your password is encrypted by the authentication service and never stored in plain text.", style = MaterialTheme.typography.bodySmall)
        Field("Full name", name, { name = it }, errs["name"])
        Field("Email", email, { email = it }, errs["email"], KeyboardType.Email)
        Field("Password", pw, { pw = it }, errs["pw"], password = true)
        Field("Confirm password", pw2, { pw2 = it }, errs["pw2"], password = true)
        Button(
            onClick = {
                val e = mutableMapOf<String, String>()
                Validation.nameError(name)?.let { e["name"] = it }
                if (!Validation.isValidEmail(email)) e["email"] = "Enter a valid email address"
                Validation.passwordError(pw)?.let { e["pw"] = it }
                if (pw != pw2) e["pw2"] = "Passwords do not match"
                errs = e
                if (e.isEmpty()) vm.register(name, email, pw)
            },
            enabled = !vm.busy, modifier = Modifier.fillMaxWidth()
        ) { Text(if (vm.busy) "Please wait..." else "Register") }
        TextButton(onClick = onBack) { Text("Back to log in") }
    }
}
