package okuragi.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import okuragi.exception.GecersizIslemException;
import okuragi.exception.KayitBulunamadiException;
import okuragi.util.Dogrula;

/**
 * Sistemdeki bir okuru temsil eder. Okur kendi kişisel kitaplığını ve
 * takip ettiği okurları yönetir. Kullanıcı adı benzersizdir ve değiştirilemez.
 */
public class Okur {

    private final String kullaniciAdi;
    private String adSoyad;
    private int yillikHedef;

    /** Takip edilen okurlar: Set aynı okurun iki kez eklenmesini engeller. */
    private final Set<Okur> takipEdilenler = new LinkedHashSet<>();

    /** Kişisel kitaplık: ISBN -> kitaplık kaydı. */
    private final Map<String, KitaplikKaydi> kitaplik = new LinkedHashMap<>();

    public Okur(String kullaniciAdi, String adSoyad, int yillikHedef) {
        this.kullaniciAdi = kullaniciAdiDogrula(kullaniciAdi);
        setAdSoyad(adSoyad);
        setYillikHedef(yillikHedef);
    }

    public static String kullaniciAdiDogrula(String kullaniciAdi) {
        String temiz = Dogrula.bosOlamaz(kullaniciAdi, "Kullanıcı adı").toLowerCase(Dogrula.TR);
        if (!temiz.matches("[a-z0-9_]{3,15}")) {
            throw new IllegalArgumentException(
                    "Kullanıcı adı 3-15 karakter olmalı; yalnızca İngilizce harf, rakam ve _ içerebilir.");
        }
        return temiz;
    }

    // ---------------- Takip işlemleri ----------------

    public void takipEt(Okur diger) throws GecersizIslemException {
        if (this.equals(diger)) {
            throw new GecersizIslemException("Kendinizi takip edemezsiniz.");
        }
        if (!takipEdilenler.add(diger)) {
            throw new GecersizIslemException("@" + diger.getKullaniciAdi() + " zaten takip ediliyor.");
        }
    }

    public void takiptenCik(Okur diger) throws GecersizIslemException {
        if (!takipEdilenler.remove(diger)) {
            throw new GecersizIslemException("@" + diger.getKullaniciAdi() + " zaten takip edilmiyor.");
        }
    }

    public boolean takipEdiyorMu(Okur diger) {
        return takipEdilenler.contains(diger);
    }

    public Set<Okur> getTakipEdilenler() {
        return Collections.unmodifiableSet(takipEdilenler);
    }

    // ---------------- Kitaplık işlemleri ----------------

    public KitaplikKaydi kitapligaEkle(Kitap kitap, RafDurumu durum) throws GecersizIslemException {
        KitaplikKaydi mevcut = kitaplik.get(kitap.getIsbn());
        if (mevcut != null) {
            throw new GecersizIslemException(
                    "'" + kitap.getAd() + "' zaten kitaplığınızda ('" + mevcut.getDurum() + "' rafında).");
        }
        KitaplikKaydi kayit = new KitaplikKaydi(kitap, durum);
        kitaplik.put(kitap.getIsbn(), kayit);
        return kayit;
    }

    public KitaplikKaydi kayitGetir(String isbn) throws KayitBulunamadiException {
        KitaplikKaydi kayit = kitaplik.get(isbn);
        if (kayit == null) {
            throw new KayitBulunamadiException("Bu kitap kitaplığınızda bulunmuyor.");
        }
        return kayit;
    }

    public boolean kitapVarMi(String isbn) {
        return kitaplik.containsKey(isbn);
    }

    public void kitapliktanCikar(String isbn) throws KayitBulunamadiException {
        if (kitaplik.remove(isbn) == null) {
            throw new KayitBulunamadiException("Bu kitap kitaplığınızda bulunmuyor.");
        }
    }

    public Collection<KitaplikKaydi> getKitaplik() {
        return Collections.unmodifiableCollection(kitaplik.values());
    }

    public List<KitaplikKaydi> raftakiKitaplar(RafDurumu durum) {
        List<KitaplikKaydi> sonuc = new ArrayList<>();
        for (KitaplikKaydi kayit : kitaplik.values()) {
            if (kayit.getDurum() == durum) {
                sonuc.add(kayit);
            }
        }
        return sonuc;
    }

    // ---------------- Okuma hedefi ----------------

    /** Belirtilen yıl içinde bitirilen kitap sayısı. */
    public int yildaOkunanKitapSayisi(int yil) {
        int sayac = 0;
        for (KitaplikKaydi kayit : kitaplik.values()) {
            LocalDate bitis = kayit.getBitisTarihi();
            if (kayit.getDurum() == RafDurumu.OKUDUM && bitis != null && bitis.getYear() == yil) {
                sayac++;
            }
        }
        return sayac;
    }

    public int hedefYuzdesi(int yil) {
        return Math.min(100, yildaOkunanKitapSayisi(yil) * 100 / yillikHedef);
    }

    // ---------------- Getter / Setter ----------------

    public String getKullaniciAdi() {
        return kullaniciAdi;
    }

    public String getAdSoyad() {
        return adSoyad;
    }

    public void setAdSoyad(String adSoyad) {
        this.adSoyad = Dogrula.bosOlamaz(adSoyad, "Ad soyad");
    }

    public int getYillikHedef() {
        return yillikHedef;
    }

    public void setYillikHedef(int yillikHedef) {
        this.yillikHedef = Dogrula.aralikta(yillikHedef, 1, 365, "Yıllık okuma hedefi");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Okur)) {
            return false;
        }
        return kullaniciAdi.equals(((Okur) o).kullaniciAdi);
    }

    @Override
    public int hashCode() {
        return Objects.hash(kullaniciAdi);
    }

    @Override
    public String toString() {
        return "@" + kullaniciAdi + " (" + adSoyad + ")";
    }
}
