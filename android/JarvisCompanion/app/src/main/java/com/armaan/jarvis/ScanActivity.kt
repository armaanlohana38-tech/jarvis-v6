package com.armaan.jarvis

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import com.journeyapps.barcodescanner.CaptureActivity
import com.journeyapps.barcodescanner.DecoratedBarcodeView
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import androidx.activity.result.contract.ActivityResultContracts

/**
 * QR scanner. The QR contains the full pairing URL:
 *   http://<laptop-ip>:8756/mobile?t=<token>
 */
class ScanActivity : ComponentActivity() {

    private val launcher = registerForActivityResult(ScanContract()) { result ->
        val contents = result.contents
        if (contents != null) {
            try {
                val u = java.net.URI(contents.trim())
                val tok = u.query.split("&").first { it.startsWith("t=") }.substring(2)
                val base = "${u.scheme}://${u.host}:${u.port}"
                Api.save(this, base, tok)
                Api.register(this)
                setResult(RESULT_OK)
            } catch (e: Exception) {
                setResult(RESULT_CANCELED)
            }
        } else {
            setResult(RESULT_CANCELED)
        }
        finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val opts = ScanOptions()
        opts.setDesiredBarcodeFormats(ScanOptions.QR_CODE)
        opts.setPrompt("J.A.R.V.I.S. QR code scan karein")
        opts.setBeepEnabled(false)
        opts.setOrientationLocked(true)
        launcher.launch(opts)
    }
}
