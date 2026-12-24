package org.nightx.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;
import android.widget.Toast;

/** User-selected documents only; no broad storage permission. */
final class NightFiles {
    static final int PICK = 710;
    private NightFiles() {}
    static void open(Home home) {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        try { home.startActivityForResult(intent, PICK); }
        catch (android.content.ActivityNotFoundException e) {
            Toast.makeText(home, home.t("Document picker unavailable", "Dosya seçici kullanılamıyor"), Toast.LENGTH_SHORT).show();
        }
    }
    static void result(Home home, int result, Intent data) {
        if (result != Activity.RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        if (!"content".equals(uri.getScheme())) return;
        String name = home.t("Document", "Belge");
        long size = -1;
        String type = null;
        try {
            type = home.getContentResolver().getType(uri);
            try (Cursor c = home.getContentResolver().query(uri, new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE}, null, null, null)) {
                if (c != null && c.moveToFirst()) {
                    int n = c.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    int s = c.getColumnIndex(OpenableColumns.SIZE);
                    if (n >= 0 && !c.isNull(n)) name = c.getString(n);
                    if (s >= 0 && !c.isNull(s)) size = c.getLong(s);
                }
            }
        } catch (RuntimeException e) {
            Toast.makeText(home, home.t("Document unavailable", "Belge kullanılamıyor"), Toast.LENGTH_SHORT).show();
            return;
        }
        final String mime = type == null ? "application/octet-stream" : type;
        new AlertDialog.Builder(home).setTitle(name)
            .setMessage(mime + "\n" + (size >= 0 ? android.text.format.Formatter.formatFileSize(home, size) : home.t("Unknown size", "Boyut bilinmiyor")))
            .setNegativeButton(android.R.string.cancel, null)
            .setNeutralButton(home.t("Share", "Paylaş"), (d,w) -> {
                Intent share = new Intent(Intent.ACTION_SEND).setType(mime)
                    .putExtra(Intent.EXTRA_STREAM, uri)
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                share.setClipData(android.content.ClipData.newRawUri("Document", uri));
                try { home.startActivity(Intent.createChooser(share, home.t("Share document", "Belge paylaş"))); }
                catch (RuntimeException e) { Toast.makeText(home, home.t("Sharing unavailable", "Paylaşım kullanılamıyor"), Toast.LENGTH_SHORT).show(); }
            })
            .setPositiveButton(home.t("Open", "Aç"), (d,w) -> {
                Intent view = new Intent(Intent.ACTION_VIEW).setDataAndType(uri, mime).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                try { home.startActivity(Intent.createChooser(view, home.t("Open with", "Birlikte aç"))); }
                catch (RuntimeException e) { Toast.makeText(home, home.t("No viewer available", "Görüntüleyici bulunamadı"), Toast.LENGTH_SHORT).show(); }
            }).show();
    }
}
