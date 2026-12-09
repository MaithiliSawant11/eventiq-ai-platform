package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import kotlinx.coroutines.*
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

@Composable
fun EventIqPlanner() {
    var type by rememberSaveable { mutableStateOf("Networking Meetup") }
    var guests by rememberSaveable { mutableStateOf("200") }
    var expense by rememberSaveable { mutableStateOf("50000") }
    var result by rememberSaveable { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("EventIQ planner", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(type, { type = it }, label = { Text("Event type") })
        OutlinedTextField(guests, { guests = it }, label = { Text("Guest count") })
        OutlinedTextField(expense, { expense = it }, label = { Text("Planned expenses (₹) for success prediction") })
        for ((label, route) in listOf("Find Mumbai venues" to "/recommend/venues", "Estimate budget" to "/predict/budget", "Experimental success prediction" to "/predict/success")) {
            Button(enabled = !busy, onClick = action@{
                val count = guests.toIntOrNull()
                if (count == null || count !in 1..1000000) { result = "Enter a guest count from 1 to 1,000,000."; return@action }
                val body = JSONObject()
                if (route == "/recommend/venues") body.put("city", "Mumbai").put("guests", count)
                else {
                    if (type.isBlank()) { result = "Enter the event type."; return@action }
                    body.put("event_type", type.trim()).put("attendees", count)
                    if (route == "/predict/success") {
                        val value = expense.toDoubleOrNull()
                        if (value == null || !value.isFinite() || value < 0) { result = "Enter a valid expense amount."; return@action }
                        body.put("expenses", value)
                    }
                }
                busy = true
                result = "Loading…"
                scope.launch {
                    try {
                        val response = withContext(Dispatchers.IO) { request(route, body) }
                        result = when (route) {
                            "/predict/budget" -> "Demo budget estimate: ₹" + response.getLong("estimate_inr")
                            "/predict/success" -> "Experimental prediction: " + (if (response.getInt("experimental_class") == 1) "success" else "unsuccessful") + ". Accuracy on synthetic test events: 51.1%."
                            else -> {
                                val rows = response.getJSONArray("venues")
                                (0 until rows.length()).joinToString("\n") { i ->
                                    val row = rows.getJSONObject(i)
                                    row.getString("venue_name") + " · capacity " + row.getInt("capacity_max_clean")
                                }.ifEmpty { "No Mumbai venues match this guest count." }
                            }
                        }
                    } catch (e: CancellationException) { throw e }
                    catch (e: Exception) { result = e.localizedMessage ?: "Connection failed. Try again." }
                    finally { busy = false }
                }
            }) { Text(label) }
        }
        if (result.isNotEmpty()) Text(result)
    }
}

private fun request(route: String, body: JSONObject): JSONObject {
    require(BuildConfig.EVENTIQ_URL.isNotBlank()) { "Configure the EventIQ backend URL." }
    val url = URL(BuildConfig.EVENTIQ_URL.trimEnd('/') + route)
    require(url.protocol == "https" || (BuildConfig.DEBUG && url.protocol == "http")) {
        "A secure backend URL is required."
    }
    val user = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
        ?: error("Sign in again.")
    val token = com.google.android.gms.tasks.Tasks.await(
        user.getIdToken(false), 10, java.util.concurrent.TimeUnit.SECONDS
    ).token ?: error("Could not refresh your session.")
    val connection = url.openConnection() as HttpURLConnection
    try {
        connection.instanceFollowRedirects = false
        connection.setRequestProperty("Authorization", "Bearer $token")
        connection.requestMethod = "POST"
        connection.connectTimeout = 10000
        connection.readTimeout = 20000
        connection.doOutput = true
        connection.setRequestProperty("Content-Type", "application/json")
        connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
        check(connection.responseCode in 200..299) { "Server returned HTTP ${connection.responseCode}. Check the inputs and retry." }
        return JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
    } finally { connection.disconnect() }
}
