package com.example.ui.tabs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.Architecture
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.example.R
import com.example.core.model.AppCompatibility
import com.example.core.strings.DexStrings
import com.example.ui.components.CompatibilityBadge
import com.example.ui.components.DexGlassCard
import com.example.ui.desktop.DexUiState
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StatusDesktopBlue
import com.example.ui.theme.StatusOfficialGreen
import com.example.ui.theme.StatusPhoneAmber
import com.example.ui.theme.StatusUnsupportedCoral

@Composable
fun GuideTabScreen(
    state: DexUiState,
    strings: DexStrings,
    onOpenUrl: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val fa = strings.isPersian
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_dex_showcase) else null

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("guide_tab_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Hero visual header
        item {
            DexGlassCard(settings = state.settings, contentPadding = 0.dp) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    AsyncImage(
                        model = R.drawable.img_dex_showcase,
                        contentDescription = stringResource(R.string.cd_showcase_banner),
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 7.5f)
                            .clip(RoundedCornerShape(topStart = state.settings.cardCornerRadiusDp.dp, topEnd = state.settings.cardCornerRadiusDp.dp)),
                    )
                }
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(strings.guideTitle, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
                    Text(strings.guideSubtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // 1. Technical Feasibility Analysis
        item {
            GuideSectionCard(
                settings = state.settings,
                title = strings.guideFeasibilityTitle,
                icon = Icons.Rounded.FactCheck,
            ) {
                Text(
                    text = if (fa) {
                        "اندروید اتو یک نمایشگر HDMI آزاد نیست؛ بلکه یک پروتکل تصویرسازی قالب‌بندی‌شده (Template-Based) توسط میزبان گوگل است. بنابراین هیچ برنامه رسمی نمی‌تواند پنجره‌های آزاد اندروید یا اسکرین‌میرور دلخواه را روی مانیتور خودرو اجرا کند. Android Dex دو لایه قانونی و واقعی ارائه می‌دهد: (۱) سرویس رسمی CarAppService با قالب‌های GridTemplate / ListTemplate / PaneTemplate روی اندروید اتو و (۲) محیط دسکتاپ کامل شبیه DeX روی گوشی و نمایشگرهای خارجی سازگار."
                    } else {
                        "Android Auto projection is not an unrestricted HDMI monitor — it is a host-rendered, template-enforced surface. No standard Android Auto app can launch arbitrary third-party windows or bypass driver-distraction templates. Android Dex delivers the strongest legitimate architecture: (1) an official CarAppService using GridTemplate, ListTemplate, and PaneTemplate inside Android Auto, and (2) a full DeX-inspired desktop workspace on phones and compatible external displays."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

        // 2. Compatibility Matrix
        item {
            GuideSectionCard(
                settings = state.settings,
                title = strings.guideMatrixTitle,
                icon = Icons.Rounded.TableChart,
            ) {
                MatrixRow(
                    badge = AppCompatibility.OFFICIAL_CAR_TEMPLATE,
                    strings = strings,
                    detail = if (fa) "مسیریابی geo:، سرویس‌های MediaBrowserService، شماره‌گیر و قالب‌های POI اندروید اتو." else "Navigation (geo:), MediaBrowserService audio apps, safe dialer/messaging handoffs, and POI CarAppService templates.",
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                MatrixRow(
                    badge = AppCompatibility.DESKTOP_COMPATIBLE,
                    strings = strings,
                    detail = if (fa) "تنظیمات سیستم، یادداشت‌ها و ابزارهای بهره‌وری روی نمایشگر گوشی یا مانیتور خارجی پارک‌شده." else "Device settings, notes, calculators, and adaptive apps on phone or external desktop displays (parked).",
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                MatrixRow(
                    badge = AppCompatibility.PHONE_SIDE_ONLY,
                    strings = strings,
                    detail = if (fa) "برنامه‌های نصب‌شده معمولی فقط روی صفحه گوشی اجرا می‌شوند؛ در اندروید اتو مسدود یا محدود هستند." else "Standard installed phone apps launch on the phone screen only; Android Auto projection does not mirror them.",
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                MatrixRow(
                    badge = AppCompatibility.UNSUPPORTED,
                    strings = strings,
                    detail = if (fa) "پخش ویدیوی آزاد و مرورگر کامل وب هنگام رانندگی ممنوع است. فقط جایگزین امن یا استفاده در پارک پیشنهاد می‌شود." else "Unrestricted video playback and full web browsing are blocked while driving for safety compliance.",
                )
            }
        }

        // 3. Setup & Connection Guide
        item {
            GuideSectionCard(
                settings = state.settings,
                title = strings.guideSetupStepsTitle,
                icon = Icons.Rounded.DirectionsCar,
            ) {
                BulletItem("1", if (fa) "اتصال USB با کابل باکیفیت یا فعال‌سازی Wireless Android Auto از طریق بلوتوث + وای‌فای ۵ گیگاهرتز." else "Connect via a certified USB data cable, or enable Wireless Android Auto (Bluetooth + 5 GHz Wi-Fi).")
                BulletItem("2", if (fa) "برای نمایشگر خارجی دسکتاپ: گوشی را با آداپتور USB-C DisplayPort / HDMI به مانیتور متصل کنید." else "For standalone external desktop mode: connect a USB-C DisplayPort/HDMI adapter to a compatible display.")
                BulletItem("3", if (fa) "تنظیمات ظاهر، پوسته AMOLED و زبان فارسی/انگلیسی را از تب Settings شخصی‌سازی کنید." else "Customize theme, AMOLED mode, dock placement, and Persian/English language inside the Settings tab.")
            }
        }

        // 4. Verify in Official Android Auto Launcher
        item {
            GuideSectionCard(
                settings = state.settings,
                title = strings.guideVerifyAutoTitle,
                icon = Icons.Rounded.CheckCircle,
            ) {
                BulletItem("A", if (fa) "در تنظیمات اندروید اتو گوشی، ۱۰ بار روی Version بزنید تا Developer Mode فعال شود." else "In Android Auto settings on your phone, tap Version 10 times to enable Developer Settings.")
                BulletItem("B", if (fa) "گزینه Unknown Sources را برای تست بیلدهای محلی Debug فعال کنید." else "Enable 'Unknown sources' to allow sideloaded debug builds during local verification.")
                BulletItem("C", if (fa) "با Desktop Head Unit (DHU) یا خودروی واقعی متصل شوید و در لانچر رسمی Android Auto دنبال Android Dex بگردید." else "Connect to a real head unit or Google's Desktop Head Unit (DHU) and look for Android Dex in the launcher.")
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Service: com.example.automotive.AndroidDexCarAppService (category: POI)",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = JetBrainsMonoFontFamily,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }

        // 5. Architecture & Modules
        item {
            GuideSectionCard(
                settings = state.settings,
                title = strings.guideArchitectureTitle,
                icon = Icons.Rounded.Architecture,
            ) {
                ArchPill("automotive", if (fa) "سرویس رسمی CarAppService، نشست و قالب‌های Grid/List/Pane" else "Official CarAppService, Session, and Grid/List/Pane templates", StatusOfficialGreen)
                ArchPill("core/connectivity", if (fa) "پایش واقعی CarConnection، نمایشگر خارجی، باتری، شبکه و صدا" else "Live CarConnection API, DisplayManager, battery, Wi-Fi & AudioManager", StatusDesktopBlue)
                ArchPill("core/catalog", if (fa) "کشف برنامه‌ها با <queries> استاندارد و دسته‌بندی سازگاری صادقانه" else "Targeted <queries> app discovery & honest compatibility classifier", StatusPhoneAmber)
                ArchPill("core/storage", if (fa) "ذخیره‌سازی محلی Jetpack DataStore، پروفایل‌ها و پشتیبان JSON" else "Local Jetpack DataStore, workspace profiles & validated JSON backup", MaterialTheme.colorScheme.primary)
                ArchPill("core/ai (Gemini)", if (fa) "دستیار جمنای از طریق Firebase AI Logic و App Check بدون کلید API" else "Streaming Gemini Co-Pilot via Firebase AI Logic (gemini-4-hydrogen → gemini-3.5-flash-lite)", StatusOfficialGreen)
                ArchPill("core/firebase", if (fa) "همگام‌سازی ابری Firestore و ورود Google از طریق Credential Manager" else "Zero-trust Cloud Firestore profile sync gated by Google Sign-In", StatusDesktopBlue)
                ArchPill("core/update", if (fa) "سیستم آپدیت کم‌حجم رسمی گوگل پلی (Delta Patch + Split AAB + Flexible/Immediate)" else "Official Google Play In-App Updates 2.1.0 (delta patch, split AAB, Flexible/Immediate)", StatusOfficialGreen)
                ArchPill("ui/desktop & tabs", if (fa) "دسکتاپ واکنش‌گرا DeX، پنل‌های چندگانه، دستیار جمنای، تنظیمات و راهنمای دوزبانه" else "Responsive DeX desktop, floating panels, Gemini tab, Settings/Guide/About", MaterialTheme.colorScheme.primary)
            }
        }

        // 6. Safety & Compliance
        item {
            GuideSectionCard(
                settings = state.settings,
                title = strings.guideSafetyTitle,
                icon = Icons.Rounded.Security,
            ) {
                BulletItem("•", if (fa) "دکمه‌های لمسی حداقل 48dp و حالت دکمه بزرگ برای رانندگی ایمن." else "Minimum 48dp touch targets and optional Large Button mode for automotive ergonomics.")
                BulletItem("•", if (fa) "عدم وجود روت، عدم استفاده از Accessibility Service، عدم خواندن پیامک یا تماس و بدون SDK تبلیغاتی." else "Zero root access, zero Accessibility abuse, zero SMS/call-log permissions, and zero ad SDKs.")
                BulletItem("•", if (fa) "آپدیت کم‌حجم فقط از طریق API رسمی گوگل پلی؛ بدون REQUEST_INSTALL_PACKAGES و بدون نصب APK خارجی." else "Lightweight updates run exclusively through Google Play In-App Updates — zero REQUEST_INSTALL_PACKAGES or sideloading.")
                BulletItem("•", if (fa) "تأییدیه ایمنی اختیاری پیش از باز کردن برنامه‌های گوشی در حالت Driving Safe." else "Optional confirmation prompt before launching phone-side apps while Driving Safe Mode is enabled.")
            }
        }

        // 7. Troubleshooting
        item {
            GuideSectionCard(
                settings = state.settings,
                title = strings.guideTroubleshootingTitle,
                icon = Icons.Rounded.Build,
            ) {
                BulletItem("•", if (fa) "برنامه در اتو دیده نمی‌شود؟ Developer Mode و Unknown Sources را بررسی کرده و گوشی را دوباره متصل کنید." else "Not visible on head unit? Verify Unknown Sources in Android Auto Developer Settings and replug USB.")
                BulletItem("•", if (fa) "نمایشگر خارجی شناسایی نمی‌شود؟ مطمئن شوید آداپتور از DisplayPort Alt Mode پشتیبانی می‌کند." else "External display not detected? Confirm your phone and cable support USB-C DisplayPort Alt Mode.")
                BulletItem("•", if (fa) "کنترل رسانه کار نمی‌کند؟ ابتدا یک پخش‌کننده موسیقی سازگار را در پس‌زمینه باز کنید." else "Media buttons unresponsive? Start a compatible music app once so Android assigns an active media session.")
                BulletItem("•", if (fa) "آپدیت درون‌برنامه‌ای در دسترس نیست؟ این قابلیت فقط برای نسخه‌های نصب‌شده از گوگل پلی (Internal Testing یا Production) فعال می‌شود." else "In-app update unavailable? Play In-App Updates activate only for builds installed via Google Play (Internal Testing / Production).")
            }
        }

        // 8. Limitations & Roadmap
        item {
            GuideSectionCard(
                settings = state.settings,
                title = strings.guideLimitationsTitle,
                icon = Icons.Rounded.WarningAmber,
            ) {
                Text(
                    text = if (fa) {
                        "• نمایش پنجره‌های آزاد روی اندروید اتو طبق سیاست گوگل امکان‌پذیر نیست.\n• نقشه راه بعدی: پشتیبانی از Android Automotive OS (AAOS)، کشف سرویس‌های MediaSession فعال با اجازه کاربر و همگام‌سازی ویجت آب‌وهوا."
                    } else {
                        "• Unrestricted floating windows inside Android Auto projection are disallowed by platform policy.\n• Roadmap: dedicated Android Automotive OS (AAOS) build target, live MediaBrowser browsing, and customizable weather/trip widgets."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { onOpenUrl("https://developer.android.com/training/cars/apps") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("guide_open_official_docs_button"),
                ) {
                    Icon(Icons.Rounded.OpenInBrowser, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.openOfficialDocs)
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun GuideSectionCard(
    settings: com.example.core.model.DexSettings,
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    DexGlassCard(settings = settings, modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
    }
}

@Composable
private fun MatrixRow(badge: AppCompatibility, strings: DexStrings, detail: String) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(vertical = 4.dp)) {
        CompatibilityBadge(compatibility = badge, strings = strings)
        Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun BulletItem(marker: String, text: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
        Text(
            text = marker,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            fontFamily = JetBrainsMonoFontFamily,
        )
        Text(text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun ArchPill(moduleName: String, description: String, accent: androidx.compose.ui.graphics.Color) {
    Surface(
        color = accent.copy(alpha = 0.12f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Text(moduleName, style = MaterialTheme.typography.labelMedium, fontFamily = JetBrainsMonoFontFamily, color = accent, fontWeight = FontWeight.Bold)
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}
