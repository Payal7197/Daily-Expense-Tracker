## Daily Expense Tracker – Beginner Friendly Android App

**Stack**: Java, XML Layouts, Material Design Components  
**Goal**: Simple, readable code you can learn from, with a unique dashboard-style UI.

### Features
- **Track today's expenses**
  - Add expenses with title, amount, and category (with emojis: 🍔 Food, 🚗 Transport, 🛍️ Shopping, 💡 Bills, 🎮 Fun, 📦 Other)
  - See a clean list of everything you spent today
- **Daily cap meter (unique UI feature)**
  - Set a daily spending cap using a slider
  - See a colorful progress meter that shows how close you are to the cap
  - Meter changes color: Green (safe) → Orange (warning) → Red (over limit)
- **Streak tracking**
  - "Streak" card shows how many days in a row you stayed under your cap
  - Motivates you to keep spending under control
- **Smart insights**
  - "Tiny Insight" card gives helpful tips based on your spending
  - Different messages based on how close you are to your daily cap
- **Beginner-friendly architecture**
  - No databases, no complicated layers
  - In-memory repository so you can focus on UI and basic logic
  - Clean separation: Model → Repository → Adapter → Activity

### Project Structure (Important Files)
- `app/build.gradle.kts` – Android and library configuration (Java, Material Components)
- `MainActivity.java` – Main screen with all features and UI logic
- `model/Expense.java` – Simple data class for a single expense
- `data/ExpenseRepository.java` – Keeps expenses in memory (Singleton pattern)
- `adapter/ExpenseAdapter.java` – RecyclerView adapter for displaying expenses
- `res/layout/activity_main.xml` – Main screen layout with cards and RecyclerView
- `res/layout/item_expense.xml` – Layout for each expense item in the list
- `res/layout/dialog_add_expense.xml` – Dialog for adding new expenses
- `res/values/colors.xml` – Color palette (dark theme with teal accents)
- `res/values/strings.xml` – All text strings

### How to Open and Run
1. **Open in Android Studio**
   - Start Android Studio
   - Click **"Open"** and choose the `D:\android_project` folder
2. **Let Gradle Sync**
   - Wait for the sync to finish (bottom status bar)
   - Make sure there are no red errors in the Gradle sync
3. **Run the App**
   - Connect an Android device or start an emulator (Android 8.0+ recommended)
   - Press the green **Run** button and select the `app` configuration

### How the Code Works (High Level)
- **Data Layer**
  - `ExpenseRepository` uses Singleton pattern to hold a list of `Expense` items
  - Simple methods: `addExpense()`, `removeExpense()`, `getTodayExpenses()`, `getTodayTotal()`
- **UI Layer**
  - `MainActivity` handles all UI logic and user interactions
  - Uses RecyclerView with `ExpenseAdapter` to display expenses
  - Custom dialog for adding expenses with category selection
  - Real-time updates: when you add an expense, UI refreshes automatically
- **Unique Features**
  - **Daily Cap Slider**: SeekBar that lets you set spending limit (₹0 - ₹10,000)
  - **Progress Meter**: Visual indicator showing spending percentage with color coding
  - **Streak Counter**: Tracks consecutive days under cap (simplified logic)
  - **Insight Messages**: Context-aware tips based on spending behavior

### Code Highlights (Beginner-Friendly)
- **Clear Comments**: Every class and method has JavaDoc comments explaining what it does
- **Simple Patterns**: Uses basic Android patterns (Singleton, Adapter, ViewHolder)
- **No Complex Dependencies**: Just standard Android libraries (AppCompat, Material, RecyclerView)
- **Easy to Extend**: Well-organized code structure makes it easy to add features

### Notes & Next Steps (For You to Practice)
- Right now, data is **not saved** when the app closes (on purpose, to keep it simple)
  - As a next step, you can try:
    - Using SharedPreferences to save daily cap
    - Using Room Database to persist expenses
    - Adding swipe-to-delete functionality
- Ideas to extend:
  - Add a weekly/monthly summary screen
  - Add simple charts (bar chart per day)
  - Add expense editing functionality
  - Add date filtering (view expenses by date)
  - Add export to CSV feature

The code is intentionally straightforward and heavily commented so you can safely experiment, break things, and learn. Feel free to ask for explanations on any file or section of the code!
