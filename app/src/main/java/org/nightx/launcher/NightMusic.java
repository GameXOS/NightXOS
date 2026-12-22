package org.nightx.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.widget.*;

final class NightMusic {
    static final int PICK = 712;
    private NightMusic() {}
    static void open(Home home) {
        try { home.startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT)
            .addCategory(Intent.CATEGORY_OPENABLE).setType("audio/*"), PICK); }
        catch (android.content.ActivityNotFoundException e) {
            Toast.makeText(home, home.t("Audio picker unavailable", "Ses seçici kullanılamıyor"), 0).show();
        }
    }
    static void result(Home home, int result, Intent data) {
        if (result != Activity.RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        if (!"content".equals(uri.getScheme())) return;
        home.stopNightMusic();
        MediaPlayer player = new MediaPlayer();
        home.nightMusicPlayer = player;
        LinearLayout body = new LinearLayout(home);
        body.setOrientation(1);
        body.setPadding(home.dp(20),home.dp(12),home.dp(20),home.dp(12));
        TextView status = home.label(home.t("Loading audio", "Ses yükleniyor"),16);
        body.addView(status);
        Button toggle = new Button(home);
        toggle.setText(home.t("Play", "Oynat"));
        toggle.setEnabled(false);
        body.addView(toggle);
        AlertDialog dialog = new AlertDialog.Builder(home).setTitle("Night Music").setView(body)
            .setNegativeButton(android.R.string.cancel,null).create();
        dialog.setOnDismissListener(d -> { if (home.nightMusicPlayer == player) home.stopNightMusic(); });
        player.setOnPreparedListener(p -> {
            if (home.nightMusicPlayer != p) return;
            status.setText(home.t("Ready", "Hazır"));
            toggle.setEnabled(true);
        });
        player.setOnCompletionListener(p -> {
            if (home.nightMusicPlayer != p) return;
            toggle.setText(home.t("Play", "Oynat"));
            status.setText(home.t("Finished", "Tamamlandı"));
        });
        player.setOnErrorListener((p,w,e) -> {
            if (home.nightMusicPlayer == p) {
                toggle.setEnabled(false);
                status.setText(home.t("Playback unavailable", "Oynatma başarısız"));
                home.stopNightMusic();
            }
            return true;
        });
        toggle.setOnClickListener(v -> {
            if (home.nightMusicPlayer != player) return;
            try {
                if (player.isPlaying()) { player.pause(); toggle.setText(home.t("Play", "Oynat")); }
                else { player.start(); toggle.setText(home.t("Pause", "Duraklat")); }
            } catch (IllegalStateException e) { dialog.dismiss(); }
        });
        try {
            player.setAudioAttributes(new android.media.AudioAttributes.Builder()
                .setUsage(android.media.AudioAttributes.USAGE_MEDIA)
                .setContentType(android.media.AudioAttributes.CONTENT_TYPE_MUSIC).build());
            player.setDataSource(home,uri);
            player.prepareAsync();
            dialog.show();
        } catch (Exception e) {
            home.stopNightMusic();
            Toast.makeText(home,home.t("Cannot open audio", "Ses açılamıyor"),0).show();
        }
    }
}
