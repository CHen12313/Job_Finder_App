package com.example.job_finder_app.data.remote.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class StreamFrame(
    val type: String,                                   // "progress" | "info" | "error" | "done"
    val completed: Int? = null,                         // progress
    val total: Int? = null,                             // progress
    val message: String? = null,                        // info, error, done (partial)
    val tag: String? = null,                            // info
    val success: Boolean? = null,                       // done
    val url: String? = null,                            // done
    val id: Int? = null,                                // done: the new report's run id
    @SerialName("exit_reason") val exitReason: String? = null,  // done (early exit)
    val partial: Boolean? = null,                       // done (degraded)
)