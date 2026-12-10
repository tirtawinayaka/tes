package travelbudget.model;

/**
 * Subkelas estimasi biaya untuk kategori Wisata.
 */
public class BiayaWisata extends BiayaPerjalanan {
    private final int jumlahPeserta;

    public BiayaWisata(String nama, double hargaSatuan, int jumlahPeserta) {
        super(nama, hargaSatuan);
        if (jumlahPeserta <= 0) {
            throw new IllegalArgumentException("Jumlah peserta wisata harus lebih besar dari 0.");
        }
        this.jumlahPeserta = jumlahPeserta;
    }

    public int getJumlahPeserta() {
        return jumlahPeserta;
    }

    @Override
    public double hitungBiaya() {
        return getHargaSatuan() * jumlahPeserta;
    }

    @Override
    public String getKategori() {
        return "Wisata";
    }

    @Override
    public String getRincian() {
        return jumlahPeserta + " orang";
    }

    @Override
    public String toStorageLine() {
        return "EST|WISATA|" + sanitize(getNama()) + "|" + getHargaSatuan() + "|" + jumlahPeserta;
    }
}
