public class Calisan {

	protected String ad;
	protected double maas;

	public Calisan(String ad, double maas) {
		this.ad = ad;
		this.maas = maas;
	}

	public void bilgileriYazdir() {
		System.out.println("Çalışan: " + ad);
		System.out.println("Maaş: " + maas);
	}

}
