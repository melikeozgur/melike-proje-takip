package com.example.melike

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class AddProjectActivity : AppCompatActivity(), ProjectAdapter.OnItemClickListener {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ProjectAdapter
    private lateinit var buttonSave: Button
    private lateinit var editTextProjectName: EditText
    private lateinit var editTextDescription: EditText
    private lateinit var textModeInfo: TextView
    private var selectedProjectId: String? = null
    private var selectedProjectName: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_project)

        // XML'deki öğeleri bul
        editTextProjectName = findViewById(R.id.editTextProjectName)
        editTextDescription = findViewById(R.id.editTextDescription)
        buttonSave = findViewById(R.id.buttonSave)
        textModeInfo = findViewById(R.id.textModeInfo)
        recyclerView = findViewById(R.id.recyclerViewProjects)

        // RecyclerView ayarla
        adapter = ProjectAdapter(emptyList(), this)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // Kaydet butonu tıklama
        buttonSave.setOnClickListener {
            saveProject()
        }

        // Projeleri yükle
        loadProjects()
    }

    private fun saveProject() {
        if (selectedProjectId == null) {
            // YENİ PROJE OLUŞTUR
            saveNewProject()
        } else {
            // MEVCUT PROJEYE YENİ KAYIT EKLE
            addToExistingProject()
        }
    }

    private fun saveNewProject() {
        val projectName = editTextProjectName.text.toString().trim()
        val description = editTextDescription.text.toString().trim()

        if (projectName.isEmpty() || description.isEmpty()) {
            Toast.makeText(this, "Lütfen tüm alanları doldurun!", Toast.LENGTH_SHORT).show()
            return
        }

        // Yeni proje oluştur
        val newProject = Project(projectName, description)

        // JSON'a kaydet
        JsonHelper.addProject(this, newProject)

        // Başarı mesajı
        Toast.makeText(this, "✅ '$projectName' projesi oluşturuldu!", Toast.LENGTH_SHORT).show()

        // Alanları temizle
        clearForm()

        // Listeyi yenile
        loadProjects()
    }

    private fun addToExistingProject() {
        val description = editTextDescription.text.toString().trim()

        if (description.isEmpty()) {
            Toast.makeText(this, "Lütfen yapılan işi yazın!", Toast.LENGTH_SHORT).show()
            return
        }

        // Seçili projeye yeni kayıt ekle
        val success = JsonHelper.addProjectEntry(this, selectedProjectId!!, description)

        if (success) {
            Toast.makeText(this, "✅ '$selectedProjectName' projesine yeni kayıt eklendi!", Toast.LENGTH_SHORT).show()

            // SADECE açıklama alanını temizle, proje aynı kalsın
            editTextDescription.text.clear()

            // Odağı açıklamaya ver (tekrar ekleyebilsin)
            editTextDescription.requestFocus()

            // Listeyi yenile
            loadProjects()
        } else {
            Toast.makeText(this, "❌ Kayıt eklenemedi!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadProjects() {
        val projects = JsonHelper.loadProjects(this)
        adapter.updateProjects(projects)
    }

    // EKLE BUTONUNA TIKLANDIĞINDA: Bu projeye yeni kayıt ekleme modu
    override fun onAddEntryClick(project: Project) {
        // Seçili projeyi kaydet
        selectedProjectId = project.id
        selectedProjectName = project.projectName

        // Formu doldur
        editTextProjectName.setText(project.projectName)
        editTextProjectName.isEnabled = false  // Proje adını değiştiremesin
        editTextDescription.setText("")  // Yeni kayıt için boş
        editTextDescription.hint = "'${project.projectName}' için yapılan işi yazın..."

        // Buton metnini değiştir
        buttonSave.text = "BU PROJEYE EKLE"

        // Mod bilgisini güncelle
        textModeInfo.text = "➕ '$selectedProjectName' projesine kayıt ekliyorsunuz"
        textModeInfo.setBackgroundColor(resources.getColor(android.R.color.holo_blue_light, theme))

        // Odağı açıklama alanına ver
        editTextDescription.requestFocus()

        // Bilgi mesajı
        val entryCount = project.description.split("\n").filter { it.isNotBlank() }.size
        Toast.makeText(this,
            "'${project.projectName}' projesine yeni kayıt ekleyebilirsiniz.\n" +
                    "Bu projede ${entryCount} kayıt var.",
            Toast.LENGTH_LONG
        ).show()
    }

    // SİL BUTONUNA TIKLANDIĞINDA: Proje silme
    override fun onDeleteClick(project: Project) {
        showDeleteDialog(project)
    }

    private fun showDeleteDialog(project: Project) {
        val entryCount = project.description.split("\n").filter { it.isNotBlank() }.size

        AlertDialog.Builder(this)
            .setTitle("🗑️ Proje Sil")
            .setMessage("'${project.projectName}' projesini silmek istediğinize emin misiniz?\n\n" +
                    "• ${entryCount} kayıt silinecek\n" +
                    "• Bu işlem geri alınamaz!")
            .setPositiveButton("EVET, SİL") { dialog, which ->
                val success = JsonHelper.deleteProject(this, project.id)
                if (success) {
                    Toast.makeText(this, "✅ '${project.projectName}' projesi silindi!", Toast.LENGTH_SHORT).show()

                    // Eğer silinen proje seçiliyse, formu temizle
                    if (selectedProjectId == project.id) {
                        clearForm()
                    }

                    loadProjects()
                } else {
                    Toast.makeText(this, "❌ Silme başarısız!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("İPTAL", null)
            .setIcon(android.R.drawable.ic_dialog_alert)
            .show()
    }

    // Formu temizle (yeni proje moduna geç)
    private fun clearForm() {
        selectedProjectId = null
        selectedProjectName = null
        editTextProjectName.text.clear()
        editTextProjectName.isEnabled = true
        editTextDescription.text.clear()
        editTextDescription.hint = "Projede ne yaptınız?"
        buttonSave.text = "KAYDET"
        textModeInfo.text = "🆕 Yeni proje oluşturuyorsunuz"
        textModeInfo.setBackgroundColor(resources.getColor(android.R.color.holo_green_light, theme))

        // Odağı proje adına ver
        editTextProjectName.requestFocus()
    }

    // YENİ butonu: Yeni proje moduna geç
    fun newProject(view: android.view.View) {
        clearForm()
        Toast.makeText(this, "Yeni proje oluşturma modu", Toast.LENGTH_SHORT).show()
    }

    // Ana menüye dön
    fun goToHome(view: android.view.View) {
        finish()
    }

    // Geri tuşuna basınca
    override fun onBackPressed() {
        if (selectedProjectId != null) {
            // Eğer proje seçiliyse, önce yeni proje moduna geç
            clearForm()
            Toast.makeText(this, "Yeni proje moduna geçildi", Toast.LENGTH_SHORT).show()
        } else {
            super.onBackPressed()
        }
    }
}