package com.example.lingualearn.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.lingualearn.data.local.ChatEntity;
import com.example.lingualearn.repository.ChatRepository;

import java.util.List;

public class AITeacherViewModel extends AndroidViewModel {

    private ChatRepository repository;
    private LiveData<List<ChatEntity>> chatHistory;

    public AITeacherViewModel(@NonNull Application application) {
        super(application);
        repository = new ChatRepository(application);
        chatHistory = repository.getAllMessages();
    }

    public LiveData<List<ChatEntity>> getChatHistory() {
        return chatHistory;
    }

    public void insertMessage(String text, boolean isUser) {
        ChatEntity message = new ChatEntity(text, isUser, System.currentTimeMillis());
        repository.insertMessage(message);
    }

    public void clearHistory() {
        repository.clearHistory();
    }
}
