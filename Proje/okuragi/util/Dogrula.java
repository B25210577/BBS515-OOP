package okuragi.util;

import java.util.Locale;

/**
 * Model sınıflarının constructor ve setter'larında kullanılan ortak doğrulama metotları.
 * Geçersiz veri geldiğinde IllegalArgumentException fırlatılır; böylece hiçbir nesne
 * geçersiz durumda oluşturulamaz.
 */
public final class Dogrula {

    /** Türkçe büyük/küçük harf dönüşümleri için (İ -> i, I -> ı). */
    public static final Locale TR = Locale.forLanguageTag("tr-TR");

    private Dogrula() {
        // Yardımcı sınıf: nesnesi oluşturulmaz.
    }

    public static String bosOlamaz(String deger, String alanAdi) {
        if (deger == null || deger.isBlank()) {
            throw new IllegalArgumentException(alanAdi + " boş olamaz.");
        }
        return deger.trim();
    }

    public static int aralikta(int deger, int min, int max, String alanAdi) {
        if (deger < min || deger > max) {
            throw new IllegalArgumentException(
                    alanAdi + " " + min + " ile " + max + " arasında olmalıdır (girilen: " + deger + ").");
        }
        return deger;
    }

    /** Arama işlemleri için büyük/küçük harf duyarsız karşılaştırma. */
    public static boolean iceriyor(String metin, String aranan) {
        return metin.toLowerCase(TR).contains(aranan.trim().toLowerCase(TR));
    }
}
