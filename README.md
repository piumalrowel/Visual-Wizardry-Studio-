# Holy Bible – Sinhala & English

<p align="center">
  <img src="docs/assets/app_icon_fg.jpg" alt="Holy Bible Logo" width="120" />
</p>

**Holy Bible – Sinhala & English** is a native Android (Kotlin + Jetpack Compose) digital Bible reading application designed to help people read, study, and understand God's Word completely offline in **Sinhala (SROV)** and **English (KJV)**.

> **Package ID:** `com.aistudio.holybible.qrzvkm`  
> **Minimum Android:** Android 7.0+ (API 24 — supports Android 8.0 and newer)  
> **Repository Name:** `holy-bible-sinhala-english`

---

## Key Features

- **Sinhala & English Bible Support:** Separate, authentic **Sinhala Old Version (SROV)** (31,087 verses) and **English King James Version (KJV)** (31,102 verses) across all **66 books** (39 Old Testament, 27 New Testament).
- **100% Offline Reading:** Complete Bible databases (`bible_kjv.bin` and `bible_si.bin`) and all stories are bundled inside the APK with Room SQLite storage for bookmarks, favorites, highlights, and reading history.
- **JESUS CHRIST – යේසුස් වහන්සේ:** Dedicated bilingual section covering 10 categories:
  1. Birth of Jesus Christ – යේසුස් වහන්සේගේ උපත
  2. Childhood of Jesus – ළමා කාලය
  3. Teachings of Jesus – යේසුස් වහන්සේගේ ඉගැන්වීම්
  4. Miracles of Jesus – හාස්කම්
  5. Parables of Jesus – උපමා කතා
  6. Disciples of Jesus – ගෝලයන්
  7. Crucifixion of Jesus – කුරුසියේ මරණය
  8. Resurrection of Jesus – නැවත නැඟිටීම
  9. Ascension of Jesus – ස්වර්ගාරෝහණය
  10. Second Coming – දෙවන පැමිණීම පිළිබඳ බයිබල් ඉගැන්වීම්
- **Words of Jesus:** Topical sayings across **Love, Forgiveness, Faith, Prayer, Peace, Hope, Compassion, and Eternal Life** with exact Bible references.
- **Audio Bible:** Streaming chapter audio playback with progress bar, speed control, and chapter switching.
- **Daily Devotional & Reading Plans:** Daily scripture, reflection, prayer, inspirational messages, and guided multi-day reading plans.
- **Study & Personalization:** Verse keyword/reference search, color highlights, bookmarks, favorites, copy/share, adjustable font size, Dark Navy & Gold / Warm Parchment Light themes, and optional Google Cloud Sync via Firebase.
- **In-App APK Update Page & GitHub Pages Download Site:** Dark Navy & Gold download pages (`DownloadScreen.kt` & `docs/index.html`) wired directly to GitHub Releases.

---

## Screenshots & Visual Showcase

| Home & Bilingual Reader | JESUS CHRIST – යේසුස් වහන්සේ | Jesus Christ Bible Stories | Daily Devotional & Audio |
| :---: | :---: | :---: | :---: |
| ![Home Artwork](docs/assets/img_home_hero.jpg) | ![Jesus Hero Artwork](docs/assets/img_jesus_hero.jpg) | ![Stories Artwork](docs/assets/img_jesus_stories.jpg) | ![Devotional Artwork](docs/assets/img_devotional_banner.jpg) |

---

## Latest Release & Direct APK Download Link

- **Direct APK Download (Always Latest):** `https://github.com/<YOUR_GITHUB_USERNAME>/holy-bible-sinhala-english/releases/latest/download/HolyBible-Sinhala-English-latest.apk`
- **Latest GitHub Release Page:** `https://github.com/<YOUR_GITHUB_USERNAME>/holy-bible-sinhala-english/releases/latest`
- **All Versions Archive:** `https://github.com/<YOUR_GITHUB_USERNAME>/holy-bible-sinhala-english/releases`
- **GitHub Pages Download Page:** `https://<YOUR_GITHUB_USERNAME>.github.io/holy-bible-sinhala-english/`

*(Replace `<YOUR_GITHUB_USERNAME>` with your GitHub username — or set `github_repo_owner` in `app/src/main/res/values/strings.xml` — after creating the repository and publishing your first release tag `v1.1.0`.)*

