# DataService - Kotlin Multiplatform Data Layer Library

A comprehensive Kotlin Multiplatform library providing abstractions for **Room Database**, **Ktor HTTP Client**, and **Firebase** (Auth, Firestore, Functions) with platform-specific optimizations for Android and iOS.

## Features

### 🗄️ Room Database
- **SQLCipher encryption** on Android (using Android Keystore)
- Platform-specific database builders
- Base DAO interfaces with common CRUD operations
- Configurable database settings

### 🌐 Ktor HTTP Client
- Pre-configured HTTP client factory
- Content negotiation with JSON serialization
- Logging and authentication support
- Base API service class with common HTTP methods
- Custom header providers

### 🔥 Firebase Integration
- **Authentication**: Email/password, anonymous sign-in, password reset
- **Firestore**: Generic repository pattern for CRUD operations
- **Cloud Functions**: Type-safe function calling with serialization
- All using GitLive Firebase KMP SDK

### 📦 Repository Pattern
- Generic repository and data source interfaces
- Swappable backend implementations (Room, Firestore, or Hybrid)
- Flow-based reactive data streams

### 🔒 Secure Storage
- **Android**: Android Keystore with AES-GCM encryption
- **iOS**: NSUserDefaults (encrypted at rest)
- Platform-agnostic interface

## Installation

### 1. Publish to Maven Local

From the DataService project directory:

```bash
./gradlew publishToMavenLocal
```

### 2. Add to Your Project

In your project's `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        mavenLocal() // Add this
        google()
        mavenCentral()
    }
}
```

In your module's `build.gradle.kts`:

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("dev.propoc:dataservice:1.0.0")
        }
    }
}
```

## Quick Start

### Room Database

#### 1. Define Your Database

```kotlin
@Database(
    entities = [User::class, Note::class],
    version = 1
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun noteDao(): NoteDao
}
```

#### 2. Create Database Instance

**Android**:

```kotlin
// In your Application class
class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AndroidContext.init(this) // Required for DataService
    }
}

// Create database
val database = Room.databaseBuilder<AppDatabase>(
    context = context,
    name = "app.db"
).let { builder ->
    RoomDatabaseBuilderConfigurator.configure(
        builder,
        DatabaseConfig(
            databaseName = "app.db",
            enableEncryption = true // Uses SQLCipher
        )
    )
}.build()
```

**iOS**:

```kotlin
val database = Room.databaseBuilder<AppDatabase>(
    name = documentDirectory() + "/app.db"
).let { builder ->
    RoomDatabaseBuilderConfigurator.configure(
        builder,
        DatabaseConfig(databaseName = "app.db")
    )
}.build()
```

### Ktor HTTP Client

```kotlin
// Configure HTTP client
val networkConfig = NetworkConfig(
    baseUrl = "https://api.example.com",
    enableLogging = true,
    timeoutMillis = 30_000,
    headers = mapOf(
        "Accept" to "application/json"
    )
)

val httpClient = HttpClientFactory.create(
    config = networkConfig,
    bearerTokenProvider = {
        // Optionally provide auth token
        tokenRepository.getToken()
    }
)

// Create API service
class MyApiService(httpClient: HttpClient) : ApiService(httpClient) {
    suspend fun getUsers(): Result<List<User>> {
        return get("/users")
    }

    suspend fun createUser(user: User): Result<User> {
        return post("/users", body = user)
    }
}
```

### Firebase Authentication

```kotlin
val authManager = FirebaseAuthManager()

// Sign in
val result = authManager.signInWithEmail("user@example.com", "password")
when (result) {
    is Result.Success -> println("Signed in: ${result.data.user?.uid}")
    is Result.Error -> println("Error: ${result.exception.message}")
}

// Listen to auth state
authManager.authStateFlow.collect { user ->
    if (user != null) {
        println("User signed in: ${user.uid}")
    } else {
        println("User signed out")
    }
}

// Sign out
authManager.signOut()
```

### Firebase Firestore

