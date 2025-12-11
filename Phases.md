# Echo AI - Development Phases

## 📋 Overview

We're building Echo AI in **6 phases over ~3 months**. Each phase builds on the previous one, and we test as we go. This keeps things manageable and lets us catch problems early.

Think of it like building a house: foundation first, then walls, then roof, then paint and decorations.

---

## 🏗️ Phase 1: Foundation & Setup (Weeks 1-2)

### **What We're Doing**
Getting all the tools and infrastructure ready. No app code yet — just setting up the "stage" where everything will run.

### **Why This Matters**
If we skip this, we'll waste time later debugging API keys and database issues. Better to get it right now.

### **Step-by-Step Breakdown**

#### **1.1 Set Up Supabase (Your Database & Backend)**

What is Supabase? Think of it as a smart database in the cloud that handles user accounts, stores echo data, and can run automated tasks.

**What you'll do:**
1. Go to [supabase.com](https://supabase.com)
2. Sign up (free tier is fine for now)
3. Create a new project
4. Name it: "Echo AI"
5. Choose a region close to your users (South Africa if possible)
6. Wait for it to set up (takes ~2 minutes)

**What you'll get:**
- A project URL (looks like: `https://xxxxx.supabase.co`)
- API keys (keep these secret!)
- An empty database ready for tables

**Time:** 10 minutes

---

#### **1.2 Create Database Tables**

Now we need to tell Supabase what data we're storing. We'll create 3 tables:

**Table 1: `echoes`** (Stores each user's echoes)
```
- id (unique identifier)
- user_id (which user owns this echo)
- title (e.g., "Epic Games Free Game")
- query (e.g., "What is the free game this week?")
- schedule_time (e.g., "09:00 AM")
- is_active (true/false)
- created_at (when it was created)
- updated_at (when it was last changed)
```

**Table 2: `echo_results`** (Stores results from each echo run)
```
- id (unique identifier)
- echo_id (which echo this result is for)
- result_text (raw data from API)
- summary (the nice formatted summary)
- fetched_at (when we got this result)
```

**Table 3: `user_tokens`** (Stores notification tokens)
```
- id (unique identifier)
- user_id (which user)
- fcm_token (the token for sending notifications)
- created_at (when we got this token)
```

**How to create them:**
1. In Supabase dashboard, click "SQL Editor"
2. Copy the SQL code from the dev guide (lines 70-101)
3. Paste it in and click "Run"
4. Done! Tables are created

**Time:** 15 minutes

---

#### **1.3 Set Up Firebase (For Push Notifications)**

Firebase is Google's service for sending push notifications to phones.

**What you'll do:**
1. Go to [firebase.google.com](https://firebase.google.com)
2. Sign in with Google account
3. Click "Create a project"
4. Name it: "Echo AI"
5. Enable Google Analytics (optional but useful)
6. Wait for setup (takes ~1 minute)

**Next steps:**
1. In Firebase, go to "Cloud Messaging" tab
2. You'll see a "Server API Key" — copy this (you'll need it later)
3. Go to "Project Settings" (gear icon)
4. Click "Service Accounts" tab
5. Click "Generate New Private Key" and download the JSON file
6. Keep this file safe — it's like a password for Firebase

**Time:** 15 minutes

---

#### **1.4 Get Perplexity API Access**

Perplexity is the AI that will search the web and summarize information for your echoes.

**What you'll do:**
1. Go to [perplexity.ai](https://perplexity.ai)
2. Sign up for an account
3. Go to your account settings
4. Find "API Keys" section
5. Create a new API key
6. Copy it and save it somewhere safe

**Test it:**
Open your terminal and run this command (replace YOUR_API_KEY):
```bash
curl -X POST https://api.perplexity.ai/chat/completions \
  -H "Authorization: Bearer YOUR_API_KEY" \
  -H "Content-Type: application/json" \
  -d '{
    "model": "llama-3.1-sonar-small-128k-online",
    "messages": [{"role": "user", "content": "What is the weather in Durban today?"}]
  }'
```

You should get back a response with weather information. If it works, you're good!

**Time:** 10 minutes

---

#### **1.5 Create Android Project**

Now we start building the actual app.

**What you'll do:**
1. Open Android Studio
2. Click "New Project"
3. Choose "Empty Compose Activity" template
4. Fill in:
   - Name: "Echo AI"
   - Package name: `com.echoai.app`
   - Minimum SDK: 24 (covers 95% of Android devices)
5. Click "Create"
6. Wait for it to set up (takes ~2 minutes)

**What you'll see:**
- A basic Android project with one empty screen
- A file structure on the left
- A preview of the app on the right

**Time:** 10 minutes

---

#### **1.6 Add Dependencies (Libraries We Need)**

Android projects use libraries to add functionality. We need to add:
- Supabase client (to talk to our database)
- Retrofit (to make API calls)
- Firebase (for notifications)

**What you'll do:**
1. Open `build.gradle.kts` file (in the `app` folder)
2. Find the `dependencies` section
3. Add these lines:
```kotlin
// Supabase
implementation("io.github.supabase:supabase-kt:2.0.0")

// Retrofit for API calls
implementation("com.squareup.retrofit2:retrofit:2.9.0")
implementation("com.squareup.retrofit2:converter-gson:2.9.0")

// Firebase
implementation("com.google.firebase:firebase-messaging:23.0.0")

// Jetpack Compose (UI)
implementation("androidx.compose.ui:ui:1.5.0")
implementation("androidx.compose.material3:material3:1.1.0")
```

4. Click "Sync Now" (Android Studio will download these libraries)
5. Wait for sync to finish

**Time:** 5 minutes (mostly waiting for downloads)

---

#### **1.7 Set Up Version Control (GitHub)**

This is important for backing up your code and tracking changes.

**What you'll do:**
1. Go to [github.com](https://github.com)
2. Sign up or log in
3. Click "New repository"
4. Name it: "Echo AI"
5. Add description: "Personal information assistant with automated daily lookups"
6. Choose "Private" (keep your code private)
7. Click "Create repository"

**Connect your local project:**
1. Open terminal in your project folder
2. Run these commands:
```bash
git init
git add .
git commit -m "Initial commit"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/echo-ai.git
git push -u origin main
```

**Time:** 10 minutes

---

### **Phase 1 Checklist**

- [ ] Supabase project created
- [ ] Database tables created
- [ ] Firebase project created
- [ ] Perplexity API key obtained and tested
- [ ] Android project created in Android Studio
- [ ] Dependencies added
- [ ] GitHub repository created and connected

### **Phase 1 Summary**

You now have:
✅ A database in the cloud (Supabase)
✅ A notification system ready (Firebase)
✅ An AI API ready to use (Perplexity)
✅ An Android project ready to code
✅ Version control set up

**Time Investment:** ~2 hours
**Code Written:** 0 lines (just setup)
**Next:** Building the app screens

---

---

## 📱 Phase 2: Core App Features (Weeks 3-5)

### **What We're Doing**
Building the main screens users see and interact with. This is where the app starts to feel real.

### **Why This Matters**
These screens are the user's window into Echo AI. If they're confusing or ugly, users will leave. If they're smooth and intuitive, users will love it.

### **Step-by-Step Breakdown**

#### **2.1 Authentication Screen (Login & Sign Up)**

This is the first screen users see. They need to create an account or log in.

**What you'll build:**
1. A welcome screen with Echo AI logo
2. Email input field
3. Password input field
4. "Sign Up" button
5. "Already have an account? Log In" link
6. "Continue with Google" button (optional but nice)

**How it works:**
- User enters email and password
- App sends this to Supabase
- Supabase creates account and returns a session token
- App saves the token locally
- User is logged in!

**Key code structure:**
```kotlin
// ViewModel (handles the logic)
class AuthViewModel(private val supabase: SupabaseClient) : ViewModel() {
    fun signUp(email: String, password: String) {
        // Send to Supabase
        // Handle success/error
    }
    
    fun logIn(email: String, password: String) {
        // Send to Supabase
        // Handle success/error
    }
}

// UI Screen (what user sees)
@Composable
fun AuthScreen(viewModel: AuthViewModel) {
    Column {
        // Logo
        // Email field
        // Password field
        // Sign Up button
        // Log In link
    }
}
```

**Time:** 3-4 hours

---

#### **2.2 Home Screen (Echo List)**

After login, users see their echoes. This is the main screen.

**What you'll build:**
1. Header showing "My Echoes" and user's name
2. List of all user's echoes
3. Each echo shows:
   - Icon (based on type)
   - Title
   - Time it runs
   - Active/Inactive toggle
   - "New" badge if there's a new result
4. "Create New Echo" button at bottom
5. Settings icon in top right

**How it works:**
- When screen loads, fetch all echoes from Supabase
- Display them in a scrollable list
- User can tap to view details
- User can toggle on/off
- User can tap "+" to create new

**Key code structure:**
```kotlin
@Composable
fun HomeScreen(viewModel: EchoViewModel) {
    Column {
        // Header
        Text("My Echoes")
        
        // List of echoes
        LazyColumn {
            items(echoes) { echo ->
                EchoCard(echo)
            }
        }
        
        // Create button
        FloatingActionButton(onClick = { /* Navigate to create */ })
    }
}

data class Echo(
    val id: String,
    val title: String,
    val query: String,
    val scheduleTime: LocalTime,
    val isActive: Boolean,
    val lastResult: String?
)
```

**Time:** 4-5 hours

---

#### **2.3 Create Echo Screen**

This is where users create new echoes. Keep it simple!

**What you'll build:**
1. Step 1: "What do you want to track?" (text input)
2. Step 2: "What question should I answer?" (text input with suggestions)
3. Step 3: "When should I check this?" (time picker)
4. Preview of what the notification will look like
5. "Create Echo" button

**How it works:**
- User fills in each step
- App validates input (title not empty, etc.)
- User taps "Create Echo"
- App saves to Supabase
- Success animation
- Return to home screen

**Key code structure:**
```kotlin
@Composable
fun CreateEchoScreen(viewModel: EchoViewModel) {
    var step by remember { mutableStateOf(1) }
    var title by remember { mutableStateOf("") }
    var query by remember { mutableStateOf("") }
    var time by remember { mutableStateOf(LocalTime.now()) }
    
    Column {
        when (step) {
            1 -> {
                Text("What do you want to track?")
                TextField(value = title, onValueChange = { title = it })
                Button(onClick = { step = 2 })
            }
            2 -> {
                Text("What question should I answer?")
                TextField(value = query, onValueChange = { query = it })
                Button(onClick = { step = 3 })
            }
            3 -> {
                Text("When should I check this?")
                TimePicker(selectedTime = time, onTimeSelected = { time = it })
                Button(onClick = { 
                    viewModel.createEcho(Echo(...))
                })
            }
        }
    }
}
```

**Time:** 4-5 hours

---

#### **2.4 Echo Detail Screen**

When user taps an echo, they see all the results from that echo.

**What you'll build:**
1. Echo title and question at top
2. Latest result in a beautiful card
3. "History" tab showing previous results
4. "Settings" button to edit/delete
5. Swipe left/right to see older results

**How it works:**
- User taps an echo from home screen
- App fetches all results for that echo from Supabase
- Display latest first
- User can swipe to see history
- User can tap settings to edit/delete

**Key code structure:**
```kotlin
@Composable
fun EchoDetailScreen(echoId: String, viewModel: EchoViewModel) {
    val echo = viewModel.getEcho(echoId)
    val results = viewModel.getResults(echoId)
    
    Column {
        // Header with title and question
        Text(echo.title)
        Text(echo.query)
        
        // Latest result
        if (results.isNotEmpty()) {
            ResultCard(results[0])
        }
        
        // History
        LazyColumn {
            items(results.drop(1)) { result ->
                ResultCard(result)
            }
        }
    }
}

data class EchoResult(
    val id: String,
    val summary: String,
    val fetchedAt: LocalDateTime
)
```

**Time:** 3-4 hours

---

#### **2.5 Settings Screen**

Simple settings for the app.

**What you'll build:**
1. Account section (email, logout)
2. Notification preferences (sound, vibration)
3. About section (version, feedback)
4. Privacy policy link

**How it works:**
- User taps settings icon
- Can toggle notifications on/off
- Can log out
- Can view privacy policy

**Time:** 2-3 hours

---

#### **2.6 Connect Everything to Supabase**

Now we wire up the app to actually talk to our database.

**What you'll do:**
1. Initialize Supabase client in your app
2. Add authentication logic (sign up, log in, log out)
3. Add echo CRUD operations (Create, Read, Update, Delete)
4. Handle errors gracefully

**Key code:**
```kotlin
// Initialize Supabase
val supabase = createSupabaseClient(
    supabaseUrl = "YOUR_SUPABASE_URL",
    supabaseKey = "YOUR_SUPABASE_KEY"
) {
    install(GoTrue)
    install(Realtime)
}

// Example: Create echo
suspend fun createEcho(echo: Echo) {
    supabase.from("echoes").insert(echo)
}

// Example: Get all echoes
suspend fun getEchoes(userId: String): List<Echo> {
    return supabase.from("echoes")
        .select()
        .eq("user_id", userId)
        .decodeList()
}
```

**Time:** 3-4 hours

---

### **Phase 2 Checklist**

- [ ] Authentication screen built and working
- [ ] Home screen displays echoes from database
- [ ] Create echo screen works end-to-end
- [ ] Echo detail screen shows results
- [ ] Settings screen built
- [ ] All screens connected to Supabase
- [ ] Can create, read, update, delete echoes
- [ ] Error handling in place

### **Phase 2 Summary**

You now have:
✅ A working Android app
✅ User authentication
✅ Ability to create and view echoes
✅ Connection to Supabase database
✅ Basic UI that feels good

**Time Investment:** ~3 weeks
**Code Written:** ~1,500 lines
**Next:** Making the automation work

---

---

## ⚙️ Phase 3: Backend Automation (Weeks 6-7)

### **What We're Doing**
Building the "magic" — the automated searches that run on a schedule and send notifications.

### **Why This Matters**
Without this, Echo AI is just a fancy note-taking app. This is what makes it actually useful.

### **Step-by-Step Breakdown**

#### **3.1 Create Supabase Edge Function**

An Edge Function is code that runs on Supabase's servers (not on the user's phone). We'll use it to:
1. Check which echoes need to run
2. Call Perplexity API for each one
3. Store the results
4. Trigger notifications

**What you'll do:**
1. In Supabase dashboard, go to "Edge Functions"
2. Click "Create a new function"
3. Name it: "process-echoes"
4. Choose "TypeScript" language
5. Copy this code:

```typescript
import { serve } from "https://deno.land/std@0.168.0/http/server.ts"
import { createClient } from 'https://esm.sh/@supabase/supabase-js@2'

serve(async (req) => {
  const supabase = createClient(
    Deno.env.get('SUPABASE_URL'),
    Deno.env.get('SUPABASE_SERVICE_ROLE_KEY')
  )
  
  // Get current time (HH:MM format)
  const now = new Date()
  const currentTime = now.toTimeString().slice(0, 5)
  
  // Find all active echoes scheduled for this time
  const { data: echoes, error } = await supabase
    .from('echoes')
    .select('*')
    .eq('is_active', true)
    .eq('schedule_time', currentTime)
  
  if (error) {
    return new Response(JSON.stringify({ error: error.message }), { status: 400 })
  }
  
  // Process each echo
  for (const echo of echoes || []) {
    try {
      // Call Perplexity API
      const response = await fetch('https://api.perplexity.ai/chat/completions', {
        method: 'POST',
        headers: {
          'Authorization': `Bearer ${Deno.env.get('PERPLEXITY_API_KEY')}`,
          'Content-Type': 'application/json'
        },
        body: JSON.stringify({
          model: 'llama-3.1-sonar-small-128k-online',
          messages: [{ role: 'user', content: echo.query }]
        })
      })
      
      const data = await response.json()
      const summary = data.choices[0].message.content
      
      // Save result to database
      await supabase.from('echo_results').insert({
        echo_id: echo.id,
        result_text: JSON.stringify(data),
        summary: summary,
        fetched_at: new Date().toISOString()
      })
      
      // Send notification (we'll implement this next)
      await sendNotification(supabase, echo.user_id, echo.title, summary)
      
    } catch (error) {
      console.error(`Error processing echo ${echo.id}:`, error)
    }
  }
  
  return new Response(JSON.stringify({ success: true }), { status: 200 })
})

async function sendNotification(supabase, userId, title, body) {
  // Get user's FCM token
  const { data: tokens } = await supabase
    .from('user_tokens')
    .select('fcm_token')
    .eq('user_id', userId)
  
  if (!tokens || tokens.length === 0) return
  
  // Send via FCM (we'll implement this in 3.2)
  // For now, just log it
  console.log(`Would send notification to ${userId}: ${title}`)
}
```

6. Click "Deploy"
7. Done! The function is live

**Time:** 30 minutes

---

#### **3.2 Set Up Cron Job**

A cron job is like a scheduled task. We want our Edge Function to run every 15 minutes to check for echoes that need to run.

**What you'll do:**
1. In Supabase dashboard, go to "Edge Functions"
2. Click on "process-echoes" function
3. Click "Manage Cron"
4. Set it to run every 15 minutes: `*/15 * * * *`
5. Click "Save"

Now the function will automatically run every 15 minutes and process any echoes scheduled for that time.

**How it works:**
- 9:00 AM: Function runs, finds all echoes scheduled for 9:00 AM
- Calls Perplexity for each one
- Stores results
- Sends notifications
- Done!
- 9:15 AM: Function runs again (no echoes scheduled, so nothing happens)
- 9:30 AM: Function runs again (no echoes scheduled)
- And so on...

**Time:** 10 minutes

---

#### **3.3 Implement Push Notifications**

Now we need to actually send notifications to users' phones.

**What you'll do:**

**Step 1: Android Side (Register for Notifications)**

In your Android app, add this code:

```kotlin
// In your MainActivity or App startup
FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
    if (task.isSuccessful) {
        val token = task.result
        
        // Send this token to Supabase
        viewModel.saveFCMToken(token)
    }
}

// In your ViewModel
fun saveFCMToken(token: String) {
    viewModelScope.launch {
        supabase.from("user_tokens").insert(mapOf(
            "user_id" to currentUserId,
            "fcm_token" to token
        ))
    }
}
```

This registers the phone with Firebase and sends the token to Supabase.

**Step 2: Backend Side (Send Notifications)**

Update your Edge Function to actually send notifications:

```typescript
async function sendNotification(supabase, userId, title, body) {
  // Get user's FCM token
  const { data: tokens } = await supabase
    .from('user_tokens')
    .select('fcm_token')
    .eq('user_id', userId)
  
  if (!tokens || tokens.length === 0) return
  
  // Send via Firebase Cloud Messaging
  for (const token of tokens) {
    await fetch('https://fcm.googleapis.com/fcm/send', {
      method: 'POST',
      headers: {
        'Authorization': `key=${Deno.env.get('FCM_SERVER_KEY')}`,
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({
        to: token.fcm_token,
        notification: {
          title: title,
          body: body.substring(0, 100) + '...',
          click_action: 'OPEN_ECHO_DETAIL'
        },
        data: {
          echo_id: echoId
        }
      })
    })
  }
}
```

**Step 3: Handle Notification Taps**

When user taps a notification, open the app to that echo's detail screen:

```kotlin
// In your MainActivity
override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    
    // Handle notification tap
    val echoId = intent?.getStringExtra("echo_id")
    if (echoId != null) {
        // Navigate to echo detail screen
        navController.navigate("echo_detail/$echoId")
    }
}
```

**Time:** 2-3 hours

---

#### **3.4 Test the Automation**

Now we test that everything works end-to-end.

**What you'll do:**
1. Create a test echo scheduled for 5 minutes from now
2. Wait for the cron job to run
3. Check that:
   - Perplexity API was called
   - Result was saved to database
   - Notification was sent
   - Notification appears on phone
4. Tap notification and verify it opens the right screen

**If something doesn't work:**
- Check Supabase logs for errors
- Check Firebase console for notification status
- Check your phone's notification settings

**Time:** 30 minutes

---

### **Phase 3 Checklist**

- [ ] Edge Function created and deployed
- [ ] Cron job set to run every 15 minutes
- [ ] Android app registers for FCM notifications
- [ ] FCM token saved to Supabase
- [ ] Edge Function sends notifications via FCM
- [ ] Notification taps open correct echo detail
- [ ] End-to-end test successful
- [ ] Error handling in place

### **Phase 3 Summary**

You now have:
✅ Automated searches running on schedule
✅ Results saved to database
✅ Push notifications sent to users
✅ Notifications tap to open app

**Time Investment:** ~2 weeks
**Code Written:** ~500 lines
**Next:** Making it beautiful and user-friendly

---

---

## 🎨 Phase 4: Polish & User Experience (Weeks 8-9)

### **What We're Doing**
Making the app feel professional, beautiful, and intuitive. This is where good apps become great apps.

### **Why This Matters**
Users judge apps in the first 3 seconds. If it looks rough, they'll uninstall. If it looks polished, they'll love it.

### **Step-by-Step Breakdown**

#### **4.1 Onboarding Flow**

First-time users need to understand what Echo AI does before they start using it.

**What you'll build:**
1. Splash screen (2 seconds)
   - Echo AI logo with animation
   - Tagline: "Stop Searching. Start Echoing."

2. Welcome carousel (3 screens)
   - Screen 1: Problem statement (show person checking phone vs relaxing)
   - Screen 2: Solution (show examples of echoes)
   - Screen 3: Benefits (show notifications)
   - "Get Started" button

3. After signup, show guided first echo creation
4. Show popular echo templates to enable

**Key code:**
```kotlin
@Composable
fun OnboardingScreen() {
    var currentScreen by remember { mutableStateOf(0) }
    
    when (currentScreen) {
        0 -> SplashScreen { currentScreen = 1 }
        1 -> WelcomeCarousel(
            onComplete = { navigateToSignUp() }
        )
    }
}

@Composable
fun WelcomeCarousel(onComplete: () -> Unit) {
    var page by remember { mutableStateOf(0) }
    
    Column {
        when (page) {
            0 -> WelcomeScreen1()
            1 -> WelcomeScreen2()
            2 -> WelcomeScreen3()
        }
        
        Button(onClick = {
            if (page < 2) page++ else onComplete()
        }) {
            Text(if (page < 2) "Next" else "Get Started")
        }
    }
}
```

**Time:** 3-4 hours

---

#### **4.2 Beautiful Result Formatting**

Raw API responses are ugly. We need to format them nicely.

**What you'll do:**
1. Parse Perplexity response
2. Extract key information
3. Format with:
   - Clear headings
   - Bullet points
   - Icons for different types
   - Color coding
   - Proper spacing

**Example:**

Instead of:
```
The Epic Games Store is offering Death Stranding Director's Cut as the free game this week...
```

Show:
```
🎮 EPIC GAMES FREE GAME

Death Stranding Director's Cut
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

Usually costs: R699
Available until: Thursday, Dec 14
Developer: Hideo Kojima Productions

A critically acclaimed action game combining 
exploration, combat, and puzzle-solving.

[Claim on Epic Games] [View Details]
```

**Key code:**
```kotlin
@Composable
fun ResultCard(result: EchoResult, echoType: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Icon and title
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(getIconForType(echoType)),
                    contentDescription = null,
                    tint = getColorForType(echoType)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = result.summary,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            
            // Formatted content
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = result.formattedContent,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
```

**Time:** 4-5 hours

---

#### **4.3 Notification Customization**

Let users control how they receive notifications.

**What you'll build:**
1. Settings screen with notification options:
   - Enable/disable notifications
   - Sound (on/off, choose sound)
   - Vibration (on/off)
   - LED light (on/off)
   - Quiet hours (e.g., no notifications 10pm-8am)

2. Per-echo notification settings:
   - Mute this echo
   - Change time
   - Change frequency (daily, weekly, etc.)

**Key code:**
```kotlin
@Composable
fun NotificationSettingsScreen(viewModel: SettingsViewModel) {
    Column {
        // Global settings
        SwitchSetting(
            title = "Enable Notifications",
            checked = notificationsEnabled,
            onCheckedChange = { viewModel.setNotificationsEnabled(it) }
        )
        
        SwitchSetting(
            title = "Sound",
            checked = soundEnabled,
            onCheckedChange = { viewModel.setSoundEnabled(it) }
        )
        
        // Quiet hours
        TimeSetting(
            title = "Quiet Hours",
            startTime = quietHoursStart,
            endTime = quietHoursEnd,
            onTimeChange = { start, end -> 
                viewModel.setQuietHours(start, end) 
            }
        )
    }
}
```

**Time:** 2-3 hours

---

#### **4.4 Error Handling & Edge Cases**

Real apps need to handle things going wrong gracefully.

**What you'll handle:**
1. No internet connection
   - Show offline message
   - Queue actions to sync later
2. Perplexity API is down
   - Show "Service temporarily unavailable"
   - Retry automatically
3. User has 20+ echoes
   - Lazy load results
   - Pagination
4. User changes time zones
   - Recalculate schedule times
   - Notify user of changes

**Key code:**
```kotlin
// Handle API errors
try {
    val result = supabase.from("echoes").select()
} catch (e: Exception) {
    when (e) {
        is SocketTimeoutException -> showError("No internet connection")
        is HttpException -> showError("Server error. Please try again.")
        else -> showError("Something went wrong")
    }
}

// Retry logic
suspend fun retryWithBackoff(
    maxRetries: Int = 3,
    block: suspend () -> Unit
) {
    repeat(maxRetries) { attempt ->
        try {
            block()
            return
        } catch (e: Exception) {
            if (attempt == maxRetries - 1) throw e
            delay((2 shl attempt) * 1000L) // Exponential backoff
        }
    }
}
```

**Time:** 3-4 hours

---

#### **4.5 Settings & Account Management**

Users need to manage their account and preferences.

**What you'll build:**
1. Account section
   - Email display
   - Change password
   - Log out
   - Delete account

2. App preferences
   - Theme (light/dark)
   - Language
   - Data usage

3. About section
   - App version
   - Send feedback
   - Privacy policy
   - Terms of service

**Time:** 2-3 hours

---

### **Phase 4 Checklist**

- [ ] Onboarding flow complete
- [ ] Splash screen with animation
- [ ] Welcome carousel (3 screens)
- [ ] First echo creation guided
- [ ] Popular templates shown
- [ ] Results formatted beautifully
- [ ] Icons for different echo types
- [ ] Color coding implemented
- [ ] Notification settings screen
- [ ] Error handling for common issues
- [ ] Offline mode (queue actions)
- [ ] Settings screen complete
- [ ] Account management
- [ ] Privacy policy and terms linked

### **Phase 4 Summary**

You now have:
✅ A polished, professional-looking app
✅ Great onboarding experience
✅ Beautiful result formatting
✅ Robust error handling
✅ Full settings and account management

**Time Investment:** ~2 weeks
**Code Written:** ~2,000 lines
**Next:** Testing everything

---

---

## 🧪 Phase 5: Testing & Optimization (Week 10)

### **What We're Doing**
Making sure everything works smoothly and the app doesn't crash or lag.

### **Why This Matters**
A buggy app is worse than no app. Users will leave if it crashes. Testing prevents this.

### **Step-by-Step Breakdown**

#### **5.1 Test All User Flows**

Go through the app like a real user and test everything.

**Checklist:**
- [ ] Sign up works
- [ ] Log in works
- [ ] Create echo works
- [ ] Edit echo works
- [ ] Delete echo works
- [ ] Toggle echo on/off works
- [ ] View echo results works
- [ ] Receive notification works
- [ ] Tap notification opens correct echo
- [ ] Settings changes save
- [ ] Log out works
- [ ] Log back in shows same data

**How to test:**
1. Create a test device or emulator
2. Go through each flow step by step
3. Note any bugs or weird behavior
4. Fix them

**Time:** 4-5 hours

---

#### **5.2 Test Edge Cases**

Test things that might break the app.

**Checklist:**
- [ ] No internet connection
  - App doesn't crash
  - Shows offline message
  - Syncs when connection returns
  
- [ ] Perplexity API is down
  - App shows error message
  - Retries automatically
  - Doesn't crash
  
- [ ] User has 20+ echoes
  - App doesn't lag
  - Results load smoothly
  - Scrolling is smooth
  
- [ ] User changes time zones
  - Echo times update correctly
  - User is notified
  
- [ ] User deletes account
  - All data is deleted
  - User can sign up again
  
- [ ] Very long echo query
  - App handles it gracefully
  - Doesn't crash
  
- [ ] Very long result text
  - Displays properly
  - Doesn't overflow screen

**Time:** 3-4 hours

---

#### **5.3 Performance Optimization**

Make the app fast and smooth.

**What to optimize:**
1. **App startup time**
   - Should launch in <2 seconds
   - Use lazy loading for screens

2. **Database queries**
   - Only fetch what you need
   - Use pagination for large lists
   - Cache frequently accessed data

3. **API calls**
   - Don't make unnecessary calls
   - Cache results
   - Use background sync

4. **Memory usage**
   - Don't load all results at once
   - Release resources when done
   - Monitor for memory leaks

**Key optimizations:**
```kotlin
// Lazy load results
@Composable
fun EchoDetailScreen(echoId: String) {
    val results = viewModel.getResults(echoId)
        .collectAsLazyPagingItems()
    
    LazyColumn {
        items(results.itemCount) { index ->
            ResultCard(results[index])
        }
    }
}

// Cache data
class EchoViewModel : ViewModel() {
    private val echoCache = mutableMapOf<String, Echo>()
    
    fun getEcho(id: String): Echo {
        return echoCache[id] ?: supabase.getEcho(id).also {
            echoCache[id] = it
        }
    }
}

// Background sync
fun syncDataInBackground() {
    WorkManager.getInstance(context).enqueueUniquePeriodicWork(
        "sync_echoes",
        ExistingPeriodicWorkPolicy.KEEP,
        PeriodicWorkRequestBuilder<SyncWorker>(
            15, TimeUnit.MINUTES
        ).build()
    )
}
```

**Time:** 3-4 hours

---

#### **5.4 Beta Testing**

Get real people to test your app.

**What you'll do:**
1. Invite 10-20 friends/family
2. Have them use the app for 1-2 weeks
3. Collect feedback:
   - What do they like?
   - What's confusing?
   - What would they change?
   - Did they encounter bugs?
4. Fix critical bugs
5. Iterate based on feedback

**How to distribute:**
1. Use Google Play's "Internal Testing" track
2. Send testers a link
3. They install from Play Store
4. They test and give feedback

**Time:** 1-2 weeks (but you're building other things too)

---

### **Phase 5 Checklist**

- [ ] All user flows tested
- [ ] No crashes found
- [ ] Edge cases handled
- [ ] Performance optimized
- [ ] App startup time <2 seconds
- [ ] Scrolling is smooth
- [ ] Memory usage is reasonable
- [ ] Beta testers recruited
- [ ] Beta feedback collected
- [ ] Critical bugs fixed
- [ ] App ready for launch

### **Phase 5 Summary**

You now have:
✅ A thoroughly tested app
✅ No major bugs
✅ Good performance
✅ Real user feedback
✅ Ready to launch!

**Time Investment:** ~1 week
**Code Written:** ~500 lines (mostly fixes)
**Next:** Getting ready for Play Store

---

---

## 🚀 Phase 6: Launch Preparation (Weeks 11-12)

### **What We're Doing**
Getting everything ready to launch on Google Play Store.

### **Why This Matters**
The Play Store has requirements and guidelines. If you don't follow them, your app will be rejected. This phase ensures you meet all requirements.

### **Step-by-Step Breakdown**

#### **6.1 Create App Assets**

The Play Store needs images and videos to show your app.

**What you need:**

1. **App Icon** (512x512 pixels)
   - Should be recognizable at small sizes
   - Use your Echo AI logo
   - Make it stand out

2. **Feature Graphic** (1024x500 pixels)
   - Shows what your app does
   - Used on Play Store listing
   - Make it eye-catching

3. **Screenshots** (at least 2, up to 8)
   - Show key features
   - Use real app screenshots
   - Add text explaining what you see
   - Examples:
     - "Create echoes in seconds"
     - "Get notifications with summaries"
     - "Manage all your echoes in one place"

4. **Promotional Video** (optional but recommended)
   - 15-30 seconds
   - Show the app in action
   - Explain the value
   - Can be done with screen recording + voiceover

**Tools to use:**
- Figma (design icon and graphics)
- Android Studio (take screenshots)
- CapCut or iMovie (edit video)

**Time:** 4-6 hours

---

#### **6.2 Write Store Listing**

Your app description is crucial for downloads.

**What you'll write:**

1. **App Title** (50 characters max)
   - "Echo AI - Smart Information Assistant"

2. **Short Description** (80 characters max)
   - "Automate daily information lookups. Get summaries via notifications."

3. **Full Description** (4,000 characters max)
   - Explain what it does
   - List key features
   - Explain benefits
   - Include keywords for SEO

**Example full description:**
```
Echo AI is your personal information assistant that automates 
daily lookups. Stop manually checking the same websites every day.

✨ KEY FEATURES:
• Create "echoes" - automated daily searches
• Get AI-powered summaries via notifications
• Customize when and what you track
• Beautiful, intuitive interface
• Works offline, syncs when connected

🎯 PERFECT FOR:
• Busy professionals who want to stay informed
• Gamers tracking free games and deals
• Investors monitoring market trends
• Entertainment fans discovering new content
• Sports fans following their favorite teams

⚡ HOW IT WORKS:
1. Create an echo (e.g., "Epic Games free game")
2. Set when to check (e.g., 9:00 AM daily)
3. Get a notification with a summary
4. Never manually search again!

🔒 PRIVACY FIRST:
We respect your privacy. Your data is encrypted and 
never shared with third parties.

Download Echo AI today and reclaim your time! 🚀
```

4. **Keywords** (for search)
   - automation, notifications, information, AI, search, news, stocks, gaming, weather

**Time:** 2-3 hours

---

#### **6.3 Set Up Google Play Console**

This is where you publish your app.

**What you'll do:**
1. Go to [play.google.com/console](https://play.google.com/console)
2. Sign in with Google account
3. Pay $25 one-time developer fee
4. Create new app
   - Name: "Echo AI"
   - Default language: English
   - App type: Free
5. Fill in app details:
   - Category: Productivity
   - Content rating: Everyone
   - Privacy policy URL (see 6.4)
6. Upload your app (APK or AAB file)
7. Fill in store listing with text and images from 6.2

**Time:** 1-2 hours

---

#### **6.4 Create Privacy Policy & Terms**

The Play Store requires these.

**Privacy Policy should include:**
- What data you collect (email, FCM token, echo queries)
- How you use it (to provide service)
- How you protect it (encryption, secure servers)
- User rights (delete data, opt-out)
- Third parties (Perplexity API, Firebase)

**Where to host it:**
- GitHub Pages (free)
- Notion (free)
- Privacy policy generator (e.g., Termly)

**Example structure:**
```
# Privacy Policy

## Data We Collect
- Email address (for authentication)
- Echo queries (what you want to track)
- FCM token (for notifications)
- App usage data (for improvements)

## How We Use Your Data
- Provide the Echo AI service
- Send you notifications
- Improve the app

## Data Security
- All data encrypted in transit and at rest
- Stored on secure Supabase servers
- No data shared with third parties

## Your Rights
- View your data
- Delete your account and all data
- Opt-out of notifications

## Contact
Email: support@echoai.com
```

**Time:** 1-2 hours

---

#### **6.5 Internal Testing Track**

Before launching to everyone, test on Play Store.

**What you'll do:**
1. In Play Console, go to "Testing" → "Internal Testing"
2. Add testers (email addresses)
3. Send them a link to install from Play Store
4. They test the app
5. You monitor crashes and feedback
6. Fix any issues

**Time:** 3-5 days

---

#### **6.6 Staged Rollout**

Don't launch to everyone at once. Roll out gradually.

**What you'll do:**
1. In Play Console, go to "Release" → "Production"
2. Create a release with your APK
3. Start with 5% of users
4. Monitor:
   - Crash rate
   - User reviews
   - Feedback
5. If all good, increase to 10%, then 25%, then 100%

**Time:** 1-2 weeks

---

### **Phase 6 Checklist**

- [ ] App icon created (512x512)
- [ ] Feature graphic created (1024x500)
- [ ] Screenshots taken (at least 2)
- [ ] Promotional video created (optional)
- [ ] App title written
- [ ] Short description written
- [ ] Full description written
- [ ] Keywords identified
- [ ] Privacy policy created and hosted
- [ ] Terms of service created
- [ ] Google Play Developer account created
- [ ] $25 fee paid
- [ ] App uploaded to Play Console
- [ ] Store listing filled in
- [ ] Internal testing track set up
- [ ] Testers recruited
- [ ] Feedback collected
- [ ] Critical issues fixed
- [ ] Staged rollout plan created
- [ ] Ready to launch!

### **Phase 6 Summary**

You now have:
✅ Professional app store listing
✅ All required legal documents
✅ App tested on Play Store
✅ Staged rollout plan
✅ Ready to launch to the world!

**Time Investment:** ~1-2 weeks
**Code Written:** 0 lines (all marketing/legal)
**Next:** LAUNCH! 🚀

---

---

## 🎉 Timeline Summary

| Phase | Duration | Focus | Outcome |
|-------|----------|-------|---------|
| 1 | Weeks 1-2 | Setup & Infrastructure | Ready to code |
| 2 | Weeks 3-5 | Core Features | Working app |
| 3 | Weeks 6-7 | Automation | Magic happens |
| 4 | Weeks 8-9 | Polish & UX | Professional app |
| 5 | Week 10 | Testing | Bug-free app |
| 6 | Weeks 11-12 | Launch Prep | Ready for Play Store |

**Total Time:** ~3 months
**Total Code:** ~4,500 lines
**Result:** A complete, professional app ready to launch

---

---

## 💡 Key Principles Throughout

### **1. Build Incrementally**
Don't try to build everything at once. Each phase builds on the previous one. This keeps you from getting overwhelmed.

### **2. Test as You Go**
Don't wait until the end to test. Test each phase as you complete it. This catches bugs early.

### **3. Get Feedback Early**
Show your app to real people early and often. Their feedback is gold.

### **4. Keep It Simple**
Don't over-engineer. Build what you need now, not what you might need later.

### **5. Iterate Based on Feedback**
Your first version won't be perfect. That's okay. Launch it, get feedback, improve it.

---

## 🚀 You've Got This!

Building Echo AI is a big project, but breaking it into phases makes it manageable. Each phase is achievable in 1-2 weeks. Stay focused, test thoroughly, and don't be afraid to iterate.

Remember: **Launch imperfect and improve continuously** is better than perfecting forever and never launching.

Good luck! 🎉
