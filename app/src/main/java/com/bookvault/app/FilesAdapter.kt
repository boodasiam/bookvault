package com.bookvault.app

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import okhttp3.*
import org.json.JSONObject

class FilesAdapter(
    private val context: Context,
    private val files: List<FileItem>,
    private val token: String,
    private val api: String
) : RecyclerView.Adapter<FilesAdapter.VH>() {

    private val client = OkHttpClient()

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val image: ImageView = view.findViewById(R.id.fileImage)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(context).inflate(R.layout.item_file, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val file = files[position]
        val request = Request.Builder()
            .url("$api/files/${file.id}")
            .header("Authorization", "Bearer $token")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: java.io.IOException) {}
            override fun onResponse(call: Call, response: Response) {
                val body = response.body?.string() ?: return
                try {
                    val url = JSONObject(body).getString("url")
                    Handler(Looper.getMainLooper()).post {
                        Glide.with(context).load(url).into(holder.image)
                    }
                } catch (e: Exception) {}
            }
        })
    }

    override fun getItemCount() = files.size
}
