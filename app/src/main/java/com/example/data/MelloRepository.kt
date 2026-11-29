package com.example.data

import android.content.Context
import android.util.Log
import com.example.R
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
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(exception: Throwable, operationType: OperationType, path: String?): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val auth = FirebaseAuth.getInstance()
    val currentUser = auth.currentUser

    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

class MelloRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun DocumentSnapshot.toSafeTask(): Task? {
        if (!exists()) return null
        val data = data ?: return null
        return Task(
            id = id,
            userId = (data["userId"] as? String) ?: "",
            title = (data["title"] as? String) ?: "",
            description = (data["description"] as? String) ?: "",
            category = (data["category"] as? String) ?: "Personal",
            priority = (data["priority"] as? String) ?: "Medium",
            dueDateEpochDay = (data["dueDateEpochDay"] as? Number)?.toLong() ?: 0L,
            dueTime = (data["dueTime"] as? String) ?: "",
            hasReminder = (data["hasReminder"] as? Boolean) ?: false,
            isCompleted = (data["isCompleted"] as? Boolean) ?: false,
            completedAtEpochMillis = (data["completedAtEpochMillis"] as? Number)?.toLong() ?: 0L,
            createdAt = getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
            updatedAt = getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        )
    }

    private fun DocumentSnapshot.toSafeHabit(): Habit? {
        if (!exists()) return null
        val data = data ?: return null
        return Habit(
            id = id,
            userId = (data["userId"] as? String) ?: "",
            title = (data["title"] as? String) ?: "",
            description = (data["description"] as? String) ?: "",
            color = (data["color"] as? String) ?: "Lavender",
            iconName = (data["iconName"] as? String) ?: "water_drop",
            isActive = (data["isActive"] as? Boolean) ?: true,
            createdAt = getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
            updatedAt = getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        )
    }

    private fun DocumentSnapshot.toSafeHabitLog(): HabitLog? {
        if (!exists()) return null
        val data = data ?: return null
        return HabitLog(
            id = id,
            userId = (data["userId"] as? String) ?: "",
            habitId = (data["habitId"] as? String) ?: "",
            completedOn = (data["completedOn"] as? String) ?: "",
            createdAt = getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        )
    }

    fun observeTasks(userId: String): Flow<List<Task>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Authenticated user mismatch" }
        val path = "users/$uid/tasks"
        emitAll(
            db.collection("users").document(uid).collection("tasks")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snapshot -> snapshot.documents.mapNotNull { it.toSafeTask() } }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeHabits(userId: String): Flow<List<Habit>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Authenticated user mismatch" }
        val path = "users/$uid/habits"
        emitAll(
            db.collection("users").document(uid).collection("habits")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snapshot -> snapshot.documents.mapNotNull { it.toSafeHabit() } }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeHabitLogs(userId: String): Flow<List<HabitLog>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Authenticated user mismatch" }
        val path = "users/$uid/habit_logs"
        emitAll(
            db.collection("users").document(uid).collection("habit_logs")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snapshot -> snapshot.documents.mapNotNull { it.toSafeHabitLog() } }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createTask(
        title: String,
        description: String,
        category: String,
        priority: String,
        dueDateEpochDay: Long,
        dueTime: String,
        hasReminder: Boolean
    ): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/tasks"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(200)
            require(cleanTitle.isNotEmpty()) { "Task title cannot be empty" }
            val cleanDesc = description.trim().take(1000)
            val cleanCategory = category.trim().take(40).ifEmpty { "Personal" }
            val cleanPriority = if (priority in ALLOWED_PRIORITIES) priority else "Medium"
            val cleanDueEpochDay = dueDateEpochDay.coerceAtLeast(0L)
            val cleanDueTime = dueTime.trim().take(20)

            val docRef = db.collection("users").document(uid).collection("tasks").document()
            docPath = docRef.path

            val payload = mapOf(
                "userId" to uid,
                "title" to cleanTitle,
                "description" to cleanDesc,
                "category" to cleanCategory,
                "priority" to cleanPriority,
                "dueDateEpochDay" to cleanDueEpochDay,
                "dueTime" to cleanDueTime,
                "hasReminder" to hasReminder,
                "isCompleted" to false,
                "completedAtEpochMillis" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateTask(
        taskId: String,
        title: String,
        description: String,
        category: String,
        priority: String,
        dueDateEpochDay: Long,
        dueTime: String,
        hasReminder: Boolean,
        isCompleted: Boolean,
        completedAtEpochMillis: Long
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/tasks/$taskId"
        return try {
            val uid = requireUserId()
            require(taskId.isNotBlank() && taskId.matches(VALID_ID_REGEX)) { "Invalid task ID" }
            val cleanTitle = title.trim().take(200)
            require(cleanTitle.isNotEmpty()) { "Task title cannot be empty" }
            val cleanDesc = description.trim().take(1000)
            val cleanCategory = category.trim().take(40).ifEmpty { "Personal" }
            val cleanPriority = if (priority in ALLOWED_PRIORITIES) priority else "Medium"
            val cleanDueEpochDay = dueDateEpochDay.coerceAtLeast(0L)
            val cleanDueTime = dueTime.trim().take(20)
            val cleanCompletedAt = if (isCompleted) completedAtEpochMillis.coerceAtLeast(1L) else 0L

            val docRef = db.collection("users").document(uid).collection("tasks").document(taskId)
            docPath = docRef.path

            val updates = mapOf(
                "title" to cleanTitle,
                "description" to cleanDesc,
                "category" to cleanCategory,
                "priority" to cleanPriority,
                "dueDateEpochDay" to cleanDueEpochDay,
                "dueTime" to cleanDueTime,
                "hasReminder" to hasReminder,
                "isCompleted" to isCompleted,
                "completedAtEpochMillis" to cleanCompletedAt,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun setTaskCompleted(taskId: String, isCompleted: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/tasks/$taskId"
        return try {
            val uid = requireUserId()
            require(taskId.isNotBlank() && taskId.matches(VALID_ID_REGEX)) { "Invalid task ID" }
            val docRef = db.collection("users").document(uid).collection("tasks").document(taskId)
            docPath = docRef.path

            val completedAt = if (isCompleted) System.currentTimeMillis() else 0L
            docRef.update(
                mapOf(
                    "isCompleted" to isCompleted,
                    "completedAtEpochMillis" to completedAt,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteTask(taskId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/tasks/$taskId"
        return try {
            val uid = requireUserId()
            require(taskId.isNotBlank() && taskId.matches(VALID_ID_REGEX)) { "Invalid task ID" }
            val docRef = db.collection("users").document(uid).collection("tasks").document(taskId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createHabit(
        title: String,
        description: String,
        color: String,
        iconName: String,
        isActive: Boolean = true
    ): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/habits"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(120)
            require(cleanTitle.isNotEmpty()) { "Habit title cannot be empty" }
            val cleanDesc = description.trim().take(500)
            val cleanColor = if (color in ALLOWED_COLORS) color else "Lavender"
            val cleanIcon = iconName.trim().take(40).ifEmpty { "water_drop" }

            val docRef = db.collection("users").document(uid).collection("habits").document()
            docPath = docRef.path

            val payload = mapOf(
                "userId" to uid,
                "title" to cleanTitle,
                "description" to cleanDesc,
                "color" to cleanColor,
                "iconName" to cleanIcon,
                "isActive" to isActive,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateHabit(
        habitId: String,
        title: String,
        description: String,
        color: String,
        iconName: String,
        isActive: Boolean
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/habits/$habitId"
        return try {
            val uid = requireUserId()
            require(habitId.isNotBlank() && habitId.matches(VALID_ID_REGEX)) { "Invalid habit ID" }
            val cleanTitle = title.trim().take(120)
            require(cleanTitle.isNotEmpty()) { "Habit title cannot be empty" }
            val cleanDesc = description.trim().take(500)
            val cleanColor = if (color in ALLOWED_COLORS) color else "Lavender"
            val cleanIcon = iconName.trim().take(40).ifEmpty { "water_drop" }

            val docRef = db.collection("users").document(uid).collection("habits").document(habitId)
            docPath = docRef.path

            val updates = mapOf(
                "title" to cleanTitle,
                "description" to cleanDesc,
                "color" to cleanColor,
                "iconName" to cleanIcon,
                "isActive" to isActive,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteHabit(habitId: String, existingLogIdsForHabit: List<String>): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/habits/$habitId"
        return try {
            val uid = requireUserId()
            require(habitId.isNotBlank() && habitId.matches(VALID_ID_REGEX)) { "Invalid habit ID" }
            val userRef = db.collection("users").document(uid)
            val habitRef = userRef.collection("habits").document(habitId)
            docPath = habitRef.path

            habitRef.delete().await()
            for (logId in existingLogIdsForHabit) {
                if (logId.isNotBlank() && logId.matches(VALID_ID_REGEX)) {
                    try {
                        userRef.collection("habit_logs").document(logId).delete().await()
                    } catch (_: Exception) {
                        // Ignore individual log cleanup errors
                    }
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    /**
     * Toggles a daily habit completion log on YYYY-MM-DD using deterministic ID: "${habitId}_${completedOn}".
     * Matches firestore.rules where habit_logs allow create and delete, and disallow update.
     */
    suspend fun setHabitCompletedOnDate(
        habitId: String,
        completedOn: String,
        shouldBeCompleted: Boolean
    ): Result<Unit> {
        val logId = "${habitId}_${completedOn}"
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/habit_logs/$logId"
        return try {
            val uid = requireUserId()
            require(habitId.isNotBlank() && habitId.matches(VALID_ID_REGEX)) { "Invalid habit ID" }
            require(completedOn.length == 10 && completedOn.matches(VALID_DATE_REGEX)) { "Invalid date format" }
            require(logId.length <= 128 && logId.matches(VALID_ID_REGEX)) { "Invalid log ID" }

            val logRef = db.collection("users").document(uid).collection("habit_logs").document(logId)
            docPath = logRef.path

            if (shouldBeCompleted) {
                val payload = mapOf(
                    "userId" to uid,
                    "habitId" to habitId,
                    "completedOn" to completedOn,
                    "createdAt" to FieldValue.serverTimestamp()
                )
                logRef.set(payload).await()
            } else {
                logRef.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (shouldBeCompleted) OperationType.CREATE else OperationType.DELETE,
                docPath
            )
            Result.failure(e)
        }
    }

    companion object {
        val ALLOWED_PRIORITIES = setOf("Low", "Medium", "High")
        val ALLOWED_COLORS = setOf("Lavender", "Pink", "Mint", "Butter", "Sky", "Peach")
        val VALID_ID_REGEX = Regex("^[a-zA-Z0-9_\\-]+$")
        val VALID_DATE_REGEX = Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$")
    }
}
