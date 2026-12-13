package okuragi.model;

import java.time.LocalDateTime;

import okuragi.util.Dogrula;

/**
 * Bir okurun bitirdiği kitap için yazdığı 1-10 puanlı inceleme.
 * "İnceleme bir paylaşımdır" (is-a) ilişkisi nedeniyle Paylasim'dan türetilmiştir.
 */
public class Inceleme extends Paylasim {

    public static final int MIN_PUAN = 1;
    public static final int MAX_PUAN = 10;

    private int puan;
    private String metin;

    public Inceleme(Okur yazar, Kitap kitap, int puan, String metin) {
        this(yazar, kitap, puan, metin, LocalDateTime.now());
    }

    public Inceleme(Okur yazar, Kitap kitap, int puan, String metin, LocalDateTime tarih) {
        super(yazar, kitap, tarih);
        setPuan(puan);
        setMetin(metin);
    }

    @Override
    public String turAdi() {
        return "İnceleme";
    }

    @Override
    public String akisMetni() {
        return "Puan: " + puan + "/" + MAX_PUAN + " - " + metin;
    }

    public int getPuan() {
        return puan;
    }

    public void setPuan(int puan) {
        this.puan = Dogrula.aralikta(puan, MIN_PUAN, MAX_PUAN, "Puan");
    }

    public String getMetin() {
        return metin;
    }

    public void setMetin(String metin) {
        this.metin = Dogrula.bosOlamaz(metin, "İnceleme metni");
    }
}
