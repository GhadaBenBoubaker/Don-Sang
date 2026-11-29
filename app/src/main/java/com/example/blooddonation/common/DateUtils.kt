package com.example.blooddonation.common

import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {
    private val FORMAT_REGEX = Regex("^\\d{2}/\\d{2}/\\d{4}$")

    /** Transforme "25/12/1999" en millisecondes, ou null si la date est invalide. */
    fun parse(text: String): Long? {
        val clean = text.trim()
        if (!FORMAT_REGEX.matches(clean)) return null
        return try {
            val format = SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE)
            format.isLenient = false   // refuse les dates impossibles (ex : 31/02/2000)
            format.parse(clean)?.time
        } catch (e: ParseException) {
            null
        }
    }

    /** Âge en années entières à partir d'une date de naissance. */
    fun ageInYears(birthDate: Long, now: Long = System.currentTimeMillis()): Int {
        val birth = Calendar.getInstance().apply { timeInMillis = birthDate }
        val today = Calendar.getInstance().apply { timeInMillis = now }
        var age = today.get(Calendar.YEAR) - birth.get(Calendar.YEAR)
        if (today.get(Calendar.DAY_OF_YEAR) < birth.get(Calendar.DAY_OF_YEAR)) age--
        return age
    }

    /** Transforme des millisecondes en texte "25/12/1999". */
    fun format(millis: Long): String =
        SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE).format(Date(millis))

    /** Transforme des millisecondes en texte "25/12/2026 14:30". */
    fun formatDateTime(millis: Long): String =
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE).format(Date(millis))
}