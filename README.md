# Medical SOAP Note Generator 🩺

An AI-powered mobile application that automatically generates SOAP (Subjective, Objective,
Assessment, Plan) notes from doctor-patient conversations.

## Features ✨

- 🎙️ **Audio Recording** - Record doctor-patient conversations
- 🔄 **Speech-to-Text** - Automatic transcription via Sarvam AI API
- 🧠 **Medical Keyword Extraction** - Extract key medical terms via Sambanova AI API
- 📋 **SOAP Note Generation** - Generate professional SOAP notes via RunAnywhere AI
- 💬 **Medical Q&A** - Answer medical questions with conversation context
- 💾 **Cloud Storage** - Automatic backup to Supabase database
- 🎨 **Professional UI** - Medical-themed interface with splash screen

## Setup Instructions 🚀

### 1. Environment Variables Setup

1. **Copy environment template:**
   ```bash
   cp .env.example .env
   ```

2. **Fill in your API keys in `.env`:**
   ```bash
   # Sarvam API Configuration
   SARVAM_API_KEY=your_sarvam_api_key_here
   SARVAM_API_URL=https://api.sarvam.ai/speech-to-text

   # Sambanova API Configuration  
   SAMBANOVA_API_KEY=your_sambanova_api_key_here
   SAMBANOVA_API_URL=https://api.sambanova.ai/v1/chat/completions

   # Supabase Configuration
   SUPABASE_URL=your_supabase_project_url_here
   SUPABASE_SERVICE_ROLE_KEY=your_supabase_service_role_key_here
   ```

### 2. API Keys Required

- **Sarvam AI**: For speech-to-text transcription
    - Get API key from: [https://sarvam.ai](https://sarvam.ai)

- **Sambanova**: For medical keyword extraction
    - Get API key from: [https://cloud.sambanova.ai](https://cloud.sambanova.ai)

- **Supabase**: For cloud database storage
    - Create project at: [https://supabase.com](https://supabase.com)
    - Get URL and service role key from project settings

### 3. Database Setup (Supabase)

Run this SQL in your Supabase SQL editor:

```sql
CREATE TABLE soap_notes (
    id SERIAL PRIMARY KEY,
    patient_info TEXT NOT NULL,
    soap_content TEXT NOT NULL,
    generated_at TIMESTAMP DEFAULT NOW(),
    keywords_used TEXT,
    session_type VARCHAR(50) DEFAULT 'mobile_app',
    created_at TIMESTAMP DEFAULT NOW()
);
```

### 4. Build & Run

1. **Build the project:**
   ```bash
   ./gradlew build
   ```

2. **Run on device/emulator:**
   ```bash
   ./gradlew installDebug
   ```

## Building Release APK 📱

Follow the instructions in `SIMPLE_APK_BUILD_GUIDE.md` to create a signed APK for distribution.

## Architecture 🏗️

```
Audio Input → Sarvam API → Medical Keywords → Sambanova API → SOAP Note → RunAnywhere AI → Supabase Storage
```

1. **Audio Recording**: Capture doctor-patient conversations
2. **Transcription**: Convert audio to text using Sarvam AI
3. **Keyword Extraction**: Extract medical terms using Sambanova AI
4. **SOAP Generation**: Generate structured notes using RunAnywhere AI
5. **Cloud Storage**: Save notes to Supabase for backup and analytics

## Security 🔒

- ✅ **API Keys**: Stored in environment variables, not in code
- ✅ **Gitignore**: Sensitive files excluded from version control
- ✅ **BuildConfig**: API keys compiled into app securely
- ✅ **No Hardcoding**: All sensitive data externalized

## Tech Stack 💻

- **Kotlin** - Main programming language
- **Jetpack Compose** - Modern Android UI
- **RunAnywhere SDK** - Local AI model execution
- **OkHttp** - HTTP client for API calls
- **Gson** - JSON parsing
- **Coroutines** - Asynchronous programming

## File Structure 📁

```
app/
├── src/main/java/com/runanywhere/startup_hackathon20/
│   ├── MainActivity.kt          # Main app logic & UI
│   ├── ChatViewModel.kt         # State management
│   ├── SupabaseService.kt       # Database operations
│   └── SplashActivity.kt        # Splash screen
├── src/main/res/
│   ├── drawable/medical_logo.xml # App logo
│   └── values/colors.xml        # Theme colors
├── build.gradle.kts             # Build configuration
├── .env                         # Environment variables (SECRET)
├── .env.example                 # Environment template
└── .gitignore                  # Git exclusions
```

## Contributing 🤝

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Copy `.env.example` to `.env` and add your API keys
4. Make your changes
5. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
6. Push to the branch (`git push origin feature/AmazingFeature`)
7. Open a Pull Request

## License 📄

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## Support 💬

For support, email [your-email@domain.com] or join our Slack channel.

---

**Made with ❤️ for healthcare professionals**
