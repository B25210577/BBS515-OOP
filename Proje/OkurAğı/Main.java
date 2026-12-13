package okuragi;

import java.util.Scanner;

import okuragi.exception.OkurAgiException;
import okuragi.service.OrnekVeri;
import okuragi.service.SosyalAgServisi;
import okuragi.ui.KonsolGirdi;
import okuragi.ui.Menu;

/**
 * OkurAğı uygulamasının giriş noktası.
 */
public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        KonsolGirdi girdi = new KonsolGirdi(scanner);
        SosyalAgServisi servis = new SosyalAgServisi();

        System.out.println("OkurAğı'na hoş geldiniz!");
        try {
            if (girdi.onayAl("Örnek veriler (7 kitap, 4 okur, paylaşımlar) yüklensin mi?")) {
                OrnekVeri.yukle(servis);
                System.out.println("Örnek veriler yüklendi.");
            }
        } catch (OkurAgiException e) {
            System.out.println("Örnek veriler yüklenirken hata oluştu: " + e.getMessage());
        } catch (java.util.NoSuchElementException e) {
            System.out.println("Girdi alınamadı. Program kapatılıyor.");
            return;
        }

        new Menu(servis, girdi).calistir();
        scanner.close();
    }
}
