package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Scholarship
import com.example.ui.components.ScholarshipCard
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.ScholarshipViewModel
import com.example.ui.util.TranslationHelper.t
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun TrackerScreen(
    viewModel: ScholarshipViewModel,
    amharicEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val trackedList by viewModel.trackedScholarships.collectAsState()

    // Counts for HUD statistics
    val savedCount = trackedList.count { it.applicationStatus == "Saved" }
    val progressCount = trackedList.count { it.applicationStatus == "In Progress" }
    val appliedCount = trackedList.count { it.applicationStatus == "Applied" }
    val acceptedCount = trackedList.count { it.applicationStatus == "Accepted" }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 32.dp, top = 8.dp)
    ) {
        // Timeline Tracker Header
        item {
            Column(modifier = Modifier.padding(top = 8.dp)) {
                Text(
                    text = t("Scholarship Application Tracker", "የማመልከቻ ደረጃዎች መከታተያ", amharicEnabled),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = t("Track your timeline milestones from Saved to Accepted", "ከማስቀመጥ ጀምሮ ማመልከቻው እስኪቀበል ድረስ ያለውን ደረጃ ይከታተሉ", amharicEnabled),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
        }

        // Feature 5 Milestone HUD Summary Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TrackerHudWidget(
                    count = savedCount,
                    label = t("Saved", "የተቀመጠ", amharicEnabled),
                    color = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f)
                )
                TrackerHudWidget(
                    count = progressCount,
                    label = t("Drafting", "በሂደት ላይ", amharicEnabled),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                TrackerHudWidget(
                    count = appliedCount,
                    label = t("Applied", "የተላከ", amharicEnabled),
                    color = Color(0xFF8B5CF6), // Royal Purple for Applied
                    modifier = Modifier.weight(1f)
                )
                TrackerHudWidget(
                    count = acceptedCount,
                    label = t("Accepted", "ተቀባይ", amharicEnabled),
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Main Switcher: If empty show pleasant CTA, otherwise show timeline milestone progress and cards
        if (trackedList.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 44.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "No saved scholarships",
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = t("Your Tracker Board is Empty", "የመከታተያ ሰሌዳዎ ባዶ ነው", amharicEnabled),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = t(
                            "Bookmark any global opportunity or click 'Save' to begin compiling your scholarship portfolio.",
                            "ማንኛውንም ዓለም አቀፍ ዕድል ምልክት ያድርጉ ወይም የማመልከቻ ደረጃ ለመጀመር 'አስቀምጥ' የሚለውን ይጫኑ።",
                            amharicEnabled
                        ),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.navigateTo(AppScreen.DASHBOARD) }
                    ) {
                        Text(t("Explore Scholarships Now", "አሁን የነፃ ትምህርት ዕድሎች ፈልግ", amharicEnabled))
                    }
                }
            }
        } else {
            // Visual Timeline Segment (Feature 5 Timeline View)
            item {
                Text(
                    text = t("Milestone Journey", "የማመልከቻ ጉዞ ውሎ", amharicEnabled),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        val timelineSorted = trackedList
                            .filter { it.applicationDate != null }
                            .sortedByDescending { it.applicationDate }

                        if (timelineSorted.isEmpty()) {
                            Text(
                                text = t("Your progress timeline is loading as you update stages...", "ደረጃዎችን ሲቀይሩ የማመልከቻ ጉዞ ውሎ እዚህ ይዘረዘራል...", amharicEnabled),
                                fontSize = 12.sp,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                            )
                        } else {
                            timelineSorted.take(5).forEachIndexed { index, item ->
                                val dateStr = item.applicationDate?.let {
                                    val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                                    sdf.format(Date(it))
                                } ?: ""

                                Row(
                                    verticalAlignment = Alignment.Top,
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
                                ) {
                                    // Chronological line drawing
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.width(28.dp)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    when (item.applicationStatus) {
                                                        "Accepted" -> MaterialTheme.colorScheme.secondary
                                                        "Rejected" -> MaterialTheme.colorScheme.error
                                                        else -> MaterialTheme.colorScheme.primary
                                                    }
                                                )
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Step",
                                                tint = Color.White,
                                                modifier = Modifier.size(10.dp)
                                            )
                                        }
                                        if (index < timelineSorted.take(5).size - 1) {
                                            Box(
                                                modifier = Modifier
                                                    .width(2.dp)
                                                    .height(38.dp)
                                                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    // Milestone description
                                    Column {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = item.name,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = dateStr,
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                            )
                                        }
                                        Text(
                                            text = when (item.applicationStatus) {
                                                "Saved" -> t("Bookmarked in portfolio", "በፖርትፎሊዮ ውስጥ ተቀምጧል", amharicEnabled)
                                                "In Progress" -> t("Started drafting application essays", "የማመልከቻ ድርሰቶችን መጻፍ ተጀምሯል", amharicEnabled)
                                                "Applied" -> t("Official application submitted online!", "በመስመር ላይ ማመልከቻው ተልኳል!", amharicEnabled)
                                                "Accepted" -> t("🎉 Celebrated Acceptance Letter!", "🎉 የቅበላ ደብዳቤ ደርሷል - እንኳን ደስ አለዎት!", amharicEnabled)
                                                "Rejected" -> t("Learned from response and looking forward", "ከተሰጠው ምላሽ በመማር ወደፊት መራመድ", amharicEnabled)
                                                else -> ""
                                            },
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Cards under tracking list
            item {
                Text(
                    text = t("Managing Tracked Opportunities", "የተቀመጡ የነፃ ትምህርት ዕድሎች አስተዳድር", amharicEnabled),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            items(trackedList, key = { "tracker_" + it.id }) { item ->
                ScholarshipCard(
                    scholarship = item,
                    amharicEnabled = amharicEnabled,
                    onToggleSave = { viewModel.toggleSavedScholarship(item) },
                    onStatusChange = { stat -> viewModel.updateApplicationStatus(item.id, stat) },
                    onAskAI = { viewModel.requestScholarshipAIAssistance(item.name) }
                )
            }
        }
    }
}

@Composable
fun TrackerHudWidget(
    count: Int,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, color.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 4.dp)
        ) {
            Text(
                text = "$count",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = color
            )
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                textAlign = TextAlign.Center
            )
        }
    }
}
