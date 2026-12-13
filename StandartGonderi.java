public class StandartGonderi extends Gonderi {

	private int teslimGunu;

	public StandartGonderi(String takipNo, double agirlik, int teslimGunu) {
		super(takipNo, agirlik);
		this.teslimGunu = teslimGunu;
	}

	@Override
	public void gonder() {
		System.out.println("Standart gönderi: " + teslimGunu + " günde teslim edilecek.");
	}

}
