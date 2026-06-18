package com.example.appbanco_s8.utils

import android.util.Base64
import org.json.JSONObject

object JwtUtils {

    fun obtenerUserIdDesdeToken(token: String): String {
        return try {
            val partes = token.split(".")

            if (partes.size < 2) {
                return ""
            }

            val payload = partes[1]

            val decodedBytes = Base64.decode(
                payload,
                Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
            )

            val decodedString = String(decodedBytes, Charsets.UTF_8)

            val jsonObject = JSONObject(decodedString)

            jsonObject.optString("sub", "")
        } catch (e: Exception) {
            ""
        }
    }
}