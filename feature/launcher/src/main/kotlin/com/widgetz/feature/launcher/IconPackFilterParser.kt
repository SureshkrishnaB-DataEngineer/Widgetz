package com.widgetz.feature.launcher

/**
 * FR-204: Parses standard third-party Android icon pack `appfilter.xml` mappings
 * (e.g., `<item component="ComponentInfo{com.pkg/com.pkg.Act}" drawable="icon_name" />`).
 */
object IconPackFilterParser {
    private val itemRegex = Regex(
        """<item\s+[^>]*component\s*=\s*"ComponentInfo\{([^}/]+)/[^}]*\}"[^>]*drawable\s*=\s*"([^"]+)"[^>]*/?>""",
        setOf(RegexOption.IGNORE_CASE),
    )

    fun parseAppFilterXml(xmlContent: String): Map<String, String> {
        val result = linkedMapOf<String, String>()
        itemRegex.findAll(xmlContent).forEach { match ->
            val pkg = match.groupValues[1].trim()
            val drawable = match.groupValues[2].trim()
            if (pkg.isNotEmpty() && drawable.isNotEmpty()) {
                result[pkg] = drawable
            }
        }
        return result
    }
}
