package okuragi.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.TreeSet;

import okuragi.exception.GecersizIslemException;
import okuragi.exception.KayitBulunamadiException;
import okuragi.model.Alinti;
import okuragi.model.Inceleme;
import okuragi.model.Kitap;
import okuragi.model.KitaplikKaydi;
import okuragi.model.Okur;
import okuragi.model.Paylasim;
import okuragi.model.RafDurumu;
import okuragi.util.Dogrula;

/**
 * Uygulamanın iş mantığını yöneten servis sınıfı. Tüm kitapları, okurları ve
 * paylaşımları koleksiyonlarda tutar ve iş kurallarını uygular.
 * Kullanıcıyla etkileşim (girdi/çıktı) bu sınıfta yapılmaz; o görev Menu sınıfındadır.
 */
public class SosyalAgServisi {

    /** ISBN -> Kitap. Map, ISBN ile hızlı arama ve tekrar eden ISBN kontrolü sağlar. */
    private final Map<String, Kitap> kitaplar = new LinkedHashMap<>();

    /** Kullanıcı adı -> Okur. */
    private final Map<String, Okur> okurlar = new LinkedHashMap<>();

    /** Tüm paylaşımlar (inceleme ve alıntılar birlikte). */
    private final List<Paylasim> paylasimlar = new ArrayList<>();

    // =====================================================================
    // KİTAP İŞLEMLERİ
    // =====================================================================

    public void kitapEkle(Kitap kitap) throws GecersizIslemException {
        if (kitaplar.containsKey(kitap.getIsbn())) {
            throw new GecersizIslemException("Bu ISBN ile kayıtlı bir kitap zaten var: "
                    + kitaplar.get(kitap.getIsbn()).getAd());
        }
        kitaplar.put(kitap.getIsbn(), kitap);
    }

    public Kitap kitapBul(String isbn) throws KayitBulunamadiException {
        Kitap kitap = kitaplar.get(Kitap.isbnTemizle(isbn));
        if (kitap == null) {
            throw new KayitBulunamadiException("ISBN'i " + isbn + " olan bir kitap bulunamadı.");
        }
        return kitap;
    }

    public List<Kitap> tumKitaplar() {
        return new ArrayList<>(kitaplar.values());
    }

    /** Kitap adı, yazar veya ISBN içinde arama yapar. */
    public List<Kitap> kitapAra(String anahtar) {
        String isbnAnahtar = Kitap.isbnTemizle(anahtar);
        List<Kitap> sonuc = new ArrayList<>();
        for (Kitap kitap : kitaplar.values()) {
            boolean isbnEslesti = !isbnAnahtar.isEmpty() && kitap.getIsbn().contains(isbnAnahtar);
            if (Dogrula.iceriyor(kitap.getAd(), anahtar) || Dogrula.iceriyor(kitap.getYazar(), anahtar)
                    || isbnEslesti) {
                sonuc.add(kitap);
            }
        }
        return sonuc;
    }

    public List<Kitap> tureGoreFiltrele(String tur) {
        List<Kitap> sonuc = new ArrayList<>();
        for (Kitap kitap : kitaplar.values()) {
            if (kitap.getTur().equalsIgnoreCase(tur.trim())) {
                sonuc.add(kitap);
            }
        }
        return sonuc;
    }

    /** Sistemdeki tüm türler, alfabetik ve tekrarsız (TreeSet). */
    public Set<String> turler() {
        Set<String> turler = new TreeSet<>();
        for (Kitap kitap : kitaplar.values()) {
            turler.add(kitap.getTur());
        }
        return turler;
    }

