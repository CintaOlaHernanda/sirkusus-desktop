package model;

/**
 * Item pilihan pendaftaran (peserta + kelas) untuk JComboBox.
 * toString() menentukan teks yang tampil di combo box.
 */
public class PendaftaranItem {
    private final int idPendaftaran;
    private final String nim;
    private final String namaPeserta;
    private final String namaKelas;

    public PendaftaranItem(int idPendaftaran, String nim, String namaPeserta, String namaKelas) {
        this.idPendaftaran = idPendaftaran;
        this.nim = nim;
        this.namaPeserta = namaPeserta;
        this.namaKelas = namaKelas;
    }

    public int getIdPendaftaran() { return idPendaftaran; }
    public String getNim() { return nim; }
    public String getNamaPeserta() { return namaPeserta; }
    public String getNamaKelas() { return namaKelas; }

    @Override
    public String toString() {
        return namaPeserta + " (" + nim + ") - " + namaKelas + " [Daftar #" + idPendaftaran + "]";
    }
}
