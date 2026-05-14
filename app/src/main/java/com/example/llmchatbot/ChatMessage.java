package com.example.chatbot;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "messages")
public class ChatMessage {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String username;
    public String content;
    public boolean isUser;     // true = sent by user, false = bot
    public long timestamp;

    public ChatMessage(String username, String content, boolean isUser, long timestamp) {
        this.username = username;
        this.content = content;
        this.isUser = isUser;
        this.timestamp = timestamp;
    }
}
