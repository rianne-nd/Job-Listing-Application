# 1CS6011 AppDev — Kotlin Reference v2 (compiled 2026-12-12, naming updated same day)

> Single reference for the HanapbuHire finals. Everything here is class work: simple, taught-style, student-explainable.
> NEW in v2: the Lesson 4 authentication pattern (as taught), optional Google Sign-In, optional Firebase Storage image upload, and ALL Kotlin files re-compiled (24 files, including the new auth lab files in EJP_HandsOn).
> NAMING RULE (Dec 12): group work — NO personal suffixes (the old ejp/puno habits are retired). Use the shared `hb` prefix on every id.
> Submission: Dec 20, 2026 11:59 PM — PDF + APK + video. Group 10: Edrianne John Puno, Rick Andrie Santos, Jade Anne Denise Ciar.

---

# Part A — Context and style rules

# 1. Final Exam Context

- Course: 1CS6011 Applications Development. Instructor: Inst. Rheaxena Gorres, MIT.
- Assigned application type: **Job Listings Application** (examples: LinkedIn, Indeed, Glassdoor).
- Stack: Kotlin + Android Studio + Cloud Firestore. Availability: Oct 14 – Dec 20, 2026.
- Deliverables (shared Google Drive): 1) PDF report (introduction/background, screenshots of collections and code per Kotlin file, screenshots of app outputs, list of members and contributions), 2) compiled APK, 3) video demo covering all features — every member participates.
- Evaluation criteria: Design, Functional Suitability, Performance Efficiency, Usability, Reliability (rubric: Excellent 15 / Very Good 12 / Good 8 / Fair 5).
- Reminders from the brief: keep the code recognizable — apply the structures practiced in class; no templates or ready-made apps; add one unique feature; be creative with app name, theme color, and processes.
- **Group 10 — app name: HanapbuHire.** Members: Edrianne John Puno, Rick Andrie Santos, Jade Anne Denise Ciar.
- Collections: tbl_users (user_id, name, email, resume_url, skills), tbl_job_listings (job_id, company_name, job_title, description, requirements array, location, salary), tbl_applications (application_id, user_id, job_id, application_status, applied_on).
- Current database state (repaired Nov 22): 12 distinct jobs, 4 demo users, 30 applications, 0 orphaned references.

# 2. Project Inventory

| Project | Package | Role |
| :--- | :--- | :--- |
| EJP_HandsOn | com.example.ejp_handson | Firebase create + real-time display + THE AUTH LAB FILES — primary style reference (old personal id suffixes kept here for history only) |
| PUNO_HandsOn | com.example.puno_handson | Create-only hands-on variant |
| MyApplication | com.example.myapplication | Midterms-era screens: intents, validation, all input widgets, lifecycle logging |
| JobListingApplication | com.example.joblistingapplication | **The finals project** — 8 activities registered; gradle already includes firebase-auth |

# 3. Coding Style Rules (the class style)

## 3.1 The exact Activity skeleton (copy for every new screen)

```kotlin
class XActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_x)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        // ... findViewById block, then listeners
    }
}
```

- One Activity per screen, extends AppCompatActivity; onCreate order fixed: super → enableEdgeToEdge() → setContentView → inset boilerplate → findViewById block → listeners.
- Everything is a local val inside onCreate; no class-level fields, no helper methods (except small local funs when a lesson uses them).
## 3.2 Naming conventions (UPDATED for group work — no personal suffixes)

- Ids: widget prefix + PascalCase with the SHARED app prefix. This is GROUP work — no personal suffixes anymore (the old `Ejp`/`Puno` habits from solo hands-ons are retired; EJP_HandsOn/MyApplication keep them only as historical examples). For HanapbuHire use the `hb` prefix on every id and keep it consistent: `hbEdtSearch`, `hbBtnApply`, `hbVlayout`, `hbTxtJobTitle`, `hbCardJob`.
- Widget prefixes: et_ (EditText), tv_/Txt (TextView), btn_ (Button), cb_ (CheckBox), sw_ (Switch), rg_ (RadioGroup), iv_/Img (ImageView), cl_ (ConstraintLayout), Vlayout (list container), Card (MaterialCardView).
- Layout files: activity_<screen>.xml; class matches the screen. Kotlin locals: camelCase mirroring the id or a plain domain word (`val search`, `val job`, `val email`).
- Firestore: finals schema uses the brief's names (tbl_users, tbl_job_listings, tbl_applications, snake_case fields like job_title, applied_on). Do NOT add personal suffixes to collection or field names.
## 3.3 Comment style

