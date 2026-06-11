package com.example.lingualearn;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.lingualearn.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupNavigation();
        checkLoginStatus();
        setupBackNavigation();
    }

    private void setupNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_dashboard) {
                replaceFragment(new DashboardFragment());
            } else if (id == R.id.nav_quiz) {
                replaceFragment(new QuizFragment());
            } else if (id == R.id.nav_ai) {
                replaceFragment(new AITeacherFragment());
            } else if (id == R.id.nav_camera) {
                replaceFragment(new CameraFragment());
            } else if (id == R.id.nav_logout) {
                showLogoutDialog();
                return false; // On ne sélectionne pas visuellement l'item logout
            }
            return true;
        });
    }

    private void setupBackNavigation() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // Si la barre de navigation est visible et qu'on n'est pas sur le Dashboard, on y revient
                if (binding.bottomNavigation.getVisibility() == View.VISIBLE && 
                    binding.bottomNavigation.getSelectedItemId() != R.id.nav_dashboard) {
                    binding.bottomNavigation.setSelectedItemId(R.id.nav_dashboard);
                } else {
                    // Sinon, comportement normal (fermer l'app)
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    private void checkLoginStatus() {
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        boolean isLoggedIn = prefs.getBoolean("isLoggedIn", false);

        if (isLoggedIn) {
            binding.bottomNavigation.setVisibility(View.VISIBLE);
            replaceFragment(new DashboardFragment());
            binding.bottomNavigation.setSelectedItemId(R.id.nav_dashboard);
        } else {
            binding.bottomNavigation.setVisibility(View.GONE);
            replaceFragment(new LoginFragment());
        }
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Déconnexion")
                .setMessage("Voulez-vous vraiment vous déconnecter ?")
                .setPositiveButton("Oui", (dialog, which) -> {
                    getSharedPreferences("app_prefs", MODE_PRIVATE).edit().putBoolean("isLoggedIn", false).apply();
                    checkLoginStatus();
                })
                .setNegativeButton("Non", null)
                .show();
    }

    public void onLoginSuccess() {
        binding.bottomNavigation.setVisibility(View.VISIBLE);
        replaceFragment(new DashboardFragment());
        binding.bottomNavigation.setSelectedItemId(R.id.nav_dashboard);
    }

    public void replaceFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .setCustomAnimations(
                        R.anim.slide_in_right,
                        R.anim.slide_out_left
                )
                .replace(R.id.container, fragment)
                .commit();
    }
}
