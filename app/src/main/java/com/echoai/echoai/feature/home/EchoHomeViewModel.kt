package com.echoai.echoai.feature.home

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.CurrencyBitcoin
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.SsidChart
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.echoai.echoai.data.SupabaseClientProvider
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.Serializable
import java.util.UUID
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

data class EchoCardData(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val icon: ImageVector,
    val scheduleTime: String,
    val isActive: Boolean,
    val hasNew: Boolean,
    val category: String,
    val gradient: Brush,
    val height: CardHeight,
    val preview: String,
    val justRan: Boolean,
    val lastRun: String,
    val summary: String,
    val keyPoints: List<String>
)

enum class CardHeight { Short, Medium, Tall }

data class NewsFeedItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val time: String,
    val icon: ImageVector,
    val gradient: Brush,
    val summary: String,
    val keyPoints: List<String>
)

data class EchoHomeUiState(
    val echoes: List<EchoCardData> = emptyList(),
    val newsFeed: List<NewsFeedItem> = emptyList(),
    val hasEchoes: Boolean = false,
    val expandedCardId: String? = null,
    val hasNewNotification: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null
)

@Serializable
data class EchoRecord(
    val id: String,
    val title: String,
    val schedule_time: String,
    val is_active: Boolean,
    val category: String? = null
)

@Serializable
data class EchoResultRecord(
    val id: String,
    val echo_id: String,
    val summary: String? = null,
    val fetched_at: String? = null
)

class EchoHomeViewModel : ViewModel() {

    private val supabase = SupabaseClientProvider.client
    private var bannerJob: Job? = null

    private val _uiState = MutableStateFlow(EchoHomeUiState())
    val uiState: StateFlow<EchoHomeUiState> = _uiState.asStateFlow()

    init {
        loadEchoes()
    }

    private fun loadEchoes() {
        viewModelScope.launch {
            try {
                val echoes = supabase.postgrest["echoes"]
                    .select()
                    .decodeList<EchoRecord>()

                val results = supabase.postgrest["echo_results"]
                    .select()
                    .order(column = "fetched_at", order = Order.DESCENDING)
                    .decodeList<EchoResultRecord>()

                val cards = echoes.map { record ->
                    val latest = results.firstOrNull { it.echo_id == record.id }
                    record.toCard(latest)
                }

                val hasNew = cards.any { it.justRan || it.hasNew }

                _uiState.update {
                    it.copy(
                        echoes = cards,
                        newsFeed = cards.take(3).map(::mapToNewsItem),
                        hasEchoes = cards.isNotEmpty(),
                        isRefreshing = false,
                        hasNewNotification = hasNew,
                        errorMessage = null,
                    )
                }
                if (hasNew) {
                    scheduleBannerAutoDismiss()
                } else {
                    bannerJob?.cancel()
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isRefreshing = false,
                        errorMessage = e.message ?: "Unable to load echoes."
                    )
                }
            }
        }
    }

    fun setExpandedCard(echoId: String?) {
        _uiState.update { it.copy(expandedCardId = echoId) }
    }

    fun refresh() {
        if (_uiState.value.isRefreshing) return
        _uiState.update { it.copy(isRefreshing = true) }
        loadEchoes()
    }

    private fun scheduleBannerAutoDismiss() {
        bannerJob?.cancel()
        bannerJob = viewModelScope.launch {
            delay(5000)
            _uiState.update { it.copy(hasNewNotification = false) }
        }
    }

    private fun EchoRecord.toCard(latest: EchoResultRecord?): EchoCardData {
        val categorySafe = category ?: "general"
        return EchoCardData(
            id = id,
            title = title,
            icon = iconForCategory(categorySafe),
            scheduleTime = schedule_time,
            isActive = is_active,
            hasNew = latest != null,
            category = categorySafe,
            gradient = gradientForCategory(categorySafe),
            height = heightForCategory(categorySafe),
            preview = latest?.summary ?: "No summary yet",
            justRan = recentlyFetched(latest?.fetched_at),
            lastRun = relativeTimeFromNow(latest?.fetched_at),
            summary = latest?.summary ?: "",
            keyPoints = extractKeyPoints(latest?.summary)
        )
    }

    private fun recentlyFetched(timestamp: String?): Boolean {
        val instant = timestamp?.toInstantOrNull() ?: return false
        val duration = Clock.System.now() - instant
        return duration in Duration.ZERO..10.minutes
    }

    private fun relativeTimeFromNow(timestamp: String?): String {
        val instant = timestamp?.toInstantOrNull() ?: return "--"
        val now = Clock.System.now()
        val duration = now - instant
        return when {
            duration < 1.minutes -> "Just now"
            duration < 60.minutes -> "${duration.inWholeMinutes} min ago"
            duration < 24.hours -> "${duration.inWholeHours} hr ago"
            else -> instant.toLocalDateTime(TimeZone.currentSystemDefault()).run {
                "${month.name.lowercase().replaceFirstChar { it.uppercase() }} $day"
            }
        }
    }

    private fun extractKeyPoints(summary: String?): List<String> {
        if (summary.isNullOrBlank()) return emptyList()
        return summary.split(".")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .take(3)
    }

    private fun mapToNewsItem(card: EchoCardData): NewsFeedItem = NewsFeedItem(
        title = card.title,
        time = card.scheduleTime,
        icon = card.icon,
        gradient = card.gradient,
        summary = card.summary.ifEmpty { card.preview },
        keyPoints = card.keyPoints.ifEmpty { listOf("Tap to view details") }
    )

    private fun iconForCategory(category: String): ImageVector = when (category.lowercase()) {
        "finance" -> Icons.Rounded.SsidChart
        "gaming" -> Icons.Rounded.Gamepad
        "weather" -> Icons.Rounded.Cloud
        "sports" -> Icons.Rounded.Newspaper
        "crypto" -> Icons.Rounded.CurrencyBitcoin
        else -> Icons.Rounded.GraphicEq
    }

    private fun gradientForCategory(category: String): Brush = when (category.lowercase()) {
        "finance" -> Brush.linearGradient(listOf(Color(0xFF9E7758), Color(0xFF705748)))
        "gaming" -> Brush.linearGradient(listOf(Color(0xFF705748), Color(0xFF4A4240)))
        "weather" -> Brush.linearGradient(listOf(Color(0xFF4A4240), Color(0xFF302D2E)))
        "sports" -> Brush.linearGradient(listOf(Color(0xFF9E7758), Color(0xFF705748)))
        "crypto" -> Brush.linearGradient(listOf(Color(0xFF705748), Color(0xFF4A4240)))
        else -> Brush.linearGradient(listOf(Color(0xFF4A4240), Color(0xFF302D2E)))
    }

    private fun heightForCategory(category: String): CardHeight = when (category.lowercase()) {
        "finance" -> CardHeight.Tall
        "gaming" -> CardHeight.Medium
        "weather" -> CardHeight.Short
        "sports" -> CardHeight.Medium
        else -> CardHeight.Short
    }

    private fun String.toInstantOrNull(): Instant? = runCatching { Instant.parse(this) }.getOrNull()
}
