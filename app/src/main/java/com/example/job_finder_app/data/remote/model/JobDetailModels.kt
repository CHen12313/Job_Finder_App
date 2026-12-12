package com.example.job_finder_app.data.remote.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class EvidencePoint(
    val point: String,
    val evidence: String = "",
)

@Serializable
data class JobReportSection(
    @SerialName("job_description") val description: String? = null,
    val matches: List<EvidencePoint> = emptyList(),
    @SerialName("non_matches") val nonMatches: List<EvidencePoint> = emptyList(),
    @SerialName("fit_score_reason") val fitScoreReason: String? = null,
)

@Serializable
data class JobDetailResponse(
    val success: Boolean,
    @SerialName("job_id") val jobId: String,
    @SerialName("job_title") val jobTitle: String = "",
    @SerialName("company_name") val companyName: String = "",
    val location: String = "",
    @SerialName("estimated_fit_score") val fitScore: Int = 0,
    @SerialName("job_report_section") val section: JobReportSection = JobReportSection(),
    @SerialName("matched_skills") val matchedSkills: List<String> = emptyList(),
    @SerialName("missing_skills") val missingSkills: List<String> = emptyList(),
    @SerialName("original_link") val originalLink: String? = null,
)