package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import com.example.data.local.entity.PickleWithDetails
import com.example.util.PersianUtils.toPersian

object RecipeActionsHelper {
    private const val PACKAGE_NAME = "red.line.torshi"
    private const val MYKET_APP_URL = "https://myket.ir/app/$PACKAGE_NAME"
    private const val MYKET_DEVELOPER_URL = "https://myket.ir/developer/dev-36089"

    // Internal developer support record (kept out of visible UI per requirement)
    @Suppress("unused")
    private const val SUPPORT_EMAIL = "gmnarcis@gmail.com"

    fun sharePickleRecipe(context: Context, details: PickleWithDetails, targetJars: Int) {
        val pickle = details.pickle
        val ingredientsText = details.ingredients.joinToString("\n") { ing ->
            val qty = PersianUtils.formatScaledIngredient(
                ing.quantity,
                ing.unit,
                pickle.servings,
                targetJars
            )
            val optionalTag = if (ing.isOptional) " (اختیاری)" else ""
            "• ${ing.name}: $qty$optionalTag"
        }
        val stepsText = details.steps.joinToString("\n") { step ->
            "${step.stepNumber.toPersian()}. ${step.description}"
        }
        val shareBody = buildString {
            appendLine("🫙 دستور تهیه: ${pickle.title}")
            appendLine("تعداد خروجی محاسبه‌شده: ${targetJars.toPersian()} شیشه")
            appendLine("زمان آماده‌سازی: ${pickle.preparationTime} | زمان رسیدن: ${pickle.fermentationTime}")
            appendLine()
            appendLine("🥕 مواد اولیه:")
            appendLine(ingredientsText)
            appendLine()
            appendLine("👩‍🍳 مراحل تهیه:")
            appendLine(stepsText)
            appendLine()
            appendLine("💡 نکات نگهداری:")
            appendLine(pickle.storageInstructions)
            appendLine()
            appendLine("ارسال‌شده از اپلیکیشن «دنیای ترشی»")
            append(MYKET_APP_URL)
        }

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "دستور تهیه ${pickle.title} - دنیای ترشی")
            putExtra(Intent.EXTRA_TEXT, shareBody)
        }
        context.startActivity(Intent.createChooser(intent, "اشتراک‌گذاری دستور تهیه"))
    }

    fun printPickleRecipe(context: Context, details: PickleWithDetails, targetJars: Int) {
        val pickle = details.pickle
        val ingredientsHtml = details.ingredients.joinToString("") { ing ->
            val qty = PersianUtils.formatScaledIngredient(
                ing.quantity,
                ing.unit,
                pickle.servings,
                targetJars
            )
            val optionalTag = if (ing.isOptional) " <small>(اختیاری)</small>" else ""
            "<li><strong>${escapeHtml(ing.name)}:</strong> ${escapeHtml(qty)}$optionalTag</li>"
        }
        val stepsHtml = details.steps.joinToString("") { step ->
            "<li>${escapeHtml(step.description)}</li>"
        }
        val html = """
            <!DOCTYPE html>
            <html dir="rtl" lang="fa">
            <head>
                <meta charset="utf-8" />
                <style>
                    body { font-family: sans-serif; padding: 24px; color: #1B1D17; line-height: 1.8; }
                    h1 { color: #28461C; border-bottom: 2px solid #4B6B28; padding-bottom: 8px; }
                    h2 { color: #4B6B28; margin-top: 18px; }
                    .meta { background: #FBF8F1; border: 1px solid #C8C5B6; padding: 12px; border-radius: 8px; margin-bottom: 16px; }
                    .safety { background: #FFF5F4; border-right: 4px solid #D14334; padding: 12px; margin-top: 16px; }
                </style>
            </head>
            <body>
                <h1>${escapeHtml(pickle.title)}</h1>
                <p>${escapeHtml(pickle.description)}</p>
                <div class="meta">
                    <div><strong>تعداد شیشه محاسبه‌شده:</strong> ${targetJars.toPersian()} شیشه</div>
                    <div><strong>زمان آماده‌سازی:</strong> ${escapeHtml(pickle.preparationTime)} | <strong>زمان پخت:</strong> ${escapeHtml(pickle.cookingTime)}</div>
                    <div><strong>زمان رسیدن:</strong> ${escapeHtml(pickle.fermentationTime)} | <strong>سختی:</strong> ${escapeHtml(pickle.difficulty)}</div>
                    <div><strong>سرکه مناسب:</strong> ${escapeHtml(pickle.vinegarType)}</div>
                    <div><strong>ادویه‌ها:</strong> ${escapeHtml(pickle.spices)}</div>
                </div>
                <h2>مواد اولیه</h2>
                <ul>$ingredientsHtml</ul>
                <h2>مراحل تهیه</h2>
                <ol>$stepsHtml</ol>
                <div class="safety">
                    <strong>نکات مهم، نگهداری و ایمنی:</strong>
                    <p>${escapeHtml(pickle.tips)}</p>
                    <p>${escapeHtml(pickle.storageInstructions)}</p>
                    <p>${escapeHtml(pickle.moldPreventionTips)}</p>
                    <p><strong>ماندگاری:</strong> ${escapeHtml(pickle.shelfLife)}</p>
                </div>
                <p style="margin-top:24px;font-size:12px;color:#555;">چاپ‌شده از اپلیکیشن دنیای ترشی</p>
            </body>
            </html>
        """.trimIndent()

        try {
            val webView = WebView(context)
            webView.webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                    if (printManager != null && view != null) {
                        val jobName = "دنیای ترشی - ${pickle.title}"
                        val adapter = view.createPrintDocumentAdapter(jobName)
                        printManager.print(
                            jobName,
                            adapter,
                            PrintAttributes.Builder().build()
                        )
                    }
                }
            }
            webView.loadDataWithBaseURL(null, html, "text/HTML", "UTF-8", null)
        } catch (e: Exception) {
            Toast.makeText(context, "امکان چاپ در این دستگاه فعال نیست", Toast.LENGTH_SHORT).show()
        }
    }

    fun openMyketAppPage(context: Context) {
        val myketAppIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("myket://comment?id=$PACKAGE_NAME")
        ).apply {
            setPackage("ir.mservices.market")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(myketAppIntent)
        } catch (_: ActivityNotFoundException) {
            openExternalUrl(context, MYKET_APP_URL)
        } catch (_: Exception) {
            openExternalUrl(context, MYKET_APP_URL)
        }
    }

    fun openMyketDeveloperPage(context: Context) {
        openExternalUrl(context, MYKET_DEVELOPER_URL)
    }

    fun shareApp(context: Context) {
        val text = "اپلیکیشن «دنیای ترشی» — مجموعه کامل و آفلاین دستورهای تهیه ترشی‌های ایرانی و بین‌المللی با ماشین‌حساب مواد اولیه:\n$MYKET_APP_URL"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "معرفی اپلیکیشن دنیای ترشی")
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "معرفی دنیای ترشی به دوستان"))
    }

    private fun openExternalUrl(context: Context, url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "مرورگر یا برنامه مایکت برای باز کردن لینک یافت نشد", Toast.LENGTH_SHORT).show()
        }
    }

    private fun escapeHtml(text: String): String = text
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
}
