package okuragi.exception;

/**
 * Uygulamaya özgü tüm kontrollü (checked) istisnaların ortak üst sınıfı.
 * Menü katmanı bu tipi yakalayarak tüm iş kuralı hatalarını tek yerde ele alır.
 */
public class OkurAgiException extends Exception {

    private static final long serialVersionUID = 1L;

    public OkurAgiException(String mesaj) {
        super(mesaj);
    }
}
