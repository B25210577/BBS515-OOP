public class Main {

	public static void main(String[] args) {
		// upcasting: referans Gonderi, nesne alt sınıf
		Gonderi g1 = new StandartGonderi("TR1001", 2.5, 3);
		Gonderi g2 = new EkspresGonderi("TR1002", 1.2, "Yüksek");
		Gonderi g3 = new StandartGonderi("TR1003", 4.0, 5);

		Gonderi[] gonderiler = {g1, g2, g3};

		for (int i = 0; i < gonderiler.length; i++) {
			gonderiler[i].bilgileriYazdir();
			GonderiIslem.gonderimiBaslat(gonderiler[i]);
			System.out.println("--------------------");
		}
	}

}
