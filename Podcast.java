public class Podcast extends Icerik implements Paylasilabilir {

	private String sunucu;

	public Podcast(String baslik, int sureDakika, String sunucu) {
		super(baslik, sureDakika);
		this.sunucu = sunucu;
	}

	@Override
	public void oynat() {
		System.out.println("Podcast oynatılıyor: " + baslik + " (Sunucu: " + sunucu + ")");
	}

	@Override
	public void paylas() {
		System.out.println("Podcast paylaşıldı: " + baslik);
	}

}
