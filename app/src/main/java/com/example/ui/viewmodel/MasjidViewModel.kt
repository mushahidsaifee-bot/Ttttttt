package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AdhanPlayerController
import com.example.audio.AdhanPlayerState
import com.example.data.LocalPreferences
import com.example.data.MasjidRepository
import com.example.data.PreferencesRepository
import com.example.data.model.AdhanSettings
import com.example.data.model.AppSettings
import com.example.data.model.CalendarEvent
import com.example.data.model.ContactSettings
import com.example.data.model.DonationSettings
import com.example.data.model.GalleryCategory
import com.example.data.model.GalleryItem
import com.example.data.model.HomeBanner
import com.example.data.model.Inquiry
import com.example.data.model.MosqueInfo
import com.example.data.model.NotificationItem
import com.example.data.model.OrganisationSettings
import com.example.data.model.PrayerTimings
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.unwrapFirestoreMessage
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

data class PrayerEntry(
    val name: String,
    val adhanTime: String,
    val jamaatTime: String,
    val isNext: Boolean
)

data class NextPrayerSummary(
    val nextPrayerName: String,
    val nextPrayerTime: String,
    val countdownText: String,
    val prayers: List<PrayerEntry>,
    val jummahAdhan: String,
    val jummahJamaat: String,
    val timezone: String,
    val specialAnnouncement: String
)