---

## Android APK Installation Instructions

1. Download the signed `.apk` file (`HolyBible-Sinhala-English-v<version>.apk`) from the **GitHub Releases** page above.
2. Open the `.apk` file from your browser downloads or Android **Files** app.
3. If Android asks for permission, tap **Settings** and enable **Allow from this source**.
4. Tap **Install**, then launch **Holy Bible** — all 66 books work immediately offline.

---

## Build & Release on GitHub Without a PC (Mobile / Browser Setup)

This project includes `.github/workflows/android-build.yml` so GitHub Actions builds, signs, verifies, and publishes installable Release APKs automatically in the cloud.

### Step 1: Create the GitHub Repository
1. Open GitHub on your mobile browser or the GitHub Mobile app and create a repository named **`holy-bible-sinhala-english`**.
2. Upload/push all project files from your export ZIP (never commit `.jks`, `.keystore`, or `.env` files — `.gitignore` already excludes them).

### Step 2: Generate a Release Signing Keystore & Add GitHub Secrets
Android requires every release APK to be digitally signed with a private keystore. Never commit the keystore file into git.

Run these commands in **Termux (on Android)** or **GitHub Codespaces** (in your mobile browser):

```bash
keytool -genkeypair -v \
  -keystore my-upload-key.jks \
  -alias upload \
  -keyalg RSA -keysize 2048 -validity 10000

base64 -w 0 my-upload-key.jks > keystore.base64.txt
```
*(Copy the contents of `keystore.base64.txt`, then delete both temporary files after adding the secrets.)*

In your GitHub repository go to **Settings → Secrets and variables → Actions → New repository secret** and add:

| Secret Name | Value |
| :--- | :--- |
| `ANDROID_KEYSTORE_BASE64` | Base64 string of `my-upload-key.jks` (must contain key alias `upload`) |
| `STORE_PASSWORD` | Keystore password you chose |
| `KEY_PASSWORD` | Key password for alias `upload` |

*(Optional: If using your own Firebase project, add `GOOGLE_SERVICES_JSON_BASE64` with base64 of your `app/google-services.json`.)*

### Step 3: Build & Publish an APK Release from Your Phone
- **Option A — Tag a Release (Automatic GitHub Release):**
  In GitHub web/mobile, go to **Releases → Draft a new release**, enter tag **`v1.1.0`**, and tap **Publish release** (or trigger the workflow with `create_release = true`). GitHub Actions automatically builds the signed APK, verifies it with `apksigner`, attaches it to the release, and preserves all older versions.
- **Option B — Manual Build (Actions Artifact):**
  Go to **Actions → Android Release APK & GitHub Release → Run workflow**, optionally enter a version, and tap **Run workflow**. Download the APK from the workflow's **Artifacts** section or publish it directly as a GitHub Release.

### Step 4: Enable the GitHub Pages Download Site
1. Go to **Settings → Pages** in your repository.
2. Under **Build and deployment**, set **Source** to **Deploy from a branch**, select **`main`** and folder **`/docs`**, and click **Save**.
3. Your Dark Navy & Gold download site will go live at `https://<YOUR_GITHUB_USERNAME>.github.io/holy-bible-sinhala-english/` and automatically fetch the latest APK version and file size from GitHub Releases.

---

## Security & APK Signature Requirements

- Release builds use `signingConfigs.release` reading `KEYSTORE_PATH`, `STORE_PASSWORD`, and `KEY_PASSWORD` strictly from environment variables / GitHub Secrets.
- Signing keys (`.jks`, `.keystore`, `.keystore.base64`) and `.env` files are excluded via `.gitignore` and removed from the GitHub runner immediately after each build.
- Never lose `my-upload-key.jks` or change its alias (`upload`): Android refuses to install an update over an existing APK if the signing certificate changes.
- Every release APK is verified with Android SDK `apksigner verify` and accompanied by a `.sha256` checksum file.

---

## Developer Information

**Created & Designed by:**  
Visual Wizardry Studio

**Copyright:**  
© Visual Wizardry Studio

*A digital Bible reading application designed to help people read, study and understand God's Word in Sinhala and English.*
