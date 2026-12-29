package com.debtledger.app.util

import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.content.res.Resources
import com.debtledger.app.data.local.Language
import java.util.Locale

object Locales {
    fun wrap(ctx: Context, language: Language): Context {
        val cfg = Configuration(ctx.resources.configuration)
        cfg.setLocale(Locale(if (language == Language.AR) "ar" else "en"))
        return ctx.createConfigurationContext(cfg)
    }

    /** يبدّل لغة الموارد مع بقاء سلسلة الـ Context تصل إلى الـ Activity (مطلوب لـ Hilt وNavigation). */
    fun wrapKeepingActivity(base: Context, language: Language): Context {
        val res: Resources = wrap(base, language).resources
        return object : ContextWrapper(base) {
            override fun getResources(): Resources = res
        }
    }
}
