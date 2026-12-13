package okuragi.ui;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.OptionalDouble;

import okuragi.exception.OkurAgiException;
import okuragi.model.Alinti;
import okuragi.model.Inceleme;
import okuragi.model.Kitap;
import okuragi.model.KitaplikKaydi;
import okuragi.model.Okur;
import okuragi.model.Paylasim;
import okuragi.model.RafDurumu;
import okuragi.service.SosyalAgServisi;

/**
 * Metin tabanlı kullanıcı arayüzü. Kullanıcıdan girdi alır, servisi çağırır ve sonucu gösterir.
 * İş kuralları burada değil, SosyalAgServisi ve model sınıflarındadır.
 */
public class Menu {

    /** Hata fırlatabilen bir menü işlemi. Lambda ile tanımlanır, islemYap() tarafından çalıştırılır. */
    @FunctionalInterface
    private interface Islem {
        void calistir() throws OkurAgiException;
    }

    private static final String CIZGI = "------------------------------------------------------------";

    private final SosyalAgServisi servis;
    private final KonsolGirdi girdi;

    /** Sosyal ağ paneline giriş yapmış okur; giriş yapılmadıysa null. */
    private Okur aktifOkur;

    public Menu(SosyalAgServisi servis, KonsolGirdi girdi) {
        this.servis = servis;
        this.girdi = girdi;
    }

    /** Uygulamanın ana döngüsü. */
    public void calistir() {
        try {
            anaMenu();
        } catch (NoSuchElementException e) {
            System.out.println("\nGirdi akışı sonlandı. Program kapatılıyor.");
        }
    }

