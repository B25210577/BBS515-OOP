public class Main {

	public static void main(String[] args) {
		Resepsiyonist resepsiyonist = new Resepsiyonist("Ayşe Demir", 32000.0, "Gündüz");
		TemizlikGorevlisi temizlikGorevlisi = new TemizlikGorevlisi("Mehmet Kaya", 28000.0, "3. Kat");

		resepsiyonist.bilgileriYazdir();
		System.out.println("------------------------");
		temizlikGorevlisi.bilgileriYazdir();
	}

}
