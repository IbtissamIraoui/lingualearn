package com.example.lingualearn;

import android.view.HapticFeedbackConstants;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lingualearn.databinding.ItemLanguageBinding;

import java.util.ArrayList;
import java.util.List;

public class LanguageAdapter extends RecyclerView.Adapter<LanguageAdapter.ViewHolder> {

    private List<Language> languages;
    private List<Language> languagesFull;
    private final OnLanguageClickListener listener;

    public interface OnLanguageClickListener {
        void onLanguageClick(Language language);
    }

    public LanguageAdapter(List<Language> languages, OnLanguageClickListener listener) {
        this.languages = languages;
        this.languagesFull = new ArrayList<>(languages);
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemLanguageBinding binding = ItemLanguageBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Language language = languages.get(position);
        holder.binding.tvFlag.setText(language.flag);
        holder.binding.tvLanguageName.setText(language.name);
        holder.binding.flagDisc.setBackgroundTintList(android.content.res.ColorStateList.valueOf(LanguageStyle.accent(language.name)));

        // Animation moderne au chargement
        holder.itemView.startAnimation(AnimationUtils.loadAnimation(
                holder.itemView.getContext(), R.anim.item_animation_fall_down));

        holder.itemView.setOnClickListener(v -> {
            // Feedback Haptique (vibration légère)
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            listener.onLanguageClick(language);
        });
    }

    @Override
    public int getItemCount() {
        return languages.size();
    }

    public void filter(String text) {
        languages = new ArrayList<>();
        if (text.isEmpty()) {
            languages.addAll(languagesFull);
        } else {
            text = text.toLowerCase();
            for (Language item : languagesFull) {
                if (item.name.toLowerCase().contains(text)) {
                    languages.add(item);
                }
            }
        }
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ItemLanguageBinding binding;

        ViewHolder(ItemLanguageBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
