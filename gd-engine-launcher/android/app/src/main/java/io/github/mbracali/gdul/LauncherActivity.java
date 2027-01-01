// SPDX-License-Identifier: LicenseRef-GDE-PolyForm-NC-1.0.0-plus-terms
// Guitar Dream Engine, https://github.com/mbracali/prj-gd-engine. See LICENSE and LICENSE-ADDITIONAL-TERMS.md.
// Modified by CryOfAbyssTEAM on 2027-01-01: GH2 launcher BETA2 (PILIH FOLDER
// picker folder asli, IMPOR validasi isi, scan kandidat ISO; sistem paten).
package io.github.mbracali.gdul;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.ParcelFileDescriptor;
import android.provider.DocumentsContract;
import android.provider.OpenableColumns;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * GH2 v0.0.1 BETA - launcher (CryOfAbyssTEAM), sistem paten CryOfAbyssTEAM.
 * Folder /storage/emulated/0/GH2-Xbox bila izin semua file diberikan
 * (NANTI = folder aplikasi), ISO dibaca langsung di tempatnya
 * (IMPOR via SAF / ISO di folder GH2-Xbox, tanpa disalin/diekstrak),
 * satu log GH2-Xbox/Logs/log.txt. Siap = boot langsung tanpa panel.
 * Based on Guitar Dream Engine, https://github.com/mbracali/prj-gd-engine
 */
public class LauncherActivity extends Activity {
    private static final int REQ_PICK_ISO = 1001;
    private static final int REQ_PERM = 1002;
    private static final int REQ_PICK_FOLDER = 1003;
    private static final String VERSION_NAME = "v0.0.1 BETA";

