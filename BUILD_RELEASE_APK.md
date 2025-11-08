# Build Signed APK - Medical SOAP Generator

## Prerequisites ✅

- Android Studio installed
- Project building successfully
- Generated keystore file

## Step-by-Step Instructions

### 1. Generate Keystore (One-time setup)

```powershell
keytool -genkey -v -keystore medical_app_keystore.jks -keyalg RSA -keysize 2048 -validity 10000 -alias medical_app_key
```

**Fill in when prompted:**

- Keystore password: (create strong password)
- First and last name: Your name
- Organizational unit: Your organization
- Organization: Your company/project
- City/Locality: Your city
- State/Province: Your state
- Country code: US (or your country)
- Key password: (same as keystore or different)

### 2. Create keystore.properties file

1. Copy `keystore.properties.template` to `keystore.properties`
2. Fill in your actual values:

```
storePassword=your_actual_keystore_password
keyPassword=your_actual_key_password
keyAlias=medical_app_key
storeFile=../medical_app_keystore.jks
```

### 3. Build Signed APK

#### Option A: Android Studio GUI

1. **Build** → **Generate Signed Bundle/APK**
2. Select **APK**
3. Choose your existing keystore file
4. Enter passwords
5. Select **release** build variant
6. Check **V1 (Jar Signature)** and **V2 (Full APK Signature)**
7. Click **Finish**

#### Option B: Command Line

```powershell
# Navigate to project directory
cd C:\Users\drips\Hackss

# Build signed APK
.\gradlew assembleRelease
```

### 4. Locate Your APK

**APK Location:**

```
app\build\outputs\apk\release\app-release.apk
```

### 5. Install on Device

```powershell
# Enable Developer Options & USB Debugging on your phone
# Connect phone via USB
adb install app\build\outputs\apk\release\app-release.apk
```

## File Structure

```
Hackss/
├── medical_app_keystore.jks     # Your keystore (BACKUP THIS!)
├── keystore.properties          # Your signing config (DON'T COMMIT)
├── keystore.properties.template # Template file
└── app/
    └── build/outputs/apk/release/
        └── app-release.apk      # Your signed APK
```

## Important Security Notes 🔒

- ⚠️ **NEVER commit keystore.properties to Git**
- ⚠️ **BACKUP your keystore file safely**
- ⚠️ **Remember your passwords** (write them down)
- 🔐 Keystore is needed for ALL future app updates

## App Information

- **Package**: `com.runanywhere.startup_hackathon20`
- **Version**: 1.0.0 (Build 1)
- **Name**: Medical SOAP Generator
- **Features**:
    - Audio recording & transcription
    - Medical keyword extraction
    - SOAP note generation
    - AI-powered medical Q&A

## Troubleshooting

- **"Keystore not found"**: Check file path in keystore.properties
- **"Wrong password"**: Verify passwords in keystore.properties
- **Build fails**: Run `.\gradlew clean` then `.\gradlew assembleRelease`