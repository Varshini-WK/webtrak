# Notification Service Output

## Overview

The **notification-service** is a **Kafka consumer-based service** that handles email notifications. It doesn't have REST APIs (except health check) - it only consumes events from Kafka and sends emails.

## Output Types

### 1. Console Logs (Primary Output)

When the service runs, you'll see logs in the console showing:

#### Application Startup:
```
INFO: Starting NotificationServiceApplication using Java 21.0.9
INFO: No active profile set, falling back to 1 default profile: "default"
INFO: Started NotificationServiceApplication in X seconds
```

#### Kafka Consumer Logs:
When events are received from Kafka topics, you'll see:
```
INFO: Received user.created event: {message content}
INFO: Received leave.requested event: {message content}
INFO: Received leave.approved event: {message content}
INFO: Received timelog.submitted event: {message content}
INFO: Received allocation.created event: {message content}
INFO: Received project.created event: {message content}
```

#### Email Sending Logs:
When emails are sent:
```
INFO: Email sent successfully to: user@example.com
INFO: HTML email sent successfully to: user@example.com
INFO: Bulk email sent successfully to 5 recipients
```

#### Error Logs:
If email sending fails:
```
ERROR: Error sending email to user@example.com: {error message}
```

### 2. Health Check Endpoint

**URL**: http://localhost:8086/actuator/health

**Response** (JSON):
```json
{
  "status": "UP",
  "service": "notification-service"
}
```

### 3. Email Notifications (Actual Output)

The service sends emails via SMTP (Gmail) to:
- **Recipients**: Based on the event (employees, managers, HR)
- **From**: abc@webknot.in
- **BCC**: abc@webknot.in (all emails are BCC'd here)

**Email Types Sent:**
1. **User Created** → Welcome email to new user
2. **Leave Requested** → Notification to managers and HR
3. **Leave Approved/Rejected** → Notification to employee
4. **Leave Reminder** → Reminder to managers for pending approvals
5. **Time Log Submitted** → Notification to manager
6. **Time Log Approved/Rejected** → Notification to employee
7. **Allocation Created** → Notification about new allocation
8. **Manager Assigned** → Notification about manager role assignment
9. **Project Created** → Notification about new project

## How to View Output

### 1. Console Logs (IntelliJ)

1. **Run the notification-service** in IntelliJ
2. **Look at the "Run" tab** at the bottom
3. **You'll see**:
   - Application startup logs
   - Kafka consumer connection status
   - Event consumption logs
   - Email sending logs

### 2. Health Check (Browser/Postman)

1. **Start the service** (runs on port 8086)
2. **Open browser**: http://localhost:8086/actuator/health
3. **You'll see**: JSON response with service status

### 3. Email Output (Email Inbox)

1. **Check recipient's email inbox** for notifications
2. **Check BCC email** (abc@webknot.in) - all emails are copied here

## Example Console Output

```
2026-01-30 10:00:00 INFO  --- [notification-service] [main] c.w.n.NotificationServiceApplication : Starting NotificationServiceApplication
2026-01-30 10:00:05 INFO  --- [notification-service] [main] c.w.n.NotificationServiceApplication : Started NotificationServiceApplication in 5.234 seconds

2026-01-30 10:05:30 INFO  --- [notification-service] [kafka-consumer-1] c.w.n.c.NotificationConsumer : Received user.created event: User created: 123
2026-01-30 10:05:31 INFO  --- [notification-service] [kafka-consumer-1] c.w.n.s.EmailService : Email sent successfully to: user@example.com

2026-01-30 10:10:15 INFO  --- [notification-service] [kafka-consumer-1] c.w.n.c.NotificationConsumer : Received leave.requested event: Leave request created: 456
2026-01-30 10:10:16 INFO  --- [notification-service] [kafka-consumer-1] c.w.n.s.EmailService : Bulk email sent successfully to 3 recipients
```

## Current Status

**Note**: The notification service currently has **stub implementations**:
- ✅ Kafka consumers are set up and listening
- ✅ Logs events when received
- ⚠️ Email sending is **commented out** (needs implementation)
- ⚠️ Message parsing is **not implemented** (needs JSON parsing)

## What You'll See When Running

1. **Service starts** → Console shows startup logs
2. **Kafka connection** → Service connects to Kafka broker
3. **Event received** → Log shows "Received {topic} event: {message}"
4. **Email sent** → Log shows "Email sent successfully to: {email}"
5. **Errors** → Log shows error messages if something fails

## Testing the Service

### Test 1: Health Check
```bash
curl http://localhost:8086/actuator/health
```

### Test 2: Send Test Event to Kafka
```bash
# Using Kafka console producer (if Kafka is running)
kafka-console-producer --broker-list localhost:9092 --topic user.created
# Then type: "Test message"
```

### Test 3: Check Logs
- Watch the console for "Received user.created event: Test message"

## Important Notes

1. **No REST APIs** - This service only consumes Kafka events
2. **Asynchronous** - Processes events in the background
3. **Email Configuration Required** - Set `MAIL_PASSWORD` environment variable
4. **Kafka Required** - Service needs Kafka running to receive events
5. **No Database** - This service doesn't have a database (pure consumer)

## Summary

**Notification Service Output:**
- ✅ **Console logs** - Event consumption and email sending status
- ✅ **Health check endpoint** - Service status (JSON)
- ✅ **Email notifications** - Actual emails sent to users
- ❌ **No REST APIs** - Only health check endpoint

The service is **event-driven** - it reacts to events from other services and sends notifications accordingly.

