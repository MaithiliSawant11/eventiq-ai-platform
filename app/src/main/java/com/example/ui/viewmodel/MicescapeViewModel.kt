package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.EventEntity
import com.example.data.local.PaymentEntity
import com.example.data.local.VendorEntity
import com.example.data.repository.MicescapeRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class CreateEventFormState(
    val eventName: String = "",
    val eventType: String = "",
    val primaryDate: String = "",
    val startTime: String = "",
    val city: String = "Bengaluru",
    val guestCountString: String = "",
    val budgetEstimateString: String = "",
    val currentStep: Int = 1
)

class MicescapeViewModel(application: Application, uid: String, val userEmail: String) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application, viewModelScope, uid)
    private val repository = MicescapeRepository(db.micescapeDao())

    // Selected Category for Vendors Filter
    private val _selectedVendorCategory = MutableStateFlow("All Vendors")
    val selectedVendorCategory: StateFlow<String> = _selectedVendorCategory.asStateFlow()

    // Selected Location for Vendors Filter
    private val _selectedLocation = MutableStateFlow("Bengaluru, Karnataka")
    val selectedLocation: StateFlow<String> = _selectedLocation.asStateFlow()

    val userName = userEmail.substringBefore('@')
    val userRole = "Verified account"

    // Vendors Stream
    val vendors: StateFlow<List<VendorEntity>> = _selectedVendorCategory
        .flatMapLatest { category -> repository.getVendorsByCategory(category) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Events Stream
    val events: StateFlow<List<EventEntity>> = repository.allEvents
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Payments Stream
    val payments: StateFlow<List<PaymentEntity>> = repository.allPayments
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Create Event Form State
    private val _formState = MutableStateFlow(CreateEventFormState())
    val formState: StateFlow<CreateEventFormState> = _formState.asStateFlow()

    // Toast notification state
    private val _userNotification = MutableSharedFlow<String>()
    val userNotification = _userNotification.asSharedFlow()

    // Calculated Predicted Budget based on Guest Count and City
    val predictedBudget: StateFlow<Double> = _formState.map { form ->
        val guests = form.guestCountString.toIntOrNull() ?: 0
        val multiplier = when (form.city.lowercase()) {
            "mumbai", "delhi", "delhi / ncr" -> 4500.0
            "bengaluru", "pune" -> 3500.0
            "jaipur", "hyderabad", "chennai" -> 2800.0
            else -> 2500.0
        }
        guests * multiplier
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    fun selectVendorCategory(category: String) {
        _selectedVendorCategory.value = category
    }

    fun selectLocation(location: String) {
        _selectedLocation.value = location
    }

    fun toggleFavorite(vendorId: String, currentFavorite: Boolean) {
        viewModelScope.launch {
            repository.toggleFavorite(vendorId, currentFavorite)
            val msg = if (!currentFavorite) "Vendor added to saved favorites" else "Vendor removed from favorites"
            _userNotification.emit(msg)
        }
    }

    fun updateFormName(name: String) {
        _formState.update { it.copy(eventName = name) }
    }

    fun updateFormType(type: String) {
        _formState.update { it.copy(eventType = type) }
    }

    fun updateFormDate(date: String) {
        _formState.update { it.copy(primaryDate = date) }
    }

    fun updateFormTime(time: String) {
        _formState.update { it.copy(startTime = time) }
    }

    fun updateFormCity(city: String) {
        _formState.update { it.copy(city = city) }
    }

    fun updateFormGuests(guests: String) {
        _formState.update { it.copy(guestCountString = guests) }
    }

    fun updateFormBudget(budget: String) {
        _formState.update { it.copy(budgetEstimateString = budget) }
    }

    fun updateFormStep(step: Int) {
        _formState.update { it.copy(currentStep = step) }
    }

    fun saveEvent(isDraft: Boolean = false, onSuccess: () -> Unit) {
        val form = _formState.value
        val name = form.eventName.ifBlank { "Untitled Event" }
        val guestCount = form.guestCountString.toIntOrNull() ?: 100
        val budget = form.budgetEstimateString.toDoubleOrNull() ?: predictedBudget.value.let { if (it > 0) it else 500000.0 }

        val newEvent = EventEntity(
            id = "e_${System.currentTimeMillis()}",
            name = name,
            eventType = form.eventType.ifBlank { "Wedding" },
            primaryDate = form.primaryDate.ifBlank { "Oct 25, 2024" },
            startTime = form.startTime.ifBlank { "18:00" },
            city = form.city.ifBlank { "Bengaluru" },
            guestCount = guestCount,
            budgetEstimate = budget,
            status = if (isDraft) "Draft" else "Active",
            categoryBadge = form.eventType.ifBlank { "Special Celebration" },
            imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuDx-LhDujTTPy3eftJHtM7V0uAmr7TQIaNso9o8TW7WwVWZKqO1Yk12sMg9LWAGjdyHCtqdQZG9LKOZQeOoFnYH9PV9K0eGS06EELR12VMt9Pb6pUseLVRP3GnYxwVuMA28K-yed4AKOARauik0yjEMFjzU-7eufqil32DgjLaDuCCu6_crMWmQorJ46MyroDFZHFZP7P69kOFEq02enP9ZHlnAao8rcv1EVaBe8OaD-Ko8Q3hHxoxE"
        )

        viewModelScope.launch {
            repository.createEvent(newEvent)
            _userNotification.emit(if (isDraft) "Event draft saved!" else "Event created successfully!")
            _formState.value = CreateEventFormState() // reset form
            onSuccess()
        }
    }

    fun reconcilePayments() {
        viewModelScope.launch {
            repository.reconcileAllPayments()
            _userNotification.emit("All vendor payments reconciled!")
        }
    }

    fun deleteAccount(password: String, onError: (String) -> Unit) {
        val auth = com.google.firebase.auth.FirebaseAuth.getInstance()
        val user = auth.currentUser
        if (user == null || user.email != userEmail) {
            onError("Sign in again to delete your account.")
            return
        }
        val credential = com.google.firebase.auth.EmailAuthProvider.getCredential(userEmail, password)
        user.reauthenticate(credential).addOnCompleteListener { authenticated ->
            if (!authenticated.isSuccessful) {
                onError("Could not confirm your password. Try again.")
                return@addOnCompleteListener
            }
            user.delete().addOnCompleteListener { deleted ->
                if (deleted.isSuccessful) {
                    viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) { db.clearAllTables() }
                    auth.signOut()
                } else onError("Could not delete the account. Try again.")
            }
        }
    }

    fun signOut() {
        com.google.firebase.auth.FirebaseAuth.getInstance().signOut()
    }
}
