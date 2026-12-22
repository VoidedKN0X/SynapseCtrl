package com.vknxworks.synapsectrl.data.qr

/**
 * What an invite's QR code says: the server to sign up on and the registration token, as two short lines of
 * text. There is no standard QR format for a Matrix registration token, so it is plain text every scanner can
 * show and copy from. Kept short on purpose: a small code scans from a phone held at arm's length.
 */
object InviteQr {
    fun text(serverName: String, homeserverHost: String?, token: String): String {
        val server = if (!homeserverHost.isNullOrBlank() && homeserverHost != serverName) "$serverName ($homeserverHost)" else serverName
        return "Matrix server: $server\nRegistration token: $token"
    }

    fun code(serverName: String, homeserverHost: String?, token: String): QrCode? =
        QrCode.encode(text(serverName, homeserverHost, token).toByteArray(Charsets.UTF_8))
}
