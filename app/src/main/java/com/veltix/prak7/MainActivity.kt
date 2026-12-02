
package com.veltix.prak7

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ListView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: FilmAdapter
    private lateinit var progress: ProgressBar
    private lateinit var tvStatus: TextView
    private lateinit var tvSession: TextView
    private lateinit var btnLoad: Button
    private lateinit var btnLogout: Button

    private val films = mutableListOf<Film>()
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ApiClient.init(this)
        session = SessionManager(this)

        if (!session.isLoggedIn()) {
            openLogin()
            return
        }

        setContentView(R.layout.activity_main)

        progress = findViewById(R.id.progress)
        tvStatus = findViewById(R.id.tvStatus)
        tvSession = findViewById(R.id.tvSession)
        btnLoad = findViewById(R.id.btnLoad)
        btnLogout = findViewById(R.id.btnLogout)

        adapter = FilmAdapter(this, films)

        val listView = findViewById<ListView>(R.id.listFilm)
        listView.adapter = adapter

        tvSession.text = "Masuk sebagai ${session.name()}"

        listView.setOnItemClickListener { _, _, position, _ ->
            val intent = Intent(this, DetailActivity::class.java)
            intent.putExtra(
                DetailActivity.EXTRA_ID,
                films[position].id
            )
            startActivity(intent)
        }

        btnLoad.setOnClickListener {
            loadFilms()
        }

        btnLogout.setOnClickListener {
            logout()
        }

        loadFilms()
    }

    private fun loadFilms() {
        progress.visibility = View.VISIBLE
        btnLoad.isEnabled = false
        tvStatus.text = "Memuat data film..."

        lifecycleScope.launch {
            try {
                val response = ApiClient.filmApi.getFilms(20, 0)
                val payload = response.data

                if (response.success && payload != null) {
                    films.clear()
                    films.addAll(payload.items)
                    adapter.notifyDataSetChanged()

                    tvStatus.text =
                        "Menampilkan ${payload.items.size} dari ${payload.total} film"
                } else {
                    tvStatus.text = response.message
                }

            } catch (e: HttpException) {
                if (e.code() == 401) {
                    session.clear()
                    openLogin()
                } else {
                    tvStatus.text =
                        "Gagal memuat film (${e.code()})"
                }

                Log.e("Film", "HTTP error", e)

            } catch (e: IOException) {
                tvStatus.text =
                    "Tidak dapat terhubung ke server"

                Log.e("Film", "Koneksi gagal", e)

            } catch (e: Exception) {
                tvStatus.text =
                    "Terjadi kesalahan: ${e.message}"

                Log.e("Film", "Gagal memuat film", e)

            } finally {
                progress.visibility = View.GONE
                btnLoad.isEnabled = true
            }
        }
    }

    private fun logout() {
        btnLogout.isEnabled = false
        tvStatus.text = "Keluar dari akun..."

        lifecycleScope.launch {
            try {
                ApiClient.filmApi.logout()

            } catch (e: Exception) {
                Log.e("Logout", "Permintaan logout gagal", e)

            } finally {
                session.clear()
                openLogin()
            }
        }
    }

    private fun openLogin() {
        startActivity(
            Intent(this, LoginActivity::class.java)
        )
        finish()
    }
}
