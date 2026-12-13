public abstract class Icerik {

	protected String baslik;
	protected int sureDakika;

	public Icerik(String baslik, int sureDakika) {
		this.baslik = baslik;
		this.sureDakika = sureDakika;
	}

	public abstract void oynat();

	public void bilgileriYazdir() {
		System.out.println("Başlık: " + baslik);
		System.out.println("Süre: " + sureDakika + " dk");
	}

}
