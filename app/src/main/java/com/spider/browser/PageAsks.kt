package com.spider.browser

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.pm.PackageManager
import android.net.Uri
import android.text.InputType
import android.webkit.GeolocationPermissions
import android.webkit.ValueCallback
import android.widget.EditText
import android.widget.LinearLayout
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.spider.browser.engine.HttpAuthHandler
import com.spider.browser.engine.PermissionRequest
import com.spider.browser.engine.WebChromeClient

/** The name and password box of sites and routers that ask through the browser instead of in a page. */
internal fun askSignIn(act: Activity, site: String, handler: HttpAuthHandler) {
    if (act.isFinishing || act.isDestroyed) return handler.cancel()
    val pad = (20 * act.resources.displayMetrics.density).toInt()
    val name = EditText(act).apply {
        hint = AppLang.translate("User name")
        inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
        setSingleLine()
    }
    val password = EditText(act).apply {
        hint = AppLang.translate("Password")
        inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        setSingleLine()
    }
    var answered = false
    AlertDialog.Builder(act, android.R.style.Theme_DeviceDefault_Dialog_Alert)
        .setTitle(AppLang.translate("Sign in"))
        .setMessage(site)
        .setView(LinearLayout(act).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, 0, pad, 0)
            addView(name); addView(password)
        })
        .setPositiveButton(AppLang.translate("Sign in")) { _, _ ->
            answered = true
            handler.proceed(name.text.toString(), password.text.toString())
        }
        .setNegativeButton(AppLang.translate("Cancel"), null)
        .setOnDismissListener { if (!answered) handler.cancel() }
        .show()
}

/**
 * Files, camera, microphone and location for pages in a custom tab, which has none of the main browser's
 * remembered site permissions: it asks every time. Make it while the activity is being created.
 */
internal class CustomTabAsks(private val act: ComponentActivity) {
    private var files: ValueCallback<Array<Uri>>? = null
    private var afterPermission: ((Boolean) -> Unit)? = null

    private val picker = act.registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        files?.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(it.resultCode, it.data))
        files = null
    }
    private val permissions = act.registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        afterPermission?.invoke(result.values.any { it })
        afterPermission = null
    }

    fun pickFiles(callback: ValueCallback<Array<Uri>>, params: WebChromeClient.FileChooserParams): Boolean {
        files?.onReceiveValue(null)
        files = callback
        if (runCatching { picker.launch(params.createIntent()) }.isFailure) {
            files = null
            return false
        }
        return true
    }

    fun devices(request: PermissionRequest) {
        val wanted = request.resources.mapNotNull {
            when (it) {
                PermissionRequest.RESOURCE_VIDEO_CAPTURE -> Manifest.permission.CAMERA
                PermissionRequest.RESOURCE_AUDIO_CAPTURE -> Manifest.permission.RECORD_AUDIO
                else -> null
            }
        }
        if (wanted.isEmpty()) {
            val drm = request.resources.filter { it == PermissionRequest.RESOURCE_PROTECTED_MEDIA_ID }
            if (drm.isNotEmpty() && request.origin?.scheme == "https") request.grant(drm.toTypedArray()) else request.deny()
            return
        }
        val what = when {
            wanted.size > 1 -> "camera and microphone"
            wanted[0] == Manifest.permission.CAMERA -> "camera"
            else -> "microphone"
        }
        ask(request.origin?.host.orEmpty(), what, wanted) { ok ->
            val open = request.resources.filter {
                val permission = when (it) {
                    PermissionRequest.RESOURCE_VIDEO_CAPTURE -> Manifest.permission.CAMERA
                    PermissionRequest.RESOURCE_AUDIO_CAPTURE -> Manifest.permission.RECORD_AUDIO
                    else -> return@filter false
                }
                has(permission)
            }
            runCatching { if (ok && open.isNotEmpty()) request.grant(open.toTypedArray()) else request.deny() }
        }
    }

    fun location(origin: String, callback: GeolocationPermissions.Callback) = ask(
        Uri.parse(origin).host.orEmpty(), "location",
        listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
    ) { ok -> callback.invoke(origin, ok, false) }

    private fun has(permission: String) =
        ContextCompat.checkSelfPermission(act, permission) == PackageManager.PERMISSION_GRANTED

    private fun ask(site: String, what: String, needed: List<String>, then: (Boolean) -> Unit) {
        if (act.isFinishing || act.isDestroyed) return then(false)
        var allowed = false
        AlertDialog.Builder(act, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setMessage(AppLang.translate("$site wants to use your $what"))
            .setPositiveButton(AppLang.translate("Allow")) { _, _ -> allowed = true }
            .setNegativeButton(AppLang.translate("Block"), null)
            .setOnDismissListener {
                val missing = needed.filterNot(::has)
                when {
                    !allowed -> then(false)
                    missing.isEmpty() -> then(true)
                    else -> {
                        afterPermission?.invoke(false)
                        afterPermission = then
                        permissions.launch(missing.toTypedArray())
                    }
                }
            }
            .show()
    }
}
