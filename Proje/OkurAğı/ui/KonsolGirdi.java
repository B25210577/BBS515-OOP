package okuragi.ui;

import java.util.Scanner;

/**
 * Konsoldan güvenli girdi okuma işlemlerini toplar. Hatalı girişlerde (sayı yerine harf,
 * aralık dışı değer, boş metin) programı sonlandırmak yerine kullanıcıdan tekrar giriş ister.
 */
public class KonsolGirdi {

    private final Scanner scanner;

    public KonsolGirdi(Scanner scanner) {
        this.scanner = scanner;
    }

    /** Boş bırakılamayan metin okur. */
    public String metinOku(String mesaj) {
        while (true) {
            String girdi = satirOku(mesaj);
            if (!girdi.isBlank()) {
                return girdi.trim();
            }
            System.out.println("  ! Bu alan boş bırakılamaz.");
        }
    }

    /** Boş bırakılabilen metin okur (güncelleme işlemlerinde "değiştirme" anlamında). */
    public String opsiyonelMetinOku(String mesaj) {
        return satirOku(mesaj).trim();
    }

    /** [min, max] aralığında tam sayı okur. */
    public int tamSayiOku(String mesaj, int min, int max) {
        while (true) {
            String girdi = satirOku(mesaj).trim();
            try {
                int deger = Integer.parseInt(girdi);
                if (deger < min || deger > max) {
                    System.out.println("  ! Lütfen " + min + " ile " + max + " arasında bir sayı girin.");
                    continue;
                }
                return deger;
            } catch (NumberFormatException e) {
                System.out.println("  ! '" + girdi + "' geçerli bir sayı değil. Lütfen tekrar deneyin.");
            }
        }
    }

    /** Boş bırakılırsa null döner; aksi halde [min, max] aralığında tam sayı okur. */
    public Integer opsiyonelTamSayiOku(String mesaj, int min, int max) {
        while (true) {
            String girdi = satirOku(mesaj).trim();
            if (girdi.isEmpty()) {
                return null;
            }
            try {
                int deger = Integer.parseInt(girdi);
                if (deger >= min && deger <= max) {
                    return deger;
                }
                System.out.println("  ! Lütfen " + min + " ile " + max + " arasında bir sayı girin.");
            } catch (NumberFormatException e) {
                System.out.println("  ! '" + girdi + "' geçerli bir sayı değil. Lütfen tekrar deneyin.");
            }
        }
    }

    /** E/H sorusu sorar. */
    public boolean onayAl(String mesaj) {
        while (true) {
            String girdi = satirOku(mesaj + " (E/H): ").trim().toUpperCase();
            if (girdi.equals("E")) {
                return true;
            }
            if (girdi.equals("H")) {
                return false;
            }
            System.out.println("  ! Lütfen E veya H girin.");
        }
    }

    private String satirOku(String mesaj) {
        System.out.print(mesaj);
        return scanner.nextLine(); // Girdi akışı kapanırsa NoSuchElementException -> Menu'de yakalanır
    }
}
