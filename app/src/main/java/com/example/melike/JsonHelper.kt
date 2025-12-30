package com.example.melike

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class JsonHelper {
    companion object {
        private const val PREF_NAME = "MelikeProjePrefs"
        private const val PROJECTS_KEY = "projects_list"
        private val gson = Gson()

        // Tüm projeleri kaydet
        fun saveProjects(context: Context, projects: List<Project>) {
            val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val json = gson.toJson(projects)
            prefs.edit().putString(PROJECTS_KEY, json).apply()
        }

        // Tüm projeleri yükle
        fun loadProjects(context: Context): List<Project> {
            val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val json = prefs.getString(PROJECTS_KEY, "")

            if (json.isNullOrEmpty()) {
                return emptyList()
            }

            return try {
                val type = object : TypeToken<List<Project>>() {}.type
                gson.fromJson(json, type)
            } catch (e: Exception) {
                e.printStackTrace()
                emptyList()
            }
        }

        // Yeni proje ekle
        fun addProject(context: Context, newProject: Project) {
            val projects = loadProjects(context).toMutableList()
            projects.add(newProject)
            saveProjects(context, projects)
        }

        // Proje güncelle
        fun updateProject(context: Context, updatedProject: Project) {
            val projects = loadProjects(context).toMutableList()

            for (i in projects.indices) {
                if (projects[i].id == updatedProject.id) {
                    projects[i] = updatedProject
                    break
                }
            }

            saveProjects(context, projects)
        }

        // ID'ye göre proje bul
        fun findProjectById(context: Context, id: String): Project? {
            val projects = loadProjects(context)
            return projects.find { it.id == id }
        }

        // Mevcut projeye yeni kayıt ekle
        // JsonHelper.kt'de bu fonksiyonu EKLE veya GÜNCELLE:
        // Bu fonksiyon zaten var, kontrol et:
        fun addProjectEntry(context: Context, projectId: String, description: String): Boolean {
            val projects = loadProjects(context).toMutableList()
            var success = false

            for (project in projects) {
                if (project.id == projectId) {
                    // Yeni tarihli kayıt oluştur
                    val currentDate = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date())
                    val dateOnly = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())

                    // Yeni kaydı ekle (alt satıra)
                    val newEntry = "\n➤ $dateOnly: $description"
                    project.description += newEntry

                    // Ziyaret sayısını artır
                    project.visitCount++

                    // Son güncelleme tarihini güncelle
                    project.date = currentDate

                    success = true
                    break
                }
            }

            if (success) {
                saveProjects(context, projects)
            }

            return success
        }


        // PROJE SİLME FONKSİYONU (YENİ)
        fun deleteProject(context: Context, projectId: String): Boolean {
            val projects = loadProjects(context).toMutableList()
            val initialSize = projects.size

            val iterator = projects.iterator()
            while (iterator.hasNext()) {
                if (iterator.next().id == projectId) {
                    iterator.remove()
                    break
                }
            }

            if (projects.size < initialSize) {
                saveProjects(context, projects)
                return true
            }
            return false
        }

        // Tüm projeleri sil
        fun clearAllProjects(context: Context) {
            val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            prefs.edit().remove(PROJECTS_KEY).apply()
        }

        // Proje sayısını getir
        fun getProjectCount(context: Context): Int {
            return loadProjects(context).size
        }

        // Toplam ziyaret sayısını getir
        fun getTotalVisits(context: Context): Int {
            return loadProjects(context).sumOf { it.visitCount }
        }
    }
}