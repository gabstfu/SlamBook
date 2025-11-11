package com.example.slambook

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.slambook.databinding.ActivityHomeBinding
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private lateinit var adapter: SlamAdapter
    private val slamList = ArrayList<SlamEntry>()
    private val gson = Gson()

    private val sharedPrefs by lazy {
        getSharedPreferences("SlamBookPrefs", Context.MODE_PRIVATE)
    }

    // Launcher for create/edit activity
    private val createOrEditLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val editedEntry = result.data?.getParcelableExtra<SlamEntry>("newEntry")
            val editIndex = result.data?.getIntExtra("editIndex", -1)

            if (editedEntry != null) {
                if (editIndex != null && editIndex >= 0) {
                    // Update existing entry
                    slamList[editIndex] = editedEntry
                    adapter.notifyItemChanged(editIndex)
                } else {
                    // Add new entry
                    slamList.add(editedEntry)
                    adapter.notifyItemInserted(slamList.size - 1)
                }
                saveEntries()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadEntries()
        setupRecyclerView()

        binding.btnCreateSlam.setOnClickListener {
            val intent = Intent(this, FormActivity::class.java)
            createOrEditLauncher.launch(intent)
        }

        binding.btnShuffleFriend.setOnClickListener {
            showFriendOfTheDay()
        }

        showFriendOfTheDay()
    }

    private fun setupRecyclerView() {
        adapter = SlamAdapter(
            slamList,
            onItemClick = { position -> toggleFavorite(position) },
            onOptionsClick = { position -> showOptionsDialog(position) } // 👈 Options button click
        )
        binding.rvSlams.layoutManager = LinearLayoutManager(this)
        binding.rvSlams.adapter = adapter
    }

    private fun showFriendOfTheDay() {
        if (slamList.isNotEmpty()) {
            val random = slamList.random()
            binding.tvFriendOfDay.text = "💫 Friend of the Day: ${random.firstname}"
            binding.tvFriendOfDay.visibility = android.view.View.VISIBLE
        } else {
            binding.tvFriendOfDay.visibility = android.view.View.GONE
        }
    }

    private fun toggleFavorite(position: Int) {
        slamList[position].isFavorite = !slamList[position].isFavorite
        adapter.notifyItemChanged(position)
        saveEntries()
    }

    private fun showOptionsDialog(position: Int) {
        val options = arrayOf("View", "Edit", "Delete", "Cancel")
        AlertDialog.Builder(this)
            .setTitle("Manage Friend")
            .setItems(options) { dialog, which ->
                when (which) {
                    0 -> viewEntry(position)
                    1 -> editEntry(position)
                    2 -> confirmDelete(position)
                }
                dialog.dismiss()
            }
            .show()
    }

    private fun viewEntry(position: Int) {
        val entry = slamList[position]
        val message = """
            👤 Name: ${entry.firstname}
            💬 Message: ${entry.message}
            🎵 Favorite Music: ${entry.favoriteMusic.ifEmpty { "None" }}
            💡 Suggested Activity: ${entry.suggestedActivity.ifEmpty { "None" }}
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("@${entry.nickname}")
            .setMessage(message)
            .setPositiveButton("Close", null)
            .show()
    }

    private fun editEntry(position: Int) {
        val intent = Intent(this, FormActivity::class.java)
        intent.putExtra("editEntry", slamList[position])
        intent.putExtra("editIndex", position)
        createOrEditLauncher.launch(intent)
    }

    private fun confirmDelete(position: Int) {
        AlertDialog.Builder(this)
            .setTitle("Delete Entry")
            .setMessage("Are you sure you want to delete ${slamList[position].firstname}?")
            .setPositiveButton("Delete") { _, _ ->
                deleteEntry(position)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteEntry(position: Int) {
        slamList.removeAt(position)
        adapter.notifyItemRemoved(position)
        saveEntries()
    }

    private fun saveEntries() {
        val json = gson.toJson(slamList)
        sharedPrefs.edit().putString("entries", json).apply()
    }

    private fun loadEntries() {
        val json = sharedPrefs.getString("entries", null)
        if (json != null) {
            val type = object : TypeToken<ArrayList<SlamEntry>>() {}.type
            val saved = gson.fromJson<ArrayList<SlamEntry>>(json, type)
            slamList.clear()
            slamList.addAll(saved)
        }
    }
}
