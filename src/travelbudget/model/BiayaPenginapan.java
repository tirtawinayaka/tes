package travelbudget.model;

/**
 * Subkelas estimasi biaya untuk kategori Penginapan.
 */
public class BiayaPenginapan extends BiayaPerjalanan {
    private final int jumlahMalam;

    public BiayaPenginapan(String nama, double hargaSatuan, int jumlahMalam) {
        super(nama, hargaSatuan);
        if (jumlahMalam <= 0) {
            throw new IllegalArgumentException("Jumlah malam penginapan harus lebih besar dari 0.");
        }
        this.jumlahMalam = jumlahMalam;
    }

    public int getJumlahMalam() {
        return jumlahMalam;
    }

    @Override
    public double hitungBiaya() {
        return getHargaSatuan() * jumlahMalam;
    }

    @Override
    public String getKategori() {
        return "Penginapan";
    }

    @Override
    public String getRincian() {
        return jumlahMalam + " malam";
    }

    @Override
    public String toStorageLine() {
        return "EST|PENGINAPAN|" + sanitize(getNama()) + "|" + getHargaSatuan() + "|" + jumlahMalam;
    }
}
