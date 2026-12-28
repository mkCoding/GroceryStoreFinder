package com.example.grocerystorefinder.presentation.search

/**
 * Turns a store's website text into a link the browser can open.
 * Returns null when it doesn't look like a web address, so it can be shown as plain text.
 */
internal fun websiteUrl(raw: String): String? {
    val text = raw.trim().replace(" ", "%20")
    return when {
        text.startsWith("http://", ignoreCase = true) ||
            text.startsWith("https://", ignoreCase = true) -> text
        // some other kind of link, such as "mailto:" or "ftp://"
        ":" in text || "." !in text -> null
        else -> "https://$text"
    }
}
