package com.example.lingualearn.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.lingualearn.data.local.AppDatabase;
import com.example.lingualearn.data.local.ChatDao;
import com.example.lingualearn.data.local.ChatEntity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ChatRepository {
    private ChatDao chatDao;
    private LiveData<List<ChatEntity>> allMessages;
    private static final ExecutorService databaseWriteExecutor = Executors.newFixedThreadPool(4);

    public ChatRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        chatDao = db.chatDao();
        allMessages = chatDao.getAllMessages();
    }

    public LiveData<List<ChatEntity>> getAllMessages() {
        return allMessages;
    }

    public void insertMessage(ChatEntity message) {
        databaseWriteExecutor.execute(() -> {
            chatDao.insertMessage(message);
            syncMessageToFirestore(message);
        });
    }

    private void syncMessageToFirestore(ChatEntity message) {
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            
            Map<String, Object> msgData = new HashMap<>();
            msgData.put("text", message.getText());
            msgData.put("isUser", message.isUser());
            msgData.put("timestamp", message.getTimestamp());

            db.collection("users").document(uid)
              .collection("chat_history").add(msgData);
        }
    }
    
    public void clearHistory() {
        databaseWriteExecutor.execute(() -> {
            chatDao.clearHistory();
        });
    }
}
