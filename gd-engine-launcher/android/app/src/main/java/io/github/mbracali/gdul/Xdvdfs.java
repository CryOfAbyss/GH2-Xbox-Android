// SPDX-License-Identifier: LicenseRef-GDE-PolyForm-NC-1.0.0-plus-terms
// Guitar Dream Engine, https://github.com/mbracali/prj-gd-engine. See LICENSE and LICENSE-ADDITIONAL-TERMS.md.
// Modified by CryOfAbyssTEAM on 2027-01-01: validasi ISO GH2 Xbox 360 BETA2
// (XDVDFS dicek dulu persis probe native iso_probe.cpp; partisi video
// ISO9660 di awal ISO XGD tidak lagi menolak ISO Xbox 360 asli).
package io.github.mbracali.gdul;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Memastikan file yang dipilih benar ISO Guitar Hero II Xbox 360:
 * partisi game XDVDFS ("MICROSOFT*XBOX*MEDIA" di sektor 32 salah satu
 * offset XGD), ada default.xex di root, dan title ID-nya 415607E7.
 * ISO PS2 (ISO9660) ditolak dengan pesan jelas, bukan dibiarkan boot
 * lalu gagal di native. File hanya dibaca, tidak disalin.
 */
final class Xdvdfs {
    static final String REQUIRED_TITLE = "415607E7";
    private static final long SECTOR = 2048;
    private static final long[] PARTITIONS = {0, 0xFD90000L, 0x2080000L, 0x18300000L};
    private static final String MAGIC = "MICROSOFT*XBOX*MEDIA";

    interface Source {
        long length() throws IOException;
        void readFully(long offset, byte[] buf, int off, int len) throws IOException;
    }

    static final class IsoException extends IOException {
        IsoException(String message) { super(message); }
    }

    private Xdvdfs() {}