    /**
     * Kitap bilgilerini günceller. null veya boş bırakılan alanlar değiştirilmez.
     * Sayfa sayısı, okurların kayıtlı ilerlemesinin veya alıntı sayfalarının altına düşürülemez.
     */
    public void kitapGuncelle(String isbn, String yeniAd, String yeniYazar, Integer yeniSayfa, String yeniTur)
            throws KayitBulunamadiException, GecersizIslemException {
        Kitap kitap = kitapBul(isbn);

        if (yeniSayfa != null) {
            for (Okur okur : okurlar.values()) {
                if (okur.kitapVarMi(kitap.getIsbn())) {
                    KitaplikKaydi kayit = okur.kayitGetir(kitap.getIsbn());
                    if (kayit.getDurum() != RafDurumu.OKUDUM && kayit.getOkunanSayfa() > yeniSayfa) {
                        throw new GecersizIslemException("@" + okur.getKullaniciAdi() + " bu kitabın "
                                + kayit.getOkunanSayfa() + ". sayfasında; sayfa sayısı bunun altına düşürülemez.");
                    }
                }
            }
            for (Paylasim p : paylasimlar) {
                if (p instanceof Alinti && p.getKitap().equals(kitap) && ((Alinti) p).getSayfaNo() > yeniSayfa) {
                    throw new GecersizIslemException("Bu kitaptan " + ((Alinti) p).getSayfaNo()
                            + ". sayfadan alıntı var; sayfa sayısı bunun altına düşürülemez.");
                }
            }
            kitap.setSayfaSayisi(yeniSayfa);
        }
        if (yeniAd != null && !yeniAd.isBlank()) {
            kitap.setAd(yeniAd);
        }
        if (yeniYazar != null && !yeniYazar.isBlank()) {
            kitap.setYazar(yeniYazar);
        }
        if (yeniTur != null && !yeniTur.isBlank()) {
            kitap.setTur(yeniTur);
        }
    }

    /**
     * Kitabı siler; kitabı içeren kitaplık kayıtları ve kitapla ilgili paylaşımlar da kaldırılır.
     *
     * @return yapılan işlemin özeti
     */
    public String kitapSil(String isbn) throws KayitBulunamadiException {
        Kitap kitap = kitapBul(isbn);
        int kitaplikKaydiSayisi = 0;
        for (Okur okur : okurlar.values()) {
            if (okur.kitapVarMi(kitap.getIsbn())) {
                okur.kitapliktanCikar(kitap.getIsbn());
                kitaplikKaydiSayisi++;
            }
        }
        int paylasimSayisi = 0;
        Iterator<Paylasim> it = paylasimlar.iterator();
        while (it.hasNext()) {
            if (it.next().getKitap().equals(kitap)) {
                it.remove();
                paylasimSayisi++;
            }
        }
        kitaplar.remove(kitap.getIsbn());
        return "'" + kitap.getAd() + "' silindi. Ayrıca " + kitaplikKaydiSayisi + " kitaplık kaydı ve "
                + paylasimSayisi + " paylaşım kaldırıldı.";
    }

    /** Kitabın incelemelerindeki puanların ortalaması; inceleme yoksa boş döner. */
    public OptionalDouble ortalamaPuan(Kitap kitap) {
        int toplam = 0;
        int adet = 0;
        for (Paylasim p : paylasimlar) {
            if (p instanceof Inceleme && p.getKitap().equals(kitap)) {
                toplam += ((Inceleme) p).getPuan();
                adet++;
            }
        }
        return adet == 0 ? OptionalDouble.empty() : OptionalDouble.of((double) toplam / adet);
    }

    /** En az bir incelemesi olan kitaplar, ortalama puana göre büyükten küçüğe. */
    public List<Kitap> puanaGoreSiraliKitaplar() {
        List<Kitap> sonuc = new ArrayList<>();
        for (Kitap kitap : kitaplar.values()) {
            if (ortalamaPuan(kitap).isPresent()) {
                sonuc.add(kitap);
            }
        }
        sonuc.sort(Comparator.comparingDouble((Kitap k) -> ortalamaPuan(k).getAsDouble()).reversed());
        return sonuc;
    }

    public List<Paylasim> kitabinPaylasimlari(Kitap kitap) {
        List<Paylasim> sonuc = new ArrayList<>();
        for (Paylasim p : paylasimlar) {
            if (p.getKitap().equals(kitap)) {
                sonuc.add(p);
            }
        }
        sonuc.sort(Comparator.comparing(Paylasim::getTarih).reversed());
        return sonuc;
    }

    // =====================================================================
    // OKUR İŞLEMLERİ
    // =====================================================================

