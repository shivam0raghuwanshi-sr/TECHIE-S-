package com.example.util

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import java.io.ByteArrayOutputStream

data class LogoSpec(
    val brandName: String,
    val slogan: String = "",
    val style: String = "Minimalist", // Minimalist, Geometric, Emblem, Monogram, Tech, Luxury
    val industry: String = "General",
    val primaryColorHex: String = "#6366F1",
    val secondaryColorHex: String = "#EC4899",
    val accentColorHex: String = "#38BDF8",
    val fontStyle: String = "Modern Bold"
)

object LogoVectorGenerator {

    /**
     * Generates clean, scalable W3C compliant SVG code string for brand logos.
     */
    fun generateSvg(spec: LogoSpec): String {
        val name = spec.brandName.ifBlank { "BRAND" }
        val slogan = spec.slogan
        val pColor = spec.primaryColorHex
        val sColor = spec.secondaryColorHex
        val aColor = spec.accentColorHex
        val firstChar = name.take(1).uppercase()
        val secondChar = if (name.length > 1) name.substring(1, 2).uppercase() else ""

        val symbolPath = when (spec.style) {
            "Geometric" -> """
                <polygon points="250,90 350,260 150,260" fill="url(#grad1)" opacity="0.9" />
                <polygon points="250,130 310,240 190,240" fill="none" stroke="$aColor" stroke-width="6" />
                <circle cx="250" cy="190" r="30" fill="$sColor" />
            """.trimIndent()

            "Emblem" -> """
                <polygon points="250,70 370,140 370,260 250,330 130,260 130,140" fill="none" stroke="$pColor" stroke-width="12" />
                <polygon points="250,100 340,155 340,245 250,300 160,245 160,155" fill="url(#grad1)" opacity="0.85" />
                <text x="250" y="215" font-family="sans-serif" font-size="70" font-weight="900" fill="#FFFFFF" text-anchor="middle">$firstChar$secondChar</text>
            """.trimIndent()

            "Monogram" -> """
                <rect x="150" y="80" width="200" height="200" rx="40" fill="url(#grad1)" />
                <circle cx="250" cy="180" r="85" fill="none" stroke="$aColor" stroke-width="8" stroke-dasharray="15,10" />
                <text x="250" y="215" font-family="sans-serif" font-size="95" font-weight="900" fill="#FFFFFF" text-anchor="middle">$firstChar</text>
            """.trimIndent()

            "Tech" -> """
                <path d="M160,250 L250,100 L340,250 L290,250 L250,170 L210,250 Z" fill="url(#grad1)" />
                <circle cx="250" cy="100" r="16" fill="$aColor" />
                <circle cx="160" cy="250" r="16" fill="$aColor" />
                <circle cx="340" cy="250" r="16" fill="$aColor" />
                <line x1="160" y1="250" x2="340" y2="250" stroke="$sColor" stroke-width="8" />
            """.trimIndent()

            "Luxury" -> """
                <path d="M250,80 L280,150 L350,150 L295,195 L315,260 L250,220 L185,260 L205,195 L150,150 L220,150 Z" fill="url(#grad1)" />
                <circle cx="250" cy="170" r="100" fill="none" stroke="$aColor" stroke-width="4" />
            """.trimIndent()

            else -> /* Minimalist */ """
                <circle cx="250" cy="180" r="90" fill="url(#grad1)" />
                <path d="M200,180 Q250,100 300,180 T400,180" fill="none" stroke="$aColor" stroke-width="12" stroke-linecap="round" />
                <circle cx="250" cy="180" r="35" fill="#111827" />
            """.trimIndent()
        }

        return """
            <?xml version="1.0" encoding="UTF-8"?>
            <svg width="500" height="500" viewBox="0 0 500 500" xmlns="http://www.w3.org/2000/svg">
              <defs>
                <linearGradient id="grad1" x1="0%" y1="0%" x2="100%" y2="100%">
                  <stop offset="0%" stop-color="$pColor" />
                  <stop offset="100%" stop-color="$sColor" />
                </linearGradient>
                <filter id="shadow" x="-10%" y="-10%" width="120%" height="120%">
                  <feDropShadow dx="0" dy="8" stdDeviation="6" flood-color="#000000" flood-opacity="0.25"/>
                </filter>
              </defs>
              
              <!-- Background Canvas -->
              <rect width="100%" height="100%" fill="#0F172A" rx="32"/>
              
              <!-- Brand Symbol -->
              <g filter="url(#shadow)">
                $symbolPath
              </g>
              
              <!-- Brand Name -->
              <text x="250" y="360" font-family="system-ui, -apple-system, sans-serif" font-size="34" font-weight="800" letter-spacing="4" fill="#F8FAFC" text-anchor="middle">
                ${name.uppercase()}
              </text>
              
              <!-- Brand Slogan -->
              ${if (slogan.isNotBlank()) """
              <text x="250" y="395" font-family="system-ui, -apple-system, sans-serif" font-size="16" font-weight="500" letter-spacing="2" fill="$aColor" text-anchor="middle" opacity="0.9">
                ${slogan.uppercase()}
              </text>
              """.trimIndent() else ""}
            </svg>
        """.trimIndent()
    }

