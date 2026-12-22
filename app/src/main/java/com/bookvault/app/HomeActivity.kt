package com.bookvault.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import okhttp3.*
import org.json.JSONObject
import java.io.IOException

class HomeActivity : AppCompatActivity() {
    private val client = OkHttpClient()
    private val API = "https://bookvault-api.forsiam50.workers.dev"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        val prefs = getSharedPreferences("app", MODE_PRIVATE)
        val token = prefs.getString("token", "") ?: ""
        val username = prefs.getString("username", "") ?: ""

        val welcome = findViewById<TextView>(R.id.welcomeText)
        welcome.text = "مرحباً بك، $username"

        val createBtn = findViewById<Button>(R.id.createAppBtn)
        val filesBtn = findViewById<Button>(R.id.myFilesBtn)
        val logoutBtn = findViewById<Button>(R.id.logoutBtn)

        createBtn.setOnClickListener {
            createApp(token)
        }

        filesBtn.setOnClickListener {
            startActivity(Intent(this, MyFilesActivity::class.java))
        }

        logoutBtn.setOnClickListener {
            prefs.edit().clear().apply()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }

    private fun createApp(token: String) {
        val request = Request.Builder()
            .url("$API/apps/create")
            .header("Authorization", "Bearer $token")
            .post("".toRequestBody())
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread { Toast.makeText(this@HomeActivity, "خطأ: ${e.message}", Toast.LENGTH_SHORT).show() }
            }

            override fun onResponse(call: Call, response: Response) {
                val body = response.body?.string() ?: return
                runOnUiThread {
                    try {
                        val obj = JSONObject(body)
                        val link = obj.getString("link")
                        val code = obj.getString("code")

                        // نسخ الرابط
                        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("link", link))

                        Toast.makeText(this@HomeActivity, "تم إنشاء التطبيق!\nالكود: $code\nالرابط منسوخ ✅", Toast.LENGTH_LONG).show()
                    } catch (e: Exception) {
                        Toast.makeText(this@HomeActivity, "خطأ: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                }
            }
        })
    }
}
