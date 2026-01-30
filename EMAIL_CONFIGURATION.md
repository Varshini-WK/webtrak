# Email Configuration for Notification Service

## Step 3: Configure Email Password

The notification service uses Gmail SMTP to send emails. You need to configure the email password.

## Option 1: Using Environment Variable (RECOMMENDED - Most Secure)

This is the recommended approach as it keeps passwords out of your code.

### For Windows (PowerShell):

1. **Set environment variable for current session**:
   ```powershell
   $env:MAIL_PASSWORD="your-actual-email-password"
   ```

2. **Set environment variable permanently**:
   ```powershell
   [System.Environment]::SetEnvironmentVariable('MAIL_PASSWORD', 'your-actual-email-password', 'User')
   ```

3. **Verify it's set**:
   ```powershell
   echo $env:MAIL_PASSWORD
   ```

### For Windows (Command Prompt):

1. **Set environment variable for current session**:
   ```cmd
   set MAIL_PASSWORD=your-actual-email-password
   ```

2. **Set environment variable permanently**:
   ```cmd
   setx MAIL_PASSWORD "your-actual-email-password"
   ```

### For IntelliJ IDEA:

1. **Go to Run** → **Edit Configurations**
2. **Select your notification-service run configuration**
3. **Under "Environment variables"**, click the folder icon
4. **Add new variable**:
   - Name: `MAIL_PASSWORD`
   - Value: `your-actual-email-password`
5. **Click OK** and **Apply**

## Option 2: Using application-local.yml (For Development)

Create a local configuration file that won't be committed to version control:

1. **Create file**: `notification-service/src/main/resources/application-local.yml`

2. **Add content**:
   ```yaml
   spring:
     mail:
       password: your-actual-email-password
   ```

3. **Run with profile**:
   - In IntelliJ: Add `--spring.profiles.active=local` to VM options
   - Or set active profile in Run Configuration → Environment variables → `SPRING_PROFILES_ACTIVE=local`

## Option 3: Direct in application.yml (NOT RECOMMENDED)

⚠️ **Warning**: This is not secure and should only be used for local development.

Edit `notification-service/src/main/resources/application.yml`:

```yaml
spring:
  mail:
    password: your-actual-email-password  # Replace the ${MAIL_PASSWORD:...} line
```

## Gmail App Password Setup

Since Gmail requires app-specific passwords for SMTP:

1. **Enable 2-Step Verification** on your Google account
2. **Go to**: https://myaccount.google.com/apppasswords
3. **Generate an App Password**:
   - Select "Mail" as the app
   - Select "Other (Custom name)" as device
   - Enter "WebTrak Notification Service"
   - Click "Generate"
4. **Copy the 16-character password** (no spaces)
5. **Use this password** in your configuration (not your regular Gmail password)

## Testing Email Configuration

After configuring, you can test by:

1. **Starting the notification service**
2. **Sending a test event to Kafka** (or wait for actual events)
3. **Check logs** for email sending status

## Current Configuration

The notification service is configured to:
- **SMTP Host**: smtp.gmail.com
- **Port**: 587 (TLS)
- **From Email**: abc@webknot.in
- **BCC**: abc@webknot.in (all emails are BCC'd here)

## Troubleshooting

### "Authentication failed" error:
- Make sure you're using an **App Password**, not your regular Gmail password
- Verify 2-Step Verification is enabled
- Check the email address is correct

### "Connection timeout" error:
- Check your firewall/antivirus isn't blocking port 587
- Verify internet connection
- Try port 465 with SSL instead (requires config change)

### "Less secure app access" error:
- Gmail no longer supports "less secure apps"
- You **must** use App Passwords with 2-Step Verification enabled

## Security Best Practices

1. ✅ **Use environment variables** for passwords
2. ✅ **Never commit passwords** to version control
3. ✅ **Use App Passwords** instead of regular passwords
4. ✅ **Add application-local.yml to .gitignore**
5. ❌ **Don't hardcode passwords** in application.yml

