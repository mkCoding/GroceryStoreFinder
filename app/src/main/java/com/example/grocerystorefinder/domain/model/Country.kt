package com.example.grocerystorefinder.domain.model

/**
 * The countries the app supports.
 * To add one, add its regions and an entry here, then check that Geoapify returns stores for each region.
 */
enum class Country(
    val code: String,
    val displayName: String,
    val regionWord: String,   // what this country calls its regions, for "Select a ..."
    val regionNamesByCode: Map<String, String>,
    val regionCodes: List<String>,
    private val showsRegionNames: Boolean = false
) {
    UNITED_STATES("US", "United States", "state", UsStates.namesByCode, UsStates.codes),
    CANADA(
        "CA", "Canada", "province",
        CanadianProvinces.namesByCode, CanadianProvinces.namesByCode.keys.sorted()
    ),

    // Mexican state codes aren't widely known, so the buttons show full names in name order
    MEXICO(
        "MX", "Mexico", "state",
        MexicanStates.namesByCode, MexicanStates.namesByCode.keys.toList(),
        showsRegionNames = true
    );

    // the text to show on a region's button
    fun regionLabel(regionCode: String): String =
        if (showsRegionNames) regionNamesByCode[regionCode] ?: regionCode else regionCode

    // Geoapify leaves the code out for a few regions, so fall back to the name
    fun findRegionCode(regionCode: String?, name: String?): String? =
        regionCode?.uppercase()?.takeIf { it in regionNamesByCode }
            ?: regionNamesByCode.entries.firstOrNull { it.value.equals(name, ignoreCase = true) }?.key

    companion object {
        fun fromCode(code: String?): Country? =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) }
    }
}

/** A region together with its country, because countries can share codes ("WA", "CA"). */
data class SelectedRegion(val country: Country, val regionCode: String)
