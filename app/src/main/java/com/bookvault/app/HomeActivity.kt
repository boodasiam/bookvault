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
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException

class HomeActivity : AppCompatActivity() {
    private val client = OkHttpClient()
    private val API = "https://bookvault-api.forsiam50.workers.dev"
    private val GH_API = "https://api.github.com"
    private val GH_REPO = "boodasiam/bookvault"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        val prefs = getSharedPreferences("app", MODE_PRIVATE)
        val token = prefs.getString("token", "") ?: ""
        val username = prefs.getString("username", "") ?: ""

        findViewById<TextView>(R.id.welcomeText).text = "مرحباً بك، $username"

        findViewById<Button>(R.id.createAppBtn).setOnClickListener { createApp(token) }
        findViewById<Button>(R.id.myFilesBtn).setOnClickListener {
            startActivity(Intent(this, MyFilesActivity::class.java))
        }
        findViewById<Button>(R.id.logoutBtn).setOnClickListener {
            prefs.edit().clear().apply()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }

    private fun createApp(token: String) {
        val request = Request.Builder()
            .url("$API/apps/create")
            .header("Authorization", "Bearer $token")
            .post("".toRequestBody("application/json".toMediaType()))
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

                        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("link", link))
                        Toast.makeText(this@HomeActivity, "تم إنشاء التطبيق!\nالكود: $code\nالرابط منسوخ ✅\nجاري بناء الـ APK...", Toast.LENGTH_LONG).show()

                        triggerBuild(code)
                    } catch (e: Exception) {
                        Toast.makeText(this@HomeActivity, "خطأ: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                }
            }
        })
    }

    private fun triggerBuild(code: String) {
        val ghToken = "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"
        if (ghToken.isEmpty()) {
            Toast.makeText(this, "GitHub Token غير موجود", Toast.LENGTH_LONG).show()
            return
        }

        val json = JSONObject()
        json.put("ref", "main")
        val inputs = JSONObject()
        inputs.put("code", code)
        json.put("inputs", inputs)

        val body = json.toString().toRequestBody("application/json".toMediaType())
        val request = Request.Builder()
            .url("$GH_API/repos/$GH_REPO/actions/workflows/build.yml/dispatches")
            .header("Authorization", "Bearer $ghToken")
            .header("Accept", "application/vnd.github+json")
            .post(body)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread { Toast.makeText(this@HomeActivity, "فشل تشغيل البناء: ${e.message}", Toast.LENGTH_LONG).show() }
            }
            override fun onResponse(call: Call, response: Response) {
                runOnUiThread {
                    if (response.isSuccessful) {
                        Toast.makeText(this@HomeActivity, "تم بدء البناء!\nاستنى 3-5 دقايق ثم افتح الرابط ✅", Toast.LENGTH_LONG).show()
                    } else {
                        val err = response.body?.string()
                        Toast.makeText(this@HomeActivity, "خطأ: ${response.code} - $err", Toast.LENGTH_LONG).show()
                    }
                }
            }
        })
    }
}
