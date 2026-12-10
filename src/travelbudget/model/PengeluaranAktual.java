package travelbudget.model;

/**
 * Mencatat satu transaksi pengeluaran aktual selama atau setelah perjalanan.
 */
public class PengeluaranAktual {
    private final String keterangan;
    private final String kategori;
    private final double nominal;

    public PengeluaranAktual(String keterangan, String kategori, double nominal) {
        if (keterangan == null || keterangan.isBlank()) {
            throw new IllegalArgumentException("Keterangan pengeluaran tidak boleh kosong.");
        }
        if (kategori == null || kategori.isBlank()) {
            throw new IllegalArgumentException("Kategori pengeluaran tidak boleh kosong.");
        }
        if (nominal <= 0) {
            throw new IllegalArgumentException("Nominal pengeluaran harus lebih besar dari 0.");
        }
        this.keterangan = keterangan.trim();
        this.kategori = kategori.trim();
        this.nominal = nominal;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public String getKategori() {
        return kategori;
    }

    public double getNominal() {
        return nominal;
    }

    public String toStorageLine() {
        return "ACT|" + sanitize(kategori) + "|" + sanitize(keterangan) + "|" + nominal;
    }

    private static String sanitize(String text) {
        return text.replace("\r", " ").replace("\n", " ").replace("|", "/").trim();
    }
}
