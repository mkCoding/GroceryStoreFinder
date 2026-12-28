package com.example.grocerystorefinder.domain.model

/** Mexico's 31 states and Mexico City, using the codes Geoapify returns, in name order. */
object MexicanStates {
    const val MEXICO_CITY = "CMX"

    val namesByCode: Map<String, String> = linkedMapOf(
        "AGU" to "Aguascalientes",
        "BCN" to "Baja California",
        "BCS" to "Baja California Sur",
        "CAM" to "Campeche",
        "CHP" to "Chiapas",
        "CHH" to "Chihuahua",
        MEXICO_CITY to "Ciudad de México",
        "COA" to "Coahuila",
        "COL" to "Colima",
        "DUR" to "Durango",
        "MEX" to "Estado de México",
        "GUA" to "Guanajuato",
        "GRO" to "Guerrero",
        "HID" to "Hidalgo",
        "JAL" to "Jalisco",
        "MIC" to "Michoacán",
        "MOR" to "Morelos",
        "NAY" to "Nayarit",
        "NLE" to "Nuevo León",
        "OAX" to "Oaxaca",
        "PUE" to "Puebla",
        "QUE" to "Querétaro",
        "ROO" to "Quintana Roo",
        "SLP" to "San Luis Potosí",
        "SIN" to "Sinaloa",
        "SON" to "Sonora",
        "TAB" to "Tabasco",
        "TAM" to "Tamaulipas",
        "TLA" to "Tlaxcala",
        "VER" to "Veracruz",
        "YUC" to "Yucatán",
        "ZAC" to "Zacatecas"
    )
}
