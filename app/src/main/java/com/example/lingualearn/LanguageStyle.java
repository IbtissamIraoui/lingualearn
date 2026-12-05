package com.example.lingualearn;

import android.graphics.Color;

import java.util.Locale;

/** Identité visuelle de chaque langue : une couleur d'accent et un drapeau, utilisés partout où la langue apparaît. */
public final class LanguageStyle {

    private LanguageStyle() {}

    public static int accent(String languageName) {
        switch (languageName == null ? "" : languageName.toLowerCase(Locale.ROOT)) {
            case "anglais":   return Color.parseColor("#2B5F8A");
            case "français":  return Color.parseColor("#C2415D");
            case "espagnol":  return Color.parseColor("#D98A0B");
            case "arabe":     return Color.parseColor("#1F8A5B");
            case "japonais":  return Color.parseColor("#B8364A");
            case "allemand":  return Color.parseColor("#5B4B8A");
            default:          return Color.parseColor("#0E7C86");
        }
    }

    public static String flag(String languageName) {
        switch (languageName == null ? "" : languageName.toLowerCase(Locale.ROOT)) {
            case "anglais":   return "🇬🇧";
            case "français":  return "🇫🇷";
            case "espagnol":  return "🇪🇸";
            case "arabe":     return "🇸🇦";
            case "japonais":  return "🇯🇵";
            case "allemand":  return "🇩🇪";
            default:          return "🌐";
        }
    }
}
