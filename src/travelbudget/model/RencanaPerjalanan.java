package travelbudget.model;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Kelas utama pengelola rencana perjalanan, estimasi biaya, pengeluaran aktual,
 * evaluasi anggaran, serta simpan/muat file lokal sederhana.
 */
public class RencanaPerjalanan {
    public static final String[] KATEGORI_LIST = {
        "Transportasi", "Penginapan", "Makanan", "Wisata", "Tambahan"
    };

    private String destinasi;
    private int durasiHari;
    private int jumlahPeserta;
    private double totalAnggaran;
    private final List<BiayaPerjalanan> daftarEstimasi = new ArrayList<>();
    private final List<PengeluaranAktual> daftarAktual = new ArrayList<>();

    public RencanaPerjalanan(String destinasi, int durasiHari, int jumlahPeserta, double totalAnggaran) {
        updateInfo(destinasi, durasiHari, jumlahPeserta, totalAnggaran);
    }

    public final void updateInfo(String destinasi, int durasiHari, int jumlahPeserta, double totalAnggaran) {
        if (destinasi == null || destinasi.isBlank()) {
            throw new IllegalArgumentException("Destinasi tidak boleh kosong.");
        }
        if (durasiHari <= 0) {
            throw new IllegalArgumentException("Durasi perjalanan harus lebih besar dari 0 hari.");
        }
        if (jumlahPeserta <= 0) {
            throw new IllegalArgumentException("Jumlah peserta harus lebih besar dari 0 orang.");
        }
        if (totalAnggaran <= 0) {
            throw new IllegalArgumentException("Total anggaran harus lebih besar dari 0.");
        }
        this.destinasi = destinasi.trim();
        this.durasiHari = durasiHari;
        this.jumlahPeserta = jumlahPeserta;
        this.totalAnggaran = totalAnggaran;
    }

    public String getDestinasi() {
        return destinasi;
    }

    public int getDurasiHari() {
        return durasiHari;
    }

    public int getJumlahPeserta() {
        return jumlahPeserta;
    }

    public double getTotalAnggaran() {
        return totalAnggaran;
    }

    public void tambahEstimasi(BiayaPerjalanan biaya) {
        if (biaya == null) {
            throw new IllegalArgumentException("Item estimasi biaya tidak boleh kosong.");
        }
        daftarEstimasi.add(biaya);
    }

    public void hapusEstimasi(int index) {
        if (index < 0 || index >= daftarEstimasi.size()) {
            throw new IllegalArgumentException("Baris estimasi yang dipilih tidak valid.");
        }
        daftarEstimasi.remove(index);
    }

    public List<BiayaPerjalanan> getDaftarEstimasi() {
        return Collections.unmodifiableList(daftarEstimasi);
    }

    public void tambahAktual(PengeluaranAktual pengeluaran) {
        if (pengeluaran == null) {
            throw new IllegalArgumentException("Data pengeluaran aktual tidak boleh kosong.");
        }
        daftarAktual.add(pengeluaran);
    }

    public void hapusAktual(int index) {
        if (index < 0 || index >= daftarAktual.size()) {
            throw new IllegalArgumentException("Baris pengeluaran aktual yang dipilih tidak valid.");
        }
        daftarAktual.remove(index);
    }

    public List<PengeluaranAktual> getDaftarAktual() {
        return Collections.unmodifiableList(daftarAktual);
    }

    public double hitungTotalEstimasi() {
        double total = 0;
        for (BiayaPerjalanan biaya : daftarEstimasi) {
            total += biaya.hitungBiaya();
        }
        return total;
    }

    public double hitungTotalAktual() {
        double total = 0;
        for (PengeluaranAktual aktual : daftarAktual) {
            total += aktual.getNominal();
        }
        return total;
    }

    public double hitungSisaAnggaran() {
        return totalAnggaran - hitungTotalAktual();
    }

    /**
     * Selisih antara pengeluaran aktual dan total estimasi (positif = lebih besar dari estimasi).
     */
    public double hitungSelisihEstimasiAktual() {
        return hitungTotalAktual() - hitungTotalEstimasi();
    }

    public double hitungPersentaseTerpakai() {
        return (hitungTotalAktual() / totalAnggaran) * 100.0;
    }

    public String getStatusAnggaran() {
        double persen = hitungPersentaseTerpakai();
        if (persen < 80.0) {
            return "AMAN";
        } else if (persen <= 100.0) {
            return "HAMPIR HABIS";
        }
        return "MELEBIHI BATAS";
    }

    public double hitungEstimasiKategori(String kategori) {
        double total = 0;
        for (BiayaPerjalanan biaya : daftarEstimasi) {
            if (biaya.getKategori().equalsIgnoreCase(kategori)) {
                total += biaya.hitungBiaya();
            }
        }
        return total;
    }

