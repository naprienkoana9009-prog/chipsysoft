package ru.chipsysoft

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*

class MainActivity : Activity() {

    private val GAME_PKG = "com.catsbit.oxidesurvivalisland"
    private val MASTER_KEY = "@chips"

    private val bg = Color.parseColor("#12061F")
    private val panel = Color.parseColor("#1D0B33")
    private val purple = Color.parseColor("#9D4EDD")
    private val purpleLight = Color.parseColor("#C77DFF")
    private val purpleDim = Color.parseColor("#B085F5")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        showLogin()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun button(text: String, color: Int, onClick: () -> Unit) =
        Button(this).apply {
            this.text = text
            setTextColor(Color.WHITE)
            textSize = 16f
            background = GradientDrawable().apply {
                cornerRadius = dp(12).toFloat()
                setColor(color)
            }
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(52)
            ).apply { topMargin = dp(12) }
            setOnClickListener { onClick() }
        }

    private fun isValidKey(key: String): Boolean {
        if (key == MASTER_KEY) return true
        if (!key.startsWith("@") || key.length < 4) return false
        return try {
            assets.open("keys.txt").bufferedReader().useLines { lines ->
                lines.any { it.trim() == key }
            }
        } catch (e: Exception) {
            false
        }
    }

    private fun showLogin() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(bg)
            setPadding(dp(28), dp(48), dp(28), dp(28))
        }

        root.addView(TextView(this).apply {
            text = "Чипсы Софт"
            textSize = 32f
            setTextColor(purpleLight)
            gravity = Gravity.CENTER
        })

        root.addView(TextView(this).apply {
            text = "Введите ключ доступа"
            textSize = 14f
            setTextColor(purpleDim)
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(28))
        })

        val input = EditText(this).apply {
            hint = "@chips"
            setTextColor(Color.WHITE)
            setHintTextColor(purpleDim)
            inputType = InputType.TYPE_CLASS_TEXT
            gravity = Gravity.CENTER
            textSize = 18f
            background = GradientDrawable().apply {
                cornerRadius = dp(12).toFloat()
                setColor(panel)
                setStroke(dp(1), purple)
            }
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }
        root.addView(input)

        root.addView(button("Войти", purple) {
            val key = input.text.toString().trim()
            if (isValidKey(key)) showMain()
            else Toast.makeText(this, "Неверный ключ", Toast.LENGTH_SHORT).show()
        })

        root.addView(TextView(this).apply {
            text = "Ключ выдаёт администратор"
            textSize = 12f
            setTextColor(purpleDim)
            gravity = Gravity.CENTER
            setPadding(0, dp(16), 0, 0)
        })

        setContentView(root)
    }

    private fun showMain() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(dp(24), dp(56), dp(24), dp(24))
        }

        root.addView(TextView(this).apply {
            text = "Чипсы Софт"
            textSize = 28f
            setTextColor(purpleLight)
        })

        root.addView(TextView(this).apply {
            text = "Ключ принят · готов к запуску"
            textSize = 14f
            setTextColor(purpleDim)
            setPadding(0, dp(8), 0, dp(28))
        })

        root.addView(button("Запустить Oxide", purple) {
            val intent = packageManager.getLaunchIntentForPackage(GAME_PKG)
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
            } else {
                Toast.makeText(this, "Oxide не установлен", Toast.LENGTH_LONG).show()
            }
        })

        root.addView(button("Назад", Color.parseColor("#261040")) {
            showLogin()
        })

        setContentView(root)
    }
}
