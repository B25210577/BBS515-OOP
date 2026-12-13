public class TemizlikGorevlisi extends Calisan {

	private String bolge;

	public TemizlikGorevlisi(String ad, double maas, String bolge) {
		super(ad, maas);
		this.bolge = bolge;
	}

	@Override
	public void bilgileriYazdir() {
		super.bilgileriYazdir();
		System.out.println("Görev: Temizlik Görevlisi");
		System.out.println("Bölge: " + bolge);
	}

}
