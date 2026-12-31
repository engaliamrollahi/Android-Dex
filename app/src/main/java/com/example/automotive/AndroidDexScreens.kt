package com.example.automotive

import android.content.Intent
import android.net.Uri
import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.model.Action
import androidx.car.app.model.CarColor
import androidx.car.app.model.CarIcon
import androidx.car.app.model.GridItem
import androidx.car.app.model.GridTemplate
import androidx.car.app.model.ItemList
import androidx.car.app.model.ListTemplate
import androidx.car.app.model.Pane
import androidx.car.app.model.PaneTemplate
import androidx.car.app.model.Row
import androidx.car.app.model.Template
import androidx.core.graphics.drawable.IconCompat
import com.example.R
import com.example.core.connectivity.EnvironmentMonitor

/**
 * Official GridTemplate home screen for Android Dex inside Android Auto.
 * Complies with driver-distraction guidelines by keeping 6 concise, high-contrast items max.
 */
class AndroidDexHomeScreen(carContext: CarContext) : Screen(carContext) {

    override fun onGetTemplate(): Template {
        val navIcon = CarIcon.Builder(IconCompat.createWithResource(carContext, android.R.drawable.ic_dialog_map)).build()
        val dialIcon = CarIcon.Builder(IconCompat.createWithResource(carContext, android.R.drawable.ic_menu_call)).build()
        val appsIcon = CarIcon.Builder(IconCompat.createWithResource(carContext, android.R.drawable.ic_menu_sort_by_size)).build()
        val statusIcon = CarIcon.Builder(IconCompat.createWithResource(carContext, android.R.drawable.ic_menu_info_details)).build()
        val settingsIcon = CarIcon.Builder(IconCompat.createWithResource(carContext, android.R.drawable.ic_menu_preferences)).build()

        val listBuilder = ItemList.Builder()
            .addItem(
                GridItem.Builder()
                    .setTitle("Navigate")
                    .setText("Map intent")
                    .setImage(navIcon)
                    .setOnClickListener {
                        runCatching {
                            val navIntent = Intent(CarContext.ACTION_NAVIGATE, Uri.parse("geo:0,0?q=gas+station"))
                            carContext.startCarApp(navIntent)
                        }
                    }
                    .build(),
            )
            .addItem(
                GridItem.Builder()
                    .setTitle("Phone")
                    .setText("Safe dialer")
                    .setImage(dialIcon)
                    .setOnClickListener {
                        runCatching {
                            carContext.startCarApp(Intent(Intent.ACTION_DIAL, Uri.parse("tel:")))
                        }
                    }
                    .build(),
            )
            .addItem(
                GridItem.Builder()
                    .setTitle("Compatible Apps")
                    .setText("Auto matrix")
                    .setImage(appsIcon)
                    .setOnClickListener {
                        screenManager.push(AndroidDexCatalogScreen(carContext))
                    }
                    .build(),
            )
            .addItem(
                GridItem.Builder()
                    .setTitle("System Status")
                    .setText(if (carContext.isDarkMode) "Night mode" else "Day mode")
                    .setImage(statusIcon)
                    .setOnClickListener {
                        screenManager.push(AndroidDexStatusScreen(carContext))
                    }
                    .build(),
            )
            .addItem(
                GridItem.Builder()
                    .setTitle("Car Policy")
                    .setText("Template rules")
                    .setImage(settingsIcon)
                    .setOnClickListener {
                        screenManager.push(AndroidDexPolicyScreen(carContext))
                    }
                    .build(),
            )

        return GridTemplate.Builder()
            .setTitle(carContext.getString(R.string.car_home_title))
            .setHeaderAction(Action.APP_ICON)
            .setSingleList(listBuilder.build())
            .build()
    }
}

class AndroidDexCatalogScreen(carContext: CarContext) : Screen(carContext) {
    override fun onGetTemplate(): Template {
        val list = ItemList.Builder()
            .addItem(
                Row.Builder()
                    .setTitle("Navigation (geo:)")
                    .addText("Official Car App intent — allowed while driving.")
                    .build(),
            )
            .addItem(
                Row.Builder()
                    .setTitle("Media Audio Services")
                    .addText("Supported via Android MediaBrowserService.")
                    .build(),
            )
            .addItem(
                Row.Builder()
                    .setTitle("Phone & Messaging")
                    .addText("Standard ACTION_DIAL & templated host handoff.")
                    .build(),
            )
            .addItem(
                Row.Builder()
                    .setTitle("Arbitrary Desktop Windows")
                    .addText("Restricted on Android Auto — available on phone or parked external display.")
                    .build(),
            )
            .build()

        return ListTemplate.Builder()
            .setTitle(carContext.getString(R.string.car_catalog_title))
            .setHeaderAction(Action.BACK)
            .setSingleList(list)
            .build()
    }
}

class AndroidDexStatusScreen(carContext: CarContext) : Screen(carContext) {
    override fun onGetTemplate(): Template {
        val monitor = EnvironmentMonitor(carContext)
        monitor.refresh()
        val diag = monitor.diagnostics.value
        val pane = Pane.Builder()
            .addRow(
                Row.Builder()
                    .setTitle("Display Mode")
                    .addText("${diag.carConnectionLabelEn} · ${diag.primaryResolution}")
                    .build(),
            )
            .addRow(
                Row.Builder()
                    .setTitle("Power & Connectivity")
                    .addText("Battery ${if (diag.batteryPercent >= 0) "${diag.batteryPercent}%" else "—"} · ${diag.networkLabelEn}")
                    .build(),
            )
            .addRow(
                Row.Builder()
                    .setTitle("Theme Adaptation")
                    .addText(if (carContext.isDarkMode) "Dark automotive palette active" else "Daylight high-contrast palette active")
                    .build(),
            )
            .addAction(
                Action.Builder()
                    .setTitle("Refresh")
                    .setBackgroundColor(CarColor.PRIMARY)
                    .setOnClickListener { invalidate() }
                    .build(),
            )
            .build()

        return PaneTemplate.Builder(pane)
            .setTitle(carContext.getString(R.string.car_status_title))
            .setHeaderAction(Action.BACK)
            .build()
    }
}

class AndroidDexPolicyScreen(carContext: CarContext) : Screen(carContext) {
    override fun onGetTemplate(): Template {
        val pane = Pane.Builder()
            .addRow(
                Row.Builder()
                    .setTitle("Android Auto Template Compliance")
                    .addText(carContext.getString(R.string.car_driving_notice))
                    .build(),
            )
            .addRow(
                Row.Builder()
                    .setTitle("No Screen Mirroring or Root")
                    .addText("Uses official Car App Library APIs exclusively.")
                    .build(),
            )
            .addRow(
                Row.Builder()
                    .setTitle("Version")
                    .addText("Android Dex v1.3.0 (Build 4)")
                    .build(),
            )
            .build()

        return PaneTemplate.Builder(pane)
            .setTitle("Safety & Compliance")
            .setHeaderAction(Action.BACK)
            .build()
    }
}