Lowercase, informal, one short step label per line above the code: //start firebase connection, //user input, //field to value, //display, //initialize layout inflater. Do NOT convert to doc-comments.

## 3.4 Firebase patterns (as taught)

**CREATE**:

```kotlin
//start firebase connection
val conn = FirebaseFirestore.getInstance()

ejpBtnPost.setOnClickListener {
    //user input
    val post = ejpEdtPost.text.toString()

    conn.collection("tbl_postsEJP").add(
        mapOf(
            //field to value
            "useridEJP" to "userid1",
            "contentEJP" to post,
            "nooflikesEJP" to 0,
            "createdateEJP" to FieldValue.serverTimestamp()
        )
    ).addOnSuccessListener {
        Toast.makeText(this, "Post Created", Toast.LENGTH_SHORT).show()
    }
}
```

(The ejp names above are the class example's own ids — in HanapbuHire the same shape becomes `hbBtnPost`, `hbEdtPost`, `hbVlayout`, and the brief's collection/field names.)

**DISPLAY (real-time)** — snapshot listener + inflated template loop (NOT a RecyclerView):

```kotlin
conn.collection("tbl_postsEJP")
    .addSnapshotListener { documents, exception ->
        if (documents != null) {
            ejpVlayout.removeAllViews()
            for (document in documents) {
                //initialize layout inflater
                val inflater = LayoutInflater.from(this)
                //call the template inflate("from what xml", "to what view", false)
                val template = inflater.inflate(R.layout.activity_post_template, ejpVlayout, false)
                //variable for each textview
                val ejpTxtContent = template.findViewById<TextView>(R.id.ejpTxtContent)
                //display
                ejpTxtContent.text = document.getString("contentEJP")
                ejpVlayout.addView(template)
            }
        }
    }
```

Accessors: getString, getLong(...).toString(), getTimestamp(...)?.toDate().

## 3.5 Validation, widgets, navigation, dates

- Read text: `val x = etName.text.toString()`; numbers: `toIntOrNull()` / `toFloatOrNull() ?: 0.0f`.
- Validation: if/else-if chain with `et.error = "..."`; `when (age) { in 0 .. 3 -> { } else -> { } }`; CheckBox/Switch `isChecked`; RadioGroup `checkedRadioButtonId` with `-1` check.
- Navigation: `val intent = Intent(this, Target::class.java)`; `putExtra` / `getStringExtra`; `finish()`.
- Dates: `SimpleDateFormat("MMM dd, yyyy", Locale.US)` + `Date()`; Firestore timestamps via `getTimestamp(...)?.toDate()` then `DateFormat.format("MMM dd, yyyy hh:mm:ss", date)`.
- Not used in class: ViewBinding, RecyclerView, data classes, ViewModel, coroutines, DI, Navigation Component. If something advanced is unavoidable, keep the class structures visible and comment it.

---

# Part B — NEW LESSONS (Lab 4: Authentication, and Image Upload)

## 4. Firebase Authentication — the class pattern (USE THIS NOW)

From the Lesson 4 guide (`google_authentication_steps.md` in this folder). The group's gradle already has `implementation("com.google.firebase:firebase-auth")`.


**REGISTER (SignUp pattern as taught)** — create the Auth account, save the user document with the UID as document id, sign out, redirect to Login:

```kotlin
//start Authentication connection
val auth = FirebaseAuth.getInstance()
val conn = FirebaseFirestore.getInstance()

btnSignup.setOnClickListener {
    //user input
    val name = edtName.text.toString()
    val email = edtEmail.text.toString()
    val password = edtPassword.text.toString()

    auth.createUserWithEmailAndPassword(email, password)
        .addOnSuccessListener { result ->
            //uid field
            val userid = result.user!!.uid

            //firestore query
            conn.collection("tbl_users").document(userid)
                .set(
                    mapOf(
                        //field to value
                        "user_id" to userid,
                        "name" to name,
                        "email" to email,
                        "resume_url" to "",
                        "skills" to listOf("")
                    )
                ).addOnSuccessListener {
                    //pop up notif
                    Toast.makeText(this, "Account Created Successfully", Toast.LENGTH_SHORT).show()
                    //logout
                    auth.signOut()
                    //redirect to login
                    val intent = Intent(this, LoginActivity::class.java)
                    startActivity(intent)
                }
        }
}
```

