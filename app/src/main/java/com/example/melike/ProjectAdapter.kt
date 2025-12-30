package com.example.melike

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ProjectAdapter(
    private var projects: List<Project>,
    private val listener: OnItemClickListener
) : RecyclerView.Adapter<ProjectAdapter.ViewHolder>() {

    // Interface: Ekle ve Sil butonları için
    interface OnItemClickListener {
        fun onAddEntryClick(project: Project)  // EKLE butonu
        fun onDeleteClick(project: Project)    // SİL butonu
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textProjectName: TextView = itemView.findViewById(R.id.textProjectName)
        val textDescription: TextView = itemView.findViewById(R.id.textDescription)
        val textDate: TextView = itemView.findViewById(R.id.textDate)
        val textVisitCount: TextView = itemView.findViewById(R.id.textVisitCount)
        val buttonAddEntry: Button = itemView.findViewById(R.id.buttonAddEntry)  // EKLE butonu
        val buttonDelete: Button = itemView.findViewById(R.id.buttonDelete)      // SİL butonu
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_project, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val project = projects[position]

        // Proje bilgilerini göster
        holder.textProjectName.text = project.projectName

        // İlk kaydı göster (veya "Henüz kayıt yok")
        val entries = project.description.split("\n").filter { it.isNotBlank() }
        val firstEntry = entries.firstOrNull() ?: "Henüz kayıt yok"
        holder.textDescription.text = firstEntry

        // Son tarihi göster
        holder.textDate.text = "📅 ${project.date}"

        // Kaç kez ziyaret edildiğini göster (kayıt sayısı)
        holder.textVisitCount.text = "📝 ${entries.size} kayıt"

        // EKLE BUTONU: Bu projeye yeni kayıt ekle
        holder.buttonAddEntry.setOnClickListener {
            listener.onAddEntryClick(project)
        }

        // SİL BUTONU: Bu projeyi sil
        holder.buttonDelete.setOnClickListener {
            listener.onDeleteClick(project)
        }

        // Kartın kendisine tıklanırsa da EKLE butonu gibi davransın
        holder.itemView.setOnClickListener {
            listener.onAddEntryClick(project)
        }
    }

    override fun getItemCount(): Int = projects.size

    fun updateProjects(newProjects: List<Project>) {
        this.projects = newProjects
        notifyDataSetChanged()
    }
}