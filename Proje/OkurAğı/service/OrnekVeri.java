package okuragi.service;

import java.time.LocalDateTime;

import okuragi.exception.OkurAgiException;
import okuragi.model.Alinti;
import okuragi.model.Inceleme;
import okuragi.model.Kitap;
import okuragi.model.Okur;
import okuragi.model.RafDurumu;

/**
 * Sunum/demo sırasında uygulamanın boş başlamaması için örnek kitap, okur ve paylaşımları yükler.
 * Veriler servisin normal metotları üzerinden eklenir, yani aynı iş kurallarından geçer.
 */
public final class OrnekVeri {

    private OrnekVeri() {
    }

    public static void yukle(SosyalAgServisi servis) throws OkurAgiException {
        // ---- Kitaplar (ISBN'ler örnek amaçlıdır) ----
        servis.kitapEkle(new Kitap("9789750000011", "Kürk Mantolu Madonna", "Sabahattin Ali", 160, "Roman"));
        servis.kitapEkle(new Kitap("9789750000028", "Tutunamayanlar", "Oğuz Atay", 724, "Roman"));
        servis.kitapEkle(new Kitap("9789750000035", "1984", "George Orwell", 352, "Distopya"));
        servis.kitapEkle(new Kitap("9789750000042", "Hayvan Çiftliği", "George Orwell", 152, "Distopya"));
        servis.kitapEkle(new Kitap("9789750000059", "Anna Karenina", "Lev Tolstoy", 864, "Klasik"));
        servis.kitapEkle(new Kitap("9789750000066", "Kozmos", "Carl Sagan", 400, "Bilim"));
        servis.kitapEkle(new Kitap("9789750000073", "Sapiens", "Yuval Noah Harari", 412, "Tarih"));

        // ---- Okurlar ----
        Okur ayse = servis.okurEkle("ayse", "Ayşe Yılmaz", 24);
        Okur mehmet = servis.okurEkle("mehmet", "Mehmet Demir", 12);
        Okur zeynep = servis.okurEkle("zeynep", "Zeynep Kaya", 30);
        Okur can = servis.okurEkle("can", "Can Öztürk", 10);

        // ---- Kişisel kitaplıklar ----
        servis.kitapligaEkle(ayse, "9789750000011", RafDurumu.OKUDUM);
        servis.kitapligaEkle(ayse, "9789750000035", RafDurumu.OKUDUM);
        servis.kitapligaEkle(ayse, "9789750000028", RafDurumu.OKUYORUM);
        servis.ilerlemeKaydet(ayse, "9789750000028", 310);
        servis.kitapligaEkle(ayse, "9789750000059", RafDurumu.OKUYACAGIM);

        servis.kitapligaEkle(mehmet, "9789750000035", RafDurumu.OKUDUM);
        servis.kitapligaEkle(mehmet, "9789750000042", RafDurumu.OKUDUM);
        servis.kitapligaEkle(mehmet, "9789750000066", RafDurumu.OKUYORUM);
        servis.ilerlemeKaydet(mehmet, "9789750000066", 120);

        servis.kitapligaEkle(zeynep, "9789750000011", RafDurumu.OKUDUM);
        servis.kitapligaEkle(zeynep, "9789750000059", RafDurumu.OKUDUM);
        servis.kitapligaEkle(zeynep, "9789750000073", RafDurumu.OKUYACAGIM);

        servis.kitapligaEkle(can, "9789750000042", RafDurumu.OKUYORUM);
        servis.ilerlemeKaydet(can, "9789750000042", 40);

        // ---- Takip ilişkileri ----
        ayse.takipEt(mehmet);
        ayse.takipEt(zeynep);
        mehmet.takipEt(ayse);
        zeynep.takipEt(ayse);
        zeynep.takipEt(mehmet);
        can.takipEt(zeynep);

        // ---- Geçmiş tarihli paylaşımlar ----
        LocalDateTime simdi = LocalDateTime.now();
        Kitap madonna = servis.kitapBul("9789750000011");
        Kitap bin984 = servis.kitapBul("9789750000035");
        Kitap ciftlik = servis.kitapBul("9789750000042");
        Kitap anna = servis.kitapBul("9789750000059");

        Inceleme i1 = new Inceleme(ayse, madonna, 9, "Sade ama çok etkileyici bir aşk hikâyesi. Bir oturuşta bitti.",
                simdi.minusDays(6));
        Inceleme i2 = new Inceleme(zeynep, madonna, 8, "Raif Efendi karakteri uzun süre aklımdan çıkmadı.",
                simdi.minusDays(4));
        Inceleme i3 = new Inceleme(mehmet, bin984, 10, "Her dönem yeniden okunması gereken bir distopya.",
                simdi.minusDays(3));
        Inceleme i4 = new Inceleme(ayse, bin984, 8, "Son bölüm çok sarsıcı.", simdi.minusDays(2));
        Inceleme i5 = new Inceleme(mehmet, ciftlik, 7, "Kısa ama mesajı çok net bir alegori.", simdi.minusDays(1));
        Alinti a1 = new Alinti(mehmet, bin984, 27, "Savaş barıştır. Özgürlük köleliktir. Cehalet güçtür.",
                simdi.minusDays(5));
        Alinti a2 = new Alinti(zeynep, anna, 1, "Bütün mutlu aileler birbirine benzer.", simdi.minusHours(20));

        servis.ornekPaylasimEkle(i1);
        servis.ornekPaylasimEkle(i2);
        servis.ornekPaylasimEkle(i3);
        servis.ornekPaylasimEkle(i4);
        servis.ornekPaylasimEkle(i5);
        servis.ornekPaylasimEkle(a1);
        servis.ornekPaylasimEkle(a2);

        // ---- Beğeniler ----
        i1.begen(zeynep);
        i1.begen(mehmet);
        i3.begen(ayse);
        a1.begen(ayse);
        a1.begen(zeynep);
        a2.begen(can);
    }
}
