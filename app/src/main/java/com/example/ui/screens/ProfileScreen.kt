package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.StudentProfile
import com.example.ui.viewmodel.ScholarshipViewModel
import com.example.ui.util.TranslationHelper.t

@Composable
fun ProfileScreen(
    viewModel: ScholarshipViewModel,
    amharicEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val profile by viewModel.studentProfile.collectAsState()
    
    // Local copy to edit in progress
    var editName by remember(profile) { mutableStateOf(profile.name) }
    var editAge by remember(profile) { mutableStateOf(profile.age.toString()) }
    var editGpa by remember(profile) { mutableStateOf(profile.gpa) }
    var editCountry by remember(profile) { mutableStateOf(profile.country) }
    var editField by remember(profile) { mutableStateOf(profile.fieldOfInterest) }
    var editNeed by remember(profile) { mutableStateOf(profile.financialNeed) }
    var localAmharic by remember(profile) { mutableStateOf(profile.amharicEnabled) }

    val countriesList = listOf("Ethiopia", "United States", "United Kingdom", "Canada", "Germany", "Japan", "Global", "Europe")
    val fieldsList = listOf("Engineering", "Computer Science", "Medicine", "Business", "Natural Sciences", "Humanities", "All Fields")

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(scrollState)
            .testTag("profile_screen_content"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Core Banner Header
        Column(modifier = Modifier.padding(top = 8.dp)) {
            Text(
                text = t("Scholar Profile System", "የተማሪ ማህደር", amharicEnabled),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = t("Modify settings to re-calculate matching metrics", "የማዛመጃ ነጥቦችን በቅጽበት እንደገና ለማስላት መለኪያዎችን ያስተካክሉ", amharicEnabled),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }

        // Feature 8: Language Preference Bilingual Toggle Bar
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ភាសា ኦሮሞ / አማርኛ / English",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Enable Amharic Translations",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "የአማርኛ የትርጉም ድጋፍን ያግብሩ",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }

                Switch(
                    checked = localAmharic,
                    onCheckedChange = {
                        localAmharic = it
                        // Immediate reactive permanent profile updating to keep whole app highly synchronized!
                        viewModel.updateProfile(
                            profile.copy(amharicEnabled = it)
                        )
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.secondary,
                        checkedTrackColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier.testTag("amharic_locale_toggle_switch")
                )
            }
        }

        // Setup Interactive Fields
        OutlinedTextField(
            value = editName,
            onValueChange = { editName = it },
            label = { Text(t("FULL NAME", "ሙሉ ስም", amharicEnabled)) },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth().testTag("profile_name_input")
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            OutlinedTextField(
                value = editAge,
                onValueChange = { editAge = it },
                label = { Text(t("AGE", "ዕድሜ", amharicEnabled)) },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f).testTag("profile_age_input")
            )

            // GPA display numeric input
            Column(modifier = Modifier.weight(1.5f)) {
                Text(
                    text = "${t("ACADEMIC GPA", "ጂፒኤ (GPA)", amharicEnabled)}: ${String.format("%.2f", editGpa)}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
                Slider(
                    value = editGpa.toFloat(),
                    onValueChange = { editGpa = it.toDouble() },
                    valueRange = 1.0f..4.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.secondary,
                        activeTrackColor = MaterialTheme.colorScheme.secondary
                    ),
                    modifier = Modifier.testTag("profile_gpa_slider")
                )
            }
        }

        // Section dropdown lists (Country of Residence selection)
        Column {
            Text(
                text = t("RESIDENCE CITIZENSHIP", "የመኖሪያ ሀገር / ዜግነት", amharicEnabled),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column {
                    var expandedCountry by remember { mutableStateOf(false) }
                    Button(
                        onClick = { expandedCountry = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(editCountry)
                    }
                    DropdownMenu(
                        expanded = expandedCountry,
                        onDismissRequest = { expandedCountry = false }
                    ) {
                        countriesList.forEach { country ->
                            DropdownMenuItem(
                                text = { Text(country) },
                                onClick = {
                                    editCountry = country
                                    expandedCountry = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // Target field selection dropdown
        Column {
            Text(
                text = t("TARGET FIELD OF STUDY", "የጥናት / የትምህርት መስክ ምርጫ", amharicEnabled),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column {
                    var expandedField by remember { mutableStateOf(false) }
                    Button(
                        onClick = { expandedField = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(editField)
                    }
                    DropdownMenu(
                        expanded = expandedField,
                        onDismissRequest = { expandedField = false }
                    ) {
                        fieldsList.forEach { f ->
                            DropdownMenuItem(
                                text = { Text(f) },
                                onClick = {
                                    editField = f
                                    expandedField = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // Financial Need Switch Option
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = t("DEMONSTRATE SIGNIFICANT need", "የገንዘብ እጥረት ወይም እርዳታ ፍላጎት ማሳያ", amharicEnabled),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Text(
                    text = t("Need Full-Tuition Funding Benefit", "ሙሉ የገንዘብ ድጋፍ ያላቸው የነፃ ትምህርቶች ቅድሚያ እንዲሰጣቸው", amharicEnabled),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Checkbox(
                checked = editNeed,
                onCheckedChange = { editNeed = it },
                colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.secondary),
                modifier = Modifier.testTag("profile_financial_need_checkbox")
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Save Action Button
        Button(
            onClick = {
                val updatedProf = StudentProfile(
                    name = editName.ifEmpty { "Guest Student" },
                    age = editAge.toIntOrNull() ?: 20,
                    gpa = editGpa,
                    country = editCountry,
                    fieldOfInterest = editField,
                    financialNeed = editNeed,
                    amharicEnabled = localAmharic
                )
                viewModel.updateProfile(updatedProf)
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("save_profile_details_button")
        ) {
            Icon(
                imageVector = Icons.Default.Done,
                contentDescription = "Save profile settings"
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = t("Apply & Recalculate Matches", "አጠቃላይ መረጃውን መዝግብ", amharicEnabled),
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }

        // Visual layout footer design (inspired by Duolingo)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = "Love scholar",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = t("Empowering worldwide global scholarship seekers", "ዓለም አቀፍ የነፃ ትምህርት ፈላጊዎችን በመደገፍ ላይ", amharicEnabled),
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
        }
    }
}
