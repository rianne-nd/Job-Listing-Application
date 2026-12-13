package com.example.joblistingapplication

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.format.DateFormat
import android.view.Gravity
import android.view.LayoutInflater
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MyApplicationsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_my_applications)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val llApplications = findViewById<LinearLayout>(R.id.llApplicationsList)
        val tvTotalCount = findViewById<TextView>(R.id.tvTotalApplicationsCount)
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigationView)

        //bottom navigation - select this screen's tab
        bottomNav.selectedItemId = R.id.nav_applications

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

        //bottom navigation switching
        bottomNav.setOnItemSelectedListener { item ->
            if (item.itemId == R.id.nav_applications) {
                return@setOnItemSelectedListener true
            }
            when (item.itemId) {
                R.id.nav_jobs -> {
                    val intent = Intent(this, JobsFeedActivity::class.java)
                    startActivity(intent)
                    finish()
                }
                R.id.nav_profile -> {
                    val intent = Intent(this, ProfileActivity::class.java)
                    startActivity(intent)
                    finish()
                }
            }
            true
        }

        //real-time listener (only my applications - matches the firestore rules)
        conn.collection("tbl_applications")
            .whereEqualTo("user_id", user.uid)
            .addSnapshotListener { documents, exception ->
                if (exception != null) {
                    //connection problem
                    Toast.makeText(this, "Failed to load applications: " + exception.message, Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }
                if (documents != null) {
                    llApplications.removeAllViews()
                    var count = 0

                    for (document in documents) {
                        //only MY applications
                        if (document.getString("user_id") == user.uid) {
                            count = count + 1

                            //initialize layout inflater
                            val inflater = LayoutInflater.from(this)

                            //call the template inflate("from what xml", "to what view", false)
                            val template = inflater.inflate(R.layout.item_application, llApplications, false)

                            //variable for each view
                            val tvInitials = template.findViewById<TextView>(R.id.tvAppCompanyInitials)
                            val tvTitle = template.findViewById<TextView>(R.id.tvAppJobTitle)
                            val tvCompany = template.findViewById<TextView>(R.id.tvAppCompanyName)
                            val tvStatus = template.findViewById<TextView>(R.id.tvAppStatusBadge)
                            val tvDate = template.findViewById<TextView>(R.id.tvAppAppliedDate)
                            val tvAction = template.findViewById<TextView>(R.id.tvAppActionLink)

                            //display
                            val company = document.getString("company_name") ?: ""
                            tvInitials.text = company.take(1).uppercase()
                            tvTitle.text = document.getString("job_title")
                            tvCompany.text = company
                            tvStatus.text = document.getString("application_status")

                            //applied date (data type: timestamp)
                            val datetimestamp = document.getTimestamp("applied_on")
                            val converteddate = datetimestamp?.toDate()
                            if (converteddate != null) {
                                tvDate.text = "Applied on " + DateFormat.format("MMM dd, yyyy", converteddate)
                            }

                            //open the job details page
                            tvAction.setOnClickListener {
                                val intent = Intent(this, JobDetailsActivity::class.java)
                                intent.putExtra("job_id", document.getString("job_id") ?: "")
                                startActivity(intent)
                            }

                            //display the card into the list
                            llApplications.addView(template)
                        }
                    }

                    //count
                    tvTotalCount.text = count.toString()

                    if (count == 0) {
                        //empty state
                        val tvEmpty = TextView(this)
                        tvEmpty.text = "You have not applied to any jobs yet"
                        tvEmpty.setPadding(16, 32, 16, 32)
                        tvEmpty.setTextColor(Color.parseColor("#666666"))
                        tvEmpty.gravity = Gravity.CENTER
                        llApplications.addView(tvEmpty)
                    }
                }
            }
    }
}