package com.example.job_finder_app.ui.matches

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.compose.ui.graphics.toArgb
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.job_finder_app.R
import com.example.job_finder_app.data.model.JobCard
import com.example.job_finder_app.ui.theme.Palette

class JobAdapter(
    private val palette: Palette,
    private val onJobClick: (JobCard) -> Unit,
) : ListAdapter<JobCard, JobAdapter.JobViewHolder>(DiffCallback) {

    // ViewHolder: Holds references to a row's views
    class JobViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val card: View = view.findViewById(R.id.jobCard)
        val icon: TextView = view.findViewById(R.id.jobIcon)
        val title: TextView = view.findViewById(R.id.jobTitle)
        val subtitle: TextView = view.findViewById(R.id.jobSubtitle)
        val score: TextView = view.findViewById(R.id.jobScore)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JobViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_job, parent, false)
        return JobViewHolder(view)
    }

    override fun onBindViewHolder(holder: JobViewHolder, position: Int) {
        val job = getItem(position)

        holder.title.text = job.jobTitle
        holder.subtitle.text = "${job.companyName} · ${job.location}"
        holder.score.text = job.estimatedFitScore.toString()

        // Theme colours from the palette, so dark mode works
        holder.title.setTextColor(palette.ink.toArgb())
        holder.subtitle.setTextColor(palette.muted.toArgb())
        holder.score.setTextColor(palette.goodDeep.toArgb())
        val strokePx = (4 * holder.itemView.resources.displayMetrics.density).toInt()
        (holder.card.background.mutate() as GradientDrawable).setColor(palette.surf.toArgb())
        (holder.icon.background.mutate() as GradientDrawable).setColor(palette.surf2.toArgb())
        (holder.score.background.mutate() as GradientDrawable).setStroke(strokePx, palette.good.toArgb())

        // Tapping + screen reader label (accessibility)
        holder.itemView.setOnClickListener { onJobClick(job) }
        holder.itemView.contentDescription =
            "${job.jobTitle} at ${job.companyName}, fit score ${job.estimatedFitScore}"
    }

    // DiffUtil: when the list changes, work out which rows actually changed
    object DiffCallback : DiffUtil.ItemCallback<JobCard>() {
        override fun areItemsTheSame(old: JobCard, new: JobCard) = old.jobId == new.jobId
        override fun areContentsTheSame(old: JobCard, new: JobCard) = old == new
    }
}
