package com.example.lingualearn;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.lingualearn.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private int statusBarInset = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // L'app dessine sous la barre d'état : on décale le contenu des écrans connectés pour ne rien masquer.
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.statusBars());
            statusBarInset = bars.top;
            applyTopInset();
            return windowInsets;
        });

        setupNavigation();
        checkLoginStatus();
        setupBackNavigation();
    }

    private void setupNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_dashboard) {
                replaceFragment(new HomeFragment());
            } else if (id == R.id.nav_profile) {
                replaceFragment(new DashboardFragment());
            } else if (id == R.id.nav_quiz) {
                replaceFragment(new QuizFragment());
            } else if (id == R.id.nav_ai) {
                replaceFragment(new AITeacherFragment());
            } else if (id == R.id.nav_camera) {
                replaceFragment(new CameraFragment());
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
            replaceFragment(new HomeFragment());
            binding.bottomNavigation.setSelectedItemId(R.id.nav_dashboard);
        } else {
            binding.bottomNavigation.setVisibility(View.GONE);
            replaceFragment(new LoginFragment());
        }
        applyTopInset();
    }

    /** L'écran de connexion couvre toute la fenêtre ; les autres écrans commencent sous la barre d'état. */
    private void applyTopInset() {
        boolean loggedInUi = binding.bottomNavigation.getVisibility() == View.VISIBLE;
        binding.container.setPadding(0, loggedInUi ? statusBarInset : 0, 0, 0);
    }

    public void showLogoutDialog() {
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

    /** Utilisé par l'accueil : le bouton « Commencer » du parcours ouvre l'onglet Quiz. */
    public void openQuizTab() {
        binding.bottomNavigation.setSelectedItemId(R.id.nav_quiz);
    }

    public void onLoginSuccess() {
        binding.bottomNavigation.setVisibility(View.VISIBLE);
        applyTopInset();
        replaceFragment(new HomeFragment());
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