class MasjidViewModel(
    private val repository: MasjidRepository,
    private val preferencesRepository: PreferencesRepository,
    appContext: Context,
    val currentUserId: String
) : ViewModel() {

    val adhanPlayer = AdhanPlayerController(appContext.applicationContext, viewModelScope)
    val adhanState: StateFlow<AdhanPlayerState> = adhanPlayer.state

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    val localPreferences: StateFlow<LocalPreferences> = preferencesRepository.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), LocalPreferences())

    private fun <T> Flow<T>.asUiState(fallbackError: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(UiState.Error(error.unwrapFirestoreMessage(fallbackError)))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val userProfileState: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId).asUiState("Unable to load profile")

    val bannersState: StateFlow<UiState<List<HomeBanner>>> =
        repository.observeBanners().asUiState("Unable to load banners")

    val mosquesState: StateFlow<UiState<List<MosqueInfo>>> =
        repository.observeMosques().asUiState("Unable to load mosques")

    val prayerTimingsState: StateFlow<UiState<PrayerTimings?>> =
        repository.observePrayerTimings().asUiState("Unable to load prayer timings")

    val adhanSettings: StateFlow<AdhanSettings> =
        repository.observeAdhanSettings()
            .catch { error ->
                val firestoreError = generateSequence(error as Throwable) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(AdhanSettings())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), AdhanSettings())

    val galleryCategoriesState: StateFlow<UiState<List<GalleryCategory>>> =
        repository.observeGalleryCategories().asUiState("Unable to load categories")

    val galleryItemsState: StateFlow<UiState<List<GalleryItem>>> =
        repository.observeGalleryItems().asUiState("Unable to load gallery")

    val donationSettingsState: StateFlow<UiState<DonationSettings>> =
        repository.observeDonationSettings().asUiState("Unable to load donation info")

    val contactSettingsState: StateFlow<UiState<ContactSettings>> =
        repository.observeContactSettings().asUiState("Unable to load contact details")

    val organisationSettingsState: StateFlow<UiState<OrganisationSettings>> =
        repository.observeOrganisationSettings().asUiState("Unable to load organisation info")

    val appSettings: StateFlow<AppSettings> =
        repository.observeAppSettings()
            .catch { error ->
                val firestoreError = generateSequence(error as Throwable) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(AppSettings())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), AppSettings())

    val calendarEventsState: StateFlow<UiState<List<CalendarEvent>>> =
        repository.observeCalendarEvents().asUiState("Unable to load calendar events")

    val myInquiriesState: StateFlow<UiState<List<Inquiry>>> =
        repository.observeMyInquiries(currentUserId).asUiState("Unable to load inquiries")

    val notificationsState: StateFlow<UiState<List<NotificationItem>>> =
        repository.observeNotificationsForUser(currentUserId).asUiState("Unable to load notifications")

    private val tickerFlow: Flow<Long> = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(15_000L)
        }
    }

    val nextPrayerSummary: StateFlow<NextPrayerSummary?> = combine(
        prayerTimingsState,
        tickerFlow
    ) { state, _ ->
        val timings = (state as? UiState.Success)?.data ?: return@combine null
        computeNextPrayerSummary(timings)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), null)

    init {
        viewModelScope.launch {
            localPreferences.collect { prefs ->
                adhanPlayer.setVolume(prefs.adhanVolume)
                if (!adhanPlayer.state.value.isPlaying &&
                    adhanPlayer.state.value.selectedTrackIndex != prefs.selectedAdhanTrackIndex
                ) {
                    adhanPlayer.selectTrack(prefs.selectedAdhanTrackIndex, autoPlay = false)
                }
            }
        }
        syncFcmTokenSafely()
    }

    fun syncFcmTokenSafely() {
        viewModelScope.launch {
            runCatching {
                val token = FirebaseMessaging.getInstance().token.await()
                if (!token.isNullOrBlank()) {
                    repository.updateFcmToken(token)
                }
            }
        }
    }

    fun refreshAll() {
        viewModelScope.launch {
            _isRefreshing.value = true
            delay(650L)
            _isRefreshing.value = false
        }
    }

    suspend fun checkUsernameAvailable(username: String): Result<Boolean> =
        repository.isUsernameAvailable(username)

    suspend fun createInitialProfile(
        fullName: String,
        username: String,
        email: String,
        photoUrl: String
    ): Result<Unit> = repository.createInitialProfile(fullName, username, email, photoUrl)

    suspend fun updateProfile(
        currentUsername: String,
        newFullName: String,
        newUsername: String
    ): Result<Unit> = repository.updateProfileDetails(currentUsername, newFullName, newUsername)

    suspend fun toggleNotifications(enabled: Boolean): Result<Unit> {
        val result = repository.updateNotificationPreference(enabled)
        if (result.isSuccess && enabled) {
            syncFcmTokenSafely()
        }
        return result
    }

    suspend fun toggleFavouriteImage(imageId: String, currentFavourites: List<String>): Result<Unit> =
        repository.toggleFavouriteImage(imageId, currentFavourites)

    suspend fun submitInquiry(
        fullName: String,
        mobileNumber: String,
        email: String,
        subject: String,
        message: String,
        recipientRole: String
    ): Result<Unit> = repository.submitInquiry(fullName, mobileNumber, email, subject, message, recipientRole)

    suspend fun deleteAccount(username: String): Result<Unit> =
        repository.deleteAccountData(username)

    fun setSecondarySplashEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setSecondarySplashEnabled(enabled)
        }
    }

    fun selectAdhanTrack(index: Int, autoPlay: Boolean = false) {
        adhanPlayer.selectTrack(index, autoPlay)
        viewModelScope.launch {
            preferencesRepository.setSelectedAdhanTrack(index)
        }
    }

    fun setAdhanVolume(volume: Float) {
        adhanPlayer.setVolume(volume)
        viewModelScope.launch {
            preferencesRepository.setAdhanVolume(volume)
        }
    }

    override fun onCleared() {
        super.onCleared()
        adhanPlayer.stopAndReleasePlayer()
    }

    private fun computeNextPrayerSummary(timings: PrayerTimings): NextPrayerSummary {
        val zone = runCatching { ZoneId.of(timings.timezone.ifBlank { "Asia/Kolkata" }) }
            .getOrElse { ZoneId.of("Asia/Kolkata") }
        val now = ZonedDateTime.now(zone)

        val rawList = listOf(
            Triple("Fajr", timings.fajrAdhan, timings.fajrJamaat),
            Triple("Dhuhr", timings.dhuhrAdhan, timings.dhuhrJamaat),
            Triple("Asr", timings.asrAdhan, timings.asrJamaat),
            Triple("Maghrib", timings.maghribAdhan, timings.maghribJamaat),
            Triple("Isha", timings.ishaAdhan, timings.ishaJamaat)
        )

        var nextIndex = -1
        var nextDateTime: ZonedDateTime? = null

        for ((index, item) in rawList.withIndex()) {
            val parsed = parsePrayerTime(item.second) ?: continue
            val candidate = ZonedDateTime.of(LocalDate.now(zone), parsed, zone)
            if (candidate.isAfter(now)) {
                nextIndex = index
                nextDateTime = candidate
                break
            }
        }

        if (nextIndex == -1) {
            val fajrTime = parsePrayerTime(rawList.first().second)
            if (fajrTime != null) {
                nextIndex = 0
                nextDateTime = ZonedDateTime.of(LocalDate.now(zone).plusDays(1), fajrTime, zone)
            }
        }

        val countdownText = if (nextDateTime != null) {
            val minsTotal = java.time.Duration.between(now, nextDateTime).toMinutes().coerceAtLeast(0)
            val hrs = minsTotal / 60
            val mins = minsTotal % 60
            when {
                hrs > 0 -> "${hrs}h ${mins}m remaining"
                mins > 0 -> "${mins}m remaining"
                else -> "Starting soon"
            }
        } else {
            "Configured by Masjid Admin"
        }

        val entries = rawList.mapIndexed { idx, item ->
            PrayerEntry(
                name = item.first,
                adhanTime = item.second.ifBlank { "--:--" },
                jamaatTime = item.third.ifBlank { "--:--" },
                isNext = idx == nextIndex
            )
        }

        val nextEntry = entries.getOrNull(nextIndex)
        return NextPrayerSummary(
            nextPrayerName = nextEntry?.name ?: "Fajr",
            nextPrayerTime = nextEntry?.adhanTime ?: "--:--",
            countdownText = countdownText,
            prayers = entries,
            jummahAdhan = timings.jummahAdhan.ifBlank { "--:--" },
            jummahJamaat = timings.jummahJamaat.ifBlank { "--:--" },
            timezone = timings.timezone.ifBlank { "Asia/Kolkata" },
            specialAnnouncement = timings.specialAnnouncement
        )
    }

    private fun parsePrayerTime(raw: String): LocalTime? {
        val clean = raw.trim().uppercase(Locale.ENGLISH)
        if (clean.isBlank()) return null
        val formatters = listOf(
            DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("H:mm", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH)
        )
        for (fmt in formatters) {
            val parsed = runCatching { LocalTime.parse(clean, fmt) }.getOrNull()
            if (parsed != null) return parsed
        }
        return null
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5000L
    }
}
