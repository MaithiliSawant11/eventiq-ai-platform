package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.EventEntity
import com.example.data.local.MUMBAI_VENDOR_LOCATION
import com.example.data.local.VendorEntity
import com.example.data.repository.MicescapeRepository
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface UiState<out T> {
    object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class CreateEventFormState(
    val draft: EventEntity? = null,
    val eventName: String = "",
    val eventType: String = "",
    val primaryDate: String = "",
    val startTime: String = "",
    val city: String = "Bengaluru",
    val guestCountString: String = "",
    val budgetEstimateString: String = ""
)

class MicescapeViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application, viewModelScope)
    private val repository = MicescapeRepository(db.micescapeDao())

    // Selected Category for Vendors Filter
    private val _selectedVendorCategory = MutableStateFlow("All Vendors")
    val selectedVendorCategory: StateFlow<String> = _selectedVendorCategory.asStateFlow()

    // Selected Location for Vendors Filter
    private val _selectedLocation = MutableStateFlow(MUMBAI_VENDOR_LOCATION)
    val selectedLocation: StateFlow<String> = _selectedLocation.asStateFlow()

    val userName = "Demo Planner"

    // Vendors Stream
    val vendors: StateFlow<List<VendorEntity>> = combine(
        _selectedVendorCategory.flatMapLatest(repository::getVendorsByCategory),
        _selectedLocation
    ) { vendors, location ->
        vendors.filter { it.location == location }.sortedBy { it.websiteUrl.isBlank() }
    }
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

    // Create Event Form State
    private val _formState = MutableStateFlow(CreateEventFormState())
    val formState: StateFlow<CreateEventFormState> = _formState.asStateFlow()

    // Toast notification state
    private val _userNotification = MutableSharedFlow<String>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val userNotification = _userNotification.asSharedFlow()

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

    private val _savingEvent = MutableStateFlow(false)
    val savingEvent = _savingEvent.asStateFlow()

    fun editDraft(draft: EventEntity) {
        _formState.value = CreateEventFormState(
            draft = draft,
            eventName = draft.name,
            eventType = draft.eventType,
            primaryDate = draft.primaryDate,
            startTime = draft.startTime,
            city = draft.city,
            guestCountString = draft.guestCount.takeIf { it > 0 }?.toString().orEmpty(),
            budgetEstimateString = draft.budgetEstimate.takeIf { it > 0 }?.toString().orEmpty()
        )
    }

    fun clearEventForm() {
        _formState.value = CreateEventFormState()
    }

    fun saveEvent(isDraft: Boolean = false, onSuccess: () -> Unit) {
        val form = _formState.value
        val enteredGuests = form.guestCountString.toIntOrNull()
        val enteredBudget = form.budgetEstimateString.toDoubleOrNull()
        if ((!isDraft && (form.eventName.isBlank() || form.eventType.isBlank() ||
                form.primaryDate.isBlank() || form.startTime.isBlank() || enteredGuests == null)) ||
            (form.guestCountString.isNotBlank() && (enteredGuests == null || enteredGuests <= 0)) ||
            (form.budgetEstimateString.isNotBlank() && (enteredBudget == null || !enteredBudget.isFinite() || enteredBudget < 0))
        ) {
            viewModelScope.launch { _userNotification.emit("Enter the event details and a valid guest count and budget.") }
            return
        }
        val name = form.eventName.ifBlank { "Untitled Event" }
        val guestCount = enteredGuests ?: 0
        val budget = enteredBudget ?: 0.0

        if (!_savingEvent.compareAndSet(false, true)) return
        val newEvent = EventEntity(
            id = form.draft?.id ?: UUID.randomUUID().toString(),
            name = name,
            eventType = form.eventType,
            primaryDate = form.primaryDate,
            startTime = form.startTime,
            city = form.city.ifBlank { "Bengaluru" },
            guestCount = guestCount,
            budgetEstimate = budget,
            status = if (isDraft) "Draft" else "Active",
            categoryBadge = form.eventType.ifBlank { "Event" },
            createdAt = form.draft?.createdAt ?: System.currentTimeMillis()
        )

        viewModelScope.launch {
            try {
                repository.createEvent(newEvent)
                _userNotification.emit(if (isDraft) "Event draft saved!" else "Event created successfully!")
                if (_formState.value == form) {
                    clearEventForm()
                    onSuccess()
                }
            } catch (_: android.database.sqlite.SQLiteException) {
                _userNotification.emit("Could not save the event. Try again.")
            } finally {
                _savingEvent.value = false
            }
        }
    }

    fun deleteEvent(event: EventEntity) {
        viewModelScope.launch {
            repository.deleteEvent(event)
            _formState.update { form ->
                if (form.draft?.id == event.id) CreateEventFormState() else form
            }
        }
    }
}
