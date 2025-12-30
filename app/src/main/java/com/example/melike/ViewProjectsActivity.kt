package com.example.melike

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class ViewProjectsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ProjectDetailAdapter  // YENİ ADAPTER
    private lateinit var textProjectCount: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_projects)

        // XML'deki öğeleri bul
        recyclerView = findViewById(R.id.recyclerViewAllProjects)
        textProjectCount = findViewById(R.id.textProjectCount)

        // YENİ ADAPTER: Tüm kayıtları gösteren
        adapter = ProjectDetailAdapter(emptyList())

        // RecyclerView ayarla
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // Projeleri yükle
        loadProjects()
    }

    private fun loadProjects() {
        val projects = JsonHelper.loadProjects(this)

        // Proje sayısını göster
        val totalEntries = projects.sumOf {
            it.description.split("\n").filter { line -> line.isNotBlank() }.size
        }
        textProjectCount.text = "${projects.size} proje, ${totalEntries} kayıt"

        // Adapter'a projeleri ver
        adapter.updateProjects(projects)

        if (projects.isEmpty()) {
            Toast.makeText(this, "Henüz proje eklenmemiş!", Toast.LENGTH_LONG).show()
        }
    }

    // Ana menüye dön
    fun goToHome(view: android.view.View) {
        finish()
    }
}