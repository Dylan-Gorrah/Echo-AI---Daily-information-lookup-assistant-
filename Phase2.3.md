# Phase 2.3 – Create Echo Screen

## Overview

Phase 2.3 implements the **Create Echo Screen**, where users define new automated information lookups. This is a single-screen form with all fields visible at once, featuring a beautiful circular clock-style time picker that matches the warm, ethereal aesthetic of Echo AI.

**Key Difference from Original Plan:**
- ❌ OLD: 3-step wizard (multiple screens)
- ✅ NEW: Single-screen form with collapsible time picker (matches React demo)

---

## What We're Building

### The User Flow

```
User on Home Screen
        ↓
   Taps FAB (+)
        ↓
Create Echo Screen Opens
        ↓
User fills:
  • Title input ("What would you like to know daily?")
  • Query textarea ("What question should I answer?")
  • Time picker (circular clock for scheduling)
        ↓
User taps "Create Echo" button
        ↓
Success animation plays (checkmark + ripple)
        ↓
Returns to Home Screen
        ↓
New echo appears in masonry grid
```

---

## Screen Layout & Components

### Visual Structure

```
┌─────────────────────────────────────────┐
│ Create New Echo                    [X]  │  ← Header with close button
├─────────────────────────────────────────┤
│                                         │
│ What would you like to know daily?      │  ← Label
│ [Input: Title________________]          │  ← Title input (50 char max)
│                                         │
│ What question should I answer?          │  ← Label
│ [Textarea: Query_______________]        │  ← Query textarea (500 char max)
│ [_____________________________]         │
│ 67/500 characters                       │  ← Character counter
│                                         │
│ What time should we check this for you? │  ← Label
│ [🕐 12:00 PM]                      ▼  │  ← Time display button
│                                         │
│ ┌─ Circular Clock Picker (Expanded) ─┐ │  ← Opens when time button clicked
│ │                                     │ │
│ │        12  1  2                     │ │
│ │      11      3                      │ │
│ │     10    ●    4                    │ │  ● = center display
│ │       9      5                      │ │  Numbers = hour buttons
│ │         8  7  6                     │ │  ─ = clock hand
│ │                                     │ │
│ │ [:00 :15 :30 :45]                  │ │  Minute buttons
│ │ [AM] [PM]                           │ │  AM/PM toggle
│ └─────────────────────────────────────┘ │
│                                         │
├─────────────────────────────────────────┤
│   [✓ Create Echo]                       │  ← Pulsing gradient button
│                                         │
└─────────────────────────────────────────┘
```

---

## Component Breakdown

### 1. Header
- **Title:** "Create New Echo" (bold, dark brown)
- **Close Button:** X icon (top-right)
- **Styling:** Glassmorphic background with subtle gradient
- **Behavior:** Close button dismisses screen without saving

### 2. Title Input Field
- **Label:** "What would you like to know daily?"
- **Placeholder:** "e.g., Latest Tesla stock price"
- **Max Length:** 50 characters
- **Styling:**
  - Glassmorphic (white/50% + backdrop blur)
  - 2px border, changes color on hover/focus
  - Gradient glow effect on hover
- **Validation:** Not empty
- **Single-line:** Yes

### 3. Query Textarea
- **Label:** "What question should I answer?"
- **Placeholder:** "e.g., What is Tesla's current stock price and should I buy, sell, or hold?"
- **Max Length:** 500 characters
- **Rows:** 4 (expandable)
- **Character Counter:** Shows "67/500" below field
- **Styling:** Same glassmorphic as title input
- **Validation:** Minimum 10 characters, maximum 500
- **Behavior:** Shows character count in real-time

### 4. Time Picker (The Star Component)

#### Collapsed State
- **Display:** Shows selected time with clock icon
  - Format: "🕐 12:00 PM"
  - Dropdown arrow (▼) indicates expandable
- **Interaction:** Click to expand picker
- **Styling:** Glassmorphic button with border highlight on active

#### Expanded State (Circular Clock)
The time picker expands below the button showing:

