package com.example.joblistingapplication

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.InputFilter
import android.text.TextWatcher
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class EditProfileActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_edit_profile)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val etFullName = findViewById<EditText>(R.id.etEditFullName)
        val etSkills = findViewById<EditText>(R.id.etEditSkillsInput)
        val etBio = findViewById<EditText>(R.id.etEditBio)
        val tvBioCounter = findViewById<TextView>(R.id.tvEditBioCounter)
        val btnSave = findViewById<Button>(R.id.btnSaveProfileChanges)
        val btnBack = findViewById<android.widget.ImageButton>(R.id.btnEditProfileBack)

        //start authentication
        val auth = FirebaseAuth.getInstance()
        val conn = FirebaseFirestore.getInstance()

        //get the logged in user
        val user = auth.currentUser
        if (user == null) {
            //not logged in - go to login
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
            return
        }

        //back to profile
        btnBack.setOnClickListener { finish() }

        //wait until the profile loads before saving (race guard)
        var profileLoaded = false
        var loadedBio = ""

        //load my profile (get) - fill the inputs
        conn.collection("tbl_users").document(user.uid).get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    etFullName.setText(document.getString("name"))
                    loadedBio = document.getString("bio") ?: ""
                    etBio.setText(loadedBio)
                    tvBioCounter.text = loadedBio.length.toString() + " / 280"
                    val skills = document.get("skills") as? List<*> ?: emptyList<Any>()
                    etSkills.setText(skills.joinToString(", ") { it.toString() })
                    profileLoaded = true
                }
            }.addOnFailureListener {
                Toast.makeText(this, "Failed to load profile: " + it.message, Toast.LENGTH_SHORT).show()
            }

        //skills: pressing enter/done appends a comma so typing continues
        etSkills.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE && etSkills.text.toString().isNotEmpty() && !etSkills.text.toString().endsWith(", ")) {
                etSkills.append(", ")
            }
            true
        }

        //bio character counter (280 max)
        etBio.filters = arrayOf(InputFilter.LengthFilter(280))
        etBio.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                tvBioCounter.text = (s?.length ?: 0).toString() + " / 280"
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }
        })

        btnSave.setOnClickListener {
            //user input
            val name = etFullName.text.toString().trim()
            val skillsText = etSkills.text.toString()

            if (!profileLoaded) {
                Toast.makeText(this, "Still loading your profile, try again", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (name.isEmpty()) {
                Toast.makeText(this, "Please enter your name", Toast.LENGTH_SHORT).show()
            } else {
                //skills: comma separated -> list
                val skills = skillsText.split(",").map { it.trim() }.filter { it.isNotEmpty() }

                conn.collection("tbl_users").document(user.uid).set(
                    mapOf(
                        //field to value
                        "user_id" to user.uid,
                        "name" to name,
                        "email" to (user.email ?: ""),
                        "skills" to skills,
                        "bio" to etBio.text.toString()
                    )
                ).addOnSuccessListener {
                    //pop up notification
                    Toast.makeText(this, "Profile saved", Toast.LENGTH_SHORT).show()
                    finish()
                }.addOnFailureListener {
                    Toast.makeText(this, "Failed to save: " + it.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}