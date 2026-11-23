package com.nijatva.appstore.data

import android.util.Base64
import java.security.KeyFactory
import java.security.Signature
import java.security.spec.X509EncodedKeySpec

/**
 * The catalogue is a JSON file fetched over the network, so the file alone proves nothing:
 * whoever can serve that URL could add an app. Every catalogue is therefore shipped with a
 * detached signature, and this object checks it against a public key compiled into the app.
 *
 * ECDSA P-256 / SHA-256 — supported on every API level this app runs on, and the signature is
 * 71 bytes, so the .sig file is a single base64 line.
 */
object CatalogSignature {

    /** X.509 SubjectPublicKeyInfo, base64. Rotating it needs a new app build. */
    const val PUBLIC_KEY_B64 =
        "MFkwEwYHKoZIzj0CAQYIKoZIzj0DAQcDQgAEDHR6nksfrZKs9ff8VG4dTq6GXVYfjpnalb3sMGF6ecQ3XzrZNy4N1TZMrxNsMlxkEdC4h69zsF1C3I+T2ichDg=="

    /** True when [signatureB64] is a valid signature over [payload] by the pinned key. */
    fun verify(payload: ByteArray, signatureB64: String): Boolean = runCatching {
        val keyBytes = Base64.decode(PUBLIC_KEY_B64, Base64.NO_WRAP)
        val key = KeyFactory.getInstance("EC")
            .generatePublic(X509EncodedKeySpec(keyBytes))
        val verifier = Signature.getInstance("SHA256withECDSA").apply {
            initVerify(key)
            update(payload)
        }
        verifier.verify(Base64.decode(signatureB64.trim(), Base64.DEFAULT))
    }.getOrDefault(false)
}
