public class Video extends Icerik implements Indirilebilir, Paylasilabilir {

	private String kanal;

	public Video(String baslik, int sureDakika, String kanal) {
		super(baslik, sureDakika);
		this.kanal = kanal;
	}

	@Override
	public void oynat() {
		System.out.println("Video oynatılıyor: " + baslik + " (Kanal: " + kanal + ")");
	}

	@Override
	public void indir() {
		System.out.println("Video indirildi: " + baslik);
	}

	@Override
	public void paylas() {
		System.out.println("Video paylaşıldı: " + baslik);
	}

}
