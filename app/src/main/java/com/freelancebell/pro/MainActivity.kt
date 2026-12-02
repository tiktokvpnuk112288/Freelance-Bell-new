package com.freelancebell.pro

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.tabs.TabLayout

class MainActivity : AppCompatActivity() {

    private val prefs by lazy { getSharedPreferences("freelance_bell_prefs", MODE_PRIVATE) }
    private val selectedPackages = mutableSetOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        selectedPackages.addAll(prefs.getStringSet("monitored_apps", emptySet()) ?: emptySet())

        val tabLayout = findViewById<TabLayout>(R.id.mainTabLayout)
        val alertsContainer = findViewById<LinearLayout>(R.id.tabAlertsContainer)
        val profileContainer = findViewById<LinearLayout>(R.id.tabProfileContainer)
        val tvSummary = findViewById<TextView>(R.id.tvSelectedSummary)

        updateSummaryText(tvSummary)

        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                when (tab?.position) {
                    0 -> {
                        alertsContainer.visibility = View.VISIBLE
                        profileContainer.visibility = View.GONE
                    }
                    1 -> {
                        alertsContainer.visibility = View.GONE
                        profileContainer.visibility = View.VISIBLE
                    }
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) = Unit
            override fun onTabReselected(tab: TabLayout.Tab?) = Unit
        })

        findViewById<MaterialButton>(R.id.btnGrantNotification).setOnClickListener {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }

        findViewById<MaterialButton>(R.id.btnDisableBattery).setOnClickListener {
            try {
                val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                    data = Uri.parse("package:$packageName")
                }
                startActivity(intent)
            } catch (_: Exception) {
                startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
            }
        }

        findViewById<MaterialButton>(R.id.btnSelectApps).setOnClickListener {
            showAllInstalledAppsDialog(tvSummary)
        }

        findViewById<MaterialButton>(R.id.btnImportFiverr).setOnClickListener {
            Toast.makeText(this, "Fiverr custom tone selector ready", Toast.LENGTH_SHORT).show()
        }

        findViewById<MaterialButton>(R.id.btnImportUpwork).setOnClickListener {
            Toast.makeText(this, "Upwork custom tone selector ready", Toast.LENGTH_SHORT).show()
        }

        findViewById<MaterialButton>(R.id.btnImportFreelancer).setOnClickListener {
            Toast.makeText(this, "Freelancer custom tone selector ready", Toast.LENGTH_SHORT).show()
        }

        findViewById<MaterialButton>(R.id.btnOpenFiverr).setOnClickListener {
            openUrl("https://www.fiverr.com")
        }

        findViewById<MaterialButton>(R.id.btnOpenUpwork).setOnClickListener {
            openUrl("https://www.upwork.com")
        }

        findViewById<MaterialButton>(R.id.btnOpenFreelancer).setOnClickListener {
            openUrl("https://www.freelancer.com")
        }

        findViewById<MaterialButton>(R.id.btnOpenGitHub).setOnClickListener {
            openUrl("https://github.com/tiktokvpnuk112288")
        }
    }

    private fun showAllInstalledAppsDialog(tvSummary: TextView) {
        val pm = packageManager
        val apps = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getInstalledApplications(PackageManager.ApplicationInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.getInstalledApplications(0)
        }
            .map { appInfo ->
                val label = pm.getApplicationLabel(appInfo)?.toString()?.takeIf { it.isNotBlank() }
                    ?: appInfo.packageName
                Pair(label, appInfo.packageName)
            }
            .distinctBy { it.second }
            .sortedBy { it.first.lowercase() }

        val labels = apps.map { "${it.first} (${it.second})" }.toTypedArray()
        val checkedItems = BooleanArray(apps.size) { index ->
            selectedPackages.contains(apps[index].second)
        }

        AlertDialog.Builder(this)
            .setTitle("Select Monitored Apps (${apps.size})")
            .setMultiChoiceItems(labels, checkedItems) { _, which, isChecked ->
                val pkg = apps[which].second
                if (isChecked) {
                    selectedPackages.add(pkg)
                } else {
                    selectedPackages.remove(pkg)
                }
            }
            .setPositiveButton("Save") { _, _ ->
                prefs.edit().putStringSet("monitored_apps", selectedPackages.toSet()).apply()
                updateSummaryText(tvSummary)
                Toast.makeText(this, "${selectedPackages.size} apps selected", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun updateSummaryText(tvSummary: TextView) {
        tvSummary.text = if (selectedPackages.isEmpty()) {
            "No freelance/installed apps selected yet"
        } else {
            "Monitoring ${selectedPackages.size} selected apps"
        }
    }

    private fun openUrl(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Exception) {
            Toast.makeText(this, "Unable to open link", Toast.LENGTH_SHORT).show()
        }
    }
}
