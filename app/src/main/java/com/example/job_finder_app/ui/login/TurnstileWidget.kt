/*
 * NOTE: The Cloudflare Turnstile verification in this file was written with AI (Claude Code).
 */
package com.example.job_finder_app.ui.login

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.example.job_finder_app.BuildConfig

/**
 * Cloudflare Turnstile widget, shown in a WebView because Turnstile has no native Android SDK.
 *
 * The page is loaded with base URL [TURNSTILE_ORIGIN], so Turnstile reports that hostname to Siteverify.
 * It must be listed in the server's `TURNSTILE_HOSTNAMES`.
 *
 * Tokens are single-use. Change [resetKey] after every login attempt to get a fresh widget.
 *
 * @param action the Turnstile action. The server expects "login" for `api/login`.
 * @param onToken called with a solved token, or null when the token expires or the widget fails.
 * @param onError called with Turnstile's error code (or "script_load" if the script could not load).
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun TurnstileWidget(
    action: String,
    resetKey: Int,
    onToken: (String?) -> Unit,
    onError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentOnToken by rememberUpdatedState(onToken)
    val currentOnError by rememberUpdatedState(onError)

    key(resetKey) {
        AndroidView(
            modifier = modifier,
            factory = { context ->
                WebView(context).apply {
                    setBackgroundColor(Color.TRANSPARENT)
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    addJavascriptInterface(
                        TurnstileBridge(
                            onToken = { currentOnToken(it) },
                            onError = { currentOnError(it) }
                        ),
                        "Android"
                    )
                    loadDataWithBaseURL(
                        TURNSTILE_ORIGIN,
                        turnstileHtml(BuildConfig.TURNSTILE_SITE_KEY, action),
                        "text/html",
                        "UTF-8",
                        null
                    )
                }
            },
            onRelease = { it.destroy() }
        )
    }
}

/** Receives Turnstile callbacks from JavaScript (on a background thread) and hands them to the main thread. */
private class TurnstileBridge(
    private val onToken: (String?) -> Unit,
    private val onError: (String) -> Unit
) {
    private val main = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun onToken(token: String) {
        main.post { onToken.invoke(token) }
    }

    @JavascriptInterface
    fun onExpired() {
        main.post { onToken.invoke(null) }
    }

    @JavascriptInterface
    fun onError(code: String) {
        main.post {
            onToken.invoke(null)
            onError.invoke(code)
        }
    }
}

/** The page origin Turnstile sees. Must be an allowed hostname for the site key and on the server. */
private const val TURNSTILE_ORIGIN = "https://prospexjobs.com/"

private fun turnstileHtml(siteKey: String, action: String) = """
<!DOCTYPE html>
<html>
<head>
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <style>html, body { margin: 0; padding: 0; background: transparent; }</style>
  <script>
    function onTurnstileLoad() {
      turnstile.render('#widget', {
        sitekey: '$siteKey',
        action: '$action',
        size: 'flexible',
        theme: 'auto',
        callback: function (token) { Android.onToken(token); },
        'expired-callback': function () { Android.onExpired(); },
        'error-callback': function (code) { Android.onError(String(code)); }
      });
    }
  </script>
  <script src="https://challenges.cloudflare.com/turnstile/v0/api.js?onload=onTurnstileLoad&render=explicit"
          async defer onerror="Android.onError('script_load')"></script>
</head>
<body><div id="widget"></div></body>
</html>
""".trimIndent()