Adapted for HanapbuHire: `tbl_users` doc id = Auth UID, fields `user_id, name, email, resume_url, skills` (skills as a list; Edit Profile fills it later).

**LOGIN (SignIn pattern as taught)**:

```kotlin
//start authentication
val auth = FirebaseAuth.getInstance()

btnLogin.setOnClickListener {
    //user input
    val emailsi = edtEmail.text.toString()
    val passwordsi = edtPassword.text.toString()

    auth.signInWithEmailAndPassword(emailsi, passwordsi)
        .addOnSuccessListener {
            //pop up notification
            Toast.makeText(this, "Log in Successfully", Toast.LENGTH_SHORT).show()
            //transfer to jobs page
            val intent = Intent(this, JobsActivity::class.java)
            startActivity(intent)
        }
}
```

**SESSION REDIRECT (MainActivity)** — no visible UI, just decide where to go:

```kotlin
//check if a user is logged in
val user = auth.currentUser
if (user != null) {
    //already logged in - go to jobs
    val intent = Intent(this, JobsActivity::class.java)
    startActivity(intent)
} else {
    //not logged in - go to login
    val intent = Intent(this, LoginActivity::class.java)
    startActivity(intent)
}
finish()
```

**LOGOUT (Profile page button)**:

```kotlin
btnLogout.setOnClickListener {
    //logout
    auth.signOut()
    val intent = Intent(this, LoginActivity::class.java)
    startActivity(intent)
    finish()
}
```

**Console setup:** Firebase Console → Authentication → Sign-in method → Email/Password enabled; `google-services.json` up to date in `app/`. Optional Google provider setup: `.\gradlew signingReport` (JAVA_HOME = C:\Program Files\Android\Android Studio\jbr) → copy SHA-1 + SHA-256 → Firebase Project settings → re-download `google-services.json`.


Note: EJP_HandsOn now also contains the auth lab files (section below) — the group's own auth code as typed in class.

## 5. Google Sign-In (OPTIONAL — decide as a group)

Adds 'Sign in with Google' via the Credential Manager API. Dependencies:

```kotlin
implementation("androidx.credentials:credentials:1.3.0")
implementation("androidx.credentials:credentials-play-services-auth:1.3.0")
implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")
implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
```

Flow: enable Google provider + SHA fingerprints → `GetSignInWithGoogleOption` + `CredentialManager.getCredential` → `GoogleAuthProvider.getCredential(token, null)` → `auth.signInWithCredential(...)` → save the user with a transaction that only creates the doc if missing. Uses `lifecycleScope` coroutines — more advanced than class style. **Recommendation: ship email/password first.** Full steps: `google_authentication_steps.md`.

## 6. Image upload + display (OPTIONAL — needs a billing account)

From `kotlin_image_upload_and_display_steps.md`. Firebase Storage requires enabling a Billing Account in the Firebase console (free tier: 5 GB storage, 1 GB/day download, 20K uploads/day — a card is required for verification, nothing deducted within free limits). **Group decision needed.** Dependencies:

```kotlin
implementation("com.google.firebase:firebase-storage")
implementation("com.github.bumptech.glide:glide:4.16.0")
```

Core pattern:

```kotlin
//select image
val imagePicker = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
    if (uri != null) {
        selectedImage = uri
        imgPreview.setImageURI(uri)
        imgPreview.visibility = View.VISIBLE
    }
}
btnSelectImage.setOnClickListener { imagePicker.launch("image/*") }

//upload inside the button listener
val ref = storage.reference.child("post_images/" + user.uid + "/" + UUID.randomUUID())
val metadata = StorageMetadata.Builder().setContentType(type).build()
ref.putFile(uri, metadata).addOnSuccessListener {
    ref.downloadUrl.addOnSuccessListener { url ->
        //save the document with url.toString() as the image field
    }
}
```

Display in the item template loop (Glide):

