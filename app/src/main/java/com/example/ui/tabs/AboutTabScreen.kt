package com.example.ui.tabs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.GppGood
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.BuildConfig
import com.example.R
import com.example.core.model.DexSettings
import com.example.core.strings.DexStrings
import com.example.core.update.PlayUpdateUiState
import com.example.ui.components.DexGlassCard
import com.example.ui.desktop.DexUiState
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StatusDesktopBlue
import com.example.ui.theme.StatusOfficialGreen

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AboutTabScreen(
    state: DexUiState,
    strings: DexStrings,
    onOpenUrl: (String) -> Unit,
    updateState: PlayUpdateUiState = PlayUpdateUiState.Idle,
    onCheckForUpdate: () -> Unit = {},
    onOpenPlayStore: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val fa = strings.isPersian
    val previewIcon = if (LocalInspectionMode.current) painterResource(R.drawable.ic_dex_foreground) else null

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("about_tab_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Brand Identity Card
        item {
            DexGlassCard(settings = state.settings, highlightBorder = true, modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    AsyncImage(
                        model = R.drawable.ic_dex_foreground,
                        contentDescription = stringResource(R.string.cd_app_icon),
                        placeholder = previewIcon,
                        error = previewIcon,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(68.dp)
                            .clip(RoundedCornerShape(18.dp)),
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(strings.appName, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Text(strings.appSubtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                        Text(
                            text = "${strings.aboutVersionLabel} v${DexSettings.APP_VERSION_NAME} (Build ${DexSettings.APP_VERSION_CODE}) · ${BuildConfig.APPLICATION_ID}",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = JetBrainsMonoFontFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(strings.aboutDescription, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = onCheckForUpdate,
                        enabled = updateState !is PlayUpdateUiState.Checking,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("about_check_updates_button"),
                    ) {
                        Icon(Icons.Rounded.SystemUpdate, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.updatesCheckButton, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onOpenPlayStore,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("about_open_playstore_button"),
                    ) {
                        Text(strings.updatesOpenPlayStore, maxLines = 1)
                    }
                }
            }
        }

        // Changelog
        item {
            DexGlassCard(settings = state.settings, modifier = Modifier.fillMaxWidth()) {
                SectionHeader(Icons.Rounded.NewReleases, strings.aboutChangelogTitle)
                Spacer(Modifier.height(8.dp))
                val notes = if (fa) {
                    listOf(
                        "• نسخه 1.3.0 (Build 4): افزودن سیستم آپدیت کم‌حجم رسمی گوگل پلی (Play In-App Updates 2.1.0).",
                        "• پشتیبانی از به‌روزرسانی تفاضلی (Binary Delta Patch) و تحویل تکه‌ای AAB برای کاهش چشمگیر حجم دانلود.",
                        "• پشتیبانی از دو حالت دانلود در پس‌زمینه (Flexible) با نوار پیشرفت و آپدیت فوری (Immediate).",
                        "• بررسی خودکار آپدیت‌های نیمه‌تمام یا دانلودشده در زمان بازگشت به برنامه (onResume).",
                        "• به‌روزرسانی کامل بخش‌های About، Settings، Guide و مستندات README.md.",
                    )
                } else {
                    listOf(
                        "• v1.3.0 (Build 4): Added official Google Play lightweight In-App Updates (2.1.0).",
                        "• Enabled AAB Split Delivery (language, density, ABI) alongside Play's binary delta patching.",
                        "• Supports Flexible background downloads with live byte progress and Immediate full-screen updates.",
                        "• Auto-resumes stalled immediate updates and prompts restart when a flexible patch is downloaded.",
                        "• Updated About, Settings, Guide tabs and README.md documentation.",
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    notes.forEach { Text(it, style = MaterialTheme.typography.bodySmall) }
                }
            }
        }

        // Tech Stack & Compliance Badges
        item {
            DexGlassCard(settings = state.settings, modifier = Modifier.fillMaxWidth()) {
                SectionHeader(Icons.Rounded.Code, strings.aboutStackTitle)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    InfoBadge("Kotlin + Compose M3", StatusDesktopBlue)
                    InfoBadge("Car App Library 1.7.0", StatusOfficialGreen)
                    InfoBadge("Play In-App Updates 2.1.0", StatusOfficialGreen)
                    InfoBadge("AAB Split Delivery", StatusDesktopBlue)
                    InfoBadge("Firebase AI Logic (Gemini)", StatusOfficialGreen)
                    InfoBadge("Cloud Firestore + Auth", StatusDesktopBlue)
                    InfoBadge("App Check Attestation", StatusOfficialGreen)
                    InfoBadge("DataStore Preferences", StatusDesktopBlue)
                    InfoBadge("Persian RTL / English LTR", MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.height(12.dp))
                SectionHeader(Icons.Rounded.GppGood, strings.aboutComplianceTitle)
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    InfoBadge("No QUERY_ALL_PACKAGES", StatusOfficialGreen)
                    InfoBadge("No REQUEST_INSTALL_PACKAGES", StatusOfficialGreen)
                    InfoBadge("No Accessibility Abuse", StatusOfficialGreen)
                    InfoBadge("No Ad SDKs", StatusOfficialGreen)
                    InfoBadge("No Root Required", StatusOfficialGreen)
                }
            }
        }

        // Privacy Summary
        item {
            DexGlassCard(settings = state.settings, modifier = Modifier.fillMaxWidth()) {
                SectionHeader(Icons.Rounded.PrivacyTip, strings.aboutPrivacyTitle)
                Spacer(Modifier.height(6.dp))
                Text(strings.aboutPrivacyBody, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // Honest Engineering Disclaimer
        item {
            DexGlassCard(settings = state.settings, modifier = Modifier.fillMaxWidth()) {
                SectionHeader(Icons.Rounded.VerifiedUser, strings.aboutDisclaimerTitle)
                Spacer(Modifier.height(6.dp))
                Text(strings.aboutDisclaimerBody, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // Official Docs Links
        item {
            DexGlassCard(settings = state.settings, modifier = Modifier.fillMaxWidth()) {
                SectionHeader(Icons.Rounded.Info, strings.aboutDocsTitle)
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DocLinkButton("Android for Cars Overview", "https://developer.android.com/training/cars", onOpenUrl)
                    DocLinkButton("Android for Cars App Library", "https://developer.android.com/training/cars/apps/library", onOpenUrl)
                    DocLinkButton("Google Play In-App Updates", "https://developer.android.com/guide/playcore/in-app-updates", onOpenUrl)
                    DocLinkButton("Templated Apps for Android Auto", "https://developer.android.com/training/cars/apps/auto", onOpenUrl)
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun SectionHeader(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun InfoBadge(text: String, tint: androidx.compose.ui.graphics.Color) {
    Surface(
        color = tint.copy(alpha = 0.14f),
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.4f)),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
        )
    }
}

@Composable
private fun DocLinkButton(label: String, url: String, onOpenUrl: (String) -> Unit) {
    OutlinedButton(
        onClick = { onOpenUrl(url) },
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
    ) {
        Icon(Icons.Rounded.OpenInBrowser, null, Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(label, modifier = Modifier.weight(1f))
    }
}
