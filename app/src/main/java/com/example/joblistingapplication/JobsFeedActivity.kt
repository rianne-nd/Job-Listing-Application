package com.example.joblistingapplication

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QueryDocumentSnapshot

class JobsFeedActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_jobs_feed)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val llJobsFeed = findViewById<LinearLayout>(R.id.llJobsFeed)
        val etSearchJobs = findViewById<EditText>(R.id.etSearchJobs)
        val tvResultsCount = findViewById<TextView>(R.id.tvJobResultsCount)
        val btnOpenFilters = findViewById<android.widget.ImageButton>(R.id.btnOpenFilters)
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigationView)

        //bottom navigation - select this screen's tab
        bottomNav.selectedItemId = R.id.nav_jobs

        //start firebase connection
        val conn = FirebaseFirestore.getInstance()

        //all jobs from the database (kept for the filters)
        var allJobs: List<QueryDocumentSnapshot> = emptyList()

        //filter state
        var filterLocation = ""
        var filterMinPay = 0
        val selectedTypes = mutableSetOf<String>()

        //parse a salary string like "₱30,000 - ₱40,000" into two numbers
        fun payBounds(salary: String?): Pair<Int, Int> {
            val clean = (salary ?: "").replace("₱", "").replace(",", "").replace("/mo", "").trim()
            val parts = clean.split("-").map { part -> part.filter { ch -> ch.isDigit() } }
            val min = parts.getOrNull(0)?.toIntOrNull() ?: 0
            val max = parts.getOrNull(1)?.toIntOrNull() ?: min
            return Pair(min, max)
        }

        //filter the jobs: search text AND selected job types AND location AND pay range
        fun applyFilters(): List<QueryDocumentSnapshot> {
            return allJobs.filter { document ->
                val title = (document.getString("job_title") ?: "").lowercase()
                val company = (document.getString("company_name") ?: "").lowercase()
                val location = (document.getString("location") ?: "").lowercase()
                val search = etSearchJobs.text.toString().lowercase()
                val okSearch = title.contains(search) || company.contains(search)
                val okType = selectedTypes.isEmpty() || selectedTypes.contains(document.getString("job_type"))
                val bounds = payBounds(document.getString("salary"))
                val okPay = filterMinPay <= 0 || bounds.second >= filterMinPay
                val okLocation = filterLocation.isEmpty() || location.contains(filterLocation.lowercase())
                okSearch && okType && okPay && okLocation
            }
        }

        //display the jobs into the list container (Display.kt pattern)
        fun renderJobs(jobs: List<QueryDocumentSnapshot>) {
            llJobsFeed.removeAllViews()

            //results count
            tvResultsCount.text = jobs.size.toString() + " jobs found"

            for (document in jobs) {
                //initialize layout inflater
                val inflater = LayoutInflater.from(this)

                //call the template inflate("from what xml", "to what view", false)
                val template = inflater.inflate(R.layout.item_job, llJobsFeed, false)

                //variable for each view
                val tvTitle = template.findViewById<TextView>(R.id.tvJobTitle)
                val tvCompany = template.findViewById<TextView>(R.id.tvCompanyName)
                val tvLocation = template.findViewById<TextView>(R.id.tvJobLocation)
                val tvSalary = template.findViewById<TextView>(R.id.tvJobSalary)
                val tvTypeBadge = template.findViewById<TextView>(R.id.tvJobTypeBadge)
                val tvPostedDate = template.findViewById<TextView>(R.id.tvJobPostedDate)
                val btnView = template.findViewById<Button>(R.id.btnViewJobDetails)

                //display
                tvTitle.text = document.getString("job_title")
                tvCompany.text = document.getString("company_name")
                tvLocation.text = document.getString("location")
                tvSalary.text = document.getString("salary")

                //job type from the database (hidden when missing); posted date not in our schema
                val jobType = document.getString("job_type")
                if (jobType != null && jobType.isNotEmpty()) {
                    tvTypeBadge.text = jobType
                    tvTypeBadge.visibility = View.VISIBLE
                } else {
                    tvTypeBadge.visibility = View.GONE
                }
                tvPostedDate.visibility = View.GONE

                //open the job details page
                btnView.setOnClickListener {
                    val intent = Intent(this, JobDetailsActivity::class.java)
                    intent.putExtra("job_id", document.id)
                    startActivity(intent)
                }

                //display the card into the list
                llJobsFeed.addView(template)
            }

            if (jobs.isEmpty()) {
                //empty state
                val tvEmpty = TextView(this)
                tvEmpty.text = "No jobs found"
                tvEmpty.setPadding(16, 32, 16, 32)
                tvEmpty.setTextColor(Color.parseColor("#666666"))
                tvEmpty.gravity = Gravity.CENTER
                llJobsFeed.addView(tvEmpty)
            }
        }

        //open the filter bottom sheet (inflate its view - activity findViewById cannot see sheet views)
        btnOpenFilters.setOnClickListener {
            val sheet = BottomSheetDialog(this)
            val view = layoutInflater.inflate(R.layout.bottom_sheet_filter_jobs, null)
            sheet.setContentView(view)

            //sync the sheet from the current filter state
            val cbFull = view.findViewById<android.widget.CheckBox>(R.id.cbFilterFullTime)
            val cbPart = view.findViewById<android.widget.CheckBox>(R.id.cbFilterPartTime)
            val cbRemote = view.findViewById<android.widget.CheckBox>(R.id.cbFilterRemote)
            cbFull.isChecked = "Full-time" in selectedTypes
            cbPart.isChecked = "Part-time" in selectedTypes
            cbRemote.isChecked = "Remote" in selectedTypes
            val etLocation = view.findViewById<EditText>(R.id.etFilterLocation)
            etLocation.setText(filterLocation)
            val etMinPay = view.findViewById<EditText>(R.id.etFilterMinPay)
            if (filterMinPay > 0) etMinPay.setText(filterMinPay.toString())

            //apply filters
            view.findViewById<Button>(R.id.btnApplyFilters).setOnClickListener {
                selectedTypes.clear()
                if (cbFull.isChecked) selectedTypes.add("Full-time")
                if (cbPart.isChecked) selectedTypes.add("Part-time")
                if (cbRemote.isChecked) selectedTypes.add("Remote")
                filterMinPay = etMinPay.text.toString().toIntOrNull() ?: 0
                renderJobs(applyFilters())
                sheet.dismiss()
            }

            //clear all filters
            view.findViewById<TextView>(R.id.tvClearAllFilters).setOnClickListener {
                selectedTypes.clear()
                filterLocation = ""
                filterMinPay = 0
                cbFull.isChecked = false
                cbPart.isChecked = false
                cbRemote.isChecked = false
                etLocation.setText("")
                etMinPay.setText("")
                renderJobs(applyFilters())
            }

            //close
            view.findViewById<android.widget.ImageButton>(R.id.btnCloseFilterSheet).setOnClickListener { sheet.dismiss() }
            sheet.show()
        }

        //bottom navigation switching
        bottomNav.setOnItemSelectedListener { item ->
            if (item.itemId == R.id.nav_jobs) {
                return@setOnItemSelectedListener true
            }
            when (item.itemId) {
                R.id.nav_applications -> {
                    val intent = Intent(this, MyApplicationsActivity::class.java)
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

        //search - render again when the text changes
        etSearchJobs.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                renderJobs(applyFilters())
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }
        })

        //real-time listener
        conn.collection("tbl_job_listings")
            .addSnapshotListener { documents, exception ->
                if (exception != null) {
                    //connection problem
                    Toast.makeText(this, "Failed to load jobs: " + exception.message, Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }
                if (documents != null) {
                    //save all jobs for the filters
                    allJobs = documents.toList()
                    renderJobs(applyFilters())
                }
            }
    }
}