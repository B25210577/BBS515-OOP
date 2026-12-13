public class Gonderi {

	protected String takipNo;
	protected double agirlik;

	public Gonderi(String takipNo, double agirlik) {
		this.takipNo = takipNo;
		this.agirlik = agirlik;
	}

	public void bilgileriYazdir() {
		System.out.println("Takip No: " + takipNo);
		System.out.println("Ağırlık: " + agirlik);
	}

	public void gonder() {
		System.out.println("Gönderi hazırlanıyor.");
	}

}