    static void openAndValidate(Source src) throws IOException {
        long length = src.length();
        // BETA2: XDVDFS dicek DULU, persis probe native (iso_probe.cpp
        // probeDisc: probeXdvdfs lalu probeIso9660). ISO Xbox 360 XGD
        // punya partisi video ISO9660 di awal (CD001 di sektor 16), jadi
        // menolak CD001 duluan membuang ISO Xbox 360 asli yang di APK
        // original bisa. Penolakan PS2 hanya sesudah XDVDFS tidak ada.
        for (long base : PARTITIONS) {
            if (base + 33 * SECTOR > length) continue;
            byte[] vd = read(src, base + 32 * SECTOR, 28);
            if (!MAGIC.equals(new String(vd, 0, 20, StandardCharsets.US_ASCII))) continue;
            long rootSector = le32(vd, 20);
            long rootSize = Math.min(le32(vd, 24), 1L << 20);
            if (rootSize < 14 || base + rootSector * SECTOR + rootSize > length) {
                throw new IsoException("Struktur XDVDFS ISO ini rusak (root directory tidak terbaca). "
                        + "Dump ulang ISO Xbox 360-nya, lalu pilih lagi.");
            }
            byte[] tree = read(src, base + rootSector * SECTOR, (int) rootSize);
            long xexSector = 0, xexSize = 0;
            ArrayDeque<Integer> todo = new ArrayDeque<>();
            Set<Integer> seen = new HashSet<>();
            todo.push(0);
            while (!todo.isEmpty()) {
                int off = todo.pop() * 4;
                if (off + 14 > tree.length || !seen.add(off / 4)) continue;
                int left = le16(tree, off), right = le16(tree, off + 2);
                if (left == 0xFFFF && right == 0xFFFF) continue; // padding
                if (left == 0xFFFF) { // padding, anak kanan tetap dijelajahi
                    if (right != 0) todo.push(right);
                    continue;
                }
                int nameLen = tree[off + 13] & 0xFF;
                if (off + 14 + nameLen > tree.length) continue;
                String name = new String(tree, off + 14, nameLen, StandardCharsets.US_ASCII)
                        .toLowerCase(Locale.US);
                if (name.equals("default.xex")) {
                    xexSector = le32(tree, off + 4);
                    xexSize = le32(tree, off + 8);
                }
                if (left != 0) todo.push(left);
                if (right != 0) todo.push(right);
            }
            if (xexSector == 0 || xexSize < 24) {
                throw new IsoException("ISO Xbox ini tidak punya default.xex di root-nya. "
                        + "Yang dibutuhkan ISO Guitar Hero II Xbox 360 (title ID "
                        + REQUIRED_TITLE + ") yang utuh.");
            }
            int readLen = (int) Math.min(xexSize, 64 * 1024);
            if (base + xexSector * SECTOR + readLen > length) {
                throw new IsoException("ISO ini terpotong (default.xex tidak utuh). "
                        + "Dump ulang ISO-nya, lalu pilih lagi.");
            }
            byte[] x = read(src, base + xexSector * SECTOR, readLen);
            String title = titleId(x);
            if (title == null) {
                throw new IsoException("default.xex di ISO ini tidak terbaca sebagai executable Xbox 360. "
                        + "Pilih ISO Guitar Hero II Xbox 360 (title ID " + REQUIRED_TITLE + ").");
            }
            if (!REQUIRED_TITLE.equals(title)) {
                throw new IsoException("ISO Xbox 360 ini title ID-nya " + title + ", bukan Guitar Hero II ("
                        + REQUIRED_TITLE + "). Pilih ISO Guitar Hero II Xbox 360 milikmu.");
            }
            return; // valid
        }
        // Tidak ada partisi XDVDFS: baru bedakan ISO PS2 supaya sebabnya jelas.
        if (length >= 17 * SECTOR) {
            byte[] pvd = read(src, 16 * SECTOR, 8);
            if (pvd[0] == 1 && "CD001".equals(new String(pvd, 1, 5, StandardCharsets.US_ASCII))) {
                throw new IsoException("ISO ini ISO PS2/ISO9660, bukan Xbox 360. "
                        + "GH2 ini butuh ISO Guitar Hero II Xbox 360 (title ID "
                        + REQUIRED_TITLE + "). ISO PS2 tidak bisa dipakai.");
            }
        }
        throw new IsoException("File ini bukan ISO Xbox 360 (partisi XDVDFS tidak ditemukan). "
                + "Yang dibutuhkan ISO Guitar Hero II Xbox 360 (title ID " + REQUIRED_TITLE
                + ") dengan akhiran .iso.");
    }

    private static String titleId(byte[] x) {
        if (x.length < 24 || !"XEX2".equals(new String(x, 0, 4, StandardCharsets.US_ASCII))) return null;
        long count = be32(x, 0x14);
        for (long k = 0; k < count && 0x18 + k * 8 + 8 <= x.length; k++) {
            long key = be32(x, (int) (0x18 + k * 8));
            long value = be32(x, (int) (0x18 + k * 8 + 4));
            if (key == 0x00040006L && value + 16 <= x.length) {
                return String.format(Locale.US, "%08X", be32(x, (int) value + 12));
            }
        }
        return null;
    }

    private static byte[] read(Source src, long offset, int len) throws IOException {
        byte[] buf = new byte[len];
        src.readFully(offset, buf, 0, len);
        return buf;
    }

    private static int le16(byte[] b, int off) {
        return (b[off] & 0xFF) | ((b[off + 1] & 0xFF) << 8);
    }

    private static long le32(byte[] b, int off) {
        return (b[off] & 0xFFL) | ((b[off + 1] & 0xFFL) << 8)
                | ((b[off + 2] & 0xFFL) << 16) | ((b[off + 3] & 0xFFL) << 24);
    }

    private static long be32(byte[] b, int off) {
        return ((b[off] & 0xFFL) << 24) | ((b[off + 1] & 0xFFL) << 16)
                | ((b[off + 2] & 0xFFL) << 8) | (b[off + 3] & 0xFFL);
    }
}
