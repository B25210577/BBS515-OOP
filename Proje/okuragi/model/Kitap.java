package okuragi.model;

import java.util.Objects;

import okuragi.util.Dogrula;

/**
 * Sistemdeki bir kitabı temsil eder. ISBN kitabın benzersiz kimliğidir ve değiştirilemez.
 */
public class Kitap {

    private final String isbn;
    private String ad;
    private String yazar;
    private int sayfaSayisi;
    private String tur;

    public Kitap(String isbn, String ad, String yazar, int sayfaSayisi, String tur) {
        this.isbn = isbnDogrula(isbn);
        setAd(ad);
        setYazar(yazar);
        setSayfaSayisi(sayfaSayisi);
        setTur(tur);
    }

    /** Tire ve boşlukları temizler; ISBN 10 veya 13 haneli bir sayı olmalıdır. */
    public static String isbnDogrula(String isbn) {
        String temiz = isbnTemizle(Dogrula.bosOlamaz(isbn, "ISBN"));
        if (!temiz.matches("\\d{10}|\\d{13}")) {
            throw new IllegalArgumentException("ISBN 10 veya 13 haneli bir sayı olmalıdır.");
        }
        return temiz;
    }

    public static String isbnTemizle(String isbn) {
        return isbn == null ? "" : isbn.replace("-", "").replace(" ", "").trim();
    }

    public String getIsbn() {
        return isbn;
    }

    public String getAd() {
        return ad;
    }

    public void setAd(String ad) {
        this.ad = Dogrula.bosOlamaz(ad, "Kitap adı");
    }

    public String getYazar() {
        return yazar;
    }

    public void setYazar(String yazar) {
        this.yazar = Dogrula.bosOlamaz(yazar, "Yazar");
    }

    public int getSayfaSayisi() {
        return sayfaSayisi;
    }

    public void setSayfaSayisi(int sayfaSayisi) {
        this.sayfaSayisi = Dogrula.aralikta(sayfaSayisi, 1, 10_000, "Sayfa sayısı");
    }

    public String getTur() {
        return tur;
    }

    public void setTur(String tur) {
        this.tur = Dogrula.bosOlamaz(tur, "Tür");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Kitap)) {
            return false;
        }
        return isbn.equals(((Kitap) o).isbn);
    }

    @Override
    public int hashCode() {
        return Objects.hash(isbn);
    }

    @Override
    public String toString() {
        return ad + " - " + yazar + " (" + sayfaSayisi + " s., " + tur + ")";
    }
}
