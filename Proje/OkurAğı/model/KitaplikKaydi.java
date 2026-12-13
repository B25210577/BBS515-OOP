package okuragi.model;

import java.time.LocalDate;

import okuragi.exception.GecersizIslemException;

/**
 * Bir kitabın bir okurun kişisel kitaplığındaki durumunu tutar:
 * hangi rafta olduğu, kaçıncı sayfada kalındığı ve ne zaman bitirildiği.
 */
public class KitaplikKaydi {

    private final Kitap kitap;
    private final LocalDate eklenmeTarihi;
    private RafDurumu durum;
    private int okunanSayfa;
    private LocalDate bitisTarihi;

    public KitaplikKaydi(Kitap kitap, RafDurumu durum) {
        if (kitap == null || durum == null) {
            throw new IllegalArgumentException("Kitap ve raf bilgisi boş olamaz.");
        }
        this.kitap = kitap;
        this.eklenmeTarihi = LocalDate.now();
        this.durum = durum;
        if (durum == RafDurumu.OKUDUM) {
            this.bitisTarihi = LocalDate.now();
        }
    }

    /** Kitabı başka bir rafa taşır. */
    public void rafDegistir(RafDurumu yeniDurum) throws GecersizIslemException {
        if (yeniDurum == null) {
            throw new IllegalArgumentException("Raf bilgisi boş olamaz.");
        }
        if (yeniDurum == durum) {
            throw new GecersizIslemException("'" + kitap.getAd() + "' zaten '" + durum + "' rafında.");
        }
        durum = yeniDurum;
        switch (yeniDurum) {
            case OKUDUM:
                bitisTarihi = LocalDate.now();
                break;
            case OKUYACAGIM:
                okunanSayfa = 0;
                bitisTarihi = null;
                break;
            case OKUYORUM:
                bitisTarihi = null;
                if (okunanSayfa >= kitap.getSayfaSayisi()) {
                    okunanSayfa = 0; // Yeniden okumaya başlanıyor
                }
                break;
            default:
                break;
        }
    }

    /**
     * Okunan sayfa sayısını kaydeder. Sayfa 0 ile toplam sayfa arasında olmalıdır.
     * İlerleme kaydedilen kitap otomatik olarak "Okuyorum" rafına geçer;
     * son sayfaya ulaşıldığında "Okudum" rafına taşınır.
     *
     * @return kitap bu işlemle bitirildiyse true
     */
    public boolean ilerlemeKaydet(int sayfa) throws GecersizIslemException {
        if (durum == RafDurumu.OKUDUM) {
            throw new GecersizIslemException("'" + kitap.getAd() + "' zaten okundu. "
                    + "Yeniden okumak için önce 'Okuyorum' rafına taşıyın.");
        }
        if (sayfa < 0) {
            throw new GecersizIslemException("Sayfa numarası negatif olamaz.");
        }
        if (sayfa > kitap.getSayfaSayisi()) {
            throw new GecersizIslemException("Girilen sayfa (" + sayfa + ") kitabın toplam sayfa sayısını ("
                    + kitap.getSayfaSayisi() + ") aşamaz.");
        }
        okunanSayfa = sayfa;
        if (durum == RafDurumu.OKUYACAGIM && sayfa > 0) {
            durum = RafDurumu.OKUYORUM;
        }
        if (sayfa == kitap.getSayfaSayisi()) {
            durum = RafDurumu.OKUDUM;
            bitisTarihi = LocalDate.now();
            return true;
        }
        return false;
    }

    public Kitap getKitap() {
        return kitap;
    }

    public RafDurumu getDurum() {
        return durum;
    }

    /** "Okudum" rafındaki kitapların tamamı okunmuş sayılır. */
    public int getOkunanSayfa() {
        return durum == RafDurumu.OKUDUM ? kitap.getSayfaSayisi() : okunanSayfa;
    }

    public int ilerlemeYuzdesi() {
        return getOkunanSayfa() * 100 / kitap.getSayfaSayisi();
    }

    public LocalDate getEklenmeTarihi() {
        return eklenmeTarihi;
    }

    public LocalDate getBitisTarihi() {
        return bitisTarihi;
    }

    @Override
    public String toString() {
        String metin = kitap.getAd() + " - " + kitap.getYazar() + " [" + durum + "]";
        if (durum == RafDurumu.OKUYORUM) {
            metin += " " + okunanSayfa + "/" + kitap.getSayfaSayisi() + " sayfa (%" + ilerlemeYuzdesi() + ")";
        } else if (durum == RafDurumu.OKUDUM && bitisTarihi != null) {
            metin += " bitiş: " + bitisTarihi;
        }
        return metin;
    }
}
