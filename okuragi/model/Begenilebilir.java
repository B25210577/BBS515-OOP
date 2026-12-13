package okuragi.model;

import okuragi.exception.GecersizIslemException;

/**
 * Okurlar tarafından beğenilebilen her şeyin uyması gereken sözleşme.
 *
 * Neden interface? Beğenilme bir "yetenek"tir, bir "tür" değildir. Bugün yalnızca
 * paylaşımlar beğenilebiliyor; ileride yorumlar veya okuma listeleri de beğenilebilir hale
 * gelirse, bu sınıflar Paylasim'dan türemek zorunda kalmadan bu interface'i uygulayabilir.
 */
public interface Begenilebilir {

    void begen(Okur okur) throws GecersizIslemException;

    void begeniyiGeriAl(Okur okur) throws GecersizIslemException;

    boolean begendiMi(Okur okur);

    int getBegeniSayisi();
}
