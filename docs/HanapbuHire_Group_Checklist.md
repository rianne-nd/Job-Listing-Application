# HanapbuHire — Group 10 Final Sprint Checklist (Dec 12 → Dec 20)

> Auth is NOW taught (Lab 4). The TODO stubs in Register/Login mark exactly where the code goes — copy the patterns from `Guides/AppDev_Kotlin_Reference_v2.md` §4.
> Submission: **Dec 20, 2026 11:59 PM** — PDF + APK + video in the shared Drive.

---

## 🔥 Dec 12–13 — Critical path (everything blocks on this)

### Edrianne (Firebase & Backend Lead)

- [ ] **RegisterActivity**: replace the TODO with the SignUp pattern — createUserWithEmailAndPassword → save tbl_users doc (doc id = Auth UID; user_id, name, email, resume_url, skills) → signOut → Login. (Reference v2 §4)

- [ ] **LoginActivity**: signInWithEmailAndPassword → Toast → JobsActivity; wrong password shows a Toast/message

- [ ] **MainActivity**: session redirect — auth.currentUser ? Jobs : Login, then finish()

- [ ] **ProfileActivity**: wire the Log Out button (auth.signOut → Login, finish)

- [ ] **Test the cycle**: register → logout → login → land on Jobs; wrong password handled


### Rick (Jobs Lead)

- [ ] **activity_job_item.xml**: the job card (title, company, location, salary — jobs-feed design)

- [ ] **JobsActivity**: addSnapshotListener + template inflate loop over tbl_job_listings (12 jobs should appear)

- [ ] Start **search**: EditText + Search button + contains() loop (Reference v2 §3.5 notes)


### Jade (Applications & Profile Lead)

- [ ] **ProfileActivity**: read own tbl_users doc — use `FirebaseAuth.getInstance().currentUser.uid` as the doc id (no more placeholder!)

- [ ] **EditProfileActivity**: save name, resume_url, skills (comma-separated → listOf)

- [ ] **JobDetailsActivity**: load one document by job_id (the list will pass it via intent extra)


---

## Dec 14–16 — Features

- [ ] Rick: **search** finish + **location filter** (location only) + **loading/empty/error states** on Jobs

- [ ] Jade: **Apply button** (write tbl_applications + copy job_title/company) + **duplicate block** + **My Applications** page + empty state

- [ ] Edrianne: **bottom navigation shell** (3 tabs, intent switching) + **security rules** (owner-only writes)

- [ ] Each page gets its wireframe styling (Hire Mobile Wireframes folder = the look to match)

- [ ] Integration test on emulator + one real phone; fix bugs


---

## Dec 17–18 — Ship preparation

- [ ] Edrianne: **keystore** + **signed APK** (Build → Generate Signed APK) + install test on a real phone

- [ ] Rick: **final PDF** — intro/background, collection screenshots, per-file code screenshots (Reference v2 has every file), app screenshots, contributions table

- [ ] Jade: **video script** + recording — all 3 members appear, each demos their own pages (5–8 min)

- [ ] Optional (ONLY if core is done): Google Sign-In (v2 §5) / image upload (v2 §6 — needs Storage billing decision)


---

## Dec 19 — Buffer

- [ ] Full flow test: register → login → browse → search → details → apply → my applications → profile → edit → logout

- [ ] Fix last bugs; freeze code; everyone confirms their report rows


---

## Dec 20 — Submit (before 11:59 PM)

- [ ] **PDF** complete per the brief: intro/background + collection screenshots + code screenshots per Kotlin file + app outputs + member contributions

- [ ] **APK** installs from the Drive link

- [ ] **Video** uploaded, all members participate

- [ ] Drive folder permissions correct for the instructor; confirmation screenshot in the group chat


---

## ⚠ Group decisions / verifications needed

1. **Verify real progress**: the app was still at skeleton stage on Dec 12 — each member confirms in `HanapbuHire_Task_Distribution.xlsx` what is actually done (statuses may be behind reality).

2. **Google Sign-In?** Optional, 4 extra dependencies, uses coroutines — only after core flows work. (v2 §5)

3. **Image upload?** Needs a Firebase **billing account** (card required; free tier is generous). The brief does not require images — skip if time is short. (v2 §6)

4. **Weekly reports 3–5** were due weekly — if any are missing, write them NOW (they are graded deliverables); the Week 2 format in this folder is the template.

---

