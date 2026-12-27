package com.example.grocerystorefinder.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PaymentOptionsModel(
    @SerializedName("credit_cards") val creditCards: Boolean,
    @SerializedName("debit_cards") val debitCards: Boolean,
    val ebt: Boolean,
    val snap: Boolean,
    val visa: Boolean,
    val wic: Boolean
)