```kotlin
@Serializable
data class Note(
    val id: String = "",
    val title: String = "",
    val content: String = ""
)

class NoteRepository : FirestoreRepository<Note>(
    deserializer = Note.serializer(),
    serializer = Note.serializer()
) {
    override fun getCollectionPath() = "notes"
}

// Usage
val noteRepo = NoteRepository()

// Get all notes
noteRepo.getAllDocumentsFlow().collect { result ->
    when (result) {
        is Result.Success -> println("Notes: ${result.data}")
        is Result.Error -> println("Error: ${result.exception.message}")
    }
}

// Add a note
val note = Note(id = "1", title = "Hello", content = "World")
noteRepo.setDocument("1", note)

// Delete a note
noteRepo.deleteDocument("1")
```

### Firebase Cloud Functions

```kotlin
@Serializable
data class FunctionResponse(val message: String)

val functionsService = FirebaseFunctionsService()

val result = functionsService.callFunction<FunctionResponse>(
    functionName = "myFunction",
    deserializer = FunctionResponse.serializer(),
    data = mapOf("param" to "value")
)
```

### Repository Pattern with DataSource

```kotlin
// Define your DAO
@Dao
interface UserDao : BaseDao<User> {
    @Query("SELECT * FROM users")
    fun getAllFlow(): Flow<List<User>>

    @Query("SELECT * FROM users WHERE id = :id")
    fun getByIdFlow(id: String): Flow<User?>
}

// Create Room DataSource
class RoomUserDataSource(
    private val dao: UserDao
) : RoomDataSource<User, String>(dao) {
    override fun getAllFlow() = dao.getAllFlow()
    override suspend fun getAll() = dao.getAllFlow().first()
    override fun getByIdFlow(id: String) = dao.getByIdFlow(id)
    override suspend fun getById(id: String) = dao.getByIdFlow(id).first()
    override suspend fun clear() = dao.deleteAll(dao.getAllFlow().first())
}

// Use in Repository
class UserRepository(
    private val dataSource: DataSource<User, String>
) {
    fun getAllUsers() = dataSource.getAllFlow()
    suspend fun saveUser(user: User) = dataSource.insert(user)
}
```

### Secure Storage

```kotlin
val secureStorage = SecureStorageFactory.create()

// Save data
secureStorage.saveString("api_token", "your-secret-token")

// Retrieve data
val token = secureStorage.getString("api_token")

// Check if exists
if (secureStorage.contains("api_token")) {
    // ...
}

// Delete
secureStorage.delete("api_token")

// Clear all
secureStorage.clear()
```

## Architecture

The library follows Clean Architecture principles with clear separation of concerns:

```
┌─────────────────────────────────────┐
│         Application Layer            │
│      (Your ViewModels/UseCases)      │
└──────────────┬──────────────────────┘
               │
┌──────────────▼──────────────────────┐
│        Repository Layer              │
│   (Business Logic & Data Access)     │
└──────────────┬──────────────────────┘
               │
┌──────────────▼──────────────────────┐
│       DataSource Layer               │
│  (Room/Firestore/Hybrid Abstraction) │
└──────────────┬──────────────────────┘
               │
    ┌──────────┴──────────┐
    │                     │
┌───▼────────┐   ┌───────▼────────┐
│    Room    │   │   Firestore    │
│  Database  │   │   (Firebase)   │
└────────────┘   └────────────────┘
```

## Important Notes

### Android Setup

1. Initialize `AndroidContext` in your Application class:

```kotlin
class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AndroidContext.init(this)
    }
}
```

2. Add to `AndroidManifest.xml`:

```xml
<application
    android:name=".MyApp"
    ...>
```

### Firebase Setup

Make sure to initialize Firebase in your app as per the Firebase documentation:

**Android**: Add `google-services.json` to your app module

**iOS**: Add `GoogleService-Info.plist` to your iOS app

### iOS Secure Storage

The current iOS implementation uses NSUserDefaults. For production apps requiring higher security, consider implementing proper Keychain storage by extending the `IOSSecureStorage` class.

## Dependencies

- Kotlin: 2.2.20
- Room: 2.8.0
- Ktor: 2.3.7
- Firebase GitLive: 2.1.0
- SQLCipher: 4.6.1

## License

Personal library based on patterns from the Guardadito project.