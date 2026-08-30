package com.example.persistenceapp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.textfield.TextInputEditText

class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var layoutContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dbHelper = DatabaseHelper(this)
        layoutContainer = findViewById(R.id.layout_task_container)

        val tvWelcome = findViewById<TextView>(R.id.tv_welcome)
        val switchTheme = findViewById<SwitchMaterial>(R.id.switch_theme)
        val btnLogout = findViewById<Button>(R.id.btn_logout)
        val etTaskTitle = findViewById<TextInputEditText>(R.id.et_task_title)
        val btnAddTask = findViewById<Button>(R.id.btn_add_task)

        // SharedPreferences settings loading
        val sharedPref = getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        val username = sharedPref.getString("LOGGED_USER", "Learner")
        tvWelcome.text = "Hello, $username!"

        val isDarkMode = sharedPref.getBoolean("DARK_MODE", false)
        switchTheme.isChecked = isDarkMode

        // Dynamic theme switching
        switchTheme.setOnCheckedChangeListener { _, isChecked ->
            sharedPref.edit().putBoolean("DARK_MODE", isChecked).apply()
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
            recreate() // Recreate activity to apply style
        }

        // Add task to SQLite database
        btnAddTask.setOnClickListener {
            val title = etTaskTitle.text.toString().trim()
            if (title.isEmpty()) {
                Toast.makeText(this, "Please enter a task title", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (dbHelper.addTask(title)) {
                etTaskTitle.text?.clear()
                Toast.makeText(this, "Task saved in SQLite", Toast.LENGTH_SHORT).show()
                refreshTasksList()
            }
        }

        btnLogout.setOnClickListener {
            sharedPref.edit().apply {
                putBoolean("IS_LOGGED_IN", false)
                remove("LOGGED_USER")
                apply()
            }
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        refreshTasksList()
    }

    // Programmatically populate task views (simplifies list showing without complex RecyclerView adapter boilerplate)
    private fun refreshTasksList() {
        layoutContainer.removeAllViews()
        val tasks = dbHelper.getAllTasks()
        
        if (tasks.isEmpty()) {
            val noTasks = TextView(this).apply {
                text = "No tasks stored in SQLite database."
                setPadding(16, 32, 16, 32)
                textAlignment = View.TEXT_ALIGNMENT_CENTER
                setTextColor(resources.getColor(R.color.text_secondary, theme))
            }
            layoutContainer.addView(noTasks)
            return
        }

        for (task in tasks) {
            val taskCard = LayoutInflater.from(this).inflate(
                android.R.layout.simple_list_item_2, 
                layoutContainer, 
                false
            )
            
            // Customize layouts dynamically
            val text1 = taskCard.findViewById<TextView>(android.R.id.text1)
            val text2 = taskCard.findViewById<TextView>(android.R.id.text2)
            
            text1.text = task.second
            text1.textSize = 16f
            text1.setTextColor(resources.getColor(R.color.text_main, theme))
            
            text2.text = "Tap to delete from SQLite"
            text2.setTextColor(resources.getColor(R.color.error, theme))
            text2.textSize = 12f

            taskCard.setOnClickListener {
                if (dbHelper.deleteTask(task.first)) {
                    Toast.makeText(this, "Task deleted", Toast.LENGTH_SHORT).show()
                    refreshTasksList()
                }
            }

            layoutContainer.addView(taskCard)
            
            // Add a simple separator line
            val divider = View(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 
                    1
                ).apply {
                    setMargins(0, 8, 0, 8)
                }
                setBackgroundColor(resources.getColor(R.color.text_secondary, theme))
            }
            layoutContainer.addView(divider)
        }
    }
}
