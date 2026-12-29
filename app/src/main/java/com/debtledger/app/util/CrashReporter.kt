package com.debtledger.app.util

import android.app.Application
import android.content.Context
import android.util.Log
import java.io.File

/** يحفظ آخر خطأ قاتل في ملف ليُعرض في التشغيل التالي، لتسهيل تشخيص الأعطال على الجهاز. */
object CrashReporter {
    private const val FILE = "crash.txt"

    fun install(app: Application) {
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            record(app, error)
            previous?.uncaughtException(thread, error)
        }
    }

    fun record(ctx: Context, error: Throwable) {
        runCatching { File(ctx.filesDir, FILE).writeText(Log.getStackTraceString(error)) }
    }

    fun read(ctx: Context): String? =
        runCatching { File(ctx.filesDir, FILE).takeIf { it.exists() }?.readText() }.getOrNull()

    fun clear(ctx: Context) {
        runCatching { File(ctx.filesDir, FILE).delete() }
    }
}