**Circular Clock Layout:**
- **Size:** 256dp × 256dp
- **Background:** Gradient circle with subtle border
- **Hour Buttons:** 12 buttons arranged in circle (12, 1, 2...11)
  - Unselected: White/50% background, hover effect
  - Selected: Gradient background (#9E7758 → #705748), white text, larger scale
  - Smooth rotation animation when selecting
- **Center Display:** Shows selected hour in large text
  - Format: "12" with "AM" or "PM" below
  - White/80% background, rounded
- **Clock Hand:** Gradient line from center to selected hour
  - Rotates smoothly (500ms transition)
  - Connects center dot to selected number

**Minute Selector:**
- 4 pill buttons: `:00`, `:15`, `:30`, `:45`
- Same styling as hour buttons (gradient when selected)
- Smooth transition on selection

**AM/PM Toggle:**
- 2 buttons side-by-side: "AM" and "PM"
- Selected button has gradient background
- Smooth color transition

---

## Data Flow & State Management

### CreateEchoViewModel

```kotlin
class CreateEchoViewModel(
    private val supabase: SupabaseClient
) : ViewModel() {
    
    // Form State
    private val _title = MutableStateFlow("")
    val title: StateFlow<String> = _title.asStateFlow()
    
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()
    
    private val _selectedHour = MutableStateFlow(12)
    val selectedHour: StateFlow<Int> = _selectedHour.asStateFlow()
    
    private val _selectedMinute = MutableStateFlow(0)
    val selectedMinute: StateFlow<Int> = _selectedMinute.asStateFlow()
    
    private val _isAM = MutableStateFlow(true)
    val isAM: StateFlow<Boolean> = _isAM.asStateFlow()
    
    private val _showTimePicker = MutableStateFlow(false)
    val showTimePicker: StateFlow<Boolean> = _showTimePicker.asStateFlow()
    
    // Validation
    val isValid: StateFlow<Boolean> = combine(
        title,
        query
    ) { titleValue, queryValue ->
        titleValue.isNotBlank() && 
        queryValue.length >= 10
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        false
    )
    
    // Formatted Time Display
    val formattedTime: StateFlow<String> = combine(
        selectedHour,
        selectedMinute,
        isAM
    ) { hour, minute, am ->
        val minuteStr = minute.toString().padStart(2, '0')
        "$hour:$minuteStr ${if (am) "AM" else "PM"}"
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        "12:00 AM"
    )
    
    // Actions
    fun onTitleChanged(newTitle: String) {
        if (newTitle.length <= 50) {
            _title.value = newTitle
        }
    }
    
    fun onQueryChanged(newQuery: String) {
        if (newQuery.length <= 500) {
            _query.value = newQuery
        }
    }
    
    fun onHourSelected(hour: Int) {
        _selectedHour.value = hour
    }
    
    fun onMinuteSelected(minute: Int) {
        _selectedMinute.value = minute
    }
    
    fun toggleAMPM() {
        _isAM.value = !_isAM.value
    }
    
    fun toggleTimePicker() {
        _showTimePicker.value = !_showTimePicker.value
    }
    
    // Save to Supabase
    suspend fun createEcho(userId: String): Result<String> {
        return try {
            // Convert 12-hour to 24-hour format
            var hour24 = _selectedHour.value
            if (!_isAM.value && hour24 != 12) {
                hour24 += 12
            } else if (_isAM.value && hour24 == 12) {
                hour24 = 0
            }
            
            val timeString = String.format(
                "%02d:%02d",
                hour24,
                _selectedMinute.value
            )
            
            val echo = mapOf(
                "user_id" to userId,
                "title" to _title.value.trim(),
                "query" to _query.value.trim(),
                "schedule_time" to timeString,
                "is_active" to true,
                "created_at" to Instant.now().toString()
            )
            
            val response = supabase.postgrest["echoes"]
                .insert(echo)
                .decodeSingle<EchoRecord>()
            
            Result.success(response.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
```

---

## Design Specifications

### Colors
- **Background Gradient:** #ECD1B4 → #F5E6D3 → #FAF0E6
- **Input Fields:** White/50% opacity + backdrop blur
- **Primary Gradient:** #9E7758 → #705748 → #4A4240
- **Borders:** #9E7758 (20%, 40%, 100% opacity variants)
- **Text Dark:** #302D2E
- **Text Medium:** #705748
- **Success Checkmark:** #9E7758 → #705748 gradient

### Typography
- **Labels:** 14sp, Black weight, tracking-tight
- **Input Text:** 16sp, Medium weight
- **Time Display (Collapsed):** 16sp, Black weight
- **Time Display (Center Clock):** 48sp, Black weight
- **Button Text:** 16sp, Black weight
- **Character Counter:** 12sp, Regular, medium brown

### Spacing
- **Screen Padding:** 24dp
- **Between Fields:** 24dp
- **Input Padding:** 20dp horizontal, 16dp vertical
- **Clock Size:** 256dp diameter
- **Hour Button Size:** 40dp
- **Bottom Button Padding:** 24dp

### Animations
- **Time Picker Expand:** 400ms slide-up (cubic-bezier)
- **Button Enable:** Pulse + glow loop (2s)
- **Clock Hand Rotation:** 500ms smooth
- **Hour Selection:** 300ms scale + color transition
- **Success Checkmark:** 600ms with bounce easing
- **Ripple Effect:** 1s ease-out infinite

---

## Implementation Plan

### Files to Create

```
app/src/main/java/com/echoai/echoai/feature/createecho/
├── CreateEchoScreen.kt          (Main UI composable)
├── CreateEchoViewModel.kt       (State management)
└── components/
    ├── CircularTimePicker.kt    (Reusable clock component)
    ├── FormField.kt             (Reusable input component)
    └── CreateEchoButton.kt      (Pulsing create button)
```

### Step 1: CreateEchoViewModel
- Manage form state (title, query, time)
- Validate inputs in real-time
- Format time for display (12-hour) and database (24-hour)
- Handle Supabase insert operation
- **Estimated Time:** 1 hour

### Step 2: CircularTimePicker Component
- Build circular clock layout with Canvas/positioning
- Implement hour button arrangement (trigonometry)
- Add clock hand rotation animation
- Minute selector buttons (:00, :15, :30, :45)
- AM/PM toggle
- **Estimated Time:** 2 hours (most complex part)

### Step 3: CreateEchoScreen UI
- Header with close button
- Title input field with validation
- Query textarea with character counter
- Time picker button (collapsed state)
- Circular time picker (expanded state)
- Create button with pulsing animation
- Success animation overlay
- **Estimated Time:** 1.5 hours

### Step 4: Navigation Wiring
- Add route to navigation graph
- Wire FAB from EchoHomeScreen to CreateEchoScreen
- Handle back navigation (dismiss without saving)
- Refresh home screen after successful creation
- **Estimated Time:** 30 minutes

### Step 5: Testing & Polish
- Validate all inputs work correctly
- Test time conversion (12-hour → 24-hour)
- Verify Supabase save
- Test animations and transitions
- Handle error states
- **Estimated Time:** 1 hour

**Total Estimated Time:** 6 hours

---

## Key Technical Details

### Time Format Conversion

The UI uses 12-hour format with AM/PM, but Supabase stores 24-hour format:

```kotlin
fun convertTo24Hour(hour12: Int, isAM: Boolean): Int {
    return when {
        hour12 == 12 && isAM -> 0      // 12:00 AM = 00:00
        hour12 == 12 && !isAM -> 12    // 12:00 PM = 12:00
        !isAM -> hour12 + 12           // 1:00 PM = 13:00
        else -> hour12                 // 1:00 AM = 01:00
    }
}

// Example: User selects 8:30 AM
// Converted to: "08:30" (24-hour format for database)
```

### Circular Clock Math

Hour buttons are positioned on a circle using trigonometry:

```kotlin
fun getClockPosition(hourIndex: Int, radius: Float): Offset {
    val angle = (hourIndex * 30f) - 90f  // 30° per hour, start at top
    val radian = Math.toRadians(angle.toDouble())
    return Offset(
        x = radius * cos(radian).toFloat(),
        y = radius * sin(radian).toFloat()
    )
}

// Hour mapping: 12→0, 1→1, 2→2, ..., 11→11
```

### Validation Rules

| Field | Min | Max | Rules |
|-------|-----|-----|-------|
| Title | 1 char | 50 chars | Not empty |
| Query | 10 chars | 500 chars | Minimum 10 for real question |
| Time | - | - | Must be selected |

**Create Button:** Enabled only when title is not empty AND query is ≥10 characters

---

## Supabase Integration

### Insert Operation

```kotlin
val echo = mapOf(
    "user_id" to userId,
    "title" to "Stock Market Brief",
    "query" to "What's the JSE performance today?",
    "schedule_time" to "08:30",  // 24-hour format
    "is_active" to true,
    "created_at" to Instant.now().toString()
)

supabase.postgrest["echoes"].insert(echo)
```

### Expected Response

```json
{
  "id": "uuid-here",
  "user_id": "user-uuid",
  "title": "Stock Market Brief",
  "query": "What's the JSE performance today?",
  "schedule_time": "08:30",
  "is_active": true,
  "created_at": "2025-12-13T17:46:00Z",
  "updated_at": "2025-12-13T17:46:00Z"
}
```

---

## Success Criteria (Testing Checklist)

### UI/UX
- [ ] Screen layout matches design (glassmorphic, warm colors)
- [ ] All animations are smooth (no jank)
- [ ] Buttons have clear hover/active states
- [ ] Time picker expands/collapses smoothly
- [ ] Clock hand rotates to selected hour
- [ ] Success animation plays with checkmark + ripple

### Functionality
- [ ] Title input validates (not empty, max 50)
- [ ] Query input validates (min 10, max 500)
- [ ] Character counter updates in real-time
- [ ] Time picker allows selecting any hour/minute/AM-PM
- [ ] Create button disabled until valid
- [ ] Time converts correctly (12-hour → 24-hour)
- [ ] Data saves to Supabase
- [ ] Returns to home screen after success
- [ ] New echo appears in home grid immediately

### Error Handling
- [ ] Network error shows toast message
- [ ] Validation errors show helpful hints
- [ ] Can retry after error without losing data
- [ ] No crashes on edge cases

---

## Current Status

### ✅ Completed (Phase 2.2)
- Home screen with masonry grid
- Real Supabase data fetching
- Pull-to-refresh mechanism
- Notification banner for new results
- Auth gating and navigation

### 🚀 Next Steps (Phase 2.3)
1. **Create CreateEchoViewModel.kt** – State management
2. **Create CircularTimePicker.kt** – Clock component
3. **Create CreateEchoScreen.kt** – Main UI
4. **Wire FAB navigation** – Connect home screen to create screen
5. **Test & Polish** – Verify all functionality

### 📋 After Phase 2.3
- Phase 2.4: Echo Detail Screen (view results, history, edit/delete)
- Phase 2.5: Settings Screen (user preferences, notification settings)
- Phase 3: Real-time Supabase updates and notifications

---

## Design Philosophy

The Create Echo screen embodies Echo AI's aesthetic:

- **Warm & Ethereal:** Cream/tan color palette with glassmorphism
- **Intuitive:** Single screen, no confusing multi-step wizards
- **Premium Feel:** Smooth animations, pulsing buttons, satisfying interactions
- **Accessible:** Clear labels, helpful hints, obvious validation
- **Fast:** Minimal steps to create an echo (3 inputs + create)

---

## Notes for Developer

### Keep in Mind
- Use existing design system (colors, fonts, spacing from EchoHomeScreen)
- Match the warm, ethereal aesthetic throughout
- Smooth animations (300-500ms transitions)
- Haptic feedback on button presses (optional but nice)
- Loading state while saving to Supabase
- Error handling with user-friendly messages

### Questions to Ask
- **Time Picker:** Use Android's native TimePicker or build custom circular one?
  - **Answer:** Build custom to match React demo exactly
- **Category Detection:** Should we auto-detect category from title?
  - **Answer:** Not in MVP, we'll add later
- **Validation Hints:** Show error messages or just disable button?
  - **Answer:** Show helpful hints below button (see demo)

---

## Summary

Phase 2.3 brings the **Create Echo Screen** to life—a beautiful, intuitive form where users define new automated information lookups. The circular clock time picker is the centerpiece, providing a premium, satisfying interaction that matches the warm aesthetic of Echo AI.

Once complete, users can create echoes from the home screen, and the app will automatically run them on schedule, fetching results from Perplexity API and displaying them in the news feed.

**Ready to build!** 🚀
