package com.gambitcoach.app;

import android.app.Activity;
import android.content.ClipData;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public final class MainActivity extends Activity {
    private TextView status;
    private TextView details;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(20);
        root.setPadding(pad, dp(32), pad, pad);

        TextView title = new TextView(this);
        title.setText("Gambit Coach");
        title.setTextSize(26f);

        status = new TextView(this);
        status.setText("Offline chess review");
        status.setTextSize(16f);
        status.setPadding(0, dp(12), 0, dp(8));

        details = new TextView(this);
        details.setText("Import a PGN file to review.");
        details.setTextSize(14f);
        details.setPadding(0, 0, 0, dp(16));

        Button importButton = new Button(this);
        importButton.setText("Import PGN");
        importButton.setOnClickListener(view -> openPgnPicker());

        ScrollView scroll = new ScrollView(this);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.addView(details);
        scroll.addView(content);

        root.addView(title);
        root.addView(status);
        root.addView(importButton);
        root.addView(scroll);
        setContentView(root);
    }

    private void openPgnPicker() {
        try {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[] {
                    "application/x-chess-pgn",
                    "application/vnd.chess-pgn",
                    "text/plain",
                    "text/*"
            });
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivityForResult(Intent.createChooser(intent, "Select PGN"), 1001);
        } catch (Throwable e) {
            showError("Could not open file picker", e);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        try {
            super.onActivityResult(requestCode, resultCode, data);
        } catch (Throwable ignored) {
            // Avoid framework edge-case crashes.
        }
        if (requestCode != 1001) return;
        if (resultCode != RESULT_OK || data == null) {
            status.setText("Import cancelled");
            return;
        }

        Uri uri = data.getData();
        if (uri == null) {
            ClipData clip = data.getClipData();
            if (clip != null && clip.getItemCount() > 0) {
                uri = clip.getItemAt(0).getUri();
            }
        }
        if (uri == null) {
            status.setText("No file selected");
            details.setText("The file picker did not return a readable file.");
            return;
        }

        try {
            String text = readText(uri);
            if (text.trim().isEmpty()) {
                status.setText("File is empty");
                details.setText(String.valueOf(uri));
                return;
            }
            status.setText("PGN imported");
            details.setText(summarize(uri, text));
        } catch (Throwable e) {
            showError("Failed to read PGN", e);
        }
    }

    private String readText(Uri uri) throws Exception {
        InputStream in = getContentResolver().openInputStream(uri);
        if (in == null) {
            throw new IllegalStateException("Could not open file stream.");
        }
        StringBuilder out = new StringBuilder();
        try (InputStream input = in;
             BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            char[] buffer = new char[4096];
            int read;
            while ((read = reader.read(buffer)) != -1) {
                int remaining = 60000 - out.length();
                if (remaining <= 0) {
                    out.append("\n\n[Preview truncated]");
                    break;
                }
                out.append(buffer, 0, Math.min(read, remaining));
            }
        }
        return out.toString();
    }

    private String summarize(Uri uri, String text) {
        String name = uri.getLastPathSegment();
        if (name == null || name.trim().isEmpty()) name = "selected file";
        String clean = text.replace("\r", "").trim();
        String preview = clean.length() <= 1200 ? clean : clean.substring(0, 1200) + "\n\n[Preview truncated]";
        return "File: " + name + "\nCharacters: " + clean.length() + "\n\n" + preview;
    }

    private void showError(String title, Throwable e) {
        status.setText(title);
        String message = e == null ? "Unknown error" : e.getClass().getSimpleName();
        if (e != null && e.getMessage() != null && !e.getMessage().trim().isEmpty()) {
            message += ": " + e.getMessage();
        }
        details.setText(message);
    }

    private int dp(int value) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(value * density);
    }
}
