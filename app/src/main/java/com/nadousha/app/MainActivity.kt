
package com.nadousha.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : Activity() {

    private val tasks = mutableListOf<Pair<String, Boolean>>()
    private lateinit var list: LinearLayout
    private lateinit var count: TextView
    private val prefs by lazy {
        getSharedPreferences("nadousha", MODE_PRIVATE)
    }

    private val pink = Color.rgb(236, 64, 122)
    private val darkPink = Color.rgb(173, 20, 87)
    private val lightPink = Color.rgb(252, 228, 236)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = lightPink
        window.navigationBarColor = lightPink
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
            View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        loadTasks()
        buildScreen()
    }

    private fun dp(n: Int) =
        (n * resources.displayMetrics.density).toInt()

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(lightPink)
            setPadding(dp(20), dp(25), dp(20), dp(12))
        }

        val title = TextView(this).apply {
            text = "🌸 ندوشة 🌸"
            textSize = 30f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(darkPink)
            gravity = Gravity.CENTER
        }
        root.addView(title)

        val subtitle = TextView(this).apply {
            text = "يومك جميل.. وإنجازاتك أجمل ❤"
            textSize = 16f
            setTextColor(darkPink)
            gravity = Gravity.CENTER
            setPadding(0, dp(10), 0, dp(20))
        }
        root.addView(subtitle)

        val input = EditText(this).apply {
            hint = "اكتبي مهمتك الجديدة..."
            textSize = 16f
            singleLine = true
            setPadding(dp(14), dp(12), dp(14), dp(12))
            setBackgroundColor(Color.WHITE)
        }
        root.addView(input)

        val add = Button(this).apply {
            text = "إضافة مهمة +"
            setTextColor(Color.WHITE)
            setBackgroundColor(pink)
            textSize = 16f
        }
        root.addView(add)

        count = TextView(this).apply {
            textSize = 17f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(darkPink)
            setPadding(0, dp(20), 0, dp(12))
        }
        root.addView(count)

        val scroll = ScrollView(this)
        list = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        scroll.addView(list)
        root.addView(scroll, LinearLayout.LayoutParams(
            -1, 0, 1f
        ))

        add.setOnClickListener {
            val text = input.text.toString().trim()
            if (text.isNotEmpty()) {
                tasks.add(text to false)
                input.text.clear()
                saveTasks()
                refresh()
            } else {
                Toast.makeText(
                    this, "اكتبي المهمة الأول 🌸",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        setContentView(root)
        refresh()
    }

    private fun refresh() {
        list.removeAllViews()

        val done = tasks.count { it.second }
        count.text = "إنجازاتك: $done / ${tasks.size} ❤"

        tasks.forEachIndexed { index, task ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setBackgroundColor(Color.WHITE)
                setPadding(dp(12), dp(10), dp(12), dp(10))
            }

            val line = LinearLayout(this).apply {
                gravity = Gravity.CENTER_VERTICAL
            }

            val check = CheckBox(this).apply {
                text = task.first
                textSize = 16f
                setTextColor(darkPink)
                isChecked = task.second
                setOnCheckedChangeListener { _, checked ->
                    tasks[index] = task.first to checked
                    saveTasks()
                    refresh()
                }
            }

            val delete = Button(this).apply {
                text = "حذف"
                setTextColor(pink)
                setOnClickListener {
                    tasks.removeAt(index)
                    saveTasks()
                    refresh()
                }
            }

            line.addView(check, LinearLayout.LayoutParams(
                0, -2, 1f
            ))
            line.addView(delete)
            row.addView(line)

            if (task.second) {
                val message = TextView(this).apply {
                    text = "أشطر ندوشة ❤"
                    textSize = 19f
                    typeface = Typeface.DEFAULT_BOLD
                    setTextColor(pink)
                    gravity = Gravity.CENTER
                    setPadding(0, dp(8), 0, dp(4))
                }
                row.addView(message)
            }

            val params = LinearLayout.LayoutParams(
                -1, -2
            )
            params.bottomMargin = dp(10)
            list.addView(row, params)
        }
    }

    private fun saveTasks() {
        val array = JSONArray()
        tasks.forEach {
            val item = JSONObject()
            item.put("name", it.first)
            item.put("done", it.second)
            array.put(item)
        }
        prefs.edit().putString("tasks", array.toString()).apply()
    }

    private fun loadTasks() {
        try {
            val array = JSONArray(
                prefs.getString("tasks", "[]")
            )
            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)
                tasks.add(
                    item.getString("name") to
                    item.getBoolean("done")
                )
            }
        } catch (_: Exception) {
            tasks.clear()
        }
    }
}
