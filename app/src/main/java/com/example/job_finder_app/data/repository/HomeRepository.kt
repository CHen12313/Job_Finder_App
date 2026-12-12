package com.example.job_finder_app.data.repository

import com.example.job_finder_app.data.model.JobCard
import com.example.job_finder_app.data.model.Report
import com.example.job_finder_app.data.model.SetupStatus
import com.example.job_finder_app.data.model.Skill
import com.example.job_finder_app.data.remote.JobFinderApi
import com.example.job_finder_app.data.remote.bodyOrThrow
import com.example.job_finder_app.data.remote.model.JobDetailResponse
import com.example.job_finder_app.data.remote.toJobCard
import com.example.job_finder_app.data.remote.toReport
import com.example.job_finder_app.data.remote.toSetupStatus
import com.example.job_finder_app.data.remote.toSkills


class HomeRepository(private val api: JobFinderApi){
    suspend fun getTopMatches(limit: Int = 3): Result<List<JobCard>> = runCatching {
        api.getReportJobs(limit = limit)
            .bodyOrThrow()
            .jobs
            .map {it.toJobCard()}
    }

    suspend fun getSkills(limit: Int = 3): Result<List<Skill>> = runCatching {
        api.getSkillsTrend(limit = limit)
            .bodyOrThrow()
            .toSkills()
    }

    suspend fun listAllReports(): Result<List<Report>> = runCatching{
        api.listAllReports().bodyOrThrow().reports.map {it.toReport()}
    }

    /** Onboarding progress for the "Finish setting up" card. */
    suspend fun getSetupStatus(): Result<SetupStatus> = runCatching{
        api.userSetupStatus().bodyOrThrow().status.toSetupStatus()
    }

    // For the individual job pages
    suspend fun getJobDetail(jobId: String): Result<JobDetailResponse> = runCatching {
        api.getJobDetail(jobId).bodyOrThrow()
    }
}