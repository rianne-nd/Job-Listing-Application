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
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class JobDetailsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_job_details)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val tvInitials = findViewById<TextView>(R.id.tvDetailsCompanyInitials)
        val tvTitle = findViewById<TextView>(R.id.tvDetailsJobTitle)
        val tvCompanyLocation = findViewById<TextView>(R.id.tvDetailsCompanyLocation)
        val tvSalary = findViewById<TextView>(R.id.tvDetailsSalary)
        val tvTypeBadge = findViewById<TextView>(R.id.tvDetailsJobTypeBadge)
        val tvPostedTime = findViewById<TextView>(R.id.tvDetailsPostedTime)
        val ivPostedIcon = findViewById<android.widget.ImageView>(R.id.ivDetailsPostedIcon)
        val chipGroupSkills = findViewById<ChipGroup>(R.id.chipGroupDetailsSkills)
        val tvAboutRole = findViewById<TextView>(R.id.tvAboutRoleDescription)
        val tvRequirements = findViewById<TextView>(R.id.tvRequirementsBullets)
        val tvReqIntro = findViewById<TextView>(R.id.tvRequirementsDescription)
        val cardAppliedBanner = findViewById<View>(R.id.cardAppliedBanner)
        val btnApply = findViewById<Button>(R.id.btnApplyNow)
        val btnAlready = findViewById<Button>(R.id.btnAlreadyApplied)
        val btnBack = findViewById<android.widget.ImageButton>(R.id.btnDetailsBack)

        //job id from the jobs feed
        val jobId = intent.getStringExtra("job_id") ?: ""

        //job info kept for the application record (declared before the listeners that use them)
        var loadedTitle = ""
        var loadedCompany = ""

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

        //default state: not applied yet
        btnApply.visibility = View.VISIBLE
        btnAlready.visibility = View.GONE
        cardAppliedBanner.visibility = View.GONE

        //back to jobs feed
        btnBack.setOnClickListener { finish() }

        //load the job (get)
        conn.collection("tbl_job_listings").document(jobId).get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    //display
                    val company = document.getString("company_name") ?: ""
                    loadedTitle = document.getString("job_title") ?: ""
                    loadedCompany = company
                    tvInitials.text = company.take(1).uppercase()
                    tvTitle.text = loadedTitle
                    tvCompanyLocation.text = company + " - " + (document.getString("location") ?: "")
                    tvSalary.text = document.getString("salary")

                    //job type from the database (hidden when missing); posted time not in our schema
                    val jobType = document.getString("job_type")
                    if (jobType != null && jobType.isNotEmpty()) {
                        tvTypeBadge.text = jobType
                        tvTypeBadge.visibility = View.VISIBLE
                    } else {
                        tvTypeBadge.visibility = View.GONE
                    }
                    ivPostedIcon.visibility = View.GONE
                    tvPostedTime.visibility = View.GONE

                    //about the role
                    tvAboutRole.text = document.getString("description")

                    //requirements intro (replaces the static placeholder)
                    tvReqIntro.text = "The following are required for this role:"

                    //requirements (array field) - chips + bullets
                    val requirements = document.get("requirements") as? List<*> ?: emptyList<Any>()
                    chipGroupSkills.removeAllViews()
                    val bullets = StringBuilder()
                    for (req in requirements) {
                        //chips (black style to match the design)
                        val chip = Chip(this)
                        chip.text = req.toString()
                        chip.chipBackgroundColor = ColorStateList.valueOf(Color.parseColor("#111827"))
                        chip.setTextColor(Color.WHITE)
                        chip.textSize = 12f
                        chip.chipStrokeWidth = 0f
                        chip.shapeAppearanceModel = chip.shapeAppearanceModel.toBuilder().setAllCornerSizes(100f).build()
                        chipGroupSkills.addView(chip)
                        //bullets
                        bullets.append("- ").append(req.toString()).append("\n")
                    }
                    tvRequirements.text = bullets.toString().trim()
                }
            }.addOnFailureListener {
                Toast.makeText(this, "Failed to load job: " + it.message, Toast.LENGTH_SHORT).show()
            }

        //check if already applied (only my applications - matches the firestore rules)
        conn.collection("tbl_applications")
            .whereEqualTo("user_id", user.uid)
            .get()
            .addOnSuccessListener { documents ->
                var alreadyApplied = false
                for (document in documents) {
                    if (document.getString("user_id") == user.uid && document.getString("job_id") == jobId) {
                        alreadyApplied = true
                    }
                }
                if (alreadyApplied) {
                    //applied state
                    btnApply.visibility = View.GONE
                    btnAlready.visibility = View.VISIBLE
                    cardAppliedBanner.visibility = View.VISIBLE
                }
            }

        btnApply.setOnClickListener {
            //check again before applying (avoid duplicates - only my applications)
            conn.collection("tbl_applications")
                .whereEqualTo("user_id", user.uid)
                .get()
                .addOnSuccessListener { documents ->
                    var duplicate = false
                    for (document in documents) {
                        if (document.getString("user_id") == user.uid && document.getString("job_id") == jobId) {
                            duplicate = true
                        }
                    }
                    if (duplicate) {
                        //already applied
                        btnApply.visibility = View.GONE
                        btnAlready.visibility = View.VISIBLE
                        cardAppliedBanner.visibility = View.VISIBLE
                        Toast.makeText(this, "You already applied to this job", Toast.LENGTH_SHORT).show()
                    } else {
                        //new application (doc id auto - application_id field uses the same id)
                        val ref = conn.collection("tbl_applications").document()
                        ref.set(
                            mapOf(
                                //field to value
                                "application_id" to ref.id,
                                "user_id" to user.uid,
                                "job_id" to jobId,
                                "application_status" to "Pending",
                                "applied_on" to FieldValue.serverTimestamp(),
                                "job_title" to loadedTitle,
                                "company_name" to loadedCompany
                            )
                        ).addOnSuccessListener {
                            //pop up notification
                            Toast.makeText(this, "Application sent!", Toast.LENGTH_SHORT).show()

                            //show the applied state
                            btnApply.visibility = View.GONE
                            btnAlready.visibility = View.VISIBLE
                            cardAppliedBanner.visibility = View.VISIBLE
                        }.addOnFailureListener {
                            Toast.makeText(this, "Failed to apply: " + it.message, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
        }
    }
}