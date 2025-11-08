# Simple APK Build Guide - Medical SOAP Generator

## ✅ Easy Method Using Android Studio

### Step 1: Build Signed APK

1. In Android Studio, go to **Build** → **Generate Signed Bundle/APK**
2. Select **APK** and click **Next**
3. Click **Create new...** to create a new keystore

### Step 2: Create Keystore

Fill in the keystore details:

- **Key store path**: Choose a location (e.g., `C:\Users\drips\medical_app_keystore.jks`)
- **Password**: Create a strong password (remember this!)
- **Confirm password**: Same password
- **Key alias**: `medical_app_key`
- **Key password**: Same as keystore password (easier)
- **Validity (years)**: 25
- **Certificate Information**:
    - First and Last Name: Your name
    - Organizational Unit: Your team/department
    - Organization: Your company
    - City or Locality: Your city
    - State or Province: Your state
    - Country Code (XX): US (or your country code)

### Step 3: Build Configuration

1. Select **release** build variant
2. Check both signature versions:
    - ✅ **V1 (Jar Signature)**
    - ✅ **V2 (Full APK Signature)**
3. Click **Finish**

### Step 4: Find Your APK

Android Studio will show the location when build completes:

```
app\build\outputs\apk\release\app-release.apk
```

## 🚀 Install APK

### On Your Phone:

1. Enable **Developer Options** and **USB Debugging**
2. Connect phone via USB
3. Use Android Studio to install: **Run** → **Run 'app'**

### Manual Installation:

1. Copy APK to your phone
2. Open file manager and tap the APK
3. Allow "Install from unknown sources" if prompted

## 📱 App Information

- **App Name**: Medical SOAP Generator
- **Package**: com.runanywhere.startup_hackathon20
- **Version**: 1.0.0
- **Size**: ~20-30MB (includes AI models)

## 🔒 Important Notes

- ⚠️ **BACKUP your keystore file** - You'll need it for app updates
- ⚠️ **Remember your passwords** - Write them down safely
- 📁 Keep keystore in a safe location outside project folder
- 🔐 Same keystore must be used for all future app updates

## 🎉 Your App Features

✅ Audio recording & transcription  
✅ Medical keyword extraction via Sambanova API  
✅ SOAP note generation with RunAnywhere AI  
✅ Medical Q&A chatbot with context  
✅ Professional medical UI

## 🐛 Troubleshooting

- **Build fails**: Try **Build** → **Clean Project** then rebuild
- **Signing fails**: Check keystore file exists and passwords are correct
- **Install fails**: Enable "Install from unknown sources" on phone