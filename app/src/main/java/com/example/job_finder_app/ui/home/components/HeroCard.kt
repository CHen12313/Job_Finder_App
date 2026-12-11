package com.example.job_finder_app.ui.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.job_finder_app.ui.home.RunState
import com.example.job_finder_app.ui.theme.Job_Finder_AppTheme
import com.example.job_finder_app.ui.theme.palette


@Composable
fun HeroCard(
    runState: RunState,
    onRunSearch: () -> Unit,
    onAdjustSearch: () -> Unit,
    onOpenReport: (Int) -> Unit,
    onReset: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            when (runState) {
                RunState.Idle -> {
                    Text(
                        text = "WELCOME BACK",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.palette.muted,
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = "Good to see you",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Your search is set and your CV is on file",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.palette.muted
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = onRunSearch,
                            shape = RoundedCornerShape(13.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.palette.primary,
                                contentColor = MaterialTheme.palette.primaryInk
                            )
                        ) {
                            Icon(
                                Icons.Default.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Run search", fontWeight = FontWeight.SemiBold)
                        }
                        Button(
                            onClick = onAdjustSearch,
                            shape = RoundedCornerShape(13.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.palette.surf2,
                                contentColor = MaterialTheme.palette.ink
                            )
                        ) {
                            Icon(
                                Icons.Default.Tune,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Adjust search", fontWeight = FontWeight.SemiBold)
                        }
                    }

                }


                is RunState.Running -> {
                    Text(
                        "SEARCHING", style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.palette.muted, letterSpacing = 2.sp
                    )
                    Text(
                        "Finding your matches…", style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))

                    if (runState.total > 0) {
                        LinearProgressIndicator(
                            progress = { runState.completed / runState.total.toFloat() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp),
                            color = MaterialTheme.palette.primary,
                            trackColor = MaterialTheme.palette.track,
                            strokeCap = StrokeCap.Round,
                            gapSize = 0.dp,
                            drawStopIndicator = {}
                        )
                        Text(
                            "Step ${runState.completed} of ${runState.total}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.palette.muted
                        )
                    } else {
                        // no total yet → a moving "busy" bar
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp),
                            color = MaterialTheme.palette.primary,
                            trackColor = MaterialTheme.palette.track,
                        )
                        Text(
                            "Starting…", style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.palette.muted
                        )
                    }

                    for (line in runState.feed) {
                        Text(
                            line,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.palette.muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                is RunState.Done -> {
                    val id = runState.reportId
                    Text(
                        if (id != null) "Your report is ready" else "No new matches today",
                        style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold
                    )
                    runState.note?.let {
                        Text(
                            it,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.palette.muted
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (id != null) {
                            Button(onClick = { onOpenReport(id) }) { Text("Open PDF") }
                        }
                        OutlinedButton(onClick = onReset) { Text("Done") }
                    }
                }

                is RunState.Failed -> {
                    Text(
                        "Something went wrong", style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        runState.message, style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.palette.muted
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(onClick = onRunSearch) { Text("Try again") }
                        OutlinedButton(onClick = onAdjustSearch) { Text("Search settings") }
                    }
                }
            }
        }
    }
}

//@Preview(showBackground = true, backgroundColor = 0xFFFAF4EE, widthDp = 360)
//@Composable
//private fun HeroCardPreview() {
//    Job_Finder_AppTheme {
//        Box(Modifier.padding(16.dp)) {
//            HeroCard(onRunSearch = {}, onAdjustSearch = {})
//        }
//    }
//}