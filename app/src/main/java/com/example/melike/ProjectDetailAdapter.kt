package com.example.melike

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ProjectDetailAdapter(
    private var projects: List<Project>
) : RecyclerView.Adapter<ProjectDetailAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textProjectName: TextView = itemView.findViewById(R.id.textProjectName)
        val textProjectInfo: TextView = itemView.findViewById(R.id.textProjectInfo)
        val layoutEntries: LinearLayout = itemView.findViewById(R.id.layoutEntries)
        val textNoEntries: TextView = itemView.findViewById(R.id.textNoEntries)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_project_detail, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val project = projects[position]

        // Proje adını göster
        holder.textProjectName.text = project.projectName

        // Proje bilgilerini göster
        val entryCount = project.description.split("\n").filter { it.isNotBlank() }.size
        holder.textProjectInfo.text = "📅 Son güncelleme: ${project.date} | 📝 Toplam: $entryCount kayıt"

        // Tüm kayıtları temizle
        holder.layoutEntries.removeAllViews()

        // Kayıtları al
        val entries = project.description.split("\n").filter { it.isNotBlank() }

        if (entries.isEmpty()) {
            // Kayıt yoksa mesaj göster
            holder.textNoEntries.visibility = View.VISIBLE
        } else {
            holder.textNoEntries.visibility = View.GONE

            // Her kaydı ayrı satırda göster
            for (entry in entries) {
                val entryView = createEntryView(holder.itemView.context, entry)
                holder.layoutEntries.addView(entryView)
            }
        }
    }

    private fun createEntryView(context: android.content.Context, entry: String): View {
        // Her kayıt için TextView oluştur
        val textView = TextView(context)

        // Stil ayarla
        textView.text = entry
        textView.textSize = 14f
        textView.setTextColor(context.resources.getColor(android.R.color.black, context.theme))
        textView.setPadding(
            16,  // left
            8,   // top
            16,  // right
            8    // bottom
        )

        // Arka plan rengi (alternatif satırlar)
        if (entry.contains("➤")) {
            textView.setBackgroundColor(context.resources.getColor(android.R.color.white, context.theme))
        } else {
            textView.setBackgroundColor(context.resources.getColor(android.R.color.background_light, context.theme))
        }

        // Layout params
        val layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        layoutParams.setMargins(0, 2, 0, 2)
        textView.layoutParams = layoutParams

        return textView
    }

    override fun getItemCount(): Int = projects.size

    fun updateProjects(newProjects: List<Project>) {
        this.projects = newProjects
        notifyDataSetChanged()
    }
}