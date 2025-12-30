package com.example.melike

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class Project {
    var id: String = ""
    var projectName: String = ""
    var description: String = ""
    var date: String = ""
    var visitCount: Int = 0

    constructor()

    constructor(projectName: String, description: String) {
        this.id = System.currentTimeMillis().toString()
        this.projectName = projectName

        // İlk kaydı oluştur
        val currentDate = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date())
        val dateOnly = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())

        this.description = "➤ $dateOnly: $description"
        this.date = currentDate
        this.visitCount = 1
    }

    // Kayıt sayısını getir
    fun getEntryCount(): Int {
        return description.split("\n").count { it.trim().isNotBlank() }
    }

    // Tüm kayıtları listele
    fun getAllEntries(): List<String> {
        return description.split("\n").filter { it.isNotBlank() }
    }

    // İlk kayıt tarihi
    fun getFirstDate(): String {
        val entries = getAllEntries()
        return if (entries.isNotEmpty()) {
            // "➤ 05.04.2025: açıklama" → "05.04.2025"
            entries.first().substringAfter("➤ ").substringBefore(":")
        } else {
            ""
        }
    }

    // Son kayıt tarihi
    fun getLastDate(): String {
        val entries = getAllEntries()
        return if (entries.isNotEmpty()) {
            entries.last().substringAfter("➤ ").substringBefore(":")
        } else {
            ""
        }
    }
}