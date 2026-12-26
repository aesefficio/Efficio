// IdlePay SDK helper for Android apps (phones, tablets, Android TV, Fire TV; minSdk 24).
//
// Add idlepay.aar and this file to the app, with the INTERNET and ACCESS_NETWORK_STATE
// permissions. With the user's consent, the install shares its own connection, on unmetered
// networks only (Wi-Fi, Ethernet), and the app's IdlePay account earns for every full hour it
// is online. To keep sharing in the background, start it from a foreground service of the app's
// own: see https://idlepay.io/docs/sdk/android.
//
//   IdlePay.askConsent(activity, "My App") { agreed -> if (agreed) IdlePay.start(activity, "ipsk_...", consent = true) }
//   if (IdlePay.consent(context) == true) IdlePay.start(context, "ipsk_...", consent = true)
//   IdlePay.status().state
//   IdlePay.stop(context)
package io.idlepay

import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Build
import android.provider.Settings
import android.text.SpannableString
import android.text.method.LinkMovementMethod
import android.text.util.Linkify
import android.widget.TextView
import io.idlepay.sdk.Sdk
import io.idlepay.sdk.State
import java.io.File

/** The user's answer to askConsent. */
fun interface ConsentAnswer {
    fun onAnswer(agreed: Boolean)
}

object IdlePay {
    private var callback: ConnectivityManager.NetworkCallback? = null

    // Sharing is paused while the app paused it or the network is metered (or gone).
    @Volatile private var userPaused = false
    @Volatile private var metered = false

    private fun applyPause() = Sdk.setPaused(userPaused || metered)

    /** Starts sharing; throws if the SDK can't start (no consent, a wrong key...). */
    @JvmStatic
    @JvmOverloads
    fun start(context: Context, key: String, consent: Boolean, maxDailyMB: Int = 0) {
        val app = context.applicationContext
        val o = Sdk.newOptions()
        o.setKey(key)
        o.setConsent(consent)
        // Out of backups: a backup restored on another phone mustn't carry this one's token.
        o.setDataDir(File(app.noBackupFilesDir, "idlepay").path)
        o.setDeviceID(deviceId(app))
        o.setName(Build.MANUFACTURER + " " + Build.MODEL)
        o.setMaxDailyMB(maxDailyMB.toLong())
        Sdk.start(o)
        userPaused = false
        watchNetwork(app)
    }

    /** Stops sharing. */
    @JvmStatic
    fun stop(context: Context) {
        callback?.let { cb ->
            context.applicationContext.getSystemService(ConnectivityManager::class.java)?.unregisterNetworkCallback(cb)
        }
        callback = null
        Sdk.stop()
    }

    /** Pauses or resumes sharing (for instance from the app's own switch). Stays paused on mobile data. */
    @JvmStatic
    fun setPaused(paused: Boolean) {
        userPaused = paused
        applyPause()
    }

    /** The connection's state: connecting, checking, online, duplicate, disabled, failed, offline, paused or stopped. */
    @JvmStatic
    fun status(): State = Sdk.status()

    /**
     * Asks the user with IdlePay's standard consent dialog and saves the answer (see [consent]).
     * [reward], if set, finishes the sentence "In return, …", for example "you use My App without ads".
     * [title], [message], [allow] and [decline] replace IdlePay's English wording, for another
     * language or your own words; links in [message] can be tapped. Dismissing the dialog counts
     * as "No thanks". Apps with their own consent screen call [setConsent] instead.
     */
    @JvmStatic
    @JvmOverloads
    fun askConsent(
        activity: Activity, appName: String, reward: String? = null,
        title: String? = null, message: String? = null, allow: String? = null, decline: String? = null,
        onAnswer: ConsentAnswer? = null,
    ) {
        if (activity.isFinishing) return
        val text = SpannableString(message ?: consentText(appName, reward))
        Linkify.addLinks(text, Linkify.WEB_URLS)
        var answered = false
        val answer = { agreed: Boolean ->
            if (!answered) {
                answered = true
                setConsent(activity, agreed)
                onAnswer?.onAnswer(agreed)
            }
        }
        val dialog = AlertDialog.Builder(activity)
            .setTitle(title ?: "Support $appName by sharing your connection")
            .setMessage(text)
            .setPositiveButton(allow ?: "Allow") { _, _ -> answer(true) }
            .setNegativeButton(decline ?: "No thanks") { _, _ -> answer(false) }
            .setOnCancelListener { answer(false) }
            .show()
        dialog.findViewById<TextView>(android.R.id.message)?.movementMethod = LinkMovementMethod.getInstance()
    }

    /** [askConsent] with IdlePay's wording and an answer callback, for Java. */
    @JvmStatic
    fun askConsent(activity: Activity, appName: String, onAnswer: ConsentAnswer) = askConsent(activity, appName, null, onAnswer = onAnswer)

    /** The user's saved answer: true, false, or null if they were never asked. */
    @JvmStatic
    fun consent(context: Context): Boolean? =
        consentFile(context).takeIf { it.exists() }?.let { runCatching { it.readText().trim() == "true" }.getOrNull() }

    /**
     * Saves the user's answer: from your own consent screen, or from the switch in your settings.
     * Turning it off stops sharing at once.
     */
    @JvmStatic
    fun setConsent(context: Context, agreed: Boolean) {
        consentFile(context).writeText(agreed.toString())
        if (!agreed) stop(context)
    }

    private fun consentText(appName: String, reward: String?): String =
        "With your permission, $appName shares a small part of your unused internet connection with IdlePay. " +
            "IdlePay's business customers use it to reach public websites, for example to compare prices." +
            (if (reward.isNullOrBlank()) "" else " In return, ${reward.trim().removeSuffix(".")}.") + "\n\n" +
            "• It never reaches your files, your devices or your home network.\n" +
            "• It only runs on Wi-Fi or Ethernet, never on mobile data.\n" +
            "• You can turn it off at any time in $appName's settings.\n\n" +
            "Learn more: https://idlepay.io/sharing-agreement"

    // Out of backups, like the token: a restored backup is another device, which asks again.
    private fun consentFile(context: Context) = File(context.applicationContext.noBackupFilesDir, "idlepay-consent")

    // ANDROID_ID is per device and app signing key; with the package name, two apps on one
    // phone are two devices, and reinstalling the app keeps its device.
    @SuppressLint("HardwareIds")
    private fun deviceId(context: Context): String =
        (Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID) ?: "") + "|" + context.packageName

    // Shares on unmetered networks only, and reconnects as soon as the network changes.
    private fun watchNetwork(context: Context) {
        val cm = context.getSystemService(ConnectivityManager::class.java) ?: return
        metered = cm.isActiveNetworkMetered
        applyPause()
        val cb = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) = Sdk.reconnect()

            override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                metered = !(caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED) ||
                    Build.VERSION.SDK_INT >= 30 && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_TEMPORARILY_NOT_METERED))
                applyPause()
            }

            override fun onLost(network: Network) {
                metered = true
                applyPause()
            }
        }
        cm.registerDefaultNetworkCallback(cb)
        callback = cb
    }
}
