package okuragi.model;

/**
 * Bir kitabın okurun kişisel kitaplığındaki rafı.
 */
public enum RafDurumu {

    OKUYACAGIM("Okuyacağım"),
    OKUYORUM("Okuyorum"),
    OKUDUM("Okudum");

    private final String etiket;

    RafDurumu(String etiket) {
        this.etiket = etiket;
    }

    public String getEtiket() {
        return etiket;
    }

    @Override
    public String toString() {
        return etiket;
    }
}
