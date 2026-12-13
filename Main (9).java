public class Main {

	public static void main(String[] args) {
		Sarki s1 = new Sarki("Gecenin Sesi", 4, "Deniz");
		Video v1 = new Video("Java Temelleri", 12, "EgitimTV");
		Podcast p1 = new Podcast("Yazilim Sohbetleri", 35, "Ayse");

		Icerik[] icerikler = {s1, v1, p1};

		// aynı nesneler, yeniden new yapmıyoruz
		Indirilebilir[] indirilecekler = {s1, v1};
		Paylasilabilir[] paylasilacaklar = {v1, p1};

		System.out.println("--- OYNATMA ---");
		for (int i = 0; i < icerikler.length; i++) {
			icerikler[i].bilgileriYazdir();
			icerikler[i].oynat();
		}

		System.out.println("--- İNDİRME ---");
		for (int i = 0; i < indirilecekler.length; i++) {
			indirilecekler[i].indir();
		}

		System.out.println("--- PAYLAŞMA ---");
		for (int i = 0; i < paylasilacaklar.length; i++) {
			paylasilacaklar[i].paylas();
		}
	}

}
