public class Sarki extends Icerik implements Indirilebilir {

	private String sanatci;

	public Sarki(String baslik, int sureDakika, String sanatci) {
		super(baslik, sureDakika);
		this.sanatci = sanatci;
	}

	@Override
	public void oynat() {
		System.out.println("Şarkı oynatılıyor: " + baslik + " (Sanatçı: " + sanatci + ")");
	}

	@Override
	public void indir() {
		System.out.println("Şarkı indirildi: " + baslik);
	}

}
