# Generate Keystore for APK Signing

## Option 1: Using Android Studio (Recommended)

1. In Android Studio, go to **Build** → **Generate Signed Bundle/APK**
2. Select **APK** and click **Next**
3. Click **Create new...** to create a new keystore
4. Fill in the details:
    - **Key store path**: Choose location (e.g., `C:\Users\drips\medical_app_keystore.jks`)
    - **Password**: Create a strong password
    - **Key alias**: `medical_app_key`
    - **Key password**: Same or different password
    - **Validity (years)**: 25 (recommended)
    - **Certificate details**: Fill your information

## Option 2: Using Command Line

Open PowerShell in your project directory and run:

```powershell
keytool -genkey -v -keystore medical_app_keystore.jks -keyalg RSA -keysize 2048 -validity 10000 -alias medical_app_key
```

Follow the prompts to enter:

- Keystore password
- Your name and organization details
- Key password (can be same as keystore password)

## Important Notes:

- ⚠️ **BACKUP YOUR KEYSTORE FILE** - You'll need it for all future app updates
- ⚠️ **REMEMBER YOUR PASSWORDS** - Write them down securely
- 📁 Keep the keystore file in a safe location outside your project folder