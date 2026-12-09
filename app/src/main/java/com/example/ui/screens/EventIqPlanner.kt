package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.planner.BudgetForest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.text.NumberFormat
import java.util.Locale

private data class Venue(val name: String, val capacity: Int, val source: String)

@Composable
fun EventIqPlanner(initialGuests: String) {
    val assets = LocalContext.current.assets
    val links = LocalUriHandler.current
    var model by remember { mutableStateOf<BudgetForest?>(null) }
    var venues by remember { mutableStateOf<List<Venue>>(emptyList()) }
    var loadError by remember { mutableStateOf(false) }
    var guests by rememberSaveable(initialGuests) { mutableStateOf(initialGuests.ifBlank { "200" }) }
    var eventType by rememberSaveable { mutableStateOf("") }
    var showTypes by remember { mutableStateOf(false) }
    var estimate by remember { mutableStateOf<String?>(null) }
    var matches by remember { mutableStateOf<List<Venue>?>(null) }
    LaunchedEffect(assets) {
        try {
            val loaded = withContext(Dispatchers.IO) {
                val forest = BudgetForest(assets.open("budget.forest"))
                val rows = JSONArray(assets.open("venues.json").bufferedReader().use { it.readText() })
                val listings = (0 until rows.length()).map { i ->
                    val row = rows.getJSONObject(i)
                    Venue(row.getString("venue_name"), row.optInt("capacity_max_clean"), row.optString("source_url"))
                }
                forest to listings
            }
            model = loaded.first
            venues = loaded.second
            if (eventType !in loaded.first.categories) eventType = loaded.first.categories.first()
        } catch (_: java.io.IOException) {
            loadError = true
        } catch (_: org.json.JSONException) {
            loadError = true
        }
    }

    val count = guests.toIntOrNull()?.takeIf { it > 0 }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Budget and venue planner", style = MaterialTheme.typography.titleLarge)
        if (loadError) Text("Planner files could not be loaded.")
        else if (model == null) LinearProgressIndicator()
        OutlinedTextField(
            guests, { guests = it; estimate = null; matches = null },
            label = { Text("Guest count") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            isError = guests.isNotBlank() && count == null
        )
        Box {
            OutlinedButton(onClick = { showTypes = true }, enabled = model != null) {
                Text(eventType.ifBlank { "Choose event type" })
            }
            DropdownMenu(expanded = showTypes, onDismissRequest = { showTypes = false }) {
                model?.categories.orEmpty().forEach { type ->
                    DropdownMenuItem(text = { Text(type) }, onClick = {
                        eventType = type
                        estimate = null
                        showTypes = false
                    })
                }
            }
        }
        Button(enabled = count != null && model != null, onClick = {
            val amount = model?.estimate(eventType, count ?: return@Button) ?: return@Button
            val currency = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
            currency.maximumFractionDigits = 0
            estimate = currency.format(amount)
        }) { Text("Estimate budget") }
        estimate?.let { Text("Demo estimate $it · Model trained on synthetic events") }

        Button(enabled = count != null && model != null, onClick = {
            val required = count ?: return@Button
            matches = venues.filter { it.capacity >= required }.sortedBy { it.capacity }.take(5)
        }) { Text("Find Mumbai venues") }
        matches?.let { rows ->
            if (rows.isEmpty()) Text("No Mumbai venue in the bundled directory fits this guest count.")
            rows.forEach { venue ->
                Text("${venue.name} · Capacity ${venue.capacity}")
                if (venue.source.startsWith("https://")) {
                    TextButton(onClick = { runCatching { links.openUri(venue.source) } }) { Text("View source") }
                }
            }
        }
    }
}
