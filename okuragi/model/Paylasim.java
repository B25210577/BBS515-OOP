package okuragi.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.Set;

import okuragi.exception.GecersizIslemException;

/**
 * Okurların kitaplar hakkında yaptığı paylaşımların ortak üst sınıfı.
 *
 * Neden abstract class? Inceleme ve Alinti'nin ortak alanları (yazar, kitap, tarih,
 * beğenenler) ve ortak davranışları (beğenme) vardır; bu kod burada bir kez yazılır.
 * Ancak "genel bir paylaşım" tek başına anlamlı değildir, her paylaşım ya inceleme
 * ya da alıntıdır. Bu yüzden sınıf abstract'tır ve doğrudan nesnesi oluşturulamaz.
 */
public abstract class Paylasim implements Begenilebilir {

    private static final DateTimeFormatter TARIH_FORMATI = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    /** Tüm paylaşımlar arasında ortak sayaç: her paylaşıma benzersiz id verir. */
    private static int sonId = 0;

    private final int id;
    private final Okur yazar;
    private final Kitap kitap;
    private final LocalDateTime tarih;
    private final Set<Okur> begenenler = new HashSet<>();

    protected Paylasim(Okur yazar, Kitap kitap, LocalDateTime tarih) {
        if (yazar == null || kitap == null || tarih == null) {
            throw new IllegalArgumentException("Paylaşımın yazarı, kitabı ve tarihi boş olamaz.");
        }
        this.id = ++sonId;
        this.yazar = yazar;
        this.kitap = kitap;
        this.tarih = tarih;
    }

    /** Paylaşımın türünün adı ("İnceleme", "Alıntı"). */
    public abstract String turAdi();

    /** Paylaşımın içeriğinin akışta nasıl görüneceği: her alt sınıf kendine göre uygular. */
    public abstract String akisMetni();

    /**
     * Akışta gösterilecek tam metin. Başlık ve beğeni satırı ortaktır,
     * ortadaki içerik alt sınıfın akisMetni() metodundan gelir (çok biçimlilik).
     */
    public String akistaGoster() {
        return "#" + id + "  @" + yazar.getKullaniciAdi() + " · " + turAdi() + " · " + kitap.getAd()
                + " (" + tarih.format(TARIH_FORMATI) + ")\n"
                + "    " + akisMetni() + "\n"
                + "    Beğeni: " + getBegeniSayisi();
    }

    // ---------------- Begenilebilir ----------------

    @Override
    public void begen(Okur okur) throws GecersizIslemException {
        if (okur.equals(yazar)) {
            throw new GecersizIslemException("Kendi paylaşımınızı beğenemezsiniz.");
        }
        if (!begenenler.add(okur)) {
            throw new GecersizIslemException("Bu paylaşımı zaten beğendiniz.");
        }
    }

    @Override
    public void begeniyiGeriAl(Okur okur) throws GecersizIslemException {
        if (!begenenler.remove(okur)) {
            throw new GecersizIslemException("Bu paylaşımı beğenmemiştiniz.");
        }
    }

    @Override
    public boolean begendiMi(Okur okur) {
        return begenenler.contains(okur);
    }

    @Override
    public int getBegeniSayisi() {
        return begenenler.size();
    }

    /** Bir okur sistemden silindiğinde beğenisini kaldırmak için kullanılır. */
    public void begenenlerdenCikar(Okur okur) {
        begenenler.remove(okur);
    }

    // ---------------- Getter ----------------

    public int getId() {
        return id;
    }

    public Okur getYazar() {
        return yazar;
    }

    public Kitap getKitap() {
        return kitap;
    }

    public LocalDateTime getTarih() {
        return tarih;
    }

    @Override
    public String toString() {
        return akistaGoster();
    }
}
