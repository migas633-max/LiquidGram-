package app.liquidgram

/**
 * Theme data is deliberately independent from screen layout.
 * Screens consume semantic color tokens; switching a palette must never
 * rearrange controls or change navigation structure.
 */
data class LiquidTheme(
    val id: String,
    val name: String,
    val background: Long,
    val surface: Long,
    val primaryText: Long,
    val secondaryText: Long,
    val accent: Long,
    val incomingBubble: Long,
    val outgoingBubble: Long,
    val profileBackgroundStart: Long,
    val profileBackgroundEnd: Long
) {
    companion object {
        val IOS_LIGHT = LiquidTheme(
            "ios-light", "iOS Light",
            0xFFF7F7F9, 0xFFFFFFFF, 0xFF17191D, 0xFF8A8D94,
            0xFF1689F8, 0xFFFFFFFF, 0xFFE5F4D5,
            0xFF9A4BB0, 0xFF58327E
        )
        val IOS_DARK = LiquidTheme(
            "ios-dark", "iOS Dark",
            0xFF101114, 0xFF1C1D22, 0xFFF5F5F7, 0xFF989BA3,
            0xFF0A84FF, 0xFF282A30, 0xFF183B2B,
            0xFF39234F, 0xFF171B2C
        )
        val PURPLE = LiquidTheme(
            "purple", "Purple",
            0xFF21152E, 0xFF38234A, 0xFFFFF8FF, 0xFFD8C5E5,
            0xFFCE8BFF, 0xFF493257, 0xFF633C78,
            0xFF9A4BB0, 0xFF58327E
        )
        val ALL = listOf(IOS_LIGHT, IOS_DARK, PURPLE)
    }
}

/**
 * Conservative .attheme reader. Telegram theme files may contain additional
 * keys and formats; unknown keys are ignored rather than guessed.
 */
object AtthemeImporter {
    data class Result(
        val theme: LiquidTheme,
        val recognizedKeys: Int,
        val ignoredKeys: Int,
        val warnings: List<String>
    )

    private val keyMap = mapOf(
        "windowBackgroundWhite" to "background",
        "windowBackgroundWhiteBlackText" to "primaryText",
        "windowBackgroundWhiteGrayText" to "secondaryText",
        "actionBarDefault" to "surface",
        "actionBarDefaultIcon" to "accent",
        "chat_inBubble" to "incomingBubble",
        "chat_outBubble" to "outgoingBubble"
    )

    fun parse(text: String, themeName: String): Result {
        val values = mutableMapOf<String, Long>()
        var recognized = 0
        var ignored = 0
        val warnings = mutableListOf<String>()

        text.lineSequence().forEachIndexed { index, raw ->
            val line = raw.trim()
            if (line.isEmpty() || line.startsWith("//") || line.startsWith("#")) return@forEachIndexed
            val split = line.indexOf('=')
            if (split <= 0) {
                ignored++
                return@forEachIndexed
            }
            val key = line.substring(0, split).trim()
            val token = keyMap[key]
            if (token == null) {
                ignored++
                return@forEachIndexed
            }
            val color = parseColor(line.substring(split + 1).trim())
            if (color == null) {
                warnings += "Invalid color for $key on line ${index + 1}"
                ignored++
            } else {
                values[token] = color
                recognized++
            }
        }

        if (recognized == 0) warnings += "No supported Telegram Android color keys were found."
        val base = LiquidTheme.IOS_LIGHT
        val imported = base.copy(
            id = "imported-${themeName.hashCode()}",
            name = themeName.ifBlank { "Imported theme" },
            background = values["background"] ?: base.background,
            surface = values["surface"] ?: base.surface,
            primaryText = values["primaryText"] ?: base.primaryText,
            secondaryText = values["secondaryText"] ?: base.secondaryText,
            accent = values["accent"] ?: base.accent,
            incomingBubble = values["incomingBubble"] ?: base.incomingBubble,
            outgoingBubble = values["outgoingBubble"] ?: base.outgoingBubble
        )
        return Result(imported, recognized, ignored, warnings)
    }

    private fun parseColor(value: String): Long? {
        val cleaned = value.removePrefix("#").removePrefix("0x").removePrefix("0X")
        return runCatching {
            when (cleaned.length) {
                6 -> (0xFF000000L or cleaned.toLong(16))
                8 -> cleaned.toLong(16)
                else -> return null
            }
        }.getOrNull()
    }
}
