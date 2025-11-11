
package com.example.slambook

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.slambook.databinding.ActivityFormBinding

class FormActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFormBinding
    private var editingPosition: Int = -1
    private var isEditing: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFormBinding.inflate(layoutInflater)
        setContentView(binding.root)


        val editEntry = intent.getParcelableExtra<SlamEntry>("editEntry")
        if (editEntry != null) {
            isEditing = true
            editingPosition = intent.getIntExtra("position", -1)


            binding.etName.setText(editEntry.firstname)
            binding.etNickname.setText(editEntry.nickname)
            binding.etMessage.setText(editEntry.message)
            binding.etFavMusic.setText(editEntry.favoriteMusic)
            binding.etFavMovie.setText(editEntry.suggestedActivity)
            binding.btnSave.text = "Update Friend"
        }

        binding.btnSave.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val nickname = binding.etNickname.text.toString().trim()
            val message = binding.etMessage.text.toString().trim()
            val favMusic = binding.etFavMusic.text.toString().trim()
            val suggestedActivity = binding.etFavMovie.text.toString().trim()

            if (name.isNotEmpty()) {
                val entry = SlamEntry(
                    firstname = name,
                    nickname = nickname,
                    message = message,
                    favoriteMusic = favMusic,
                    suggestedActivity = suggestedActivity
                )

                val resultIntent = Intent()
                if (isEditing) {
                    resultIntent.putExtra("updatedEntry", entry)
                    resultIntent.putExtra("position", editingPosition)
                } else {
                    resultIntent.putExtra("newEntry", entry)
                }

                setResult(Activity.RESULT_OK, resultIntent)
                finish()
            } else {
                binding.etName.error = "Please enter a name"
            }
        }
    }
}

