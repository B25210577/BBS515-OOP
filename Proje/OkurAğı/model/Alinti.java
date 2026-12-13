package okuragi.model;

import java.time.LocalDateTime;

import okuragi.util.Dogrula;

/**
 * Bir kitaptan sayfa numarasıyla paylaşılan alıntı.
 * "Alıntı bir paylaşımdır" (is-a) ilişkisi nedeniyle Paylasim'dan türetilmiştir.
 */
public class Alinti extends Paylasim {

    private final int sayfaNo;
    private final String metin;

    public Alinti(Okur yazar, Kitap kitap, int sayfaNo, String metin) {
        this(yazar, kitap, sayfaNo, metin, LocalDateTime.now());
    }

    public Alinti(Okur yazar, Kitap kitap, int sayfaNo, String metin, LocalDateTime tarih) {
        super(yazar, kitap, tarih);
        this.sayfaNo = Dogrula.aralikta(sayfaNo, 1, kitap.getSayfaSayisi(), "Sayfa numarası");
        this.metin = Dogrula.bosOlamaz(metin, "Alıntı metni");
    }

    @Override
    public String turAdi() {
        return "Alıntı";
    }

    @Override
    public String akisMetni() {
        return "\"" + metin + "\" (s. " + sayfaNo + ")";
    }

    public int getSayfaNo() {
        return sayfaNo;
    }

    public String getMetin() {
        return metin;
    }
}
