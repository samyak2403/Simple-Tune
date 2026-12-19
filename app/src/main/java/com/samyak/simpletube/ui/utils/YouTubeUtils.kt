package com.samyak.simpletube.ui.utils

import kotlin.math.max
import kotlin.math.roundToInt

private val GOOGLE_IMAGE_HOST_REGEX =
    "^https?://(?:lh\\d+\\.googleusercontent\\.com|yt3\\.googleusercontent\\.com|yt3\\.ggpht\\.com)/.*".toRegex()
private val WH_PARAM_REGEX = "=w(\\d+)-h(\\d+)[^/?#]*$".toRegex()
private val W_PARAM_REGEX = "=w(\\d+)(?:-[^/?#]*)?$".toRegex()
private val S_PARAM_REGEX = "=s(\\d+)([^/?#]*)$".toRegex()

fun String.resize(
    width: Int? = null,
    height: Int? = null,
): String {
    if (width == null && height == null) return this
    if (!GOOGLE_IMAGE_HOST_REGEX.matches(this)) return this

    WH_PARAM_REGEX.find(this)?.let { match ->
        val origW = match.groupValues[1].toIntOrNull()?.takeIf { it > 0 } ?: 1
        val origH = match.groupValues[2].toIntOrNull()?.takeIf { it > 0 } ?: 1
        val w = width ?: (height!!.toFloat() / origH * origW).roundToInt().coerceAtLeast(1)
        val h = height ?: (width!!.toFloat() / origW * origH).roundToInt().coerceAtLeast(1)
        val base = substring(0, match.range.first)
        return "$base=w$w-h$h-p-l95-rj"
    }

    W_PARAM_REGEX.find(this)?.let { match ->
        val base = substring(0, match.range.first)
        return if (width != null && height != null) {
            "$base=w$width-h$height-p-l95-rj"
        } else {
            "$base=w${width ?: height}-l95-rj"
        }
    }

    S_PARAM_REGEX.find(this)?.let { match ->
        val size = max(width ?: 0, height ?: 0).coerceAtLeast(1)
        val base = substring(0, match.range.first)
        val suffix = match.groupValues[2]
        return "$base=s$size$suffix"
    }

    return if (width != null && height != null) {
        "$this=w$width-h$height-p-l95-rj"
    } else {
        "$this=s${width ?: height}"
    }
}
