package com.example.data

import android.content.Context
import com.example.R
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
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class MasjidRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun <T> Flow<T>.logFirestoreErrors(op: OperationType, path: String, expectedUid: String? = null): Flow<T> {
        return this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val toLog = firestoreError ?: (error as? Exception)
            val uidMatches = expectedUid == null || auth.currentUser?.uid == expectedUid
            if (toLog != null && auth.currentUser != null && uidMatches) {
                handleFirestoreError(toLog, op, path)
            }
            throw error
        }
    }

    // --- USER PROFILE & USERNAME ---

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user profile observation." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreErrors(OperationType.GET, path, uid)
        )
    }

    suspend fun isUsernameAvailable(rawUsername: String): Result<Boolean> {
        val clean = normalizeUsername(rawUsername)
        if (!USERNAME_REGEX.matches(clean)) {
            return Result.failure(IllegalArgumentException("Username must be 3-30 chars (lowercase letters, numbers, . or _)."))
        }
        return try {
            val uid = requireUserId()
            val snap = db.collection("usernames").document(clean).get().await()
            val available = !snap.exists() || snap.getString("userId") == uid
            Result.success(available)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "usernames/$clean")
            Result.failure(e)
        }
    }

    suspend fun createInitialProfile(
        fullName: String,
        rawUsername: String,
        email: String,
        photoUrl: String
    ): Result<Unit> {
        val cleanName = fullName.trim().take(100)
        val cleanUsername = normalizeUsername(rawUsername)
        val cleanEmail = email.trim().take(200)
        if (cleanName.isBlank()) return Result.failure(IllegalArgumentException("Full name is required."))
        if (!USERNAME_REGEX.matches(cleanUsername)) {
            return Result.failure(IllegalArgumentException("Username must be 3-30 characters using a-z, 0-9, dot or underscore."))
        }
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in."))
        return try {
            val usernameRef = db.collection("usernames").document(cleanUsername)
            val existingUsername = usernameRef.get().await()
            if (existingUsername.exists() && existingUsername.getString("userId") != uid) {
                return Result.failure(IllegalStateException("Username @$cleanUsername is already taken."))
            }

            val batch = db.batch()
            if (!existingUsername.exists()) {
                batch.set(
                    usernameRef,
                    mapOf(
                        "userId" to uid,
                        "username" to cleanUsername,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            val userPayload = mutableMapOf<String, Any>(
                "userId" to uid,
                "fullName" to cleanName,
                "username" to cleanUsername,
                "email" to cleanEmail,
                "notificationsEnabled" to true,
                "accountStatus" to "active",
                "favouriteImageIds" to emptyList<String>(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (photoUrl.isNotBlank()) {
                userPayload["photoUrl"] = photoUrl.take(500)
            }
            batch.set(db.collection("users").document(uid), userPayload)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "users/$uid")
            Result.failure(e)
        }
    }

    suspend fun updateProfileDetails(
        currentUsername: String,
        newFullName: String,
        newRawUsername: String
    ): Result<Unit> {
        val cleanName = newFullName.trim().take(100)
        val newUsername = normalizeUsername(newRawUsername)
        if (cleanName.isBlank()) return Result.failure(IllegalArgumentException("Full name cannot be empty."))
        if (!USERNAME_REGEX.matches(newUsername)) {
            return Result.failure(IllegalArgumentException("Username must be 3-30 chars (a-z, 0-9, . or _)."))
        }
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in."))
        return try {
            if (newUsername != currentUsername) {
                val targetRef = db.collection("usernames").document(newUsername)
                val targetSnap = targetRef.get().await()
                if (targetSnap.exists() && targetSnap.getString("userId") != uid) {
                    return Result.failure(IllegalStateException("Username @$newUsername is already taken."))
                }
                val batch = db.batch()
                if (!targetSnap.exists()) {
                    batch.set(
                        targetRef,
                        mapOf(
                            "userId" to uid,
                            "username" to newUsername,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                if (currentUsername.isNotBlank()) {
                    batch.delete(db.collection("usernames").document(currentUsername))
                }
                batch.update(
                    db.collection("users").document(uid),
                    mapOf(
                        "fullName" to cleanName,
                        "username" to newUsername,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.commit().await()
            } else {
                db.collection("users").document(uid).update(
                    mapOf(
                        "fullName" to cleanName,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    suspend fun updateNotificationPreference(enabled: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in."))
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "notificationsEnabled" to enabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    suspend fun updateFcmToken(token: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in."))
        if (token.isBlank()) return Result.success(Unit)
        return try {
            val userDoc = db.collection("users").document(uid).get().await()
            if (userDoc.exists()) {
                db.collection("users").document(uid).update(
                    mapOf(
                        "fcmToken" to token.take(500),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    suspend fun toggleFavouriteImage(imageId: String, currentFavourites: List<String>): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in."))
        val updated = if (imageId in currentFavourites) {
            currentFavourites.filterNot { it == imageId }
        } else {
            (currentFavourites + imageId).distinct().take(100)
        }
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "favouriteImageIds" to updated,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    suspend fun deleteAccountData(username: String): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in."))
        val uid = user.uid
        return try {
            val batch = db.batch()
            if (username.isNotBlank()) {
                batch.delete(db.collection("usernames").document(username))
            }
            batch.delete(db.collection("users").document(uid))
            val ownInquiries = db.collection("inquiries").whereEqualTo("userId", uid).get().await()
            ownInquiries.documents.forEach { batch.delete(it.reference) }
            batch.commit().await()
            user.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/$uid")
            Result.failure(e)
        }
    }

    // --- COMMUNITY CONTENT STREAMS ---

    fun observeBanners(): Flow<List<HomeBanner>> =
        db.collection("banners")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(HomeBanner::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.sortOrder }
            }
            .logFirestoreErrors(OperationType.LIST, "banners")

    fun observeMosques(): Flow<List<MosqueInfo>> =
        db.collection("mosques")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(MosqueInfo::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.sortOrder }
            }
            .logFirestoreErrors(OperationType.LIST, "mosques")

    fun observeGalleryCategories(): Flow<List<GalleryCategory>> =
        db.collection("galleryCategories")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(GalleryCategory::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.sortOrder }
            }
            .logFirestoreErrors(OperationType.LIST, "galleryCategories")

    fun observeGalleryItems(): Flow<List<GalleryItem>> =
        db.collection("gallery")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(GalleryItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.sortOrder }
            }
            .logFirestoreErrors(OperationType.LIST, "gallery")

    fun observePrayerTimings(): Flow<PrayerTimings?> =
        db.collection("prayerTimings").document("current")
            .snapshots()
            .map { snap ->
                if (!snap.exists()) null
                else snap.toObject(PrayerTimings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .logFirestoreErrors(OperationType.GET, "prayerTimings/current")

    fun observeAdhanSettings(): Flow<AdhanSettings> =
        db.collection("adhanSettings").document("current")
            .snapshots()
            .map { snap ->
                snap.toObject(AdhanSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: AdhanSettings()
            }
            .logFirestoreErrors(OperationType.GET, "adhanSettings/current")

    fun observeDonationSettings(): Flow<DonationSettings> =
        db.collection("donationSettings").document("current")
            .snapshots()
            .map { snap ->
                snap.toObject(DonationSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: DonationSettings()
            }
            .logFirestoreErrors(OperationType.GET, "donationSettings/current")

    fun observeContactSettings(): Flow<ContactSettings> =
        db.collection("contactSettings").document("current")
            .snapshots()
            .map { snap ->
                snap.toObject(ContactSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: ContactSettings()
            }
            .logFirestoreErrors(OperationType.GET, "contactSettings/current")

    fun observeOrganisationSettings(): Flow<OrganisationSettings> =
        db.collection("organisationSettings").document("current")
            .snapshots()
            .map { snap ->
                snap.toObject(OrganisationSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: OrganisationSettings()
            }
            .logFirestoreErrors(OperationType.GET, "organisationSettings/current")

    fun observeAppSettings(): Flow<AppSettings> =
        db.collection("appSettings").document("current")
            .snapshots()
            .map { snap ->
                snap.toObject(AppSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: AppSettings()
            }
            .logFirestoreErrors(OperationType.GET, "appSettings/current")

    fun observeCalendarEvents(): Flow<List<CalendarEvent>> =
        db.collection("calendarEvents")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(CalendarEvent::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.gregorianDate }
            }
            .logFirestoreErrors(OperationType.LIST, "calendarEvents")

    // --- INQUIRIES ---

    fun observeMyInquiries(userId: String): Flow<List<Inquiry>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user inquiry query." }
        emitAll(
            db.collection("inquiries")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Inquiry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, "inquiries", uid)
        )
    }

    suspend fun submitInquiry(
        fullName: String,
        mobileNumber: String,
        email: String,
        subject: String,
        message: String,
        recipientRole: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in."))
        val validRole = if (recipientRole in listOf("Maulana", "Mouzene", "Trust Member")) recipientRole else "Maulana"
        val cleanName = fullName.trim().take(120)
        val cleanPhone = mobileNumber.trim().take(30)
        val cleanEmail = email.trim().take(150)
        val cleanSubject = subject.trim().take(150)
        val cleanMessage = message.trim().take(2000)

        if (cleanName.isBlank() || cleanPhone.length < 5 || cleanEmail.length < 3 || cleanSubject.isBlank() || cleanMessage.isBlank()) {
            return Result.failure(IllegalArgumentException("Please fill in all inquiry fields properly."))
        }

        val docRef = db.collection("inquiries").document()
        return try {
            val payload = mapOf(
                "userId" to uid,
                "fullName" to cleanName,
                "mobileNumber" to cleanPhone,
                "email" to cleanEmail,
                "subject" to cleanSubject,
                "message" to cleanMessage,
                "recipientRole" to validRole,
                "status" to "pending",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    // --- TARGETED NOTIFICATIONS ---

    fun observeNotificationsForUser(userId: String): Flow<List<NotificationItem>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user notifications query." }
        val allFlow = db.collection("notifications")
            .whereEqualTo("targetType", "all")
            .snapshots()
            .map { it.toObjects(NotificationItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logFirestoreErrors(OperationType.LIST, "notifications(all)", uid)

        val targetedFlow = db.collection("notifications")
            .whereArrayContains("targetUserIds", uid)
            .snapshots()
            .map { it.toObjects(NotificationItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logFirestoreErrors(OperationType.LIST, "notifications(targeted)", uid)

        emitAll(
            combine(allFlow, targetedFlow) { allList, targetedList ->
                (allList + targetedList)
                    .distinctBy { it.id }
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
        )
    }

    companion object {
        private val USERNAME_REGEX = Regex("^[a-z0-9._]{3,30}$")

        fun normalizeUsername(raw: String): String {
            return raw.trim().lowercase().removePrefix("@").replace(" ", "_")
        }
    }
}
