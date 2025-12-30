package com.example.melike

import android.os.Bundle
import android.os.Environment
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.layout.Document
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.properties.TextAlignment
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReportsActivity : AppCompatActivity() {

    private lateinit var textReportSummary: TextView
    private lateinit var buttonGeneratePdf: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reports)

        textReportSummary = findViewById(R.id.textReportSummary)
        buttonGeneratePdf = findViewById(R.id.buttonGeneratePdf)

        // Rapor özetini göster
        showReportSummary()

        // PDF oluştur butonu
        buttonGeneratePdf.setOnClickListener {
            generatePdfReport()
        }
    }

    private fun showReportSummary() {
        val projects = JsonHelper.loadProjects(this)

        if (projects.isEmpty()) {
            textReportSummary.text = "Henüz proje yok. Rapor oluşturmak için önce proje ekleyin."
            return
        }

        val totalProjects = projects.size
        val totalVisits = projects.sumOf { it.visitCount }
        val mostVisited = projects.maxByOrNull { it.visitCount }

        val summary = """
            📊 PROJE RAPORU
            
            Toplam Proje Sayısı: $totalProjects
            Toplam Ziyaret Sayısı: $totalVisits
            En Çok Ziyaret Edilen: ${mostVisited?.projectName ?: "Yok"} (${mostVisited?.visitCount ?: 0} kez)
            
            📋 Proje Detayları:
            ${projects.joinToString("\n") { "• ${it.projectName}: ${it.visitCount} kez ziyaret" }}
        """.trimIndent()

        textReportSummary.text = summary
    }

    private fun generatePdfReport() {
        val projects = JsonHelper.loadProjects(this)

        if (projects.isEmpty()) {
            Toast.makeText(this, "Rapor oluşturmak için önce proje ekleyin!", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            // PDF dosya yolu
            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "Proje_Raporu_$timeStamp.pdf"
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val filePath = File(downloadsDir, fileName).absolutePath

            // PDF oluştur
            val writer = PdfWriter(filePath)
            val pdf = PdfDocument(writer)
            val document = Document(pdf)

            // Başlık
            document.add(
                Paragraph("MELİKE PROJE TAKİP RAPORU")
                    .setBold()
                    .setFontSize(20f)
                    .setTextAlignment(TextAlignment.CENTER)
            )

            document.add(Paragraph("\n"))

            // Tarih
            val currentDate = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date())
            document.add(
                Paragraph("Oluşturulma Tarihi: $currentDate")
                    .setFontSize(12f)
            )

            document.add(Paragraph("\n"))

            // Özet
            document.add(
                Paragraph("RAPOR ÖZETİ")
                    .setBold()
                    .setFontSize(16f)
            )

            val totalProjects = projects.size
            val totalVisits = projects.sumOf { it.visitCount }

            document.add(Paragraph("Toplam Proje Sayısı: $totalProjects"))
            document.add(Paragraph("Toplam Ziyaret Sayısı: $totalVisits"))

            document.add(Paragraph("\n"))

            // Detaylı Liste
            document.add(
                Paragraph("PROJE DETAYLARI")
                    .setBold()
                    .setFontSize(16f)
            )

            for ((index, project) in projects.withIndex()) {
                document.add(
                    Paragraph("${index + 1}. ${project.projectName}")
                        .setBold()
                        .setFontSize(14f)
                )
                document.add(Paragraph("   Açıklama: ${project.description}"))
                document.add(Paragraph("   Son Güncelleme: ${project.date}"))
                document.add(Paragraph("   Ziyaret Sayısı: ${project.visitCount}"))
                document.add(Paragraph("\n"))
            }

            document.close()

            Toast.makeText(
                this,
                "PDF oluşturuldu: Downloads/$fileName",
                Toast.LENGTH_LONG
            ).show()

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "PDF oluşturulurken hata: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    // Ana menüye dön
    fun goToHome(view: android.view.View) {
        finish()
    }
}