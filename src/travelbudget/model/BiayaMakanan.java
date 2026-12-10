package travelbudget.model;

/**
 * Subkelas estimasi biaya untuk kategori Makanan.
 */
public class BiayaMakanan extends BiayaPerjalanan {
    private final int durasiHari;
    private final int jumlahPeserta;

    public BiayaMakanan(String nama, double hargaSatuan, int durasiHari, int jumlahPeserta) {
        super(nama, hargaSatuan);
        if (durasiHari <= 0) {
            throw new IllegalArgumentException("Durasi hari makanan harus lebih besar dari 0.");
        }
        if (jumlahPeserta <= 0) {
            throw new IllegalArgumentException("Jumlah peserta makanan harus lebih besar dari 0.");
        }
        this.durasiHari = durasiHari;
        this.jumlahPeserta = jumlahPeserta;
    }

    public int getDurasiHari() {
        return durasiHari;
    }

    public int getJumlahPeserta() {
        return jumlahPeserta;
    }

    @Override
    public double hitungBiaya() {
        return getHargaSatuan() * durasiHari * jumlahPeserta;
    }

    @Override
    public String getKategori() {
        return "Makanan";
    }

    @Override
    public String getRincian() {
        return durasiHari + " hari x " + jumlahPeserta + " orang";
    }

    @Override
    public String toStorageLine() {
        return "EST|MAKANAN|" + sanitize(getNama()) + "|" + getHargaSatuan()
                + "|" + durasiHari + "|" + jumlahPeserta;
    }
}
