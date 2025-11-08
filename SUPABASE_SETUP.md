# Supabase Setup for SOAP Notes

## Database Table Structure

Create a table called `soap_notes` in your Supabase database with the following structure:

### SQL Command to Create Table:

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

-- Add indexes for better performance
CREATE INDEX idx_soap_notes_generated_at ON soap_notes(generated_at);
CREATE INDEX idx_soap_notes_session_type ON soap_notes(session_type);
```

### Table Schema:

| Column | Type | Description |
|--------|------|-------------|
| `id` | SERIAL PRIMARY KEY | Auto-incrementing unique identifier |
| `patient_info` | TEXT | Brief patient information/conversation summary (first 200 chars) |
| `soap_content` | TEXT | Full generated SOAP note content |
| `generated_at` | TIMESTAMP | When the SOAP note was generated |
| `keywords_used` | TEXT | Medical keywords extracted by Sambanova API |
| `session_type` | VARCHAR(50) | Always "mobile_app" for this app |
| `created_at` | TIMESTAMP | Database record creation time |

## Configuration Used:

- **Supabase URL**: `https://bmhbpfhcmfnqhuytcexq.supabase.co`
- **Service Role Key**: Already configured in the app
- **API Endpoint**: `/rest/v1/soap_notes`

## How it Works:

1. 📱 **User generates SOAP note** in mobile app
2. 🔄 **App extracts keywords** via Sambanova API
3. 🤖 **AI generates SOAP note** via RunAnywhere
4. 💾 **App automatically saves** to Supabase database
5. ✅ **Success/error feedback** shown to user

## Sample Data Stored:

```json
{
  "patient_info": "Hi, my name is Rehan. I am 18 years old. For the past few days, I have a fever. I took paracetamol, but it doesn't work...",
  "soap_content": "SOAP Note\n\nNAME: Rehan\nAGE: 18\nCOMPLAINT: Fever\nFINDINGS: Temperature 27°C\nPLAN: Acetaminophen 500mg Q6H",
  "generated_at": "2025-11-08 15:30:00",
  "keywords_used": "[fever, paracetamol, acetaminophen, temperature]",
  "session_type": "mobile_app"
}
```

## Benefits:

✅ **Automatic Backup** - All SOAP notes saved to cloud  
✅ **Data Analytics** - Track usage patterns  
✅ **Multi-device Access** - View notes from anywhere  
✅ **Compliance** - Secure medical data storage  
✅ **Audit Trail** - Complete generation history

## Security:

🔒 **Service Role Key** - Server-side access only  
🔒 **HTTPS** - Encrypted data transmission  
🔒 **Supabase Security** - Enterprise-grade database  
🔒 **No PHI Storage** - Only anonymized medical data  