    public double hitungAktualKategori(String kategori) {
        double total = 0;
        for (PengeluaranAktual aktual : daftarAktual) {
            if (aktual.getKategori().equalsIgnoreCase(kategori)) {
                total += aktual.getNominal();
            }
        }
        return total;
    }

    public void simpanKeFile(Path path) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("PLAN|" + BiayaPerjalanan.sanitize(destinasi) + "|" + durasiHari
                + "|" + jumlahPeserta + "|" + totalAnggaran);
        for (BiayaPerjalanan biaya : daftarEstimasi) {
            lines.add(biaya.toStorageLine());
        }
        for (PengeluaranAktual aktual : daftarAktual) {
            lines.add(aktual.toStorageLine());
        }
        Files.write(path, lines, StandardCharsets.UTF_8);
    }

    public static RencanaPerjalanan muatDariFile(Path path) throws IOException {
        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        RencanaPerjalanan rencana = null;

        for (String rawLine : lines) {
            if (rawLine == null || rawLine.isBlank()) {
                continue;
            }
            String[] parts = rawLine.split("\\|", -1);
            String tipe = parts[0];

            switch (tipe) {
                case "PLAN" -> {
                    if (parts.length < 5) {
                        throw new IllegalArgumentException("Format baris PLAN tidak valid.");
                    }
                    rencana = new RencanaPerjalanan(
                            parts[1],
                            Integer.parseInt(parts[2]),
                            Integer.parseInt(parts[3]),
                            Double.parseDouble(parts[4]));
                }
                case "EST" -> {
                    if (rencana == null || parts.length < 4) {
                        throw new IllegalArgumentException("Format baris estimasi tidak valid.");
                    }
                    rencana.tambahEstimasi(parseEstimasi(parts));
                }
                case "ACT" -> {
                    if (rencana == null || parts.length < 4) {
                        throw new IllegalArgumentException("Format baris pengeluaran aktual tidak valid.");
                    }
                    rencana.tambahAktual(new PengeluaranAktual(
                            parts[2], parts[1], Double.parseDouble(parts[3])));
                }
                default -> throw new IllegalArgumentException("Tipe data tidak dikenal: " + tipe);
            }
        }

        if (rencana == null) {
            throw new IllegalArgumentException("File tidak berisi data rencana perjalanan.");
        }
        return rencana;
    }

    private static BiayaPerjalanan parseEstimasi(String[] parts) {
        String jenis = parts[1];
        String nama = parts[2];
        double hargaSatuan = Double.parseDouble(parts[3]);

        return switch (jenis) {
            case "TRANSPORTASI" -> new BiayaTransportasi(
                    nama, hargaSatuan, Integer.parseInt(parts[4]), Boolean.parseBoolean(parts[5]));
            case "PENGINAPAN" -> new BiayaPenginapan(
                    nama, hargaSatuan, Integer.parseInt(parts[4]));
            case "MAKANAN" -> new BiayaMakanan(
                    nama, hargaSatuan, Integer.parseInt(parts[4]), Integer.parseInt(parts[5]));
            case "WISATA" -> new BiayaWisata(
                    nama, hargaSatuan, Integer.parseInt(parts[4]));
            case "TAMBAHAN" -> new BiayaTambahan(nama, hargaSatuan);
            default -> throw new IllegalArgumentException("Kategori estimasi tidak dikenal: " + jenis);
        };
    }

    public static RencanaPerjalanan buatContohYogyakarta() {
        RencanaPerjalanan rencana = new RencanaPerjalanan("Yogyakarta", 4, 2, 2_500_000);

        // Estimasi biaya (total Rp2.200.000)
        rencana.tambahEstimasi(new BiayaTransportasi("Tiket Kereta PP", 175_000, 2, true));
        rencana.tambahEstimasi(new BiayaPenginapan("Hotel Malioboro", 250_000, 3));
        rencana.tambahEstimasi(new BiayaMakanan("Makan Harian", 50_000, 4, 2));
        rencana.tambahEstimasi(new BiayaWisata("Tiket Candi & Wisata", 125_000, 2));
        rencana.tambahEstimasi(new BiayaTambahan("Oleh-oleh & Parkir", 100_000));

        // Pengeluaran aktual (total Rp2.350.000)
        rencana.tambahAktual(new PengeluaranAktual("Tiket Kereta PP & Ojek", "Transportasi", 750_000));
        rencana.tambahAktual(new PengeluaranAktual("Hotel 3 Malam", "Penginapan", 750_000));
        rencana.tambahAktual(new PengeluaranAktual("Kuliner Gudeg & Angkringan", "Makanan", 450_000));
        rencana.tambahAktual(new PengeluaranAktual("Tiket Prambanan & Taman Sari", "Wisata", 250_000));
        rencana.tambahAktual(new PengeluaranAktual("Bakpia & Parkir", "Tambahan", 150_000));

        return rencana;
    }
}
