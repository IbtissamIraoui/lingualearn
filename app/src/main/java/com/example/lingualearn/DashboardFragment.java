package com.example.lingualearn;

import android.content.Context;
import android.content.SharedPreferences;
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

import com.example.lingualearn.databinding.FragmentDashboardBinding;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.progressindicator.LinearProgressIndicator;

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
        loadStatistics();
    }

    private void loadStatistics() {
        if (getActivity() == null) return;
        SharedPreferences prefs = getActivity().getSharedPreferences("stats", Context.MODE_PRIVATE);
        Map<String, ?> allStats = prefs.getAll();

        // Update quick stat cards
        binding.tvTotalQuizzes.setText(String.valueOf(allStats.size()));
        binding.tvLanguagesCount.setText(String.valueOf(allStats.size()));

        // Find best score
        int bestScore = 0;
        for (Map.Entry<String, ?> entry : allStats.entrySet()) {
            String info = entry.getValue().toString();
            try {
                int score = Integer.parseInt(info.substring(0, 1));
                if (score > bestScore) bestScore = score;
            } catch (Exception ignored) {}
        }
        binding.tvBestScore.setText(bestScore > 0 ? bestScore + "/5" : "--");

        if (allStats.isEmpty()) {
            binding.tvNoStats.setVisibility(View.VISIBLE);
        } else {
            binding.tvNoStats.setVisibility(View.GONE);
            binding.statsContainer.removeAllViews();

            for (Map.Entry<String, ?> entry : allStats.entrySet()) {
                addStatCard(entry.getKey(), entry.getValue().toString());
            }
        }
    }

    private int resolveThemeColor(int attrResId) {
        TypedValue typedValue = new TypedValue();
        requireContext().getTheme().resolveAttribute(attrResId, typedValue, true);
        return typedValue.data;
    }

    private void addStatCard(String language, String info) {
        MaterialCardView card = new MaterialCardView(requireContext());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        int marginDp = (int) (12 * getResources().getDisplayMetrics().density);
        params.setMargins(0, 0, 0, marginDp);
        card.setLayoutParams(params);
        card.setCardElevation(2f * getResources().getDisplayMetrics().density);
        card.setRadius(20f * getResources().getDisplayMetrics().density);
        card.setStrokeWidth(0);

        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        int padDp = (int) (20 * getResources().getDisplayMetrics().density);
        layout.setPadding(padDp, padDp, padDp, padDp);

        // Language name
        TextView tvLang = new TextView(requireContext());
        tvLang.setText(language);
        tvLang.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_TitleMedium);
        tvLang.setTextColor(resolveThemeColor(androidx.appcompat.R.attr.colorPrimary));

        // Score info
        TextView tvInfo = new TextView(requireContext());
        tvInfo.setText(info);
        int infoPad = (int) (8 * getResources().getDisplayMetrics().density);
        tvInfo.setPadding(0, infoPad, 0, infoPad);
        tvInfo.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_BodyLarge);
        tvInfo.setTextColor(resolveThemeColor(com.google.android.material.R.attr.colorOnSurface));

        // Progress bar
        LinearProgressIndicator progressIndicator = new LinearProgressIndicator(requireContext());
        progressIndicator.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        progressIndicator.setTrackCornerRadius((int) (4 * getResources().getDisplayMetrics().density));
        progressIndicator.setTrackThickness((int) (8 * getResources().getDisplayMetrics().density));
        progressIndicator.setIndicatorColor(resolveThemeColor(androidx.appcompat.R.attr.colorPrimary));
        progressIndicator.setTrackColor(ContextCompat.getColor(requireContext(), R.color.md_theme_light_surfaceVariant));

        if (info.contains("/5")) {
            try {
                int score = Integer.parseInt(info.substring(0, 1));
                progressIndicator.setProgress(score * 20);
            } catch (Exception e) {
                progressIndicator.setProgress(0);
            }
        }

        layout.addView(tvLang);
        layout.addView(tvInfo);
        layout.addView(progressIndicator);
        card.addView(layout);

        binding.statsContainer.addView(card);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
