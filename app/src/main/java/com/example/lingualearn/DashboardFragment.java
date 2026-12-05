package com.example.lingualearn;

import android.os.Bundle;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.lingualearn.data.local.QuizScoreEntity;
import com.example.lingualearn.databinding.FragmentDashboardBinding;
import com.example.lingualearn.viewmodel.QuizViewModel;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DashboardFragment extends Fragment {

    private FragmentDashboardBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.btnLogout.setOnClickListener(v -> ((MainActivity) requireActivity()).showLogoutDialog());

        QuizViewModel quizViewModel = new ViewModelProvider(this).get(QuizViewModel.class);
        quizViewModel.getAllScores().observe(getViewLifecycleOwner(), this::showStatistics);
    }

    private void showStatistics(List<QuizScoreEntity> scores) {
        // Les scores sont triés du plus récent au plus ancien : la 1re occurrence d'une langue est son dernier résultat.
        Map<String, QuizScoreEntity> latestByLanguage = new LinkedHashMap<>();
        QuizScoreEntity best = null;
        for (QuizScoreEntity entity : scores) {
            if (!latestByLanguage.containsKey(entity.getLanguage())) {
                latestByLanguage.put(entity.getLanguage(), entity);
            }
            if (entity.getTotalQuestions() > 0 && (best == null || ratio(entity) > ratio(best))) {
                best = entity;
            }
        }

        binding.tvTotalQuizzes.setText(String.valueOf(scores.size()));
        binding.tvLanguagesCount.setText(String.valueOf(latestByLanguage.size()));
        binding.tvBestScore.setText(best == null
                ? getString(R.string.dashboard_best_none)
                : getString(R.string.quiz_score_format, best.getScore(), best.getTotalQuestions()));

        binding.statsContainer.removeAllViews();
        binding.tvNoStats.setVisibility(scores.isEmpty() ? View.VISIBLE : View.GONE);
        for (QuizScoreEntity entity : latestByLanguage.values()) {
            addStatCard(entity);
        }
    }

    private static double ratio(QuizScoreEntity e) {
        return (double) e.getScore() / e.getTotalQuestions();
    }

    private int resolveThemeColor(int attrResId) {
        TypedValue typedValue = new TypedValue();
        requireContext().getTheme().resolveAttribute(attrResId, typedValue, true);
        return typedValue.data;
    }

    private void addStatCard(QuizScoreEntity entity) {
        float d = getResources().getDisplayMetrics().density;
        int accent = LanguageStyle.accent(entity.getLanguage());
        int total = entity.getTotalQuestions();

        MaterialCardView card = new MaterialCardView(requireContext());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, (int) (10 * d));
        card.setLayoutParams(params);
        card.setCardElevation(0f);
        card.setRadius(16 * d);
        card.setCardBackgroundColor(resolveThemeColor(com.google.android.material.R.attr.colorSurface));
        card.setStrokeColor(resolveThemeColor(com.google.android.material.R.attr.colorSurfaceVariant));
        card.setStrokeWidth((int) d);

        LinearLayout column = new LinearLayout(requireContext());
        column.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * d);
        column.setPadding(pad, pad, pad, pad);

        // Ligne 1 : drapeau + langue à gauche, score à droite
        LinearLayout top = new LinearLayout(requireContext());
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(android.view.Gravity.CENTER_VERTICAL);

        TextView tvLang = new TextView(requireContext());
        tvLang.setText(LanguageStyle.flag(entity.getLanguage()) + "  " + entity.getLanguage());
        tvLang.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_TitleMedium);
        tvLang.setTextColor(resolveThemeColor(com.google.android.material.R.attr.colorOnSurface));
        tvLang.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView tvScore = new TextView(requireContext());
        tvScore.setText(getString(R.string.quiz_score_format, entity.getScore(), total));
        tvScore.setTextAppearance(R.style.TextAppearance_Lingua_HeadlineSmall);
        tvScore.setTextColor(accent);

        top.addView(tvLang);
        top.addView(tvScore);

        // Ligne 2 : niveau
        TextView tvLevel = new TextView(requireContext());
        tvLevel.setText(entity.getLevel());
        tvLevel.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_BodyMedium);
        tvLevel.setTextColor(resolveThemeColor(com.google.android.material.R.attr.colorOnSurfaceVariant));
        tvLevel.setPadding(0, (int) (2 * d), 0, (int) (12 * d));

        // Ligne 3 : progression dans la couleur de la langue
        LinearProgressIndicator progress = new LinearProgressIndicator(requireContext());
        progress.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        progress.setTrackCornerRadius((int) (3 * d));
        progress.setTrackThickness((int) (6 * d));
        progress.setIndicatorColor(accent);
        progress.setTrackColor(resolveThemeColor(com.google.android.material.R.attr.colorSurfaceVariant));
        progress.setProgress(total > 0 ? entity.getScore() * 100 / total : 0);

        column.addView(top);
        column.addView(tvLevel);
        column.addView(progress);
        card.addView(column);
        binding.statsContainer.addView(card);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
