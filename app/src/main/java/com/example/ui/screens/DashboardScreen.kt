package com.example.ui.screens

import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Scholarship
import com.example.ui.components.ScholarshipCard
import com.example.ui.viewmodel.AppNotification
import com.example.ui.viewmodel.NotificationType
import com.example.ui.viewmodel.ScholarshipViewModel
import com.example.ui.util.TranslationHelper.t

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: ScholarshipViewModel,
    amharicEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val scholarships by viewModel.filteredScholarships.collectAsState()
    val notifications by viewModel.notifications.collectAsState()

    var showFilters by remember { mutableStateOf(false) }

    val countries = listOf("All", "United States", "United Kingdom", "Canada", "Germany", "Japan", "Europe", "Global", "Ethiopia")
    val studyLevels = listOf("All", "High School", "Undergraduate", "Masters", "PhD")
    val fundingTypes = listOf("All", "Full Funding", "Partial Funding")
    val sortingOptions = listOf("Match Score", "Deadline", "Popularity")

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 32.dp, top = 8.dp)
    ) {
        // App Title Banner / Stats HUD
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = t("Scholarship Navigator", "ስኮላርሽፕ መሪ", amharicEnabled),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = t("Real-time worldwide education finder", "ትክክለኛ የነፃ ትምህርት እድሎች መፈለጊያ", amharicEnabled),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                    contentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "${scholarships.size}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }

        // Feature 4: Dynamic Alerts Shelf (Horizontal scrolling notifications widget)
        if (notifications.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Alerts",
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = t("Alerts & Reminders", "ማሳሰቢያዎች እና መልዕክቶች", amharicEnabled),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                        )
                    }
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        items(notifications) { alert ->
                            AlertCardItem(notification = alert, amharicEnabled = amharicEnabled)
                        }
                    }
                }
            }
        }

        // Feature 1: Live Advanced Search Engine Header
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Search Input
                OutlinedTextField(
                    value = viewModel.searchQuery,
                    onValueChange = { viewModel.searchQuery = it },
                    placeholder = {
                        Text(
                            text = t("Search country, degree, or major...", "ሀገር፣ የትምህርት ደረጃ ወይም ጥናቶችን ፈልግ...", amharicEnabled),
                            fontSize = 14.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search"
                        )
                    },
                    trailingIcon = {
                        IconButton(onClick = { showFilters = !showFilters }) {
                            Icon(
                                imageVector = if (showFilters) Icons.Default.Close else Icons.Default.Build,
                                contentDescription = "Advanced Filter Option",
                                tint = if (showFilters) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            )
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_field_input")
                )

                // Advanced Filtering drawer
                AnimatedVisibility(visible = showFilters) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                                RoundedCornerShape(12.dp)
                            )
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Country Filter Selector
                        Column {
                            Text(
                                text = t("Destination Country:", "መዳረሻ ሀገር፡", amharicEnabled),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(countries) { country ->
                                    val isSel = viewModel.filterCountry == country
                                    FilterChipItem(
                                        label = country,
                                        selected = isSel,
                                        onClick = { viewModel.filterCountry = country }
                                    )
                                }
                            }
                        }

                        // Study Level Selector Filter
                        Column {
                            Text(
                                text = t("Target Study Level:", "የትምህርት ደረጃ፡", amharicEnabled),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(studyLevels) { level ->
                                    val isSel = viewModel.filterStudyLevel == level
                                    FilterChipItem(
                                        label = level,
                                        selected = isSel,
                                        onClick = { viewModel.filterStudyLevel = level }
                                    )
                                }
                            }
                        }

                        // Funding level Selector Filter
                        Column {
                            Text(
                                text = t("Funding Class:", "የገንዘብ ድጋፍ ዓይነት፡", amharicEnabled),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(fundingTypes) { funding ->
                                    val isSel = viewModel.filterFundingType == funding
                                    FilterChipItem(
                                        label = funding,
                                        selected = isSel,
                                        onClick = { viewModel.filterFundingType = funding }
                                    )
                                }
                            }
                        }

                        // Sorting selectors
                        Column {
                            Text(
                                text = t("Sort Results By:", "ደረደርበት ሁኔታ፡", amharicEnabled),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                sortingOptions.forEach { opt ->
                                    val isSel = viewModel.sortBy == opt
                                    FilterChipItem(
                                        label = opt,
                                        selected = isSel,
                                        onClick = { viewModel.sortBy = opt }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Scholarship list / Dynamic Empty States representation
        if (scholarships.isEmpty()) {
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
                        contentDescription = "Not found",
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = t("No Matches Found", "ምንም የተዛመደ ውጤት አልተገኘም", amharicEnabled),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = t(
                            "Try clearing your search term or adjusting filters inside the advanced tray.",
                            "እባክዎን የፍለጋ ቃሉን ያጥፉ ወይም የላቁ ማጣሪያዎችን ያስተካክሉ።",
                            amharicEnabled
                        ),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }
            }
        } else {
            items(scholarships, key = { it.id }) { item ->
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
fun FilterChipItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(100.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, if (selected) Color.Transparent else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = modifier
            .padding(vertical = 2.dp)
            .clickable { onClick() }
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun AlertCardItem(
    notification: AppNotification,
    amharicEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val (bgColor, tintColor) = when (notification.type) {
        NotificationType.URGENT -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f) to MaterialTheme.colorScheme.tertiary
        NotificationType.WARNING -> MaterialTheme.colorScheme.error.copy(alpha = 0.15f) to MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) to MaterialTheme.colorScheme.primary
    }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, tintColor.copy(alpha = 0.25f)),
        modifier = modifier
            .width(280.dp)
            .height(98.dp)
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(bgColor)
            ) {
                Icon(
                    imageVector = when (notification.type) {
                        NotificationType.URGENT -> Icons.Default.Warning
                        NotificationType.WARNING -> Icons.Default.Warning
                        else -> Icons.Default.Info
                    },
                    contentDescription = "Alert type",
                    tint = tintColor,
                    modifier = Modifier.size(14.dp)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (amharicEnabled) notification.titleAm else notification.title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = tintColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (amharicEnabled) notification.descriptionAm else notification.description,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                    maxLines = 3,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }
        }
    }
}
