package dev.personal.sessionhub

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import top.niunaijun.blackbox.BlackBoxCore

class MainActivity : Activity() {

    private lateinit var spinner: Spinner
    private lateinit var logView: TextView
    private val apps = ArrayList<Pair<String, String>>() // label to package name

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        loadApps()

        val pad = (16 * resources.displayMetrics.density).toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }
        root.addView(TextView(this).apply {
            text = "SessionHub - Phase 1: two clones"
            textSize = 20f
        })

        spinner = Spinner(this)
        spinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            apps.map { "${it.first}  (${it.second})" }
        )
        root.addView(spinner)

        root.addView(button("Clone #1 (user 0): install + start") { cloneAndStart(0) })
        root.addView(button("Clone #2 (user 1): install + start") { cloneAndStart(1) })

        logView = TextView(this).apply { textSize = 13f }
        val scroll = ScrollView(this)
        scroll.addView(logView)
        root.addView(
            scroll,
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
        )
        setContentView(root)
    }

    private fun button(label: String, onClick: () -> Unit): Button =
        Button(this).apply {
            text = label
            isAllCaps = false
            setOnClickListener { onClick() }
        }

    private fun loadApps() {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val found = packageManager.queryIntentActivities(intent, 0)
            .map { it.loadLabel(packageManager).toString() to it.activityInfo.packageName }
            .filter { it.second != packageName }
            .distinctBy { it.second }
            .sortedBy { it.first.lowercase() }
        apps.addAll(found)
    }

    private fun append(line: String) {
        Log.i("SessionHub", line)
        logView.append(line + "\n")
    }

    private fun cloneAndStart(userId: Int) {
        val pkg = apps.getOrNull(spinner.selectedItemPosition)?.second
        if (pkg == null) {
            append("No app selected")
            return
        }
        val n = userId + 1
        append("Clone #$n: installing $pkg ...")
        Thread {
            try {
                val installed = BlackBoxCore.get().installPackageAsUser(pkg, userId)
                runOnUiThread {
                    append("Clone #$n: install result = $installed")
                    try {
                        val launched = BlackBoxCore.get().launchApk(pkg, userId)
                        append("Clone #$n: launch result = $launched")
                    } catch (t: Throwable) {
                        append("Clone #$n: launch failed: $t")
                    }
                }
            } catch (t: Throwable) {
                runOnUiThread { append("Clone #$n: install failed: $t") }
            }
        }.start()
    }
}
