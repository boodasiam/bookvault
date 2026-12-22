package com.bookvault.app

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException

class MainActivity : AppCompatActivity() {
    private val client = OkHttpClient()
    private val API = "https://bookvault-api.forsiam50.workers.dev"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // لو مسجل دخول قبل كده، افتح Home
        val prefs = getSharedPreferences("app", MODE_PRIVATE)
        val savedToken = prefs.getString("token", null)
        if (savedToken != null) {
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
            return
        }

        val usernameInput = findViewById<EditText>(R.id.usernameInput)
        val passwordInput = findViewById<EditText>(R.id.passwordInput)
        val loginBtn = findViewById<Button>(R.id.loginBtn)
        val statusText = findViewById<TextView>(R.id.statusText)

        loginBtn.setOnClickListener {
            val username = usernameInput.text.toString().trim()
            val password = passwordInput.text.toString().trim()

            if (username.isEmpty() || password.isEmpty()) {
                statusText.text = "اكتب اسم المستخدم وكلمة المرور"
                return@setOnClickListener
            }

            statusText.text = "جاري تسجيل الدخول..."

            val json = JSONObject()
            json.put("username", username)
            json.put("password", password)

            val body = json.toString().toRequestBody("application/json".toMediaType())
            val request = Request.Builder()
                .url("$API/login")
                .post(body)
                .build()

            client.newCall(request).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    runOnUiThread { statusText.text = "خطأ: ${e.message}" }
                }

                override fun onResponse(call: Call, response: Response) {
                    val bodyStr = response.body?.string()
                    runOnUiThread {
                        if (response.isSuccessful && bodyStr != null) {
                            try {
                                val obj = JSONObject(bodyStr)
                                val token = obj.getString("token")
                                prefs.edit()
                                    .putString("token", token)
                                    .putString("username", username)
                                    .apply()
                                startActivity(Intent(this@MainActivity, HomeActivity::class.java))
                                finish()
                            } catch (e: Exception) {
                                statusText.text = "خطأ: ${e.message}"
                            }
                        } else {
                            statusText.text = "فشل تسجيل الدخول"
                        }
                    }
                }
            })
        }
    }
}