```kotlin
val imgPost = template.findViewById<ImageView>(R.id.imgPost)
val imageUrl = document.getString("imageurl")
if (!imageUrl.isNullOrBlank()) {
    imgPost.visibility = View.VISIBLE
    Glide.with(this).load(imageUrl).into(imgPost)
} else {
    imgPost.visibility = View.GONE
}
```

---

# Part C — Current project setup (verbatim)

## 7. JobListingApplication app/build.gradle.kts (firebase-auth already added)

```kts
plugins {
    alias(libs.plugins.android.application)
    id("com.google.gms.google-services")
}

android {
    namespace = "com.example.joblistingapplication"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.joblistingapplication"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)

    // Firebase BoM and Database dependencies
    implementation(platform("com.google.firebase:firebase-bom:34.19.0"))
    implementation("com.google.firebase:firebase-analytics")
    implementation("com.google.firebase:firebase-firestore")
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-database")

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}
```

Optional additions per lesson: `firebase-storage` + Glide (section 6), or the 4 Credential Manager lines (section 5).

## 8. AndroidManifest.xml (all 8 activities registered)

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools">

    <application
        android:allowBackup="true"
        android:dataExtractionRules="@xml/data_extraction_rules"
        android:fullBackupContent="@xml/backup_rules"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.JobListingApplication">
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:windowSoftInputMode="adjustResize">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />

                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
        <activity
            android:name=".RegisterActivity"
            android:exported="false" />
        <activity
            android:name=".LoginActivity"
            android:exported="false" />
        <activity
            android:name=".JobsActivity"
            android:exported="false" />
        <activity
            android:name=".JobDetailsActivity"
            android:exported="false" />
        <activity
            android:name=".MyApplicationsActivity"
            android:exported="false" />
        <activity
            android:name=".ProfileActivity"
            android:exported="false" />
        <activity
            android:name=".EditProfileActivity"
            android:exported="false" />
    </application>

</manifest>
```
---

# Part D — ALL Kotlin source files (verbatim)

## EJP_HandsOn (5 files)

### EJP_HandsOn/app/src/main/java/com/example/ejp_handson/Display.kt

```kotlin
package com.example.ejp_handson

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.firestore.FirebaseFirestore
import android.text.format.DateFormat

class Display : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_display)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val ejpVlayout = findViewById<LinearLayout>(R.id.ejpVlayout)
        val ejpBtnCreatePost = findViewById<LinearLayout>(R.id.ejpBtnCreatePost)

        //start firebase connection
        val conn = FirebaseFirestore.getInstance()

        ejpBtnCreatePost.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
        }

        conn.collection("tbl_postsEJP")
            .addSnapshotListener { documents, exception ->
                if (documents != null) {
                    ejpVlayout.removeAllViews()

                    for (document in documents) {
                        //initialize layout inflater
                        val inflater = LayoutInflater.from(this)

                        //call the template inflate("from what xml", "to what view", false)
                        val template = inflater.inflate(R.layout.activity_post_template, ejpVlayout, false)

                        //variable for each textview
                        val ejpTxtContent = template.findViewById<TextView>(R.id.ejpTxtContent)
                        val ejpTxtUsername = template.findViewById<TextView>(R.id.ejpTxtUsername)
                        val ejpTxtComments = template.findViewById<TextView>(R.id.ejpTxtComments)
                        val ejpTxtLikes = template.findViewById<TextView>(R.id.ejpTxtLikes)
                        val ejpTxtDate = template.findViewById<TextView>(R.id.ejpTxtDate)

                        //display
                        ejpTxtContent.text = document.getString("contentEJP")
                        ejpTxtUsername.text = document.getString("useridEJP")
                        ejpTxtComments.text = document.getLong("nocommentsEJP").toString()
                        ejpTxtLikes.text = document.getLong("nooflikesEJP").toString()

                        //createdat (data type: timestamp)
                        val datetimestamp = document.getTimestamp("createdateEJP")
                        val converteddate = datetimestamp?.toDate()

                        if (converteddate != null) {
                            ejpTxtDate.text = DateFormat.format("MMM dd, yyyy \n hh:mm:ss", converteddate)
                        }

                        //display vertical layout to vertical layout
                        ejpVlayout.addView(template)
                    }
                }
            }
    }
}
```

### EJP_HandsOn/app/src/main/java/com/example/ejp_handson/MainActivity.kt

```kotlin
package com.example.ejp_handson

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val ejpEdtPost = findViewById<EditText>(R.id.ejpEdtPost)
        val ejpBtnPost = findViewById<Button>(R.id.ejpBtnPost)

        //start firebase connection
        val conn = FirebaseFirestore.getInstance()

        ejpBtnPost.setOnClickListener {
            //user input
            val post = ejpEdtPost.text.toString()

            conn.collection("tbl_postsEJP").add(
                mapOf(
                    //field to value
                    "useridEJP" to "userid1",
                    "contentEJP" to post,
                    "nooflikesEJP" to 0,
                    "nocommentsEJP" to 0,
                    "createdateEJP" to FieldValue.serverTimestamp()
                )
            ).addOnSuccessListener {
                Toast.makeText(this, "Post Created", Toast.LENGTH_SHORT).show()

                val intent = Intent(this, Display::class.java)
                startActivity(intent)
            }
        }
    }
}
```

### EJP_HandsOn/app/src/main/java/com/example/ejp_handson/PostTemplate.kt

```kotlin
package com.example.ejp_handson

