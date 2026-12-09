package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val username: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val notificationsEnabled: Boolean = true,
    val fcmToken: String = "",
    val accountStatus: String = "active",
    val favouriteImageIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class HomeBanner(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val imageUrl: String = "",
    val actionTarget: String = "",
    val sortOrder: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GalleryCategory(
    @DocumentId val id: String = "",
    val name: String = "",
    val sortOrder: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GalleryItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val categoryId: String = "",
    val categoryName: String = "",
    val imageUrl: String = "",
    val featured: Boolean = false,
    val sortOrder: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PrayerTimings(
    @DocumentId val id: String = "",
    val timezone: String = "Asia/Kolkata",
    val fajrAdhan: String = "",
    val fajrJamaat: String = "",
    val dhuhrAdhan: String = "",
    val dhuhrJamaat: String = "",
    val asrAdhan: String = "",
    val asrJamaat: String = "",
    val maghribAdhan: String = "",
    val maghribJamaat: String = "",
    val ishaAdhan: String = "",
    val ishaJamaat: String = "",
    val jummahAdhan: String = "",
    val jummahJamaat: String = "",
    val specialAnnouncement: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdhanSettings(
    @DocumentId val id: String = "",
    val defaultTrackIndex: Long = 0L,
    val trackTitles: List<String> = listOf(
        "Fajr Dawn Adhan",
        "Makkah Haram Style",
        "Madinah Nabawi Style",
        "Al-Aqsa Classic",
        "Masjid-e-Ahlebaith Chime"
    ),
    val guidanceNote: String = "Offline Adhan audio tracks bundled for prayer reflection.",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DonationSettings(
    @DocumentId val id: String = "",
    val upiId: String = "ahelesunnatwal@ucobank",
    val payeeName: String = "Masjid-e-Ahlebaith",
    val purposes: List<String> = listOf(
        "Masjid maintenance",
        "Electricity and water expenses",
        "Religious activities",
        "Charity",
        "General donations"
    ),
    val instructions: String = "Enter your amount and choose a donation purpose. Tap a UPI app or scan the QR code to complete your contribution in your UPI app. Payment confirmation is verified separately by bank reconciliation.",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ContactSettings(
    @DocumentId val id: String = "",
    val masjidName: String = "Masjid-e-Ahlebaith",
    val address: String = "Configure full masjid address in Admin Panel",
    val phone: String = "+91 89996 10354",
    val email: String = "contact@masjid-e-ahlebaith.org",
    val officeDetails: String = "Office open daily after Fajr & Asr prayers",
    val whatsappNumber: String = "+91 89996 10354",
    val latitude: Double = 19.0760,
    val longitude: Double = 72.8777,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Inquiry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val mobileNumber: String = "",
    val email: String = "",
    val subject: String = "",
    val message: String = "",
    val recipientRole: String = "Maulana",
    val status: String = "pending",
    val adminNotes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NotificationItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val message: String = "",
    val category: String = "general",
    val targetType: String = "all",
    val targetUserIds: List<String> = emptyList(),
    val deliveryStatus: String = "queued",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CalendarEvent(
    @DocumentId val id: String = "",
    val title: String = "",
    val titleUrdu: String = "",
    val description: String = "",
    val gregorianDate: String = "",
    val hijriLabel: String = "",
    val category: String = "event",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MosqueInfo(
    @DocumentId val id: String = "",
    val name: String = "",
    val subtitle: String = "",
    val address: String = "",
    val imageUrl: String = "",
    val sortOrder: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OrganisationSettings(
    @DocumentId val id: String = "",
    val organisationName: String = "GAZI",
    val tagline: String = "Serving Faith, Knowledge & Community",
    val introduction: String = "GAZI manages Masjid-e-Ahlebaith community services, daily prayer schedules, educational gatherings, and charitable outreach.",
    val aboutUs: String = "Masjid-e-Ahlebaith under the GAZI organisation is dedicated to fostering spiritual growth, unity, education, and compassionate community welfare.",
    val privacyPolicy: String = "We collect only your Google profile information, chosen username, optional FCM notification token, and inquiry details you submit to provide community services. Private contact numbers of masjid leadership are protected on the server. You can edit your profile or delete your account at any time from Settings.",
    val termsConditions: String = "By using Masjid-e-Ahlebaith, you agree to submit respectful community inquiries, use gallery wallpapers for personal non-commercial use, and verify donations directly through your UPI provider.",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppSettings(
    @DocumentId val id: String = "",
    val secondarySplashEnabled: Boolean = true,
    val hijriAdjustmentDays: Long = 0L,
    val welcomeTitle: String = "Assalamu Alaikum",
    val welcomeSubtitle: String = "Welcome to Masjid-e-Ahlebaith community portal",
    @ServerTimestamp val updatedAt: Timestamp? = null
)
