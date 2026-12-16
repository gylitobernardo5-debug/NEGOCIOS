package com.example.ui.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Formatters {
    private val mzLocale = Locale("pt", "MZ")

    fun formatMzn(amount: Long): String {
        val formatter = NumberFormat.getIntegerInstance(mzLocale)
        return "${formatter.format(amount)} MT"
    }

    fun formatDateTime(millis: Long): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy • HH:mm", mzLocale)
        return sdf.format(Date(millis))
    }

    fun formatShortDate(millis: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy", mzLocale)
        return sdf.format(Date(millis))
    }
}
