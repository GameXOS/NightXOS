package org.nightx.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.ImageDecoder;
import android.graphics.Bitmap;
import android.net.Uri;
import android.widget.ImageView;
import android.widget.Toast;

final class NightGallery {
    static final int PICK = 711;
    private NightGallery() {}
    static void open(Home home) {
        Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*");
        try { home.startActivityForResult(pick, PICK); }
        catch (android.content.ActivityNotFoundException e) {
            Toast.makeText(home, home.t("Image picker unavailable", "Görsel seçici kullanılamıyor"), 0).show();
        }
    }
    static void result(Home home, int result, Intent data) {
        if (result != Activity.RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        if (!"content".equals(uri.getScheme())) return;
        new Thread(() -> {
            Bitmap bitmap;
            try {
                if (android.os.Build.VERSION.SDK_INT >= 28) {
                    bitmap = ImageDecoder.decodeBitmap(ImageDecoder.createSource(home.getContentResolver(), uri), (decoder, info, source) -> {
                        int w = info.getSize().getWidth(), h = info.getSize().getHeight();
                        double scale = Math.min(1.0, 1600.0 / Math.max(w, h));
                        decoder.setTargetSize(Math.max(1, (int)(w * scale)), Math.max(1, (int)(h * scale)));
                    });
                } else {
                    android.graphics.BitmapFactory.Options opts = new android.graphics.BitmapFactory.Options();
                    opts.inJustDecodeBounds = true;
                    try (java.io.InputStream in = home.getContentResolver().openInputStream(uri)) {
                        android.graphics.BitmapFactory.decodeStream(in, null, opts);
                    }
                    opts.inSampleSize = 1;
                    while (Math.max(opts.outWidth, opts.outHeight) / opts.inSampleSize > 1600) opts.inSampleSize *= 2;
                    opts.inJustDecodeBounds = false;
                    try (java.io.InputStream in = home.getContentResolver().openInputStream(uri)) {
                        bitmap = android.graphics.BitmapFactory.decodeStream(in, null, opts);
                    }
                }
                if (bitmap == null) throw new java.io.IOException("Image decode failed");
            } catch (Exception e) {
                home.runOnUiThread(() -> { if (!home.isDestroyed() && !home.isFinishing()) Toast.makeText(home, home.t("Cannot preview image", "Görsel açılamıyor"), 0).show(); });
                return;
            }
            home.runOnUiThread(() -> {
                if (home.isDestroyed() || home.isFinishing()) return;
                ImageView image = new ImageView(home);
                image.setImageBitmap(bitmap);
                image.setAdjustViewBounds(true);
                image.setScaleType(ImageView.ScaleType.FIT_CENTER);
                image.setContentDescription(home.t("Selected image", "Seçilen görsel"));
                new AlertDialog.Builder(home).setTitle("Night Gallery").setView(image)
                    .setPositiveButton(android.R.string.ok, null).show();
            });
        }, "night-gallery-decode").start();
    }
}
