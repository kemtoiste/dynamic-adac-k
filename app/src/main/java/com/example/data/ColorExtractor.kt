package com.example.data

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.os.Build
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import com.example.ui.theme.OledBlack

/**
 * Cohesive tonal triad computed automatically from the active app, track art, or screen tone.
 * Ensures capsule surface, rim glow, app label, sender name, and message body share one
 * harmonious high-contrast palette without manual tweaking.
 */
data class IslandTonePalette(
    val accent: Color,
    val capsuleSurface: Color,
    val appText: Color,
    val senderText: Color,
    val messageText: Color,
    val rimColor: Color,
)

/**
 * Pure-Kotlin color harmony extractor (no Palette SDK needed — keeps APK tiny).
 * Reads real WallpaperColors on API 27+, extracts dominant album-art tones, and computes
 * automatic harmonious palettes matched to the active app or notification source.
 */
object ColorExtractor {

    fun extractWallpaperAccent(context: Context): Color? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O_MR1) return null
        return try {
            val wm = WallpaperManager.getInstance(context)
            val colors = wm.getWallpaperColors(WallpaperManager.FLAG_SYSTEM) ?: return null
            val chosen = colors.secondaryColor ?: colors.primaryColor
            ensureVivid(Color(chosen.toArgb()))
        } catch (_: Throwable) {
            null
        }
    }

    fun extractDominantColor(bitmap: Bitmap): Color {
        val scaled = Bitmap.createScaledBitmap(bitmap, 24, 24, true)
        var bestR = 69f
        var bestG = 217f
        var bestB = 255f
        var bestScore = -1f
        val hsv = FloatArray(3)

        var totalR = 0f
        var totalG = 0f
        var totalB = 0f
        var count = 0

        for (y in 0 until scaled.height) {
            for (x in 0 until scaled.width) {
                val px = scaled.getPixel(x, y)
                val r = AndroidColor.red(px)
                val g = AndroidColor.green(px)
                val b = AndroidColor.blue(px)
                totalR += r
                totalG += g
                totalB += b
                count++

                AndroidColor.RGBToHSV(r, g, b, hsv)
                val sat = hsv[1]
                val valB = hsv[2]
                if (valB in 0.25f..0.95f && sat > 0.2f) {
                    val score = sat * 1.4f + valB * 0.5f
                    if (score > bestScore) {
                        bestScore = score
                        bestR = r.toFloat()
                        bestG = g.toFloat()
                        bestB = b.toFloat()
                    }
                }
            }
        }

        if (scaled !== bitmap) scaled.recycle()

        val raw = if (bestScore > 0f) {
            Color(bestR / 255f, bestG / 255f, bestB / 255f)
        } else if (count > 0) {
            Color((totalR / count) / 255f, (totalG / count) / 255f, (totalB / count) / 255f)
        } else {
            Color(0xFF45D9FF)
        }

        return ensureVivid(raw)
    }

    /**
     * Automatically infers a tasteful brand-harmonized accent color for an app name.
     */
    fun inferAppTone(appName: String, fallback: Color): Color {
        val key = appName.lowercase()
        return when {
            key.contains("harita") || key.contains("maps") || key.contains("navig") -> Color(0xFF2EE59D)
            key.contains("whatsapp") || key.contains("wp") -> Color(0xFF3DD68C)
            key.contains("spotify") -> Color(0xFF22D472)
            key.contains("youtube") || key.contains("yt") -> Color(0xFFFF6B7A)
            key.contains("instagram") || key.contains("insta") -> Color(0xFFFF75A0)
            key.contains("telegram") -> Color(0xFF4AB8FF)
            key.contains("mesaj") || key.contains("sms") -> Color(0xFF45D9FF)
            key.contains("pil") || key.contains("şarj") || key.contains("batarya") -> Color(0xFF34D399)
            key.contains("hatırlat") || key.contains("takvim") || key.contains("not") -> Color(0xFFB197FC)
            key.contains("müzik") || key.contains("ses") -> Color(0xFF60A5FA)
            else -> fallback
        }
    }

    /**
     * Identifies communication apps that support inline "Cevap ver" replies.
     */
    fun supportsQuickReply(appName: String, category: NotifCategory): Boolean {
        val key = appName.lowercase()
        if (key.contains("whatsapp") ||
            key.contains("instagram") ||
            key.contains("insta") ||
            key.contains("telegram") ||
            key.contains("mesaj") ||
            key.contains("sms") ||
            key.contains("messenger") ||
            key.contains("discord") ||
            key.contains("signal") ||
            key.contains("dm")
        ) {
            return true
        }
        return category == NotifCategory.MESSAGE
    }

    fun resolveIslandAccent(state: IslandUiState): Color {
        val settings = state.settings
        if (!settings.adaptiveColorEnabled) {
            return Color(settings.customAccentArgb)
        }

        // Context-aware automatic mode coloring (feels alive for whatever app/action is active)
        val contextTone: Color? = when (state.mode) {
            IslandMode.NAVIGATION -> inferAppTone(state.navigation.appName, Color(0xFF2EE59D))
            IslandMode.CHARGING -> state.battery.accentColor
            IslandMode.MUSIC -> state.track.dominantColor
            IslandMode.NOTIFICATION -> state.currentNotification?.let {
                val inferred = inferAppTone(it.appName, it.accentColor)
                // Gently harmonize inferred app tone with current screen tone
                lerp(inferred, settings.screenTone.accentColor, 0.22f)
            }
            else -> null
        }

        val screenBase = when (settings.colorMode) {
            ColorHarmonyMode.SCREEN_AUTO -> {
                if (settings.screenTone != ScreenTonePreset.NIGHT) settings.screenTone.accentColor
                else state.wallpaperAccent ?: settings.screenTone.accentColor
            }
            ColorHarmonyMode.ALBUM_ART -> state.track.dominantColor ?: settings.screenTone.accentColor
            ColorHarmonyMode.AMOLED_PURE -> state.track.dominantColor ?: settings.screenTone.accentColor
            ColorHarmonyMode.FROSTED_GLASS -> state.track.dominantColor ?: settings.screenTone.accentColor
            ColorHarmonyMode.CUSTOM -> Color(settings.customAccentArgb)
        }

        return ensureVivid(contextTone ?: screenBase)
    }

    /**
     * Generates a unified palette where the capsule background, rim glow, app name,
     * sender name, and 2-line message text all shift together in harmony with the active tone.
     */
    fun resolveTonePalette(state: IslandUiState, accentOverride: Color? = null): IslandTonePalette {
        val settings = state.settings
        val accent = ensureVivid(accentOverride ?: resolveIslandAccent(state))
        val screenHint = settings.screenTone.accentColor

        // Blend subtly with screen tone so notification colors never clash with the current app theme
        val blendedAccent = if (settings.adaptiveColorEnabled) {
            ensureVivid(lerp(accent, screenHint, 0.20f))
        } else {
            accent
        }

        val capsuleSurface = when (settings.colorMode) {
            ColorHarmonyMode.AMOLED_PURE -> Color(0xFF000000)
            ColorHarmonyMode.FROSTED_GLASS -> lerp(Color(0xFF090D14), blendedAccent, 0.20f).copy(alpha = 0.90f)
            else -> {
                if (!settings.adaptiveColorEnabled) Color(0xFF030508)
                else lerp(OledBlack, blendedAccent, 0.14f)
            }
        }

        // Harmonized typography tints — ultra-legible AND visibly coordinated with the active tone!
        val appText = lerp(blendedAccent, Color.White, 0.18f)
        val senderText = lerp(Color.White, blendedAccent, 0.26f)
        val messageText = lerp(Color(0xFFE6EEF6), blendedAccent, 0.18f).copy(alpha = 0.90f)

        return IslandTonePalette(
            accent = blendedAccent,
            capsuleSurface = capsuleSurface,
            appText = appText,
            senderText = senderText,
            messageText = messageText,
            rimColor = blendedAccent,
        )
    }

    fun resolveCapsuleSurface(state: IslandUiState, accent: Color): Color =
        resolveTonePalette(state, accent).capsuleSurface

    private fun ensureVivid(color: Color): Color {
        val lum = color.luminance()
        return when {
            lum < 0.18f -> lerp(color, Color.White, 0.42f)
            lum > 0.86f -> lerp(color, Color(0xFF38BDF8), 0.35f)
            else -> color
        }
    }
}
