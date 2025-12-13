package com.echoai.echoai.feature.createecho

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.echoai.echoai.data.SupabaseClientProvider
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable

@Serializable
data class EchoRecord(
    val id: String = "",
    val user_id: String = "",
    val title: String = "",
    val query: String = "",
    val schedule_time: String = "",
    val is_active: Boolean = true,
    val created_at: String = "",
    val updated_at: String = ""
)

class CreateEchoViewModel : ViewModel() {
    private val supabase = SupabaseClientProvider.client

    // Form State
    private val _title = MutableStateFlow("")
    val title: StateFlow<String> = _title.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _selectedHour = MutableStateFlow(12)
    val selectedHour: StateFlow<Int> = _selectedHour.asStateFlow()

    private val _selectedMinute = MutableStateFlow(0)
    val selectedMinute: StateFlow<Int> = _selectedMinute.asStateFlow()

    private val _isAM = MutableStateFlow(true)
    val isAM: StateFlow<Boolean> = _isAM.asStateFlow()

    private val _showTimePicker = MutableStateFlow(false)
    val showTimePicker: StateFlow<Boolean> = _showTimePicker.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    // Validation - Title not empty
    val isTitleValid: StateFlow<Boolean> = title.combine(title) { t, _ ->
        t.isNotBlank()
    }.asStateFlow()

    // Validation - Query at least 10 chars
    val isQueryValid: StateFlow<Boolean> = query.combine(query) { q, _ ->
        q.length >= 10
    }.asStateFlow()

    // Overall validation - both fields valid
    val isValid: StateFlow<Boolean> = title.combine(query) { titleValue, queryValue ->
        titleValue.isNotBlank() && queryValue.length >= 10
    }.asStateFlow()

    // Formatted Time Display (12-hour format for UI)
    val formattedTime: StateFlow<String> = combine(
        selectedHour,
        selectedMinute,
        isAM
    ) { hour, minute, am ->
        val minuteStr = minute.toString().padStart(2, '0')
        "$hour:$minuteStr ${if (am) "AM" else "PM"}"
    }.asStateFlow()

    // Actions
    fun onTitleChanged(newTitle: String) {
        if (newTitle.length <= 50) {
            _title.value = newTitle
        }
    }

    fun onQueryChanged(newQuery: String) {
        if (newQuery.length <= 500) {
            _query.value = newQuery
        }
    }

    fun onHourSelected(hour: Int) {
        _selectedHour.value = hour
    }

    fun onMinuteSelected(minute: Int) {
        _selectedMinute.value = minute
    }

    fun toggleAMPM() {
        _isAM.value = !_isAM.value
    }

    fun toggleTimePicker() {
        _showTimePicker.value = !_showTimePicker.value
    }

    // Convert 12-hour format to 24-hour format for database
    private fun convertTo24Hour(hour12: Int, isAM: Boolean): Int {
        return when {
            hour12 == 12 && isAM -> 0      // 12:00 AM = 00:00
            hour12 == 12 && !isAM -> 12    // 12:00 PM = 12:00
            !isAM -> hour12 + 12           // 1:00 PM = 13:00
            else -> hour12                 // 1:00 AM = 01:00
        }
    }

    // Save to Supabase
    fun createEcho(userId: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _errorMessage.value = null

                // Convert 12-hour to 24-hour format
                val hour24 = convertTo24Hour(_selectedHour.value, _isAM.value)
                val timeString = String.format(
                    "%02d:%02d",
                    hour24,
                    _selectedMinute.value
                )

                val echo = mapOf(
                    "user_id" to userId,
                    "title" to _title.value.trim(),
                    "query" to _query.value.trim(),
                    "schedule_time" to timeString,
                    "is_active" to true,
                    "created_at" to Instant.now().toString()
                )

                supabase.postgrest["echoes"].insert(echo)

                _isLoading.value = false
                onSuccess()
            } catch (e: Exception) {
                _isLoading.value = false
                val errorMsg = e.message ?: "Failed to create echo"
                _errorMessage.value = errorMsg
                onError(errorMsg)
            }
        }
    }

    // Reset form
    fun resetForm() {
        _title.value = ""
        _query.value = ""
        _selectedHour.value = 12
        _selectedMinute.value = 0
        _isAM.value = true
        _showTimePicker.value = false
        _errorMessage.value = null
    }
}