    private final Handler main = new Handler(Looper.getMainLooper());
    private volatile boolean busy = false;
    private boolean waitingForPermission = false;
    private File baseDir;
    private String isoUriString;
    private String isoName;
    private String isoPath;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        try {
            evaluate();
        } catch (Throwable t) {
            showError("GH2 tidak bisa mulai", describe(t), null);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (waitingForPermission && !busy) {
            waitingForPermission = false;
            try {
                if (hasStorageAccess()) evaluate();
                else showExplain("Izin belum diberikan. Izinkan, atau tekan NANTI untuk memakai folder aplikasi.");
            } catch (Throwable t) {
                showError("Ada masalah saat memeriksa folder", describe(t), null);
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        try {
            if (requestCode != REQ_PICK_ISO && requestCode != REQ_PICK_FOLDER) return;
            if (resultCode != RESULT_OK || data == null || data.getData() == null) {
                if (baseDir != null) showPicker(baseDir, "Pemilihan dibatalkan. Tekan IMPOR atau PILIH FOLDER untuk pilih lagi.");
                else evaluate();
                return;
            }
            if (requestCode == REQ_PICK_FOLDER) handlePickedFolder(data.getData());
            else handlePicked(data.getData());
        } catch (Throwable t) {
            showError("ISO tidak bisa dibuka", describe(t), baseDir);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        try {
            if (requestCode == REQ_PERM) {
                if (hasStorageAccess()) evaluate();
                else showExplain("Izin belum diberikan. Izinkan, atau tekan NANTI untuk memakai folder aplikasi.");
            }
        } catch (Throwable t) {
            showError("Ada masalah izin folder", describe(t), null);
        }
    }

    private void evaluate() {
        File friendly = friendlyBase();
        File fallback = fallbackBase();
        if (hasStorageAccess()) {
            try {
                ensureBaseDirs(friendly);
            } catch (Throwable ignored) {
            }
            if (tryBootPersistedIso(friendly)) return;
            // BETA2: scan GH2-Xbox + GH2 + Download (tempat ISO user
            // biasanya berada / ditemukan APK original), semua kandidat
            // .iso dicoba satu-satu, bukan hanya file pertama.
            if (tryBootIsoScan(friendly)) return;
            if (tryBootPersistedIso(fallback)) return;
            showPicker(friendly, null);
        } else {
            showExplain(null);
        }
    }

    private File friendlyBase() {
        return new File(Environment.getExternalStorageDirectory(), "GH2-Xbox");
    }

    private File fallbackBase() {
        File ext = getExternalFilesDir(null);
        return ext != null ? ext : getFilesDir();
    }

    private boolean hasStorageAccess() {
        try {
            if (Build.VERSION.SDK_INT >= 30) return Environment.isExternalStorageManager();
            return checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED;
        } catch (Throwable t) {
            return false;
        }
    }

    private void requestStorageAccess() {
        try {
            if (Build.VERSION.SDK_INT >= 30) {
                waitingForPermission = true;
                Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                intent.setData(Uri.parse("package:" + getPackageName()));
                try {
                    startActivity(intent);
                } catch (Throwable t) {
                    startActivity(new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION));
                }
            } else {
                requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, REQ_PERM);
            }
        } catch (Throwable t) {
            waitingForPermission = false;
            showError("Halaman izin tidak bisa dibuka",
                    "Buka manual: Pengaturan > Aplikasi > GH2 > Izin > Akses semua file, lalu kembali ke sini.\n\n"
                            + describe(t), null);
        }
    }

    private void boot(final File base) {
        baseDir = base;
        FrameLayout black = new FrameLayout(this);
        black.setBackgroundColor(C_BG);
        setContentView(black);
        new Thread(() -> {
            try {
                ensureBaseDirs(base);
                writeBootConfig(base);
                main.post(() -> {
                    try {
                        startActivity(new Intent(this, GdulActivity.class));
                        finish();
                    } catch (Throwable t) {
                        showError("Game tidak bisa dibuka", describe(t), base);
                    }
                });
            } catch (Throwable t) {
                main.post(() -> showError("Persiapan game gagal", describe(t), base));
            }
        }, "gh2-boot").start();
    }

    private void ensureBaseDirs(File base) throws IOException {
        for (String sub : new String[]{"", "Logs"}) {
            File dir = sub.isEmpty() ? base : new File(base, sub);
            if (!dir.isDirectory() && !dir.mkdirs()) {
                throw new IOException("Tidak bisa membuat folder " + dir.getAbsolutePath()
                        + ". Cek izin penyimpanan dan ruang kosong, lalu coba lagi.");
            }
        }
    }

    /**
     * Native membaca config.txt di folder save-nya (GH2-Xbox/ bila izin ada,
     * files/gd-engine/gdul/ bila NANTI): tulis iso.gd-game-02 ke keduanya,
     * baris lain dipertahankan. ISO tidak disalin, hanya alamatnya.
     */
    private void writeBootConfig(File base) throws Exception {
        String iso = isoUriString != null ? isoUriString : isoPath;
        JSONObject settings = new JSONObject();
        File settingsFile = new File(base, "gh2_settings.json");
        if (settingsFile.isFile()) {
            try {
                settings = new JSONObject(readText(settingsFile));
            } catch (Throwable ignored) {
            }
        }
        if (isoUriString != null) settings.put("isoUri", isoUriString);
        if (isoName != null) settings.put("isoName", isoName);
        writeTextAtomic(settingsFile, settings.toString(2));
        if (iso == null) return;
        File[] targets = {new File(base, "config.txt"),
                new File(getFilesDir(), "gd-engine/gdul/config.txt")};
        for (File target : targets) {
            StringBuilder kept = new StringBuilder();
            if (target.isFile()) {
                for (String line : readText(target).split("\n")) {
                    if (!line.startsWith("iso.gd-game-02=") && !line.trim().isEmpty()) {
                        kept.append(line).append("\n");
                    }
                }
            }
            File parent = target.getParentFile();
            if (parent != null && !parent.isDirectory()) parent.mkdirs();
            writeTextAtomic(target, kept + "iso.gd-game-02=" + iso + "\n");
        }
    }

    private void pickIso(File base) {
        baseDir = base;
        try {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                    | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            startActivityForResult(intent, REQ_PICK_ISO);
        } catch (Throwable t) {
            showError("Pemilih file tidak bisa dibuka",
                    "Install aplikasi File Manager, lalu coba lagi.\n\n" + describe(t), base);
        }
    }

    private void handlePicked(Uri uri) {
        final File base = baseDir != null ? baseDir : fallbackBase();
        String name = queryDisplayName(uri);
        if (name == null || name.isEmpty()) {
            String seg = uri.getLastPathSegment();
            name = seg != null ? seg : "tanpa-nama";
        }
        try {
            getContentResolver().takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (Throwable ignored) {
        }
        // BETA2: akhiran nama tidak lagi menolak; isi file yang
        // divalidasi (XDVDFS + title ID), persis probe native original.
        isoUriString = uri.toString();
        isoName = name;
        isoPath = null;
        final String pickedName = name;
        validateAndBoot(() -> validateUri(uri, pickedName), pickedName, base);
    }

    private interface Validator {
        void run() throws Exception;
    }

    private void validateAndBoot(final Validator v, String name, final File base) {
        busy = true;
        try {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        } catch (Throwable ignored) {
        }
        showStatus("Memeriksa ISO...\n" + name);
        new Thread(() -> {
            try {
                ensureBaseDirs(base);
                v.run();
                busy = false;
                main.post(() -> boot(base));
            } catch (Throwable t) {
                busy = false;
                main.post(() -> showError("ISO tidak bisa dipakai", describe(t), base));
            } finally {
                main.post(() -> {
                    try {
                        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                    } catch (Throwable ignored) {
                    }
                });
            }
        }, "gh2-iso-validate").start();
    }

    private void validateUri(Uri uri, String name) throws IOException {
        try (ParcelFileDescriptor pfd = getContentResolver().openFileDescriptor(uri, "r")) {
            if (pfd == null) {
                throw new IOException("File ISO tidak bisa dibuka (izin baca ditolak). Pilih ISO-nya lagi.");
            }
            validateChannel(pfd, name);
        }
    }

    private void validateFile(File isoFile) throws IOException {
        try (ParcelFileDescriptor pfd = ParcelFileDescriptor.open(
                isoFile, ParcelFileDescriptor.MODE_READ_ONLY)) {
            validateChannel(pfd, isoFile.getName());
        }
    }

    private void validateChannel(ParcelFileDescriptor pfd, String name) throws IOException {
        FileInputStream fis = new FileInputStream(pfd.getFileDescriptor());
        long length = pfd.getStatSize();
        if (length < 0) length = fis.getChannel().size();
        if (length > 0 && length < 32L * 1024 * 1024) {
            throw new Xdvdfs.IsoException("ISO ini terlalu kecil (" + formatBytes(length)
                    + ") untuk Guitar Hero II Xbox 360. Pilih ISO-nya yang utuh.");
        }
        if (length > 16L * 1024 * 1024 * 1024) {
            throw new Xdvdfs.IsoException("ISO ini terlalu besar (" + formatBytes(length)
                    + ") untuk disc Xbox 360. Pilih ISO Guitar Hero II Xbox 360.");
        }
        Xdvdfs.openAndValidate(new ChannelSource(fis.getChannel(), length));
    }

    private boolean tryBootPersistedIso(final File base) {
        try {
            File settingsFile = new File(base, "gh2_settings.json");
            if (!settingsFile.isFile()) return false;
            JSONObject settings = new JSONObject(readText(settingsFile));
            final String uriString = settings.optString("isoUri", "");
            if (uriString.isEmpty()) return false;
            final String name = settings.optString("isoName", "GH2.iso");
            isoUriString = uriString;
            isoName = name;
            isoPath = null;
            busy = true;
            showStatus("Membuka ISO...\n" + name);
            new Thread(() -> {
                try {
                    ensureBaseDirs(base);
                    validateUri(Uri.parse(uriString), name);
                    busy = false;
                    main.post(() -> boot(base));
                } catch (Throwable t) {
                    busy = false;
                    main.post(() -> {
                        if (!tryBootIsoInBase(base)) {
                            showPicker(base, "ISO sebelumnya tidak bisa dibuka lagi. Pilih ISO-nya lagi.");
                        }
                    });
                }
            }, "gh2-iso-reopen").start();
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private List<File> isoCandidates(File dir) {
        List<File> out = new ArrayList<>();
        try {
            File[] kids = dir.listFiles();
            if (kids == null) return out;
            for (File kid : kids) {
                if (kid.isFile() && kid.getName().toLowerCase(Locale.US).endsWith(".iso")) {
                    out.add(kid);
                }
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    private boolean tryBootIsoInBase(final File base) {
        List<File> candidates = isoCandidates(base);
        if (candidates.isEmpty()) return false;
        bootFirstValidFile(base, candidates, true);
        return true;
    }

    private boolean tryBootIsoScan(final File base) {
        List<File> candidates = new ArrayList<>(isoCandidates(base));
        File root = Environment.getExternalStorageDirectory();
        candidates.addAll(isoCandidates(new File(root, "GH2")));
        candidates.addAll(isoCandidates(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)));
        if (candidates.isEmpty()) return false;
        bootFirstValidFile(base, candidates, true);
        return true;
    }

    private void bootFirstValidFile(final File base, final List<File> candidates,
                                    final boolean noteOnFail) {
        busy = true;
        showStatus("Membuka ISO...");
        new Thread(() -> {
            String lastError = null;
            for (File isoFile : candidates) {
                try {
                    ensureBaseDirs(base);
                    validateFile(isoFile);
                    isoName = isoFile.getName();
                    isoPath = isoFile.getAbsolutePath();
                    isoUriString = null;
                    busy = false;
                    main.post(() -> boot(base));
                    return;
                } catch (Throwable t) {
                    lastError = isoFile.getName() + ": " + describe(t);
                }
            }
            busy = false;
            final String note = noteOnFail && lastError != null
                    ? "ISO yang ditemukan tidak bisa dipakai (" + lastError
                            + "). Tekan IMPOR atau PILIH FOLDER untuk memilih ISO-nya."
                    : null;
            main.post(() -> showPicker(base, note));
        }, "gh2-iso-scan").start();
    }

    // BETA2: PILIH FOLDER membuka picker folder asli (SAF tree), lalu
    // folder itu dicari ISO-nya dan divalidasi isinya. Sebelumnya tombol
    // ini hanya menukar folder aplikasi, jadi ISO di folder lain tidak
    // pernah bisa dipilih.
    private void pickFolder(File base) {
        baseDir = base;
        try {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                    | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            startActivityForResult(intent, REQ_PICK_FOLDER);
        } catch (Throwable t) {
            showError("Pemilih folder tidak bisa dibuka",
                    "Install aplikasi File Manager, lalu coba lagi.\n\n" + describe(t), base);
        }
    }

    private void handlePickedFolder(final Uri treeUri) {
        final File base = baseDir != null ? baseDir : friendlyBase();
        try {
            getContentResolver().takePersistableUriPermission(
                    treeUri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (Throwable ignored) {
        }
        busy = true;
        showStatus("Mencari ISO di folder yang dipilih...");
        new Thread(() -> {
            List<Uri> isoUris = new ArrayList<>();
            List<String> isoNames = new ArrayList<>();
            List<Uri> bigUris = new ArrayList<>();
            List<String> bigNames = new ArrayList<>();
            try {
                ArrayDeque<String> todo = new ArrayDeque<>();
                ArrayDeque<Integer> depths = new ArrayDeque<>();
                todo.push(DocumentsContract.getTreeDocumentId(treeUri));
                depths.push(0);
                int seen = 0;
                while (!todo.isEmpty() && seen < 2000) {
                    String docId = todo.pop();
                    int depth = depths.pop();
                    Uri children = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, docId);
                    try (Cursor c = getContentResolver().query(children, new String[]{
                            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                            DocumentsContract.Document.COLUMN_MIME_TYPE,
                            DocumentsContract.Document.COLUMN_SIZE}, null, null, null)) {
                        if (c == null) continue;
                        while (c.moveToNext() && seen < 2000) {
                            seen++;
                            String childId = c.getString(0);
                            String name = c.getString(1) != null ? c.getString(1) : "";
                            String mime = c.getString(2);
                            long size = c.isNull(3) ? -1 : c.getLong(3);
                            if (DocumentsContract.Document.MIME_TYPE_DIR.equals(mime)) {
                                if (depth < 4) {
                                    todo.push(childId);
                                    depths.push(depth + 1);
                                }
                            } else {
                                Uri doc = DocumentsContract.buildDocumentUriUsingTree(treeUri, childId);
                                if (name.toLowerCase(Locale.US).endsWith(".iso")) {
                                    isoUris.add(doc);
                                    isoNames.add(name);
                                } else if (size >= 32L * 1024 * 1024) {
                                    bigUris.add(doc);
                                    bigNames.add(name);
                                }
                            }
                        }
                    }
                }
            } catch (Throwable t) {
                busy = false;
                main.post(() -> showError("Folder tidak bisa dibaca", describe(t), base));
                return;
            }
            if (isoUris.isEmpty()) {
                isoUris.addAll(bigUris);
                isoNames.addAll(bigNames);
            }
            if (isoUris.isEmpty()) {
                busy = false;
                main.post(() -> showPicker(base,
                        "Di folder yang dipilih tidak ada file .iso. Pilih folder tempat ISO Guitar Hero II Xbox 360 berada."));
                return;
            }
            String lastError = null;
            for (int i = 0; i < isoUris.size(); i++) {
                try {
                    ensureBaseDirs(base);
                    validateUri(isoUris.get(i), isoNames.get(i));
                    isoUriString = isoUris.get(i).toString();
                    isoName = isoNames.get(i);
                    isoPath = null;
                    busy = false;
                    main.post(() -> boot(base));
                    return;
                } catch (Throwable t) {
                    lastError = isoNames.get(i) + ": " + describe(t);
                }
            }
            busy = false;
            final String note = "ISO di folder yang dipilih tidak bisa dipakai (" + lastError + ").";
            main.post(() -> showPicker(base, note));
        }, "gh2-folder-scan").start();
    }

    private static final class ChannelSource implements Xdvdfs.Source {
        private final FileChannel channel;
        private final long length;

        ChannelSource(FileChannel channel, long length) {
            this.channel = channel;
            this.length = length;
        }

        @Override
        public long length() {
            return length;
        }

        @Override
        public void readFully(long offset, byte[] buf, int off, int len) throws IOException {
            ByteBuffer bb = ByteBuffer.wrap(buf, off, len);
            long pos = offset;
            while (bb.hasRemaining()) {
                int n = channel.read(bb, pos);
                if (n < 0) {
                    throw new IOException("ISO terpotong: data habis di offset " + pos
                            + ". Dump ulang ISO-nya, lalu pilih lagi.");
                }
                pos += n;
            }
        }
    }

    // Panel satu layar tanpa scroll, sistem paten CryOfAbyssTEAM (57% lebar, header judul+versi,
    // footer tombol kanan, kredit kiri-bawah).
    private static final int C_BG = Color.rgb(4, 8, 20);
    private static final int C_PANEL = Color.rgb(9, 18, 38);
    private static final int C_HEAD = Color.rgb(13, 26, 52);
    private static final int C_LINE = Color.rgb(62, 110, 160);
    private static final int C_ICE = Color.rgb(140, 210, 255);
    private static final int C_WHITE = Color.rgb(240, 248, 255);
    private static final int C_MUT = Color.rgb(175, 200, 225);
    private static final int C_BTN = Color.rgb(24, 102, 196);
    private static final int C_BTN2 = Color.rgb(16, 32, 58);
    private static final int C_CREDIT = Color.rgb(90, 120, 155);

    private static final class Panel {
        LinearLayout body;
        LinearLayout footer;
        View spacer;
        int buttons;
    }

    private Panel panel(String title) {
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(C_BG);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(C_PANEL);
        bg.setStroke(Math.max(1, dp(1)), C_LINE);
        box.setBackground(bg);
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setBackgroundColor(C_HEAD);
        head.setPadding(dp(20), dp(14), dp(20), dp(14));
        head.addView(text(title != null ? title : "GH2", 20, C_WHITE, true),
                new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        head.addView(text(VERSION_NAME, 13, C_ICE, true));
        box.addView(head);
        box.addView(divider());
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        // BETA6: teks mulai dari atas, tidak kepotong dua arah.
        body.setGravity(Gravity.TOP);
        body.setPadding(dp(20), dp(18), dp(20), dp(18));
        box.addView(body, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        box.addView(divider());
        LinearLayout footer = new LinearLayout(this);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.CENTER_VERTICAL);
        footer.setPadding(dp(20), dp(12), dp(20), dp(12));
        View spacer = new View(this);
        footer.addView(spacer, new LinearLayout.LayoutParams(0, dp(1), 3f));
        box.addView(footer);
        int screenW = getResources().getDisplayMetrics().widthPixels;
        int screenH = getResources().getDisplayMetrics().heightPixels;
        float widthFrac = screenW / getResources().getDisplayMetrics().density >= 760 ? 0.57f : 0.82f;
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                (int) (screenW * widthFrac), (int) (screenH * 0.74f));
        lp.gravity = Gravity.CENTER;
        root.addView(box, lp);
        TextView credit = text("GH2  \u2022  CryOfAbyssTEAM", 11, C_CREDIT, false);
        FrameLayout.LayoutParams clp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        clp.gravity = Gravity.BOTTOM | Gravity.START;
        clp.setMargins(dp(20), 0, 0, dp(12));
        root.addView(credit, clp);
        setContentView(root);
        Panel p = new Panel();
        p.body = body;
        p.footer = footer;
        p.spacer = spacer;
        return p;
    }

    private View divider() {
        View v = new View(this);
        v.setBackgroundColor(C_LINE);
        v.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Math.max(1, dp(1))));
        return v;
    }

    private void addLine(Panel p, String s, int style) {
        TextView tv = style == 1 ? text(s, 16, C_ICE, true)
                : style == 2 ? text(s, 14, C_MUT, false) : text(s, 16, C_WHITE, false);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        if (p.body.getChildCount() > 0) lp.setMargins(0, dp(16), 0, 0);
        p.body.addView(tv, lp);
    }

    private void addButton(Panel p, String label, boolean primary, View.OnClickListener listener) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        b.setTextColor(C_WHITE);
        b.setTypeface(uiFont(true));
        b.setAllCaps(false);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(primary ? C_BTN : C_BTN2);
        bg.setStroke(Math.max(1, dp(1)), primary ? C_ICE : C_LINE);
        b.setBackground(bg);
        b.setMinHeight(dp(48));
        b.setGravity(Gravity.CENTER);
        b.setPadding(dp(14), dp(10), dp(14), dp(10));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        if (p.buttons > 0) lp.setMargins(dp(10), 0, 0, 0);
        p.footer.addView(b, lp);
        p.buttons++;
        LinearLayout.LayoutParams sp = (LinearLayout.LayoutParams) p.spacer.getLayoutParams();
        sp.weight = Math.max(0f, 4f - p.buttons);
        p.spacer.setLayoutParams(sp);
        b.setOnClickListener(v -> {
            try {
                listener.onClick(v);
            } catch (Throwable t) {
                showError("Ada masalah", describe(t), baseDir);
            }
        });
    }

    private void showExplain(String note) {
        Panel p = panel("Akses Penyimpanan");
        addLine(p, "GH2 menyimpan dan membaca file game, save, dan pengaturan di folder ini:\n"
                + friendlyBase().getAbsolutePath(), 0);
        addLine(p, note != null ? note
                : "Ketuk IZINKAN, lalu aktifkan \"Izinkan akses untuk mengelola semua file\" untuk GH2.", 2);
        addButton(p, "NANTI", false, v -> {
            File fallback = fallbackBase();
            if (!tryBootPersistedIso(fallback) && !tryBootIsoInBase(fallback)) {
                showPicker(fallback, null);
            }
        });
        addButton(p, "IZINKAN", true, v -> requestStorageAccess());
    }

    private void showPicker(final File base, String note) {
        baseDir = base;
        Panel p = panel("File Game Diperlukan");
        addLine(p, "Ketuk IMPOR untuk memilih file game Guitar Hero II Xbox 360 (.iso, "
                + "title ID " + Xdvdfs.REQUIRED_TITLE + "). File dibaca langsung, tanpa disalin.", 0);
        addLine(p, "Atau salin file .iso ke folder ini, game berjalan otomatis setelah file terdeteksi:\n"
                + base.getAbsolutePath(), 2);
        if (note != null) addLine(p, note, 2);
        addButton(p, "PILIH FOLDER", false, v -> pickFolder(base));
        addButton(p, "IMPOR", true, v -> pickIso(base));
    }

    private void showStatus(String message) {
        Panel p = panel(null);
        addLine(p, message, 0);
    }

    private void showError(String title, String detail, final File baseForPick) {
        try {
            Panel p = panel(title);
            String shown = detail.length() > 700 ? detail.substring(0, 700) + "..." : detail;
            addLine(p, shown + "\n\nSave kamu tidak dihapus. Log ada di GH2-Xbox/Logs/log.txt. "
                    + "Kalau masalahnya berlanjut, laporkan pesan ini ke CryOfAbyssTEAM.", 0);
            if (baseForPick == null || !baseForPick.equals(fallbackBase())) {
                addButton(p, "FOLDER APLIKASI", false, v -> {
                    File fallback = fallbackBase();
                    if (!tryBootPersistedIso(fallback) && !tryBootIsoInBase(fallback)) {
                        showPicker(fallback, null);
                    }
                });
            }
            addButton(p, "COBA LAGI", false, v -> {
                try {
                    evaluate();
                } catch (Throwable t) {
                    showError("Masih bermasalah", describe(t), baseForPick);
                }
            });
            if (baseForPick != null) addButton(p, "IMPOR", true, v -> pickIso(baseForPick));
        } catch (Throwable ignored) {
            try {
                TextView tv = new TextView(this);
                tv.setText("GH2 " + VERSION_NAME + "\nCryOfAbyssTEAM\n\n" + title + "\n\n" + detail);
                tv.setTextColor(C_WHITE);
                tv.setBackgroundColor(C_BG);
                tv.setPadding(dp(24), dp(24), dp(24), dp(24));
                setContentView(tv);
            } catch (Throwable ignored2) {
            }
        }
    }

    private android.graphics.Typeface fontRegular;
    private android.graphics.Typeface fontSemiBold;
    private boolean fontTried;

    private android.graphics.Typeface uiFont(boolean semiBold) {
        if (!fontTried) {
            fontTried = true;
            try {
                fontRegular = android.graphics.Typeface.createFromAsset(
                        getAssets(), "fonts/NotoSans-Regular.ttf");
                fontSemiBold = android.graphics.Typeface.createFromAsset(
                        getAssets(), "fonts/NotoSans-SemiBold.ttf");
            } catch (Throwable ignored) {
                fontRegular = null;
                fontSemiBold = null;
            }
        }
        android.graphics.Typeface tf = semiBold ? fontSemiBold : fontRegular;
        return tf != null ? tf : android.graphics.Typeface.SANS_SERIF;
    }

    private TextView text(String s, int sp, int color, boolean bold) {
        TextView tv = new TextView(this);
        tv.setText(s);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        tv.setTextColor(color);
        tv.setTypeface(uiFont(bold));
        tv.setLineSpacing(0, 1.15f);
        return tv;
    }

    private int dp(int value) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                getResources().getDisplayMetrics());
    }

    private String queryDisplayName(Uri uri) {
        try (Cursor c = getContentResolver().query(uri,
                new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                int i = c.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (i >= 0) return c.getString(i);
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static String describe(Throwable t) {
        String msg = t.getMessage();
        if (msg == null || msg.trim().isEmpty()) {
            msg = "Penyebab tidak diketahui (" + t.getClass().getSimpleName() + ").";
        }
        return msg;
    }

    private static String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        String[] units = {"KB", "MB", "GB"};
        double v = bytes;
        int u = -1;
        while (v >= 1024 && u < units.length - 1) {
            v /= 1024;
            u++;
        }
        return String.format(Locale.US, "%.1f %s", v, units[u]);
    }

    private static String readText(File file) throws IOException {
        try (FileInputStream in = new FileInputStream(file)) {
            return new String(readAll(in), StandardCharsets.UTF_8);
        }
    }

    private static byte[] readAll(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[64 * 1024];
        int n;
        while ((n = in.read(buf)) >= 0) out.write(buf, 0, n);
        return out.toByteArray();
    }

    private static void writeTextAtomic(File file, String text) throws IOException {
        File tmp = new File(file.getParentFile(), file.getName() + ".tmp");
        try (FileOutputStream fos = new FileOutputStream(tmp)) {
            fos.write(text.getBytes(StandardCharsets.UTF_8));
            fos.getFD().sync();
        }
        if (file.exists() && !file.delete()) {
            throw new IOException("Tidak bisa memperbarui " + file.getAbsolutePath());
        }
        if (!tmp.renameTo(file)) {
            throw new IOException("Tidak bisa menyimpan " + file.getAbsolutePath());
        }
    }
}