import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PostTemplate : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_post_template)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val ejpTxtUsername = findViewById<TextView>(R.id.ejpTxtUsername)
        val ejpTxtContent = findViewById<TextView>(R.id.ejpTxtContent)
        val ejpTxtDate = findViewById<TextView>(R.id.ejpTxtDate)
        val ejpTxtLikes = findViewById<TextView>(R.id.ejpTxtLikes)
        val ejpTxtComments = findViewById<TextView>(R.id.ejpTxtComments)
        val dateFormat = SimpleDateFormat("MMM dd,\nyyyy", Locale.US)

        //sample data for the template preview
        ejpTxtUsername.text = "userid1"
        ejpTxtContent.text = "TextView"
        ejpTxtDate.text = dateFormat.format(Date())
        ejpTxtLikes.text = "0"
        ejpTxtComments.text = "0"
    }
}
```

### EJP_HandsOn/app/src/main/java/com/example/ejp_handson/SignIn.kt

```kotlin
package com.example.ejp_handson

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth

class SignIn : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_signin)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val email = findViewById<EditText>(R.id.ejpEtEmail)
        val password = findViewById<EditText>(R.id.ejpEtPassword)
        val ejpBtnLogin = findViewById<Button>(R.id.ejpBtnLogin)

        //start authentication
        val auth = FirebaseAuth.getInstance()

        ejpBtnLogin.setOnClickListener {
            //user input
            val emailsi = email.text.toString()
            val passwordsi = password.text.toString()

            auth.signInWithEmailAndPassword(emailsi, passwordsi)
                .addOnSuccessListener {

                    //pop up notification
                    Toast.makeText(this, "Log in Successfully",
                        Toast.LENGTH_SHORT).show()

                    //transfer to display
                    val intent = Intent(this, Display::class.java)
                    startActivity(intent)
                }
        }
    }
}
```

### EJP_HandsOn/app/src/main/java/com/example/ejp_handson/SignUp.kt

```kotlin
package com.example.ejp_handson

import android.content.Intent
import android.os.Bundle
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

