package com.example.joblistingapplication

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ProfileActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_profile)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val btnEdit = findViewById<Button>(R.id.btnGoToEditProfile)
        val btnLogout = findViewById<Button>(R.id.btnProfileLogOut)
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigationView)

        //bottom navigation - select this screen's tab
        bottomNav.selectedItemId = R.id.nav_profile

        //start authentication
        val auth = FirebaseAuth.getInstance()

        //get the logged in user
        val user = auth.currentUser
        if (user == null) {
            //not logged in - go to login
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
            return
        }

        //go to edit profile page
        btnEdit.setOnClickListener {
            val intent = Intent(this, EditProfileActivity::class.java)
            startActivity(intent)
        }

        //logout
        btnLogout.setOnClickListener {
            auth.signOut()
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }

        //bottom navigation switching
        bottomNav.setOnItemSelectedListener { item ->
            if (item.itemId == R.id.nav_profile) {
                return@setOnItemSelectedListener true
            }
            when (item.itemId) {
                R.id.nav_jobs -> {
                    val intent = Intent(this, JobsFeedActivity::class.java)
                    startActivity(intent)
                    finish()
                }
                R.id.nav_applications -> {
                    val intent = Intent(this, MyApplicationsActivity::class.java)
                    startActivity(intent)
                    finish()
                }
            }
            true
        }

    }

    override fun onResume() {
        super.onResume()
        //load my profile (get) - runs every time the screen shows, so edits reflect immediately
        val tvFullName = findViewById<TextView>(R.id.tvProfileFullName)
        val tvEmail = findViewById<TextView>(R.id.tvProfileEmail)
        val tvBio = findViewById<TextView>(R.id.tvProfileBio)
        val chipGroupSkills = findViewById<ChipGroup>(R.id.chipGroupProfileSkills)
        val auth = FirebaseAuth.getInstance()
        val conn = FirebaseFirestore.getInstance()
        //build a black skill chip (matches the design)
        fun blackChip(text: String): Chip {
            val chip = Chip(this)
            chip.text = text
            chip.chipBackgroundColor = ColorStateList.valueOf(Color.parseColor("#111827"))
            chip.setTextColor(Color.WHITE)
            chip.textSize = 12f
            chip.chipStrokeWidth = 0f
            chip.shapeAppearanceModel = chip.shapeAppearanceModel.toBuilder().setAllCornerSizes(100f).build()
            return chip
        }

        val user = auth.currentUser ?: return

        conn.collection("tbl_users").document(user.uid).get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    //display
                    tvFullName.text = document.getString("name")
                    tvEmail.text = document.getString("email")

                    //bio (hidden when empty)
                    val bio = document.getString("bio") ?: ""
                    tvBio.text = bio
                    tvBio.visibility = if (bio.isEmpty()) View.GONE else View.VISIBLE

                    //skills (display as chips, black style to match the design)
                    val skills = document.get("skills") as? List<*> ?: emptyList<Any>()
                    chipGroupSkills.removeAllViews()
                    for (skill in skills) {
                        if (skill.toString().isBlank()) {
                            continue
                        }
                        chipGroupSkills.addView(blackChip(skill.toString()))
                    }
                }
            }.addOnFailureListener {
                Toast.makeText(this, "Failed to load profile: " + it.message, Toast.LENGTH_SHORT).show()
            }
    }
}