package com.sohag.mymusicplayer

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
// --- সঠিক ইম্পোর্ট স্টেটমেন্ট ---
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // YTDL লাইব্রেরি ইনিশিয়ালাইজ করা
        try {
            YoutubeDL.getInstance().init(application)
        } catch (e: Exception) {
            Log.e("AudioTubeApp", "Failed to initialize YoutubeDL", e)
        }

        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        val youtubeLinkEditText: EditText = findViewById(R.id.et_youtube_link)
        val addButton: MaterialButton = findViewById(R.id.btn_add)

        addButton.setOnClickListener {
            val link = youtubeLinkEditText.text.toString()
            if (link.isNotBlank()) {
                youtubeLinkEditText.text.clear()
                extractAudioStream(link)
            } else {
                Toast.makeText(this, "Please enter a YouTube link", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun extractAudioStream(url: String) {
        Toast.makeText(this, "Extracting audio, please wait...", Toast.LENGTH_SHORT).show()

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                // একটি রিকোয়েস্ট তৈরি করা
                val request = YoutubeDLRequest(url)
                request.addOption("-f", "bestaudio")
                request.addOption("--get-url")

                // রিকোয়েস্টটি চালানো এবং তথ্য পাওয়া
                val streamInfo = YoutubeDL.getInstance().getInfo(request)

                // ফলাফল থেকে URL টি বের করা
                val audioUrl = streamInfo.url

                if (!audioUrl.isNullOrBlank()) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@MainActivity, "Audio URL Found!", Toast.LENGTH_LONG).show()
                        Log.d("AudioTubeApp", "Audio URL: $audioUrl")
                        // **এই URL টি এখন গান বাজানোর জন্য প্রস্তুত**
                    }
                } else {
                    // ভিডিওর শিরোনাম বের করার চেষ্টা (URL না পাওয়া গেলে)
                    val videoTitle = YoutubeDL.getInstance().getInfo(url).title
                    showError("Could not get audio URL for: $videoTitle")
                }

            } catch (e: Exception) {
                e.printStackTrace()
                showError("Error extracting link: ${e.message}")
            }
        }
    }

    private suspend fun showError(message: String) {
        withContext(Dispatchers.Main) {
            Toast.makeText(this@MainActivity, message, Toast.LENGTH_LONG).show()
        }
    }

    // মেনু সম্পর্কিত কোড অপরিবর্তিত
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_search -> {
                Toast.makeText(this, "Search clicked", Toast.LENGTH_SHORT).show()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}