package com.example.ui.screens

import android.app.Application
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ui.MicescapeApp
import com.example.ui.viewmodel.MicescapeViewModel
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth

@Composable
fun AccountGate() {
    val application = LocalContext.current.applicationContext as Application
    val auth = remember {
        FirebaseApp.getApps(application).firstOrNull { it.name == FirebaseApp.DEFAULT_APP_NAME }
            ?.let { FirebaseAuth.getInstance(it) }
    }
    if (auth == null) {
        Text("Account service is not configured.", Modifier.padding(24.dp))
        return
    }

    var user by remember { mutableStateOf(auth.currentUser) }
    var verifiedUid by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    fun verifySession() {
        val current = auth.currentUser ?: return
        busy = true
        current.reload().addOnCompleteListener { refresh ->
            if (auth.currentUser?.uid == current.uid && refresh.isSuccessful && current.isEmailVerified) {
                current.getIdToken(true).addOnCompleteListener { token ->
                    if (auth.currentUser?.uid == current.uid && token.isSuccessful) {
                        verifiedUid = current.uid
                        message = ""
                    } else message = "Could not refresh your session. Try again."
                    busy = false
                }
            } else {
                message = if (refresh.isSuccessful) "Open the verification link in your email first."
                    else "Could not verify your session. Try again or sign out."
                busy = false
            }
        }
    }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener {
            user = it.currentUser
            if (verifiedUid != user?.uid) verifiedUid = null
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }
    LaunchedEffect(Unit) { if (auth.currentUser != null) verifySession() }

    val account = user
    if (account != null && account.uid == verifiedUid) {
        val factory = remember(account.uid) {
            viewModelFactory {
                initializer { MicescapeViewModel(application, account.uid, account.email.orEmpty()) }
            }
        }
        key(account.uid) {
            MicescapeApp(viewModel = viewModel(key = account.uid, factory = factory))
        }
        return
    }

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var signingUp by remember { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("MICESCAPE", style = MaterialTheme.typography.headlineMedium)
        if (account == null) {
            Text(if (signingUp) "Create your account" else "Sign in")
            OutlinedTextField(email, { email = it }, label = { Text("Email") }, singleLine = true)
            OutlinedTextField(
                password, { password = it }, label = { Text("Password") },
                visualTransformation = PasswordVisualTransformation(), singleLine = true
            )
            Button(enabled = !busy && email.isNotBlank() && password.isNotBlank(), onClick = {
                if (signingUp && password.length < 12) {
                    message = "Use at least 12 characters for your password."
                } else {
                    busy = true
                    message = ""
                    val operation = if (signingUp) auth.createUserWithEmailAndPassword(email.trim(), password)
                        else auth.signInWithEmailAndPassword(email.trim(), password)
                    operation.addOnCompleteListener { result ->
                        if (!result.isSuccessful) {
                            message = "Could not continue. Check your details or reset your password."
                            busy = false
                        } else {
                            password = ""
                            if (signingUp) {
                                result.result.user?.sendEmailVerification()?.addOnCompleteListener { sent ->
                                    message = if (sent.isSuccessful) "Verification email sent." else "Could not send the email. Try resending."
                                    busy = false
                                } ?: run { busy = false }
                            } else verifySession()
                        }
                    }
                }
            }) { Text(if (signingUp) "Create account" else "Sign in") }
            TextButton(enabled = !busy, onClick = { signingUp = !signingUp; message = "" }) {
                Text(if (signingUp) "Back to sign in" else "Create an account")
            }
            TextButton(enabled = !busy && email.isNotBlank(), onClick = {
                busy = true
                auth.sendPasswordResetEmail(email.trim()).addOnCompleteListener {
                    message = "If the account exists, check your inbox for a password reset link."
                    busy = false
                }
            }) { Text("Reset password") }
        } else {
            Text("Verify ${account.email.orEmpty()} to use the app.")
            Button(enabled = !busy, onClick = { verifySession() }) { Text("I've verified my email") }
            TextButton(enabled = !busy, onClick = {
                busy = true
                account.sendEmailVerification().addOnCompleteListener {
                    message = if (it.isSuccessful) "Verification email sent." else "Could not send the email. Try again later."
                    busy = false
                }
            }) { Text("Resend verification email") }
            TextButton(enabled = !busy, onClick = { auth.signOut(); message = "" }) { Text("Sign out") }
        }
        if (busy) LinearProgressIndicator()
        if (message.isNotBlank()) Text(message)
    }
}
