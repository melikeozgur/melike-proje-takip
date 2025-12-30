package com.example.melike  // BUNU YAP
import com.example.melike.HomeActivity
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button

class HomeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        // Butonları bul
        val buttonAddProject = findViewById<Button>(R.id.buttonAddProject)
        val buttonViewProjects = findViewById<Button>(R.id.buttonViewProjects)
        val buttonReports = findViewById<Button>(R.id.buttonReports)

        // Proje Ekle butonu
        buttonAddProject.setOnClickListener {
            val intent = Intent(this, AddProjectActivity::class.java)
            startActivity(intent)
        }

        // Projeleri Gör butonu
        buttonViewProjects.setOnClickListener {
            val intent = Intent(this, ViewProjectsActivity::class.java)
            startActivity(intent)
        }

        // Raporlar butonu
        buttonReports.setOnClickListener {
            val intent = Intent(this, ReportsActivity::class.java)
            startActivity(intent)
        }
    }
}