    public Okur okurEkle(String kullaniciAdi, String adSoyad, int yillikHedef) throws GecersizIslemException {
        Okur okur = new Okur(kullaniciAdi, adSoyad, yillikHedef);
        if (okurlar.containsKey(okur.getKullaniciAdi())) {
            throw new GecersizIslemException("@" + okur.getKullaniciAdi() + " kullanıcı adı zaten alınmış.");
        }
        okurlar.put(okur.getKullaniciAdi(), okur);
        return okur;
    }

    public Okur okurBul(String kullaniciAdi) throws KayitBulunamadiException {
        String anahtar = kullaniciAdi == null ? "" : kullaniciAdi.trim().replace("@", "").toLowerCase(Dogrula.TR);
        Okur okur = okurlar.get(anahtar);
        if (okur == null) {
            throw new KayitBulunamadiException("@" + anahtar + " kullanıcı adına sahip bir okur bulunamadı.");
        }
        return okur;
    }

    public List<Okur> tumOkurlar() {
        return new ArrayList<>(okurlar.values());
    }

    public List<Okur> okurAra(String anahtar) {
        List<Okur> sonuc = new ArrayList<>();
        for (Okur okur : okurlar.values()) {
            if (Dogrula.iceriyor(okur.getKullaniciAdi(), anahtar) || Dogrula.iceriyor(okur.getAdSoyad(), anahtar)) {
                sonuc.add(okur);
            }
        }
        return sonuc;
    }

    public void okurGuncelle(String kullaniciAdi, String yeniAdSoyad, Integer yeniHedef)
            throws KayitBulunamadiException {
        Okur okur = okurBul(kullaniciAdi);
        if (yeniAdSoyad != null && !yeniAdSoyad.isBlank()) {
            okur.setAdSoyad(yeniAdSoyad);
        }
        if (yeniHedef != null) {
            okur.setYillikHedef(yeniHedef);
        }
    }

    /** Okuru siler; takip ilişkileri, paylaşımları ve beğenileri de kaldırılır. */
    public String okurSil(String kullaniciAdi) throws KayitBulunamadiException {
        Okur silinecek = okurBul(kullaniciAdi);
        for (Okur diger : okurlar.values()) {
            if (diger.takipEdiyorMu(silinecek)) {
                try {
                    diger.takiptenCik(silinecek);
                } catch (GecersizIslemException e) {
                    // takipEdiyorMu kontrolü yapıldığı için buraya düşülmez
                }
            }
        }
        int paylasimSayisi = 0;
        Iterator<Paylasim> it = paylasimlar.iterator();
        while (it.hasNext()) {
            Paylasim p = it.next();
            if (p.getYazar().equals(silinecek)) {
                it.remove();
                paylasimSayisi++;
            } else {
                p.begenenlerdenCikar(silinecek);
            }
        }
        okurlar.remove(silinecek.getKullaniciAdi());
        return silinecek + " silindi. Ayrıca " + paylasimSayisi + " paylaşımı kaldırıldı.";
    }

    // =====================================================================
    // KİŞİSEL KİTAPLIK İŞLEMLERİ
    // =====================================================================

    public KitaplikKaydi kitapligaEkle(Okur okur, String isbn, RafDurumu durum)
            throws KayitBulunamadiException, GecersizIslemException {
        return okur.kitapligaEkle(kitapBul(isbn), durum);
    }

    public void rafDegistir(Okur okur, String isbn, RafDurumu yeniDurum)
            throws KayitBulunamadiException, GecersizIslemException {
        okur.kayitGetir(isbn).rafDegistir(yeniDurum);
    }

    /** @return kitap bu ilerlemeyle bitirildiyse true */
    public boolean ilerlemeKaydet(Okur okur, String isbn, int sayfa)
            throws KayitBulunamadiException, GecersizIslemException {
        return okur.kayitGetir(isbn).ilerlemeKaydet(sayfa);
    }

    public void kitapliktanCikar(Okur okur, String isbn) throws KayitBulunamadiException {
        okur.kitapliktanCikar(isbn);
    }

    // =====================================================================
    // PAYLAŞIM İŞLEMLERİ
    // =====================================================================

