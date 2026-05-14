# LLM ChatBot App 🤖
An Android chatbot application powered by the **Gemini 2.5 Flash API**, built as part of **SIT708 Task 8.1** at Deakin University.

## Overview
The LLM ChatBot app lets users log in with a username, send messages to Google's Gemini AI, and receive markdown-rendered responses in a polished chat interface. All conversation history is persisted locally using **Room** (SQLite), so previous sessions are reloaded on login. Multi-turn context is maintained in-memory so the model remembers earlier messages within a session.

---

## Features

- **Login Screen**
  - Enter a username to enter the chat interface
  - Chat history is scoped and reloaded per username from the Room database

- **Chat Interface**
  - Send messages to the Gemini 2.5 Flash API
  - "Thinking..." placeholder displayed while awaiting a response
  - Multi-turn conversation context — the model receives full session history on every request
  - Timestamps on every message bubble in 12-hour format (e.g. `02:45 PM`)

- **Markdown Rendering**
  - Bot responses rendered with the **Markwon** library, supporting bold text, bullet points, and code spans

- **Chat History**
  - Messages persisted to a Room database and reloaded on login
  - Clear history via the toolbar menu — resets both the database and the in-memory conversation context

---

## Screenshots

*(Add screenshots here)*

| Login Screen | Chat Interface |
|---|---|
| <img width="401" height="885" alt="image" src="https://github.com/user-attachments/assets/4bba9f64-aa48-4564-b1fa-1de2ecf017dc" />| <img width="399" height="886" alt="image" src="https://github.com/user-attachments/assets/74082356-2a99-44ca-b4d4-e5fbfde92b40" />|

---

## Tech Stack

| Component | Technology |
|---|---|
| Language | Java |
| UI | XML Layouts, Material Design Components |
| AI Backend | Gemini 2.5 Flash API (Google) |
| HTTP Client | OkHttp (async `enqueue`) |
| Database | Room (SQLite) — `@Entity`, `@Dao`, `@Database` |
| Markdown | Markwon library |
| Threading | `ExecutorService` + `runOnUiThread` |
| Timestamps | `System.currentTimeMillis()` + `SimpleDateFormat` |
| Min SDK | API 24 |
| Target SDK | API 35 |

---

## Project Structure

```
app/src/main/
│
├── java/com/example/llmchatbot/
│   ├── model/
│   │   └── ChatMessage.java            — Room @Entity: message text, role, username, timestamp
│   ├── database/
│   │   ├── AppDatabase.java            — RoomDatabase singleton with double-checked locking
│   │   └── MessageDao.java             — @Insert, @Query (by username), @Delete operations
│   ├── api/
│   │   └── GeminiApiClient.java        — OkHttp client: builds multi-turn JSON payload, parses response
│   └── ui/
│       ├── LoginActivity.java          — Username entry and navigation to chat
│       ├── ChatActivity.java           — Main chat screen, history loading, clear history flow
│       └── ChatAdapter.java            — RecyclerView adapter with dual view types + Markwon rendering
│
└── res/
    └── layout/
        ├── activity_login.xml
        ├── activity_chat.xml
        ├── item_message_user.xml
        └── item_message_bot.xml
```

---

## Setup & Configuration

### Prerequisites
- Android Studio (Hedgehog or later recommended)
- Android device or emulator running **API 24 or higher**
- A valid **Gemini API key** from [Google AI Studio](https://aistudio.google.com/)

### Steps

1. **Clone the repository**
   ```bash
   git clone https://github.com/BikuDas-Deakin/SIT708_8.1_LLMChatBot.git
   ```

2. **Open in Android Studio**
   - File → Open → select the cloned folder
   - Wait for Gradle sync to complete

3. **Add your Gemini API key**
   - Open `GeminiApiClient.java`
   - Replace the placeholder with your key:
     ```java
     private static final String API_KEY = "YOUR_GEMINI_API_KEY_HERE";
     ```

4. **Run the app**
   - Select an emulator or connected device (API 24+)
   - Click **Run ▶**

---

## Key Implementation Notes

### Gemini API Integration (`GeminiApiClient.java`)
Uses **OkHttp** with asynchronous `enqueue` calls to the Gemini `generateContent` endpoint. Each request includes the full in-memory `conversationHistory` list as a `contents` array, where each element has a `role` (`"user"` or `"model"`) and a `parts` array containing the message text. The reply is extracted by traversing: `candidates[0] → content → parts[0] → text`.

### Room Database (`AppDatabase.java`, `MessageDao.java`, `ChatMessage.java`)
`ChatMessage` is annotated with `@Entity`, defining a `messages` table with an auto-generated primary key, role, username, text, and a Unix millisecond timestamp. The `AppDatabase` singleton uses double-checked locking with a `volatile` instance variable. All database operations run on a dedicated background thread via `ExecutorService`, with results posted back to the UI using `runOnUiThread`.

### RecyclerView with Dual View Types (`ChatAdapter.java`)
Overrides `getItemViewType()` to return different constants for user vs. bot messages, inflating `item_message_user.xml` or `item_message_bot.xml` accordingly. Bot message text is rendered using the **Markwon** library to correctly display bold, bullets, and inline code returned by the Gemini API. User messages use plain `setText`.

### Timestamps
A Unix millisecond timestamp is stored in Room at insertion time via `System.currentTimeMillis()` in `ChatActivity`. The adapter formats it for display using `SimpleDateFormat("hh:mm a")`, producing strings like `02:45 PM`, rendered in a `TextView` inside both message bubble layouts.

---

## YouTube Demo

Watch the full 4–5 minute demonstration here:  
**[https://youtu.be/PLACEHOLDER](https://youtu.be/n8Slz068UNw)**

---

## AI Assistance Declaration

This project was completed with supplementary assistance from **Claude (Anthropic)**. The AI tool was used to assist with the following specific areas:

- Gemini API integration using OkHttp, including constructing the multi-turn JSON request payload and parsing the nested response in `GeminiApiClient.java`
- Room database setup using `@Entity`, `@Dao`, and `@Database`, including the singleton pattern with double-checked locking in `AppDatabase.java` and `MessageDao.java`
- RecyclerView adapter with dual view types for user and bot message bubbles, and Markwon integration for markdown rendering in `ChatAdapter.java`
- Conversation history feature including per-user database queries, background thread execution using `ExecutorService`, and the clear history flow in `ChatActivity.java`
- Diagnosing a JSON parsing issue caused by incorrect traversal of the Gemini API response structure (`candidates[0].content.parts[0].text`)

All final decisions, testing, and submission were carried out by the student. See the full LLM Declaration Statement in the submission document for annotated prompt details.

---

## References

- Android Developers. (2024). *Room persistence library*. https://developer.android.com/training/data-storage/room
- Android Developers. (2024). *RecyclerView*. https://developer.android.com/reference/androidx/recyclerview/widget/RecyclerView
- Android Developers. (2024). *ExecutorService — Android threading guide*. https://developer.android.com/guide/background/threading
- Google. (2024). *Gemini API — generateContent reference*. https://ai.google.dev/api/generate-content
- Square. (2024). *OkHttp documentation*. https://square.github.io/okhttp/
- Noties. (2024). *Markwon — Markdown rendering library for Android*. https://noties.io/Markwon/
- Android Developers. (2024). *Material Design Components for Android*. https://m3.material.io/develop/android

---

## Author

**Bisheshwar Das (Biku)** — S225010182  
SIT708 Mobile Application Development, Deakin University, T1 2026
