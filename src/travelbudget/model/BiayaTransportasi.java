package travelbudget.model;

/**
 * Subkelas estimasi biaya untuk kategori Transportasi.
 */
public class BiayaTransportasi extends BiayaPerjalanan {
    private final int jumlahPeserta;
    private final boolean pulangPergi;

    public BiayaTransportasi(String nama, double hargaSatuan, int jumlahPeserta, boolean pulangPergi) {
        super(nama, hargaSatuan);
        if (jumlahPeserta <= 0) {
            throw new IllegalArgumentException("Jumlah peserta transportasi harus lebih besar dari 0.");
        }
        this.jumlahPeserta = jumlahPeserta;
        this.pulangPergi = pulangPergi;
    }

    public int getJumlahPeserta() {
        return jumlahPeserta;
    }

    public boolean isPulangPergi() {
        return pulangPergi;
    }

    @Override
    public double hitungBiaya() {
        return getHargaSatuan() * jumlahPeserta * (pulangPergi ? 2 : 1);
    }

    @Override
    public String getKategori() {
        return "Transportasi";
    }

    @Override
    public String getRincian() {
        return jumlahPeserta + " orang" + (pulangPergi ? " (PP)" : " (Sekali jalan)");
    }

    @Override
    public String toStorageLine() {
        return "EST|TRANSPORTASI|" + sanitize(getNama()) + "|" + getHargaSatuan()
                + "|" + jumlahPeserta + "|" + pulangPergi;
    }
}
