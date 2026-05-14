package com.example.llmchatbot;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ChatActivity extends AppCompatActivity {

    private RecyclerView rvMessages;
    private EditText etMessage;
    private ImageButton btnSend;
    private TextView tvWelcome;

    private com.example.chatbot.ChatAdapter adapter;
    private List<com.example.chatbot.ChatMessage> messageList;

    private String username;
    private AppDatabase db;
    private GeminiApiClient geminiClient;
    private ExecutorService executor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        username = getIntent().getStringExtra("USERNAME");
        if (username == null) username = "User";

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("LetsChat");
        }

        tvWelcome  = findViewById(R.id.tvWelcome);
        rvMessages = findViewById(R.id.rvMessages);
        etMessage  = findViewById(R.id.etMessage);
        btnSend    = findViewById(R.id.btnSend);

        tvWelcome.setText("Welcome, " + username + "!");

        db = AppDatabase.getInstance(this);
        geminiClient = new GeminiApiClient();
        executor = Executors.newSingleThreadExecutor();

        messageList = new ArrayList<>();
        adapter = new ChatAdapter(messageList);
        rvMessages.setLayoutManager(new LinearLayoutManager(this));
        rvMessages.setAdapter(adapter);

        loadChatHistory();

        btnSend.setOnClickListener(v -> sendMessage());
    }

    private void loadChatHistory() {
        executor.execute(() -> {
            List<ChatMessage> history = db.messageDao().getMessagesForUser(username);
            runOnUiThread(() -> {
                messageList.addAll(history);
                adapter.notifyDataSetChanged();
                scrollToBottom();
            });
        });
    }

    private void sendMessage() {
        String text = etMessage.getText().toString().trim();
        if (TextUtils.isEmpty(text)) return;

        etMessage.setText("");

        ChatMessage userMsg = new ChatMessage(username, text, true, System.currentTimeMillis());
        addMessage(userMsg);
        saveMessage(userMsg);

        // Add a "thinking..." placeholder
        ChatMessage thinkingMsg = new ChatMessage(username, "Thinking...", false, System.currentTimeMillis());
        addMessage(thinkingMsg);
        int thinkingIndex = messageList.size() - 1;

        geminiClient.sendMessage(text, new GeminiApiClient.ResponseCallback() {
            @Override
            public void onSuccess(String responseText) {
                runOnUiThread(() -> {
                    // Replace thinking placeholder with actual response
                    messageList.remove(thinkingIndex);
                    adapter.notifyItemRemoved(thinkingIndex);

                    ChatMessage botMsg = new ChatMessage(username, responseText, false, System.currentTimeMillis());
                    addMessage(botMsg);
                    saveMessage(botMsg);
                });
            }

            @Override
            public void onFailure(String error) {
                runOnUiThread(() -> {
                    messageList.remove(thinkingIndex);
                    adapter.notifyItemRemoved(thinkingIndex);

                    ChatMessage errMsg = new ChatMessage(username,
                            "Sorry, I couldn't get a response. Please check your API key or network.",
                            false, System.currentTimeMillis());
                    addMessage(errMsg);
                });
            }
        });
    }

    private void addMessage(ChatMessage msg) {
        messageList.add(msg);
        adapter.notifyItemInserted(messageList.size() - 1);
        scrollToBottom();
    }

    private void saveMessage(ChatMessage msg) {
        executor.execute(() -> db.messageDao().insertMessage(msg));
    }

    private void scrollToBottom() {
        if (messageList.size() > 0) {
            rvMessages.smoothScrollToPosition(messageList.size() - 1);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_chat, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_clear) {
            executor.execute(() -> {
                db.messageDao().clearHistoryForUser(username);
                runOnUiThread(() -> {
                    messageList.clear();
                    adapter.notifyDataSetChanged();
                    Toast.makeText(this, "Chat history cleared", Toast.LENGTH_SHORT).show();
                });
            });
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
