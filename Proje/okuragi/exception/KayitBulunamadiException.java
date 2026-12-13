package okuragi.exception;

/**
 * Aranan kitap, okur, kitaplık kaydı veya paylaşım bulunamadığında fırlatılır.
 */
public class KayitBulunamadiException extends OkurAgiException {

    private static final long serialVersionUID = 1L;

    public KayitBulunamadiException(String mesaj) {
        super(mesaj);
    }
}
