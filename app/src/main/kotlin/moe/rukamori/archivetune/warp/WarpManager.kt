package moe.rukamori.archivetune.warp

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.telephony.TelephonyManager
import android.util.Log
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import com.wireguard.android.backend.GoBackend
import com.wireguard.android.backend.Tunnel
import com.wireguard.config.Config
import com.wireguard.config.Interface
import com.wireguard.config.Peer
import com.wireguard.crypto.KeyPair
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import moe.rukamori.archivetune.utils.dataStore
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File
import java.time.Instant
import java.util.TimeZone
import java.util.concurrent.TimeUnit

val WarpAutoKey = booleanPreferencesKey("warpAutoSyria")

/** Cloudflare WARP over WireGuard, limited to this app's own traffic. */
object WarpManager {
    private const val TAG = "WarpManager"
    private const val REGISTER_URL = "https://api.cloudflareclient.com/v0a2158/reg"
    private const val ENDPOINT = "engage.cloudflareclient.com:2408"

    private val mutex = Mutex()
    private var backend: GoBackend? = null
    private val tunnel = object : Tunnel {
        override fun getName() = "warp"

        override fun onStateChange(newState: Tunnel.State) = Unit
    }

    private fun backend(context: Context) =
        backend ?: GoBackend(context.applicationContext).also { backend = it }

    suspend fun isAutoEnabled(context: Context): Boolean =
        context.dataStore.data.first()[WarpAutoKey] ?: true

    suspend fun setAutoEnabled(context: Context, enabled: Boolean) {
        context.dataStore.edit { it[WarpAutoKey] = enabled }
    }

    private fun isInSyria(context: Context): Boolean {
        val telephony = context.getSystemService(TelephonyManager::class.java)
        val countries =
            listOfNotNull(telephony?.networkCountryIso, telephony?.simCountryIso)
                .filter { it.isNotBlank() }
        if (countries.isEmpty()) return TimeZone.getDefault().id == "Asia/Damascus"
        return countries.any { it.equals("sy", ignoreCase = true) }
    }

    private fun isOtherVpnActive(context: Context): Boolean {
        val connectivity = context.getSystemService(ConnectivityManager::class.java) ?: return false
        val capabilities = connectivity.getNetworkCapabilities(connectivity.activeNetwork)
        return capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true
    }

    /** True only in Syria, with the option on and no VPN of the user's own to replace. */
    suspend fun shouldAutoConnect(context: Context): Boolean =
        withContext(Dispatchers.IO) {
            isAutoEnabled(context) && isInSyria(context) && !isOtherVpnActive(context)
        }

    /** The caller must have obtained the VpnService permission first. */
    suspend fun connect(context: Context): Result<Unit> =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                runCatching {
                    val account = loadAccount(context) ?: register(context)
                    backend(context).setState(tunnel, Tunnel.State.UP, buildConfig(context, account))
                    Unit
                }.onFailure { Log.w(TAG, "WARP connection failed", it) }
            }
        }

    suspend fun disconnect(context: Context) {
        withContext(Dispatchers.IO) {
            mutex.withLock {
                runCatching { backend(context).setState(tunnel, Tunnel.State.DOWN, null) }
                    .onFailure { Log.w(TAG, "WARP disconnect failed", it) }
            }
        }
    }

    private fun accountFile(context: Context) = File(context.noBackupFilesDir, "warp.json")

    private fun loadAccount(context: Context): JSONObject? =
        accountFile(context).takeIf { it.isFile }?.let { runCatching { JSONObject(it.readText()) }.getOrNull() }

    private fun register(context: Context): JSONObject {
        val keys = KeyPair()
        val body =
            JSONObject()
                .put("key", keys.publicKey.toBase64())
                .put("install_id", "")
                .put("fcm_token", "")
                .put("tos", Instant.now().toString())
                .put("type", "Android")
                .put("locale", "en_US")
        val request =
            Request.Builder()
                .url(REGISTER_URL)
                .header("CF-Client-Version", "a-6.10-2158")
                .header("User-Agent", "okhttp/3.12.1")
                .post(body.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()
        val client = OkHttpClient.Builder().callTimeout(20, TimeUnit.SECONDS).build()
        val json =
            client.newCall(request).execute().use { response ->
                check(response.isSuccessful) { "WARP registration failed: ${response.code}" }
                JSONObject(response.body.string())
            }
        val config = (json.optJSONObject("result") ?: json).getJSONObject("config")
        val addresses = config.getJSONObject("interface").getJSONObject("addresses")
        val account =
            JSONObject()
                .put("privateKey", keys.privateKey.toBase64())
                .put("peerKey", config.getJSONArray("peers").getJSONObject(0).getString("public_key"))
                .put("v4", addresses.getString("v4"))
                .put("v6", addresses.getString("v6"))
        accountFile(context).writeText(account.toString())
        return account
    }

    private fun buildConfig(context: Context, account: JSONObject): Config {
        val local =
            Interface.Builder()
                .parsePrivateKey(account.getString("privateKey"))
                .parseAddresses("${account.getString("v4")}/32, ${account.getString("v6")}/128")
                .parseDnsServers("1.1.1.1, 1.0.0.1")
                .parseMtu("1280")
                .includeApplication(context.packageName)
                .build()
        val peer =
            Peer.Builder()
                .parsePublicKey(account.getString("peerKey"))
                .parseAllowedIPs("0.0.0.0/0, ::/0")
                .parseEndpoint(ENDPOINT)
                .parsePersistentKeepalive("25")
                .build()
        return Config.Builder().setInterface(local).addPeer(peer).build()
    }
}
