package com.example.job_finder_app.data.repository

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.job_finder_app.data.model.Report
import com.example.job_finder_app.data.remote.ApiException
import com.example.job_finder_app.data.remote.JobFinderApi
import com.example.job_finder_app.data.remote.bodyOrThrow
import com.example.job_finder_app.data.remote.errorText
import com.example.job_finder_app.data.remote.model.JsonReportResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class ReportRepository(private val api: JobFinderApi) {

    suspend fun getFullReport(runId: Long): Result<JsonReportResponse> = runCatching {
        val response = api.getJsonReport(runId)
        if (!response.isSuccessful) throw ApiException(response.code(), response.errorText())
        val body = response.bodyOrThrow()
        if (!body.success) throw ApiException(response.code(), body.error ?: "Could not get full report")
        body
    }

    suspend fun downloadReport(runId: Int, fileName: String, dir: File): Result<File> =
        withContext(Dispatchers.IO) {
            runCatching {
                // 1. ask the server for the PDF
                val response = api.downloadReport(runId)

                // 2. stop if the server said no (404, not logged in, etc.)
                if (!response.isSuccessful) throw ApiException(response.code(), response.errorText())
                val body = response.body() ?: error("Empty file")

                // 3. copy the bytes into a file in `dir`
                val file = File(dir, fileName)
                body.byteStream().use { input ->
                    file.outputStream().use { output -> input.copyTo(output) }
                }

                // 4. the last line is what gets returned
                file
            }
        }
}

class ReportsViewModel(
    private val repository: HomeRepository,
    private val reportRepository: ReportRepository,
) : ViewModel() {

    fun download(report: Report, dir: File, onReady: (File) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            reportRepository.downloadReport(report.runId, report.fileName, dir)
                .onSuccess { file -> onReady(file) }
                .onFailure { e -> onError(e.message ?: "Download failed") }
        }
    }}
