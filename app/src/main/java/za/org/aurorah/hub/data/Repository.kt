package za.org.aurorah.hub.data

import android.content.Context
import android.util.Log
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import za.org.aurorah.hub.BuildConfig
import java.io.IOException
import java.util.concurrent.TimeUnit

private const val TAG = "AurorahRepo"

// References (Harvard):
// Square (2025) Retrofit. https://square.github.io/retrofit/
// Google (2025) Sign in with Google using Credential Manager. https://developer.android.com/identity/sign-in/credential-manager-siwg
// PHP.net (2025) password_hash. https://www.php.net/manual/en/function.password-hash.php

// ---------- request / response bodies (JSON keys match the PHP API) ----------
data class LoginBody(val email: String, val password: String)
data class RegisterBody(val fullName: String, val email: String, val password: String)
data class GoogleBody(val idToken: String)
data class NameBody(val fullName: String)
data class AuthResponse(val token: String = "", val user: UserProfile = UserProfile())
data class Ack(val ok: Boolean = false)

/** Retrofit definition of the hosted API (see aurorah-hub-web/api/index.php). */
interface AuroraApi {
    @POST("auth/register") suspend fun register(@Body b: RegisterBody): AuthResponse
    @POST("auth/login") suspend fun login(@Body b: LoginBody): AuthResponse
    @POST("auth/google") suspend fun google(@Body b: GoogleBody): AuthResponse
    @GET("me") suspend fun me(): UserProfile
    @PUT("me") suspend fun updateMe(@Body b: NameBody): UserProfile
    @GET("news") suspend fun news(): List<NewsItem>
    @GET("volunteers") suspend fun volunteers(): List<Volunteer>
    @POST("volunteers") suspend fun addVolunteer(@Body v: Volunteer): Ack
    @GET("needs") suspend fun needs(): List<Need>
    @POST("needs") suspend fun addNeed(@Body n: Need): Ack
    @GET("donations") suspend fun donations(): List<Donation>
    @POST("donations") suspend fun addDonation(@Body d: Donation): Ack
}

/** Stores the bearer token on the device. The password is never stored. */
class TokenStore(context: Context) {
    private val prefs = context.getSharedPreferences("auth", Context.MODE_PRIVATE)
    var token: String?
        get() = prefs.getString("token", null)
        set(v) { prefs.edit().apply { if (v == null) remove("token") else putString("token", v) }.apply() }
}

/**
 * Single access point to the hosted API (PHP + MySQL). Passwords are sent over HTTPS and hashed
 * on the server with bcrypt; the app only keeps a revocable bearer token.
 */
class Repository(context: Context) {
    private val store = TokenStore(context.applicationContext)

    private val api: AuroraApi = Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL)
        .client(
            OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS).readTimeout(20, TimeUnit.SECONDS)
                .addInterceptor(Interceptor { chain ->
                    val req = chain.request().newBuilder().apply {
                        store.token?.let { header("Authorization", "Bearer $it") }
                    }.build()
                    val res = chain.proceed(req)
                    // Log method, path and status only - never bodies, which contain passwords
                    Log.d(TAG, "${req.method} ${req.url.encodedPath} -> ${res.code}")
                    res
                }).build()
        )
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(AuroraApi::class.java)

    val isSignedIn: Boolean get() = store.token != null

    /** Runs an API call and converts every failure into a Result with a user-friendly message. */
    private suspend fun <T> call(block: suspend () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: HttpException) {
        val msg = parseApiError(e.response()?.errorBody()?.string())
        Log.e(TAG, "HTTP ${e.code()}: $msg")
        if (e.code() == 401 && isSignedIn) store.token = null   // expired token -> back to login
        Result.failure(ApiException(msg))
    } catch (e: IOException) {
        Log.e(TAG, "network error", e)
        Result.failure(ApiException("No internet connection. Please try again."))
    } catch (e: Exception) {
        Log.e(TAG, "unexpected error", e)
        Result.failure(e)
    }

    // ---------- Authentication ----------
    suspend fun register(name: String, email: String, password: String): Result<Unit> =
        call { store.token = api.register(RegisterBody(name.trim(), email.trim(), password)).token }
    suspend fun login(email: String, password: String): Result<Unit> =
        call { store.token = api.login(LoginBody(email.trim(), password)).token }
    /** Single sign-on: the server verifies the Google ID token and returns our own token. */
    suspend fun signInWithGoogle(idToken: String): Result<Unit> =
        call { store.token = api.google(GoogleBody(idToken)).token }
    fun signOut() { Log.d(TAG, "signOut"); store.token = null }

    // ---------- Profile ----------
    suspend fun profile(): UserProfile? = call { api.me() }.getOrNull()
    suspend fun updateName(name: String): Result<Unit> = call { api.updateMe(NameBody(name.trim())); Unit }

    // ---------- Writes ----------
    suspend fun addVolunteer(v: Volunteer): Result<Unit> = call { api.addVolunteer(v); Unit }
    suspend fun addNeed(n: Need): Result<Unit> = call { api.addNeed(n); Unit }
    suspend fun addDonation(d: Donation): Result<Unit> = call { api.addDonation(d); Unit }

    // ---------- Reads ----------
    suspend fun news(): List<NewsItem> = call { api.news() }.getOrDefault(emptyList())
    suspend fun volunteers(): List<Volunteer> = call { api.volunteers() }.getOrDefault(emptyList())
    suspend fun needs(): List<Need> = call { api.needs() }.getOrDefault(emptyList())
    suspend fun donations(): List<Donation> = call { api.donations() }.getOrDefault(emptyList())
}
