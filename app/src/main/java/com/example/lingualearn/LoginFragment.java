package com.example.lingualearn;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.lingualearn.databinding.FragmentLoginBinding;
import com.example.lingualearn.viewmodel.AuthViewModel;

public class LoginFragment extends Fragment {

    private FragmentLoginBinding binding;

    private AuthViewModel authViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentLoginBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        // Check if user is already logged in (Firebase persist session)
        if (authViewModel.getCurrentUser() != null) {
            loginSuccess();
        }

        binding.btnLogin.setOnClickListener(v -> {
            String email = binding.etEmail.getText().toString();
            String password = binding.etPassword.getText().toString();

            if (!email.isEmpty() && password.length() >= 6) {
                authViewModel.login(email, password).observe(getViewLifecycleOwner(), success -> {
                    if (success) {
                        loginSuccess();
                    } else {
                        Toast.makeText(getContext(), "Échec de connexion (vérifiez l'email/mot de passe ou créez un compte)", Toast.LENGTH_LONG).show();
                    }
                });
            } else {
                Toast.makeText(getContext(), "Email valide et mot de passe (6+ chars) requis", Toast.LENGTH_SHORT).show();
            }
        });

        binding.btnRegister.setOnClickListener(v -> {
            String email = binding.etEmail.getText().toString();
            String password = binding.etPassword.getText().toString();
            
            if (!email.isEmpty() && password.length() >= 6) {
                authViewModel.register(email, password).observe(getViewLifecycleOwner(), success -> {
                    if (success) {
                        Toast.makeText(getContext(), "Inscription réussie", Toast.LENGTH_SHORT).show();
                        loginSuccess();
                    } else {
                        Toast.makeText(getContext(), "Échec de l'inscription (email peut-être déjà utilisé)", Toast.LENGTH_LONG).show();
                    }
                });
            } else {
                Toast.makeText(getContext(), "Email valide et mot de passe (6+ chars) requis", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loginSuccess() {
        SharedPreferences prefs = requireActivity().getSharedPreferences("app_prefs", Context.MODE_PRIVATE);
        prefs.edit().putBoolean("isLoggedIn", true).apply();

        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).onLoginSuccess();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
