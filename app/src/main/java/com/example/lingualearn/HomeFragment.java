package com.example.lingualearn;

import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.lingualearn.data.local.QuizScoreEntity;
import com.example.lingualearn.databinding.FragmentHomeBinding;
import com.example.lingualearn.quiz.StreakCalculator;
import com.example.lingualearn.viewmodel.QuizViewModel;

import java.util.ArrayList;
import java.util.List;
import java.util.TimeZone;

/** Accueil : parcours de quiz (étapes faites / en cours / à venir), série de jours et XP. */
public class HomeFragment extends Fragment {

    private static final int STEPS = 5;
    private static final int XP_PER_POINT = 10;
    /** Décalage horizontal (dp) de chaque étape par rapport au centre : crée le zigzag. */
    private static final int[] ZIGZAG_DP = {0, 44, 70, 30, -20};
    private static final int NODE_DP = 76;
    private static final int STEP_DP = 104;

    private FragmentHomeBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        QuizViewModel viewModel = new ViewModelProvider(this).get(QuizViewModel.class);
        viewModel.getAllScores().observe(getViewLifecycleOwner(), this::render);
    }

    private void render(List<QuizScoreEntity> scores) {
        List<Long> timestamps = new ArrayList<>();
        int points = 0;
        for (QuizScoreEntity s : scores) {
            timestamps.add(s.getTimestamp());
            points += s.getScore();
        }
        int streak = StreakCalculator.currentStreak(timestamps, System.currentTimeMillis(), TimeZone.getDefault());
        binding.tvStreak.setText("🔥 " + streak);
        binding.tvXp.setText("⚡ " + points * XP_PER_POINT);

        int done = Math.min(scores.size(), STEPS);
        binding.tvUnitLabel.setText(done >= STEPS
                ? getString(R.string.home_unit_done)
                : getString(R.string.home_unit_progress, done + 1, STEPS));
        buildPath(done);
    }

    private void buildPath(int done) {
        FrameLayout container = binding.pathContainer;
        container.removeAllViews();
        float d = getResources().getDisplayMetrics().density;
        container.post(() -> {
            if (binding == null) return;
            int centerX = container.getWidth() / 2;
            for (int i = 0; i < STEPS; i++) {
                boolean isDone = i < done;
                boolean isCurrent = i == done;

                ImageView node = new ImageView(requireContext());
                node.setBackgroundResource(isDone ? R.drawable.bg_node_done
                        : isCurrent ? R.drawable.bg_node_current : R.drawable.bg_node_locked);
                node.setImageResource(isDone ? R.drawable.ic_node_check
                        : isCurrent ? R.drawable.ic_node_star : R.drawable.ic_node_lock);
                node.setScaleType(ImageView.ScaleType.CENTER);
                node.setPadding(0, 0, 0, (int) (6 * d));
                node.setContentDescription(getString(isDone ? R.string.home_unit_done : R.string.home_start));
                int size = (int) (NODE_DP * d);
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(size, size);
                lp.leftMargin = centerX - size / 2 + (int) (ZIGZAG_DP[i] * d);
                lp.topMargin = (int) ((16 + i * STEP_DP) * d);
                container.addView(node, lp);

                if (isDone || isCurrent) {
                    node.setOnClickListener(v -> ((MainActivity) requireActivity()).openQuizTab());
                }
                if (isCurrent) addStartBubble(container, lp, d);
            }
        });
    }

    private void addStartBubble(FrameLayout container, FrameLayout.LayoutParams nodeLp, float d) {
        TextView bubble = new TextView(requireContext());
        bubble.setText(R.string.home_start);
        bubble.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_LabelLarge);
        bubble.setTextColor(androidx.core.content.ContextCompat.getColor(requireContext(), R.color.md_theme_light_primary));
        bubble.setTypeface(bubble.getTypeface(), android.graphics.Typeface.BOLD);
        bubble.setGravity(Gravity.CENTER);
        int padH = (int) (14 * d), padV = (int) (8 * d);
        bubble.setPadding(padH, padV, padH, padV);
        bubble.setBackgroundResource(R.drawable.bg_bubble);
        bubble.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = nodeLp.leftMargin - bubble.getMeasuredWidth() - (int) (12 * d);
        lp.topMargin = nodeLp.topMargin + (int) (22 * d);
        container.addView(bubble, lp);
        bubble.setOnClickListener(v -> ((MainActivity) requireActivity()).openQuizTab());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