## 🎨 UPDATE Dec 12/13 — Edrianne's layouts are imported

- All 11 layouts from `Finals Exam/Layout/` are now in the project (`res/layout/` + `res/menu/`), including `bottom_nav_menu`, `bottom_sheet_filter_jobs` (filter bottom sheet), `item_job` and a new `item_application` (created to match `activity_my_applications`).
- Class renames to match her files: `RegisterActivity` → **CreateAccountActivity**, `JobsActivity` → **JobsFeedActivity**; added **ResetPasswordActivity**. Manifest updated; the old register/jobs skeletons were removed.
- ⚠ Her layouts use **RecyclerViews** (`rvJobsFeed`, `rvApplications`) — GROUP DECISION: keep them (needs adapter code — more advanced) or swap for ScrollView + LinearLayout containers (pure class style). Also `activity_job_details.xml` was truncated and has been repaired (About body + Apply section completed — review it).
- Wiring targets are now Edrianne's ids: e.g. `etSignUpEmail`, `etLoginPassword`, `rvJobsFeed`, `etSearchJobs`, `btnApplyJob`, `etEditSkillsInput` — see the TODO comments in each activity.

---

## 🔥 FIREBASE CONSOLE CHECKLIST (Dec 13 — do this BEFORE wiring code)

1. [ ] **Firestore → Rules — CHECK FIRST!** The project was created Nov 9 in TEST MODE; test rules expire after 30 days (≈ Dec 9 — likely ALREADY EXPIRED). If expired, the app cannot read/write anything. Replace with the authenticated rules (paste-ready text in the chat / Reference v2 §4 notes). Firestore → Rules → paste → Publish.

2. [ ] **Authentication → Sign-in method → Email/Password ENABLED** (Lesson 4 step 1). Screenshot it for the report.

3. [ ] **google-services.json** in `app/` is the CURRENT download (re-download from Project settings if you changed anything, e.g. added fingerprints).

4. [ ] Collections: nothing to create — tbl_users, tbl_job_listings, tbl_applications exist (repaired Nov 22: 12 jobs, 4 demo users, 30 applications).

5. [ ] **Storage: SKIP unless the group votes yes** — needs a billing account (card). The brief does not require images; the unique feature is the Job Fit Indicator.

6. [ ] **Indexes: none needed** while queries stay class-simple (client-side filtering). If a query errors with 'requires an index', click the link the console shows.

7. [ ] After Auth wiring: **Authentication → Users** shows the registered accounts — screenshot for the PDF. Register 3 real accounts (one per member) for the demo video; note My Applications starts EMPTY for fresh accounts (expected — apply live during the demo).

8. [ ] Optional Google Sign-In: enable Google provider + add SHA-1/SHA-256 (`gradlew signingReport`) + re-download google-services.json + 4 gradle deps — ONLY after email/password + core app work.

---

## 💻 UPDATE Dec 13 — ALL 9 KT FILES IMPLEMENTED (teacher patterns + Edrianne's ids)

- Auth flow wired: session redirect (MainActivity), SignUp + SignIn + reset + logout — exactly the Lab 4 patterns (SignUp.kt/SignIn.kt), plus failure Toasts and finish() calls that the lab code lacked.
- Google Sign-In included: btnGoogle → Credential Manager code from the lesson, saveGoogleUser adapted to our tbl_users fields, opens JobsFeedActivity.
- Jobs feed: Display.kt pattern (addSnapshotListener + inflate item_job) into `llJobsFeed` — NOTE: the RecyclerViews were swapped for LinearLayout containers so the code stays 100% teacher-taught (group can revert to RecyclerView + adapter if preferred). Search works via a TextWatcher (small non-lesson addition). Bottom nav switches tabs with intents.
- Job details: get() loads the job, requirements show as chips + bullets, and the **Job Fit Indicator** (unique feature) compares your skills with the requirements (a `cardJobFit` section was inserted into her layout). Apply flow: duplicate check → tbl_applications record (Pending + serverTimestamp + copied job_title/company) → applied banner state.
- My Applications: filtered by your uid, count badge, empty state. Profile: reads your doc, skills as chips, logout. Edit Profile: loads + saves name/resume_url/skills (phone/bio fields left unwired — not in the schema).
- 🔥 STILL REQUIRED FROM THE GROUP: publish the authenticated Firestore rules (currently open `if true`!), Sync Gradle in Android Studio, build, and test the full flow. Push to GitHub only with Edrianne's OK.