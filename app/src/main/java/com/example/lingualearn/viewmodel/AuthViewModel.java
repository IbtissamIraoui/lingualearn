package com.example.lingualearn.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.lingualearn.repository.AuthRepository;
import com.google.firebase.auth.FirebaseUser;

public class AuthViewModel extends AndroidViewModel {

    private AuthRepository authRepository;

    public AuthViewModel(@NonNull Application application) {
        super(application);
        authRepository = new AuthRepository();
    }

    public FirebaseUser getCurrentUser() {
        return authRepository.getCurrentUser();
    }

    public LiveData<Boolean> login(String email, String password) {
        return authRepository.login(email, password);
    }

    public LiveData<Boolean> register(String email, String password) {
        return authRepository.register(email, password);
    }

    public void logout() {
        authRepository.logout();
    }
}