class SignUp : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_signup)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val ejpName = findViewById<EditText>(R.id.ejpEtFullName)
        val ejpEmail = findViewById<EditText>(R.id.ejpEtEmail)
        val ejpContactNumber = findViewById<EditText>(R.id.ejpEtContactNumber)
        val ejpPassword = findViewById<EditText>(R.id.ejpEtPassword)
        val ejpConfirmPassword = findViewById<EditText>(R.id.ejpEtConfirmPassword)
        val ejpBtnSignUp = findViewById<Button>(R.id.ejpBtnSignUp)
        val ejpTvGoToSignIn = findViewById<TextView>(R.id.ejpTvGoToSignIn)

        //start the authentication
        val auth = FirebaseAuth.getInstance()
        val conn = FirebaseFirestore.getInstance()

        ejpBtnSignUp.setOnClickListener {
            // user input
            val email = ejpEmail.text.toString()
            val password = ejpPassword.text.toString()
            val fullname = ejpName.text.toString()
            val contact = ejpContactNumber.text.toString()

            auth.createUserWithEmailAndPassword(email,password)
                .addOnSuccessListener {
                    result ->
                    //uid field from created account
                    val uid = result.user!!.uid

                    conn.collection("ejp_tbl_users").document(uid).set(
                        mapOf(
                            //field to value
                            "fullname" to fullname,
                            "contact" to contact,
                            "email" to email,
                            "role" to "User"
                        )
                    ).addOnSuccessListener {
                        // pop up notification
                        Toast.makeText(this, "Account created Succesffuly",
                            Toast.LENGTH_SHORT).show()

                        //logout
                        auth.signOut()

                        val intent = Intent(this, SignIn::class.java)
                        startActivity(intent)

                    }
                }
        }


    }
}
```

## JobListingApplication (8 files)

### JobListingApplication/app/src/main/java/com/example/joblistingapplication/EditProfileActivity.kt

```kotlin
package com.example.joblistingapplication

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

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

        //save name, resume_url and skills back to tbl_users (finals lab create pattern)
    }
}
```

### JobListingApplication/app/src/main/java/com/example/joblistingapplication/JobDetailsActivity.kt

```kotlin
package com.example.joblistingapplication

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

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

        //read the job_id extra, load the document, add the apply button (week 3)
    }
}
```

### JobListingApplication/app/src/main/java/com/example/joblistingapplication/JobsActivity.kt

```kotlin
package com.example.joblistingapplication

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class JobsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_jobs)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        //display tbl_job_listings with addSnapshotListener and the card template (finals lab display pattern)
    }
}
```

### JobListingApplication/app/src/main/java/com/example/joblistingapplication/LoginActivity.kt

```kotlin
package com.example.joblistingapplication

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        //sign in with Firebase Authentication once it is taught; forgot password sends a reset email
    }
}
```

### JobListingApplication/app/src/main/java/com/example/joblistingapplication/MainActivity.kt

```kotlin
package com.example.joblistingapplication

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}
```

### JobListingApplication/app/src/main/java/com/example/joblistingapplication/MyApplicationsActivity.kt

```kotlin
package com.example.joblistingapplication

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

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

        //list the current user's applications from tbl_applications (week 4)
    }
}
```

### JobListingApplication/app/src/main/java/com/example/joblistingapplication/ProfileActivity.kt

```kotlin
package com.example.joblistingapplication

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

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

        //read the current user's document from tbl_users; use a currentUserId placeholder until authentication is taught
    }
}
```

### JobListingApplication/app/src/main/java/com/example/joblistingapplication/RegisterActivity.kt

```kotlin
package com.example.joblistingapplication

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class RegisterActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_register)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        //create the account with Firebase Authentication once it is taught, then save the user to tbl_users using the auth uid
    }
}
```

## MyApplication (10 files)

### MyApplication/app/src/main/java/com/example/myapplication/AgeVerificationActivity.kt

```kotlin
package com.example.myapplication

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.textfield.TextInputEditText

class AgeVerificationActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_age_vereification)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val etAgeEjp = findViewById<TextInputEditText>(R.id.et_ageEjp)
        val tvAgeResultEjp = findViewById<TextView>(R.id.tv_ageResultEjp)
        val btnVerifyEjp = findViewById<Button>(R.id.btn_verifyEjp)

        btnVerifyEjp.setOnClickListener {
            val ageInput = etAgeEjp.text.toString()
            val age = ageInput.toIntOrNull()

            if (ageInput.isEmpty()){
                etAgeEjp.error = "Input is Required"
            } else if(ageInput.toIntOrNull() == null){
                etAgeEjp.error = "Please input a number"
            }else if(ageInput.length < 2){
                etAgeEjp.error = "Please enter atleast 2 digits"
            }else {
                val age = ageInput.toIntOrNull() ?: 0

                when(age){
                    in 0 .. 3 -> {
                        tvAgeResultEjp.text = "Infant"
                    }
                    in 13 .. 19 -> {
                        tvAgeResultEjp.text = "Teen"
                    }
                    20 -> {
                        tvAgeResultEjp.text = "Adult"
                    }

                    else ->  {
                        tvAgeResultEjp.text = "Invalid Age"
                    }
                }
            }
        }
    }
}
```

### MyApplication/app/src/main/java/com/example/myapplication/CalculatorActivity.kt

```kotlin
package com.example.myapplication

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.textfield.TextInputEditText

class CalculatorActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_calcultator)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val et_num1Ejp = findViewById<TextInputEditText>(R.id.et_num1Ejp)
        val et_num2Ejp = findViewById<TextInputEditText>(R.id.et_num2Ejp)

        val btn_addEjp = findViewById<Button>(R.id.btn_addEjp)
        val btn_subEjp = findViewById<Button>(R.id.btn_subEjp)
        val btn_mulEjp = findViewById<Button>(R.id.btn_mulEjp)
        val btn_divEjp = findViewById<Button>(R.id.btn_divEjp)

        val tv_resultEjp = findViewById<TextView>(R.id.tv_resultEjp)

        btn_addEjp.setOnClickListener {
            val num1 = et_num1Ejp.text.toString().toFloatOrNull() ?: 0.0f
            val num2 = et_num2Ejp.text.toString().toFloatOrNull() ?: 0.0f
            val sum = num1 + num2

            tv_resultEjp.text = sum.toString()
        }

        btn_subEjp.setOnClickListener {
            val num1 = et_num1Ejp.text.toString().toFloatOrNull() ?: 0.0f
            val num2 = et_num2Ejp.text.toString().toFloatOrNull() ?: 0.0f
            val difference = num1 - num2

            tv_resultEjp.text = difference.toString()
        }

        btn_mulEjp.setOnClickListener {
            val num1 = et_num1Ejp.text.toString().toFloatOrNull() ?: 0.0f
            val num2 = et_num2Ejp.text.toString().toFloatOrNull() ?: 0.0f
            val product = num1 * num2

            tv_resultEjp.text = product.toString()
        }

        btn_divEjp.setOnClickListener {
            val num1 = et_num1Ejp.text.toString().toFloatOrNull() ?: 0.0f
            val num2 = et_num2Ejp.text.toString().toFloatOrNull() ?: 0.0f

            if (num2 == 0.0f) {
                tv_resultEjp.text = "Cannot divide by zero"
            } else {
                val quotient = num1 / num2
                tv_resultEjp.text = quotient.toString()
            }
        }


    }
}
```

### MyApplication/app/src/main/java/com/example/myapplication/CartActivity.kt

```kotlin
package com.example.myapplication

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class CartActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_cart)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.ejp_constraintLayout)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}
```

### MyApplication/app/src/main/java/com/example/myapplication/CartActivity1.kt

```kotlin
package com.example.myapplication

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class CartActivity1 : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_cart1)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}
```

### MyApplication/app/src/main/java/com/example/myapplication/MainActivity.kt

```kotlin
package com.example.myapplication

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}
```

### MyApplication/app/src/main/java/com/example/myapplication/OptionsActivity.kt

```kotlin
package com.example.myapplication

import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Switch
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class OptionsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_options)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val cbGiftWrapEjp = findViewById<CheckBox>(R.id.cb_giftWrapEjp)
        val swContactlessEjp = findViewById<Switch>(R.id.sw_contactlessEjp)
        val rgDeliveryEjp = findViewById<RadioGroup>(R.id.rg_deliveryEjp)
        val tvGiftWrapSummaryEjp = findViewById<TextView>(R.id.tv_giftWrapSummaryEjp)
        val tvContactlessDeliverySummaryEjp = findViewById<TextView>(R.id.tv_contactlessDeliverySummaryEjp)
        val tvDeeliveryTypeSummaryEjp = findViewById<TextView>(R.id.tv_deeliveryTypeSummaryEjp)
        val btnConfirmEjp = findViewById<Button>(R.id.btn_confirmEjp)


        btnConfirmEjp.setOnClickListener {
            var giftWrap = ""
            if (cbGiftWrapEjp.isChecked) {
                giftWrap = "Add Gift Wrap: Yes"
            } else {
                giftWrap = "Add Gift Wrap: No"
            }
            tvGiftWrapSummaryEjp.text = giftWrap

            var contactless = ""
            if (swContactlessEjp.isChecked) {
                contactless = "Contactless Delivery: Yes"
            } else {
                contactless = "Contactless Delivery: No"
            }
            tvContactlessDeliverySummaryEjp.text = contactless

            val rbID = rgDeliveryEjp.checkedRadioButtonId
            var deliveryType = ""

            if (rbID == -1) {
                deliveryType = "Delivery option: None selected"
            } else {
                val rbChosenDelivery = findViewById<RadioButton>(rbID)
                deliveryType = "Delivery option: ${rbChosenDelivery.text}"
            }
            tvDeeliveryTypeSummaryEjp.text = deliveryType
        }
    }
}
```

### MyApplication/app/src/main/java/com/example/myapplication/ProfileActivity.kt

```kotlin
package com.example.myapplication

