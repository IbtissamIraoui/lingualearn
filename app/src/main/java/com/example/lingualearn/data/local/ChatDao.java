package com.example.lingualearn.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ChatDao {
    @Insert
    void insertMessage(ChatEntity message);

    @Query("SELECT * FROM chat_history ORDER BY timestamp ASC")
    LiveData<List<ChatEntity>> getAllMessages();
    
    @Query("DELETE FROM chat_history")
    void clearHistory();
}
