package com.devmandir.app.data.update

import java.security.KeyFactory
import java.security.Signature
import java.security.spec.X509EncodedKeySpec
import java.util.Base64

/**
 * Optional check that manifest.json was signed by our publish job (ECDSA P-256, SHA-256; key from
 * `publish.py keygen`). With it, even someone who takes over the hosting account cannot push wrong dates:
 * every file is pinned by its SHA-256 inside the signed manifest.
 */
object ManifestSignature {
    fun verify(manifest: ByteArray, signatureBase64: ByteArray, publicKeyBase64: String): Boolean = try {
        val key = KeyFactory.getInstance("EC")
            .generatePublic(X509EncodedKeySpec(Base64.getDecoder().decode(publicKeyBase64.trim())))
        val sig = Signature.getInstance("SHA256withECDSA")
        sig.initVerify(key)
        sig.update(manifest)
        sig.verify(Base64.getDecoder().decode(String(signatureBase64, Charsets.US_ASCII).trim()))
    } catch (_: Exception) {
        false
    }
}
