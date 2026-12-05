package tj.shahrvand.app

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient

class PrivacyPolicyActivity : Activity() {
    private lateinit var policyView: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val policy = assets.open("index.html").bufferedReader(Charsets.UTF_8).use { it.readText() }
        policyView = WebView(this).apply {
            settings.apply {
                blockNetworkLoads = true
                allowFileAccess = false
                allowContentAccess = false
            }
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    if (request.isForMainFrame && request.hasGesture() && request.url.scheme == "https") {
                        try {
                            startActivity(Intent(Intent.ACTION_VIEW, request.url))
                        } catch (_: ActivityNotFoundException) {
                            // The bundled policy remains readable without a browser.
                        }
                    }
                    return true
                }
            }
            loadDataWithBaseURL(POLICY_URL, policy, "text/html", "UTF-8", null)
        }
        setContentView(policyView)
    }

    override fun onDestroy() {
        policyView.destroy()
        super.onDestroy()
    }

    private companion object {
        const val POLICY_URL = "https://khayom1.github.io/SHAHRVAND/privacy/"
    }
}