    /**
     * Tüm menü işlemleri buradan çalıştırılır. Böylece hata yönetimi tek bir yerde toplanır:
     * iş kuralı hataları ve geçersiz veriler kullanıcıya açıklanır, program sonlanmaz.
     */
    private void islemYap(Islem islem) {
        try {
            islem.calistir();
        } catch (OkurAgiException e) {
            System.out.println("  X İşlem gerçekleştirilemedi: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("  X Geçersiz veri: " + e.getMessage());
        }
    }

    // =====================================================================
    // ANA MENÜ
    // =====================================================================

    private void anaMenu() {
        while (true) {
            baslik("OKURAĞI - Kitap ve Okur Sosyal Ağı");
            System.out.println("1. Kitap işlemleri");
            System.out.println("2. Okur işlemleri");
            System.out.println("3. Okur girişi (kitaplığım, paylaşımlar, akış)");
            System.out.println("0. Çıkış");
            int secim = girdi.tamSayiOku("Seçiminiz: ", 0, 3);
            switch (secim) {
                case 1:
                    kitapMenusu();
                    break;
                case 2:
                    okurMenusu();
                    break;
                case 3:
                    islemYap(this::okurGirisi);
                    break;
                case 0:
                    System.out.println("İyi okumalar! Görüşmek üzere.");
                    return;
                default:
                    break;
            }
        }
    }

    // =====================================================================
    // KİTAP MENÜSÜ
    // =====================================================================

    private void kitapMenusu() {
        while (true) {
            baslik("KİTAP İŞLEMLERİ");
            System.out.println("1. Kitap ekle");
            System.out.println("2. Tüm kitapları listele");
            System.out.println("3. Kitap ara (ad / yazar / ISBN)");
            System.out.println("4. Türe göre filtrele");
            System.out.println("5. Kitap detayı (ortalama puan ve paylaşımlar)");
            System.out.println("6. En yüksek puanlı kitaplar");
            System.out.println("7. Kitap güncelle");
            System.out.println("8. Kitap sil");
            System.out.println("0. Ana menüye dön");
            int secim = girdi.tamSayiOku("Seçiminiz: ", 0, 8);
            switch (secim) {
                case 1: islemYap(this::kitapEkle); break;
                case 2: kitapListesiYazdir(servis.tumKitaplar()); break;
                case 3: kitapListesiYazdir(servis.kitapAra(girdi.metinOku("Aranacak kelime: "))); break;
                case 4: tureGoreFiltrele(); break;
                case 5: islemYap(this::kitapDetayi); break;
                case 6: puanSiralamasi(); break;
                case 7: islemYap(this::kitapGuncelle); break;
                case 8: islemYap(this::kitapSil); break;
                case 0: return;
                default: break;
            }
        }
    }

    private void kitapEkle() throws OkurAgiException {
        String isbn = girdi.metinOku("ISBN (10 veya 13 hane): ");
        String ad = girdi.metinOku("Kitap adı: ");
        String yazar = girdi.metinOku("Yazar: ");
        int sayfa = girdi.tamSayiOku("Sayfa sayısı: ", 1, 10_000);
        String tur = girdi.metinOku("Tür (Roman, Bilim, Tarih...): ");
        Kitap kitap = new Kitap(isbn, ad, yazar, sayfa, tur);
        servis.kitapEkle(kitap);
        basari("Kitap eklendi: " + kitap);
    }

    private void tureGoreFiltrele() {
        System.out.println("Mevcut türler: " + String.join(", ", servis.turler()));
        kitapListesiYazdir(servis.tureGoreFiltrele(girdi.metinOku("Tür: ")));
    }

    private void kitapDetayi() throws OkurAgiException {
        Kitap kitap = kitapSec(servis.tumKitaplar());
        if (kitap == null) {
            return;
        }
        System.out.println(CIZGI);
        System.out.println(kitap.getAd() + " - " + kitap.getYazar());
        System.out.println("ISBN: " + kitap.getIsbn() + " | " + kitap.getSayfaSayisi() + " sayfa | " + kitap.getTur());
        System.out.println("Ortalama puan: " + puanMetni(servis.ortalamaPuan(kitap)));
        List<Paylasim> paylasimlar = servis.kitabinPaylasimlari(kitap);
        System.out.println("Paylaşımlar (" + paylasimlar.size() + "):");
        paylasimListesiYazdir(paylasimlar);
    }

    private void puanSiralamasi() {
        List<Kitap> sirali = servis.puanaGoreSiraliKitaplar();
        if (sirali.isEmpty()) {
            System.out.println("Henüz incelenmiş kitap yok.");
            return;
        }
        int sira = 1;
        for (Kitap kitap : sirali) {
            System.out.printf("%d. %-28s %-20s Ort. puan: %s%n", sira++, kitap.getAd(), kitap.getYazar(),
                    puanMetni(servis.ortalamaPuan(kitap)));
        }
    }

    private void kitapGuncelle() throws OkurAgiException {
        Kitap kitap = kitapSec(servis.tumKitaplar());
        if (kitap == null) {
            return;
        }
        System.out.println("Değiştirmek istemediğiniz alanları boş bırakıp Enter'a basın.");
        String ad = girdi.opsiyonelMetinOku("Kitap adı [" + kitap.getAd() + "]: ");
        String yazar = girdi.opsiyonelMetinOku("Yazar [" + kitap.getYazar() + "]: ");
        Integer sayfa = girdi.opsiyonelTamSayiOku("Sayfa sayısı [" + kitap.getSayfaSayisi() + "]: ", 1, 10_000);
        String tur = girdi.opsiyonelMetinOku("Tür [" + kitap.getTur() + "]: ");
        servis.kitapGuncelle(kitap.getIsbn(), ad, yazar, sayfa, tur);
        basari("Kitap güncellendi: " + kitap);
    }

    private void kitapSil() throws OkurAgiException {
        Kitap kitap = kitapSec(servis.tumKitaplar());
        if (kitap == null) {
            return;
        }
        if (girdi.onayAl("'" + kitap.getAd() + "' ve ilgili tüm kayıtlar silinecek. Emin misiniz?")) {
            basari(servis.kitapSil(kitap.getIsbn()));
        } else {
            System.out.println("Silme işlemi iptal edildi.");
        }
    }

    // =====================================================================
    // OKUR MENÜSÜ
    // =====================================================================

    private void okurMenusu() {
        while (true) {
            baslik("OKUR İŞLEMLERİ");
            System.out.println("1. Okur ekle");
            System.out.println("2. Tüm okurları listele");
            System.out.println("3. Okur ara (kullanıcı adı / ad soyad)");
            System.out.println("4. Okur güncelle");
            System.out.println("5. Okur sil");
            System.out.println("0. Ana menüye dön");
            int secim = girdi.tamSayiOku("Seçiminiz: ", 0, 5);
            switch (secim) {
                case 1: islemYap(this::okurEkle); break;
                case 2: okurListesiYazdir(servis.tumOkurlar()); break;
                case 3: okurListesiYazdir(servis.okurAra(girdi.metinOku("Aranacak kelime: "))); break;
                case 4: islemYap(this::okurGuncelle); break;
                case 5: islemYap(this::okurSil); break;
                case 0: return;
                default: break;
            }
        }
    }

    private void okurEkle() throws OkurAgiException {
        String kullaniciAdi = girdi.metinOku("Kullanıcı adı (3-15 karakter, harf/rakam/_): ");
        String adSoyad = girdi.metinOku("Ad soyad: ");
        int hedef = girdi.tamSayiOku("Yıllık okuma hedefi (kitap sayısı): ", 1, 365);
        Okur okur = servis.okurEkle(kullaniciAdi, adSoyad, hedef);
        basari("Okur eklendi: " + okur);
    }

    private void okurGuncelle() throws OkurAgiException {
        Okur okur = servis.okurBul(girdi.metinOku("Güncellenecek okurun kullanıcı adı: "));
        System.out.println("Değiştirmek istemediğiniz alanları boş bırakıp Enter'a basın.");
        String adSoyad = girdi.opsiyonelMetinOku("Ad soyad [" + okur.getAdSoyad() + "]: ");
        Integer hedef = girdi.opsiyonelTamSayiOku("Yıllık hedef [" + okur.getYillikHedef() + "]: ", 1, 365);
        servis.okurGuncelle(okur.getKullaniciAdi(), adSoyad, hedef);
        basari("Okur güncellendi: " + okur + ", yıllık hedef: " + okur.getYillikHedef());
    }

    private void okurSil() throws OkurAgiException {
        Okur okur = servis.okurBul(girdi.metinOku("Silinecek okurun kullanıcı adı: "));
        if (girdi.onayAl(okur + " ve tüm paylaşımları silinecek. Emin misiniz?")) {
            if (okur.equals(aktifOkur)) {
                aktifOkur = null;
            }
            basari(servis.okurSil(okur.getKullaniciAdi()));
        } else {
            System.out.println("Silme işlemi iptal edildi.");
        }
    }

    // =====================================================================
    // OKUR PANELİ (giriş yapmış okur)
    // =====================================================================

    private void okurGirisi() throws OkurAgiException {
        System.out.print("Kayıtlı okurlar: ");
        for (Okur okur : servis.tumOkurlar()) {
            System.out.print("@" + okur.getKullaniciAdi() + "  ");
        }
        System.out.println();
        aktifOkur = servis.okurBul(girdi.metinOku("Kullanıcı adınız: "));
        basari("Hoş geldin, " + aktifOkur.getAdSoyad() + "!");
        okurPaneli();
    }

    private void okurPaneli() {
        while (aktifOkur != null) {
            baslik("OKUR PANELİ - @" + aktifOkur.getKullaniciAdi());
            System.out.println("-- Kitaplığım --");
            System.out.println(" 1. Kitaplığımı görüntüle");
            System.out.println(" 2. Kitaplığa kitap ekle");
            System.out.println(" 3. Kitabın rafını değiştir");
            System.out.println(" 4. Okuma ilerlemesi kaydet");
            System.out.println(" 5. Kitaplıktan kitap çıkar");
            System.out.println(" 6. Yıllık okuma hedefim");
            System.out.println("-- Paylaşımlar --");
            System.out.println(" 7. İnceleme yaz");
            System.out.println(" 8. Alıntı paylaş");
            System.out.println(" 9. Paylaşımlarım / paylaşım sil");
            System.out.println("-- Sosyal --");
            System.out.println("10. Akışım (takip ettiklerimin paylaşımları)");
            System.out.println("11. Paylaşım beğen");
            System.out.println("12. Beğeniyi geri al");
            System.out.println("13. Okur takip et");
            System.out.println("14. Takipten çık");
            System.out.println("15. Takip ettiklerim ve takipçilerim");
            System.out.println(" 0. Çıkış yap");
            int secim = girdi.tamSayiOku("Seçiminiz: ", 0, 15);
            switch (secim) {
                case 1: kitapligiGoster(); break;
                case 2: islemYap(this::kitapligaEkle); break;
                case 3: islemYap(this::rafDegistir); break;
                case 4: islemYap(this::ilerlemeKaydet); break;
                case 5: islemYap(this::kitapliktanCikar); break;
                case 6: hedefDurumu(); break;
                case 7: islemYap(this::incelemeYaz); break;
                case 8: islemYap(this::alintiPaylas); break;
                case 9: islemYap(this::paylasimlarim); break;
                case 10: akisiGoster(); break;
                case 11: islemYap(this::paylasimBegen); break;
                case 12: islemYap(this::begeniyiGeriAl); break;
                case 13: islemYap(this::takipEt); break;
                case 14: islemYap(this::takiptenCik); break;
                case 15: takipBilgisi(); break;
                case 0:
                    System.out.println("@" + aktifOkur.getKullaniciAdi() + " çıkış yaptı.");
                    aktifOkur = null;
                    break;
                default: break;
            }
        }
    }

    // ---------------- Kitaplık ----------------

    private void kitapligiGoster() {
        for (RafDurumu raf : RafDurumu.values()) {
            List<KitaplikKaydi> kayitlar = aktifOkur.raftakiKitaplar(raf);
            System.out.println("[" + raf + "] (" + kayitlar.size() + ")");
            if (kayitlar.isEmpty()) {
                System.out.println("   - boş -");
            }
            for (KitaplikKaydi kayit : kayitlar) {
                System.out.println("   - " + kayit);
            }
        }
    }

    private void kitapligaEkle() throws OkurAgiException {
        Kitap kitap = kitapSec(servis.tumKitaplar());
        if (kitap == null) {
            return;
        }
        RafDurumu raf = rafSec();
        KitaplikKaydi kayit = servis.kitapligaEkle(aktifOkur, kitap.getIsbn(), raf);
        basari("Kitaplığa eklendi: " + kayit);
    }

    private void rafDegistir() throws OkurAgiException {
        KitaplikKaydi kayit = kitaplikKaydiSec();
        if (kayit == null) {
            return;
        }
        RafDurumu yeniRaf = rafSec();
        servis.rafDegistir(aktifOkur, kayit.getKitap().getIsbn(), yeniRaf);
        basari("Raf değiştirildi: " + kayit);
    }

    private void ilerlemeKaydet() throws OkurAgiException {
        KitaplikKaydi kayit = kitaplikKaydiSec();
        if (kayit == null) {
            return;
        }
        int sayfa = girdi.tamSayiOku("Kaçıncı sayfadasınız? (toplam " + kayit.getKitap().getSayfaSayisi() + "): ",
                0, Integer.MAX_VALUE);
        boolean bitti = servis.ilerlemeKaydet(aktifOkur, kayit.getKitap().getIsbn(), sayfa);
        if (bitti) {
            basari("Tebrikler, kitabı bitirdiniz! '" + kayit.getKitap().getAd()
                    + "' 'Okudum' rafına taşındı. Artık inceleme yazabilirsiniz.");
        } else {
            basari("İlerleme kaydedildi: " + kayit);
        }
    }

    private void kitapliktanCikar() throws OkurAgiException {
        KitaplikKaydi kayit = kitaplikKaydiSec();
        if (kayit == null) {
            return;
        }
        servis.kitapliktanCikar(aktifOkur, kayit.getKitap().getIsbn());
        basari("'" + kayit.getKitap().getAd() + "' kitaplığınızdan çıkarıldı.");
    }

    private void hedefDurumu() {
        int yil = LocalDate.now().getYear();
        int okunan = aktifOkur.yildaOkunanKitapSayisi(yil);
        int hedef = aktifOkur.getYillikHedef();
        int yuzde = aktifOkur.hedefYuzdesi(yil);
        int dolu = yuzde / 5;
        String bar = "#".repeat(dolu) + ".".repeat(20 - dolu);
        System.out.println(yil + " okuma hedefi: " + okunan + " / " + hedef + " kitap");
        System.out.println("[" + bar + "] %" + yuzde);
        if (okunan >= hedef) {
            System.out.println("Hedefinize ulaştınız, tebrikler!");
        } else {
            System.out.println("Hedefe ulaşmak için " + (hedef - okunan) + " kitap daha okumalısınız.");
        }
    }

    // ---------------- Paylaşımlar ----------------

    private void incelemeYaz() throws OkurAgiException {
        Kitap kitap = kitapSec(kitaplariGetir(new ArrayList<>(aktifOkur.getKitaplik())));
        if (kitap == null) {
            return;
        }
        int puan = girdi.tamSayiOku("Puanınız (" + Inceleme.MIN_PUAN + "-" + Inceleme.MAX_PUAN + "): ",
                Integer.MIN_VALUE, Integer.MAX_VALUE);
        String metin = girdi.metinOku("İnceleme metni: ");
        Inceleme inceleme = servis.incelemeYaz(aktifOkur, kitap.getIsbn(), puan, metin);
        basari("İnceleme paylaşıldı:\n" + inceleme.akistaGoster());
    }

    private void alintiPaylas() throws OkurAgiException {
        Kitap kitap = kitapSec(kitaplariGetir(new ArrayList<>(aktifOkur.getKitaplik())));
        if (kitap == null) {
            return;
        }
        int sayfa = girdi.tamSayiOku("Sayfa numarası: ", Integer.MIN_VALUE, Integer.MAX_VALUE);
        String metin = girdi.metinOku("Alıntı: ");
        Alinti alinti = servis.alintiPaylas(aktifOkur, kitap.getIsbn(), sayfa, metin);
        basari("Alıntı paylaşıldı:\n" + alinti.akistaGoster());
    }

    private void paylasimlarim() throws OkurAgiException {
        List<Paylasim> paylasimlar = servis.okurunPaylasimlari(aktifOkur);
        paylasimListesiYazdir(paylasimlar);
        if (paylasimlar.isEmpty()) {
            return;
        }
        int id = girdi.tamSayiOku("Silmek istediğiniz paylaşımın numarası (0 = geri): ", 0, Integer.MAX_VALUE);
        if (id != 0) {
            servis.paylasimSil(aktifOkur, id);
            basari("#" + id + " numaralı paylaşım silindi.");
        }
    }

    // ---------------- Sosyal ----------------

    private void akisiGoster() {
        List<Paylasim> akis = servis.akis(aktifOkur);
        if (aktifOkur.getTakipEdilenler().isEmpty()) {
            System.out.println("Henüz kimseyi takip etmiyorsunuz. Akışınızı doldurmak için okur takip edin.");
            return;
        }
        System.out.println("Akışınız (" + akis.size() + " paylaşım, en yeniden eskiye):");
        paylasimListesiYazdir(akis);
    }

    private void paylasimBegen() throws OkurAgiException {
        int id = girdi.tamSayiOku("Beğenmek istediğiniz paylaşımın numarası: ", 1, Integer.MAX_VALUE);
        Paylasim p = servis.paylasimBegen(aktifOkur, id);
        basari("Beğenildi! #" + id + " paylaşımının beğeni sayısı: " + p.getBegeniSayisi());
    }

    private void begeniyiGeriAl() throws OkurAgiException {
        int id = girdi.tamSayiOku("Beğenisini geri almak istediğiniz paylaşımın numarası: ", 1, Integer.MAX_VALUE);
        Paylasim p = servis.begeniyiGeriAl(aktifOkur, id);
        basari("Beğeni geri alındı. #" + id + " paylaşımının beğeni sayısı: " + p.getBegeniSayisi());
    }

    private void takipEt() throws OkurAgiException {
        okurListesiYazdir(servis.tumOkurlar());
        String kullaniciAdi = girdi.metinOku("Takip etmek istediğiniz kullanıcı adı: ");
        servis.takipEt(aktifOkur, kullaniciAdi);
        basari(servis.okurBul(kullaniciAdi) + " takip edilmeye başlandı.");
    }

    private void takiptenCik() throws OkurAgiException {
        okurListesiYazdir(new ArrayList<>(aktifOkur.getTakipEdilenler()));
        String kullaniciAdi = girdi.metinOku("Takipten çıkmak istediğiniz kullanıcı adı: ");
        servis.takiptenCik(aktifOkur, kullaniciAdi);
        basari(servis.okurBul(kullaniciAdi) + " takipten çıkarıldı.");
    }

    private void takipBilgisi() {
        System.out.println("Takip ettikleriniz (" + aktifOkur.getTakipEdilenler().size() + "):");
        for (Okur okur : aktifOkur.getTakipEdilenler()) {
            System.out.println("   - " + okur);
        }
        List<Okur> takipciler = servis.takipcileri(aktifOkur);
        System.out.println("Takipçileriniz (" + takipciler.size() + "):");
        for (Okur okur : takipciler) {
            System.out.println("   - " + okur);
        }
    }

    // =====================================================================
    // YARDIMCI METOTLAR
    // =====================================================================

    /** Numaralı listeden kitap seçtirir; 0 girilirse null döner. */
    private Kitap kitapSec(List<Kitap> kitaplar) {
        if (kitaplar.isEmpty()) {
            System.out.println("Seçilebilecek kitap yok.");
            return null;
        }
        for (int i = 0; i < kitaplar.size(); i++) {
            System.out.printf("%2d. %s%n", i + 1, kitaplar.get(i));
        }
        int secim = girdi.tamSayiOku("Kitap numarası (0 = vazgeç): ", 0, kitaplar.size());
        return secim == 0 ? null : kitaplar.get(secim - 1);
    }

    /** Aktif okurun kitaplığından numaralı listeyle kayıt seçtirir; 0 girilirse null döner. */
    private KitaplikKaydi kitaplikKaydiSec() {
        List<KitaplikKaydi> kayitlar = new ArrayList<>(aktifOkur.getKitaplik());
        if (kayitlar.isEmpty()) {
            System.out.println("Kitaplığınız boş. Önce kitaplığa kitap ekleyin.");
            return null;
        }
        for (int i = 0; i < kayitlar.size(); i++) {
            System.out.printf("%2d. %s%n", i + 1, kayitlar.get(i));
        }
        int secim = girdi.tamSayiOku("Kitap numarası (0 = vazgeç): ", 0, kayitlar.size());
        return secim == 0 ? null : kayitlar.get(secim - 1);
    }

    private RafDurumu rafSec() {
        RafDurumu[] raflar = RafDurumu.values();
        for (int i = 0; i < raflar.length; i++) {
            System.out.println((i + 1) + ". " + raflar[i]);
        }
        int secim = girdi.tamSayiOku("Raf: ", 1, raflar.length);
        return raflar[secim - 1];
    }

    private List<Kitap> kitaplariGetir(List<KitaplikKaydi> kayitlar) {
        List<Kitap> kitaplar = new ArrayList<>();
        for (KitaplikKaydi kayit : kayitlar) {
            kitaplar.add(kayit.getKitap());
        }
        return kitaplar;
    }

    private void kitapListesiYazdir(List<Kitap> kitaplar) {
        if (kitaplar.isEmpty()) {
            System.out.println("Kayıt bulunamadı.");
            return;
        }
        System.out.printf("%-14s %-28s %-20s %6s  %-10s %s%n", "ISBN", "Ad", "Yazar", "Sayfa", "Tür", "Puan");
        System.out.println(CIZGI + "-------------------------");
        for (Kitap k : kitaplar) {
            System.out.printf("%-14s %-28s %-20s %6d  %-10s %s%n", k.getIsbn(), kisalt(k.getAd(), 28),
                    kisalt(k.getYazar(), 20), k.getSayfaSayisi(), kisalt(k.getTur(), 10),
                    puanMetni(servis.ortalamaPuan(k)));
        }
        System.out.println(kitaplar.size() + " kitap listelendi.");
    }

    private void okurListesiYazdir(List<Okur> okurlar) {
        if (okurlar.isEmpty()) {
            System.out.println("Kayıt bulunamadı.");
            return;
        }
        System.out.printf("%-16s %-22s %8s %8s %9s%n", "Kullanıcı adı", "Ad soyad", "Kitaplık", "Takip", "Takipçi");
        System.out.println(CIZGI + "-----");
        for (Okur o : okurlar) {
            System.out.printf("%-16s %-22s %8d %8d %9d%n", "@" + o.getKullaniciAdi(), kisalt(o.getAdSoyad(), 22),
                    o.getKitaplik().size(), o.getTakipEdilenler().size(), servis.takipcileri(o).size());
        }
    }

    /** Polimorfizm: liste Paylasim tipinde, ama her eleman kendi akisMetni() metodunu kullanır. */
    private void paylasimListesiYazdir(List<Paylasim> paylasimlar) {
        if (paylasimlar.isEmpty()) {
            System.out.println("   - paylaşım yok -");
            return;
        }
        for (Paylasim p : paylasimlar) {
            System.out.println(p.akistaGoster()
                    + (aktifOkur != null && p.begendiMi(aktifOkur) ? "  (beğendiniz)" : ""));
            System.out.println();
        }
    }

    private String puanMetni(OptionalDouble puan) {
        return puan.isPresent() ? String.format("%.1f/10", puan.getAsDouble()) : "-";
    }

    private String kisalt(String metin, int uzunluk) {
        return metin.length() <= uzunluk ? metin : metin.substring(0, uzunluk - 2) + "..";
    }

    private void baslik(String metin) {
        System.out.println();
        System.out.println(CIZGI);
        System.out.println("  " + metin);
        System.out.println(CIZGI);
    }

    private void basari(String mesaj) {
        System.out.println("  [OK] " + mesaj);
    }
}
