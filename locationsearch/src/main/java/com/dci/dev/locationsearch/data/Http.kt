package com.dci.dev.locationsearch.data

import android.util.Log
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor

private val KEY_PARAM = Regex("""(?i)([?&]key=)[^&\s"]+""")

internal fun redactApiKey(line: String): String = KEY_PARAM.replace(line, "\$1***")

internal fun buildHttpClient(enableLogging: Boolean): OkHttpClient =
    OkHttpClient.Builder()
        .callTimeout(15, TimeUnit.SECONDS)
        .apply {
            if (enableLogging) {
                addInterceptor(
                    HttpLoggingInterceptor { Log.d("LocationSearch", redactApiKey(it)) }
                        .setLevel(HttpLoggingInterceptor.Level.BODY)
                )
            }
        }
        .build()
