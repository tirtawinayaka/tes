package travelbudget.model;

/**
 * Kelas abstrak dasar untuk seluruh kategori estimasi biaya perjalanan.
 * Menerapkan Abstraction dan Encapsulation untuk kontrak perhitungan biaya.
 */
public abstract class BiayaPerjalanan {
    private final String nama;
    private final double hargaSatuan;

    public BiayaPerjalanan(String nama, double hargaSatuan) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama item biaya tidak boleh kosong.");
        }
        if (hargaSatuan <= 0) {
            throw new IllegalArgumentException("Harga satuan harus lebih besar dari 0.");
        }
        this.nama = nama.trim();
        this.hargaSatuan = hargaSatuan;
    }

    public String getNama() {
        return nama;
    }

    public double getHargaSatuan() {
        return hargaSatuan;
    }

    /**
     * Menghitung total estimasi biaya secara polimorfik sesuai kategori.
     */
    public abstract double hitungBiaya();

    public abstract String getKategori();

    public abstract String getRincian();

    public abstract String toStorageLine();

    protected static String sanitize(String text) {
        return text.replace("\r", " ").replace("\n", " ").replace("|", "/").trim();
    }
}
