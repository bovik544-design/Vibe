package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Scholarship
import com.example.ui.util.TranslationHelper.t

@Composable
fun ScholarshipCard(
    scholarship: Scholarship,
    amharicEnabled: Boolean,
    onToggleSave: () -> Unit,
    onStatusChange: (String?) -> Unit,
    onAskAI: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val context = LocalContext.current

    // Determine circular color based on matchScore
    val scoreColor = when {
        scholarship.matchScore >= 85 -> MaterialTheme.colorScheme.secondary // Green for top fit
        scholarship.matchScore >= 70 -> MaterialTheme.colorScheme.primary // Blue for strong fit
        else -> MaterialTheme.colorScheme.tertiary // Gold/Amber for average fit
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        modifier = modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
            .testTag("scholarship_item_${scholarship.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Left Side: Name and general attributes
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                            contentColor = MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                text = scholarship.studyLevel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f),
                            contentColor = MaterialTheme.colorScheme.secondary
                        ) {
                            Text(
                                text = scholarship.fundingType,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = scholarship.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Place,
                            contentDescription = "Country",
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = scholarship.country,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = "Deadline",
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = scholarship.deadline,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = if (scholarship.deadline.contains("2026-06") || scholarship.deadline.contains("2026-07")) {
                                MaterialTheme.colorScheme.tertiary
                            } else {
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                            }
                        )
                    }
                }

                // Right Side: Match score circle (30 points match percentage indicator)
                Spacer(modifier = Modifier.width(12.dp))
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(scoreColor.copy(alpha = 0.15f))
                            .border(BorderStroke(2.dp, scoreColor), CircleShape)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${scholarship.matchScore}%",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Black,
                                color = scoreColor
                            )
                        }
                    }
                    Text(
                        text = t("Match", "ብቁነት", amharicEnabled),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            // Expanded / Details State (Real details!)
            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 16.dp)) {
                    Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                    Spacer(modifier = Modifier.height(12.dp))

                    // Benefits section
                    Text(
                        text = t("BENEFITS", "ጥቅማ ጥቅሞች", amharicEnabled),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = scholarship.benefits,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Eligibility section
                    Text(
                        text = t("ELIGIBILITY", "የማመልከቻ ብቃት ሁኔታ", amharicEnabled),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = scholarship.eligibility,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Requirements list
                    Text(
                        text = t("REQUIREMENTS LIST", "የሚያስፈልጉ መስፈርቶች ዝርዝር", amharicEnabled),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    Text(
                        text = scholarship.requirements,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Buttons and Dropdown Status Manager Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Official Link Icon Button
                        IconButton(
                            onClick = {
                                try {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(scholarship.applicationLink))
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    // Fallback if browser error
                                }
                            },
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Apply Online",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        // AI Consultation Button
                        Button(
                            onClick = onAskAI,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f),
                                contentColor = MaterialTheme.colorScheme.secondary
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountBox,
                                contentDescription = "AI Advice",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = t("Consult AI", "AI አማክር", amharicEnabled),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Save Bookmark Switcher
                        IconToggleButton(
                            checked = scholarship.isSaved,
                            onCheckedChange = { onToggleSave() },
                            modifier = Modifier.background(
                                color = if (scholarship.isSaved) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(8.dp)
                            )
                        ) {
                            Icon(
                                imageVector = if (scholarship.isSaved) Icons.Filled.Star else Icons.Outlined.Star,
                                contentDescription = "Save",
                                tint = if (scholarship.isSaved) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Application Tracker Dropdown Selector (Feature 5 + 8)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                MaterialTheme.colorScheme.background.copy(alpha = 0.4f),
                                RoundedCornerShape(8.dp)
                            )
                            .padding(8.dp)
                    ) {
                        Text(
                            text = t("Tracker Status:", "የማመልከቻ ደረጃ፡", amharicEnabled),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            modifier = Modifier.padding(start = 4.dp)
                        )

                        var openMenu by remember { mutableStateOf(false) }
                        Box {
                            val statusLabel = when (scholarship.applicationStatus) {
                                "Saved" -> t("Saved", "የተቀመጠ", amharicEnabled)
                                "In Progress" -> t("In Progress", "በሂደት ላይ", amharicEnabled)
                                "Applied" -> t("Applied", "የተላከ/ያመለከተ", amharicEnabled)
                                "Accepted" -> t("Accepted (Success)", "ተቀባይነት አግኝቷል", amharicEnabled)
                                "Rejected" -> t("Rejected", "ውድቅ ተደርጓል", amharicEnabled)
                                else -> t("Not Tracking", "አልተቀመጠም", amharicEnabled)
                            }
                            
                            val labelColor = when (scholarship.applicationStatus) {
                                "Accepted" -> MaterialTheme.colorScheme.secondary
                                "Rejected" -> MaterialTheme.colorScheme.error
                                "Applied", "In Progress" -> MaterialTheme.colorScheme.primary
                                "Saved" -> MaterialTheme.colorScheme.tertiary
                                else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            }

                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = labelColor.copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, labelColor.copy(alpha = 0.3f)),
                                modifier = Modifier.clickable { openMenu = true }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = statusLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = labelColor
                                    )
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = "Change Status",
                                        tint = labelColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = openMenu,
                                onDismissRequest = { openMenu = false }
                            ) {
                                val stages = listOf(
                                    null to t("Stop Tracking", "መከታተል አቁም", amharicEnabled),
                                    "Saved" to t("Saved", "አስቀምጥ", amharicEnabled),
                                    "In Progress" to t("In Progress", "በሂደት ላይ", amharicEnabled),
                                    "Applied" to t("Applied", "አመልክቻለሁ", amharicEnabled),
                                    "Accepted" to t("Accepted", "ተቀባይነት አግኝቷል", amharicEnabled),
                                    "Rejected" to t("Rejected", "ውድቅ ተደርጓል", amharicEnabled)
                                )
                                stages.forEach { (statusVal, labelText) ->
                                    DropdownMenuItem(
                                        text = { Text(labelText) },
                                        onClick = {
                                            onStatusChange(statusVal)
                                            openMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
