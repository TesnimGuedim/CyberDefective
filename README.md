# 🔍 CyberDetective

> A gamified Android application for cybersecurity awareness in schools

![Android](https://img.shields.io/badge/Platform-Android-green?logo=android)
![Kotlin](https://img.shields.io/badge/Language-Kotlin-purple?logo=kotlin)
![Firebase](https://img.shields.io/badge/Backend-Firebase-orange?logo=firebase)
![Architecture](https://img.shields.io/badge/Architecture-MVVM-blue)
![Status](https://img.shields.io/badge/Status-PFE%202025--2026-cyan)

---

## 📱 About

**CyberDetective** is an Android mobile app that turns students into cyber detectives.
Instead of boring theory classes, students solve real-world-inspired cybersecurity cases —
analyzing fake phishing emails, suspicious social media profiles, and shady chat messages —
to learn how to protect themselves online.

Built as a **Projet de Fin d'Études (PFE)** — 2025/2026.

---

## ✨ Features

### 🕵️ Mission System
- Story-based cybersecurity cases (Phishing, Social Engineering, Data Privacy, Password Security)
- Each case includes a narrative story, 3 evidence clues (email / chat / text), and 4 MCQ questions
- Detailed explanations for every answer

### 🎮 Gamification
- XP points and level progression (20 levels)
- 7 detective ranks: Rookie Detective → Legendary Cyber Hero
- Coins rewarded per mission
- 10 unlockable badges (First Case, Phishing Pro, Perfect Score, Legend...)

### 🤖 CYRA — AI Assistant
- Built-in chatbot available during any mission
- Context-aware: knows which cybersecurity topic the student is on
- Provides hints, tips, and encouragement
- Teachers can extend CYRA's knowledge with custom Q&A pairs

### 👩‍🏫 Teacher Dashboard
- Create custom missions and cases
- Manage lessons and glossary content
- Train CYRA with new knowledge
- Two separate app flows: Student UI / Teacher UI

### 📚 Learning Module
- 8 ordered cybersecurity lessons (Phishing, Password Security, VPN, Encryption...)
- Glossary of 15+ cybersecurity terms with real-world examples

---

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin |
| Platform | Android (API 24+) |
| Architecture | MVVM + Navigation Component |
| Backend | Firebase Authentication + Cloud Firestore |
| UI | Material Design 3 |
| IDE | Android Studio |

---

## 🗂️ Project Structure
app/
├── ui/
│   ├── auth/          # Login, Signup, Splash
│   ├── home/          # Home screen
│   ├── mission/       # Story, Clues, Questions, Result
│   ├── casemap/       # Visual case map
│   ├── cyra/          # CYRA chatbot dialog
│   ├── learning/      # Lessons & Glossary
│   ├── profile/       # User profile, badges, stats
│   └── teacher/       # Teacher dashboard & mission creation
├── data/
│   ├── model/         # Case, User, Badge, Lesson, Clue, Question
│   └── repository/    # UserRepository, CaseRepository, CyraRepository
├── MainActivity.kt
└── TeacherMainActivity.kt

---

## 🚀 Getting Started

### Prerequisites
- Android Studio (latest version)
- Android device or emulator (API 24+)
- A Firebase project

### Setup

1. **Clone the repository**
```bash
   git clone https://github.com/TesnimGuedim/CyberDefective.git
   cd CyberDefective
```

2. **Connect Firebase**
   - Create a project at [firebase.google.com](https://firebase.google.com)
   - Add an Android app with package name `com.cyberdetective.app`
   - Download `google-services.json` and place it in `app/`
   - Enable **Authentication** (Email/Password) and **Firestore**

3. **Run the app**
   - Open in Android Studio
   - Sync Gradle
   - Run on emulator or device

---

## 📸 Screenshots

> *(Add your screenshots here after taking them from the app)*

| Home | Mission | CYRA | Profile |
|------|---------|------|---------|
| ![](#) | ![](#) | ![](#) | ![](#) |

---

## 🎓 Academic Context

- **Type:** Projet de Fin d'Études (PFE)
- **Field:** Computer Science / Mobile Development
- **Topic:** Gamified cybersecurity education for school students
- **Year:** 2025 – 2026
- **Developer:** Tesnim Guedim

---

## 📄 License

This project was developed for academic purposes.

