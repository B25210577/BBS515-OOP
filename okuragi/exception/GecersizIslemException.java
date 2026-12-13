package okuragi.exception;

/**
 * Bir iş kuralını ihlal eden işlemlerde fırlatılır.
 * Örnek: aynı kitabı rafa ikinci kez eklemek, kendini takip etmek,
 * "Okudum" rafında olmayan kitaba inceleme yazmak.
 */
public class GecersizIslemException extends OkurAgiException {

    private static final long serialVersionUID = 1L;

    public GecersizIslemException(String mesaj) {
        super(mesaj);
    }
}