import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class ProfileActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_profile)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.cl_profileEjp)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val name = intent.getStringExtra("name")
        val email = intent.getStringExtra("email")
        val phone = intent.getStringExtra("phone")

        findViewById<TextView>(R.id.tv_profileNameEjp).text = name
        findViewById<TextView>(R.id.tv_nameValueEjp).text = name
        findViewById<TextView>(R.id.tv_emailValueEjp).text = email
        findViewById<TextView>(R.id.tv_phoneValueEjp).text = phone
    }
}
```

### MyApplication/app/src/main/java/com/example/myapplication/SignUpActivity.kt

```kotlin
package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.textfield.TextInputEditText

class SignUpActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_sign_up)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.cl_signupEjp)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val etName = findViewById<TextInputEditText>(R.id.et_nameEjp)
        val etEmail = findViewById<TextInputEditText>(R.id.et_emailEjp)
        val etPhone = findViewById<TextInputEditText>(R.id.et_phoneEjp)
        val btnSignUp = findViewById<Button>(R.id.btn_signupEjp)
        val btnBack = findViewById<ImageView>(R.id.iv_backEjp)

        btnBack.setOnClickListener {
            finish()
        }

        btnSignUp.setOnClickListener {
            val name = etName.text.toString()
            val email = etEmail.text.toString()
            val phone = etPhone.text.toString()

            val intent = Intent(this, ProfileActivity::class.java)
            intent.putExtra("name", name)
            intent.putExtra("email", email)
            intent.putExtra("phone", phone)
            startActivity(intent)
        }
    }
}
```

### MyApplication/app/src/main/java/com/example/myapplication/WelcomeActivity.kt

```kotlin
package com.example.myapplication

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class WelcomeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_welcome)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}
```

### MyApplication/app/src/main/java/com/example/myapplication/ejpHandsOn.kt

```kotlin
package com.example.myapplication

import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class ejpHandsOn : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_ejp_hands_on)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        Log.d("Phase", "The application is onCreate phase - Initialize and set up")
    }

    override fun onStart() {
        super.onStart()
        Log.d("Phase", "The application is onStart phase - Visible UI but not yet interactive")
    }

    override fun onRestart() {
        super.onRestart()
        Log.d("Phase", "The application is onRestart phase - Restarting after being stopped")
    }

    override fun onResume() {
        super.onResume()
        Log.d("Phase", "The application is onResume phase - Running and interactive")
    }

    override fun onPause() {
        super.onPause()
        Log.d("Phase", "The application is onPause phase - User is leaving but the ui is partially visible")
    }

    override fun onStop() {
        super.onStop()
        Log.d("Phase", "The application is onStop phase - User already left but still running in the background")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("Phase", "The application is onDestroy phase - The app is already terminated")
    }

}
```

## PUNO_HandsOn (1 files)

### PUNO_HandsOn/app/src/main/java/com/example/puno_handson/MainActivity.kt

```kotlin
package com.example.puno_handson

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.*
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val ejpEdtPost = findViewById<EditText>(R.id.ejpEdtPost)
        val ejpBtnPost = findViewById<Button>(R.id.ejpBtnPost)

        //startfireebaseconnection

        val conn = FirebaseFirestore.getInstance()

        ejpBtnPost.setOnClickListener {
            //user input
            val post = ejpEdtPost.text.toString()

            conn.collection("tbl_postsEjt").add(
                mapOf(
                    //field to value
                    "useridEjt" to "userid1",
                    "contentEjt" to post,
                    "nooflikesEjt" to 0,
                    "createdateEjt" to FieldValue.serverTimestamp()
                )
            ).addOnSuccessListener {
                Toast.makeText(this, "Post Created", Toast.LENGTH_SHORT).show()
            }
        }

    }
}
```

End of Reference v2. Re-compile whenever the code changes.