    public Inceleme incelemeYaz(Okur okur, String isbn, int puan, String metin)
            throws KayitBulunamadiException, GecersizIslemException {
        Kitap kitap = kitapBul(isbn);
        if (!okur.kitapVarMi(kitap.getIsbn()) || okur.kayitGetir(kitap.getIsbn()).getDurum() != RafDurumu.OKUDUM) {
            throw new GecersizIslemException("Yalnızca 'Okudum' rafınızdaki kitaplara inceleme yazabilirsiniz.");
        }
        for (Paylasim p : paylasimlar) {
            if (p instanceof Inceleme && p.getYazar().equals(okur) && p.getKitap().equals(kitap)) {
                throw new GecersizIslemException("'" + kitap.getAd() + "' için zaten bir inceleme yazdınız (#"
                        + p.getId() + ").");
            }
        }
        Inceleme inceleme = new Inceleme(okur, kitap, puan, metin);
        paylasimlar.add(inceleme);
        return inceleme;
    }

    public Alinti alintiPaylas(Okur okur, String isbn, int sayfaNo, String metin)
            throws KayitBulunamadiException, GecersizIslemException {
        Kitap kitap = kitapBul(isbn);
        if (!okur.kitapVarMi(kitap.getIsbn())) {
            throw new GecersizIslemException("Alıntı paylaşmak için kitabın kitaplığınızda olması gerekir.");
        }
        Alinti alinti = new Alinti(okur, kitap, sayfaNo, metin);
        paylasimlar.add(alinti);
        return alinti;
    }

    public Paylasim paylasimBul(int id) throws KayitBulunamadiException {
        for (Paylasim p : paylasimlar) {
            if (p.getId() == id) {
                return p;
            }
        }
        throw new KayitBulunamadiException("#" + id + " numaralı bir paylaşım bulunamadı.");
    }

    public Paylasim paylasimBegen(Okur okur, int id) throws KayitBulunamadiException, GecersizIslemException {
        Paylasim p = paylasimBul(id);
        p.begen(okur);
        return p;
    }

    public Paylasim begeniyiGeriAl(Okur okur, int id) throws KayitBulunamadiException, GecersizIslemException {
        Paylasim p = paylasimBul(id);
        p.begeniyiGeriAl(okur);
        return p;
    }

    public void paylasimSil(Okur okur, int id) throws KayitBulunamadiException, GecersizIslemException {
        Paylasim p = paylasimBul(id);
        if (!p.getYazar().equals(okur)) {
            throw new GecersizIslemException("Yalnızca kendi paylaşımlarınızı silebilirsiniz.");
        }
        paylasimlar.remove(p);
    }

    public List<Paylasim> okurunPaylasimlari(Okur okur) {
        List<Paylasim> sonuc = new ArrayList<>();
        for (Paylasim p : paylasimlar) {
            if (p.getYazar().equals(okur)) {
                sonuc.add(p);
            }
        }
        sonuc.sort(Comparator.comparing(Paylasim::getTarih).reversed());
        return sonuc;
    }

    /** Okurun takip ettiği kişilerin paylaşımları, en yeniden en eskiye. */
    public List<Paylasim> akis(Okur okur) {
        List<Paylasim> sonuc = new ArrayList<>();
        for (Paylasim p : paylasimlar) {
            if (okur.takipEdiyorMu(p.getYazar())) {
                sonuc.add(p);
            }
        }
        sonuc.sort(Comparator.comparing(Paylasim::getTarih).reversed());
        return sonuc;
    }

    // =====================================================================
    // TAKİP İŞLEMLERİ
    // =====================================================================

    public void takipEt(Okur okur, String hedefKullaniciAdi)
            throws KayitBulunamadiException, GecersizIslemException {
        okur.takipEt(okurBul(hedefKullaniciAdi));
    }

    public void takiptenCik(Okur okur, String hedefKullaniciAdi)
            throws KayitBulunamadiException, GecersizIslemException {
        okur.takiptenCik(okurBul(hedefKullaniciAdi));
    }

    public List<Okur> takipcileri(Okur okur) {
        List<Okur> sonuc = new ArrayList<>();
        for (Okur diger : okurlar.values()) {
            if (diger.takipEdiyorMu(okur)) {
                sonuc.add(diger);
            }
        }
        return sonuc;
    }

    /** Yalnızca örnek veri yüklerken, geçmiş tarihli paylaşım eklemek için (paket içi erişim). */
    void ornekPaylasimEkle(Paylasim paylasim) {
        paylasimlar.add(paylasim);
    }
}