    /**
     * Creates a high-res Bitmap PNG version of the logo specs for bitmap export.
     */
    fun createHighResBitmap(spec: LogoSpec, width: Int = 1024, height: Int = 1024): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Draw dark background
        val bgPaint = Paint().apply {
            color = Color.parseColor("#0F172A")
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(RectF(0f, 0f, width.toFloat(), height.toFloat()), 48f, 48f, bgPaint)

        // Draw primary & secondary shapes
        val primaryPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = try { Color.parseColor(spec.primaryColorHex) } catch (e: Exception) { Color.BLUE }
            style = Paint.Style.FILL
        }

        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = try { Color.parseColor(spec.accentColorHex) } catch (e: Exception) { Color.CYAN }
            style = Paint.Style.STROKE
            strokeWidth = 16f
        }

        val centerX = width / 2f
        val centerY = height * 0.38f

        val pColor = try { Color.parseColor(spec.primaryColorHex) } catch (e: Exception) { Color.parseColor("#6366F1") }
        val sColor = try { Color.parseColor(spec.secondaryColorHex) } catch (e: Exception) { Color.parseColor("#EC4899") }
        val aColor = try { Color.parseColor(spec.accentColorHex) } catch (e: Exception) { Color.parseColor("#38BDF8") }

        val name = spec.brandName.ifBlank { "BRAND" }
        val firstChar = name.take(1).uppercase()
        val secondChar = if (name.length > 1) name.substring(1, 2).uppercase() else ""

        // Style specific symbol rendering on bitmap
        when (spec.style) {
            "Geometric" -> {
                val polyPath = Path().apply {
                    moveTo(centerX, centerY - 160f)
                    lineTo(centerX + 180f, centerY + 120f)
                    lineTo(centerX - 180f, centerY + 120f)
                    close()
                }
                canvas.drawPath(polyPath, primaryPaint.apply { color = pColor })
                canvas.drawCircle(centerX, centerY, 60f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = sColor })
                canvas.drawCircle(centerX, centerY, 110f, accentPaint.apply { color = aColor; strokeWidth = 12f })
            }
            "Emblem" -> {
                val hexPath = Path().apply {
                    moveTo(centerX, centerY - 170f)
                    lineTo(centerX + 160f, centerY - 80f)
                    lineTo(centerX + 160f, centerY + 90f)
                    lineTo(centerX, centerY + 170f)
                    lineTo(centerX - 160f, centerY + 90f)
                    lineTo(centerX - 160f, centerY - 80f)
                    close()
                }
                canvas.drawPath(hexPath, primaryPaint.apply { color = pColor })
                val textInitPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE
                    textSize = 110f
                    textAlign = Paint.Align.CENTER
                    isFakeBoldText = true
                }
                canvas.drawText("$firstChar$secondChar", centerX, centerY + 38f, textInitPaint)
            }
            "Monogram" -> {
                canvas.drawRoundRect(
                    RectF(centerX - 150f, centerY - 150f, centerX + 150f, centerY + 150f),
                    40f, 40f,
                    primaryPaint.apply { color = pColor }
                )
                canvas.drawCircle(centerX, centerY, 130f, accentPaint.apply { color = aColor; strokeWidth = 10f })
                val textInitPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE
                    textSize = 140f
                    textAlign = Paint.Align.CENTER
                    isFakeBoldText = true
                }
                canvas.drawText(firstChar, centerX, centerY + 48f, textInitPaint)
            }
            "Tech" -> {
                canvas.drawCircle(centerX, centerY - 100f, 30f, primaryPaint.apply { color = aColor })
                canvas.drawCircle(centerX - 140f, centerY + 100f, 30f, primaryPaint.apply { color = aColor })
                canvas.drawCircle(centerX + 140f, centerY + 100f, 30f, primaryPaint.apply { color = aColor })
                val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = pColor
                    strokeWidth = 16f
                    style = Paint.Style.STROKE
                }
                canvas.drawLine(centerX, centerY - 100f, centerX - 140f, centerY + 100f, linePaint)
                canvas.drawLine(centerX, centerY - 100f, centerX + 140f, centerY + 100f, linePaint)
                canvas.drawLine(centerX - 140f, centerY + 100f, centerX + 140f, centerY + 100f, linePaint)
            }
            "Luxury" -> {
                val starPath = Path().apply {
                    moveTo(centerX, centerY - 160f)
                    lineTo(centerX + 40f, centerY - 50f)
                    lineTo(centerX + 160f, centerY - 50f)
                    lineTo(centerX + 70f, centerY + 20f)
                    lineTo(centerX + 100f, centerY + 140f)
                    lineTo(centerX, centerY + 70f)
                    lineTo(centerX - 100f, centerY + 140f)
                    lineTo(centerX - 70f, centerY + 20f)
                    lineTo(centerX - 160f, centerY - 50f)
                    lineTo(centerX - 40f, centerY - 50f)
                    close()
                }
                canvas.drawPath(starPath, primaryPaint.apply { color = pColor })
                canvas.drawCircle(centerX, centerY, 160f, accentPaint.apply { color = aColor; strokeWidth = 8f })
            }
            else -> /* Minimalist */ {
                canvas.drawCircle(centerX, centerY, 150f, primaryPaint.apply { color = pColor })
                canvas.drawCircle(centerX, centerY, 180f, accentPaint.apply { color = aColor; strokeWidth = 14f })
                canvas.drawCircle(centerX, centerY, 60f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = sColor })
            }
        }

        // Text
        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 72f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }

        val sloganPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = try { Color.parseColor(spec.accentColorHex) } catch (e: Exception) { Color.LTGRAY }
            textSize = 36f
            textAlign = Paint.Align.CENTER
        }

        canvas.drawText(name.uppercase(), centerX, height * 0.72f, namePaint)

        if (spec.slogan.isNotBlank()) {
            canvas.drawText(spec.slogan.uppercase(), centerX, height * 0.80f, sloganPaint)
        }

        return bitmap
    }
}
