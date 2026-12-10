package travelbudget.model;

/**
 * Subkelas estimasi biaya untuk kategori Tambahan (nominal tetap).
 */
public class BiayaTambahan extends BiayaPerjalanan {

    public BiayaTambahan(String nama, double hargaSatuan) {
        super(nama, hargaSatuan);
    }

    @Override
    public double hitungBiaya() {
        return getHargaSatuan();
    }

    @Override
    public String getKategori() {
        return "Tambahan";
    }

    @Override
    public String getRincian() {
        return "Nominal tetap";
    }

    @Override
    public String toStorageLine() {
        return "EST|TAMBAHAN|" + sanitize(getNama()) + "|" + getHargaSatuan();
    }
}
