import java.time.LocalDate;

public class DemostracionCampanas {

    public static void main(String[] args) {
        Cliente ana = new Cliente(1, "CLI-001", "Ana", "600111111", "1111AAA");
        Cliente luis = new Cliente(2, "CLI-002", "Luis", "600222222", "2222BBB");

        Campana campana = new Campana(10, "CMP-VERANO", "Verano 2026", "Promo verano",
                LocalDate.of(2026, 6, 1), LocalDate.of(2026, 8, 31));

        System.out.println("Inscribir Ana: " + campana.inscribir(ana, LocalDate.of(2026, 6, 15)));
        System.out.println("Inscribir Ana otra vez: " + campana.inscribir(ana, LocalDate.of(2026, 6, 20)));
        System.out.println("Inscribir Luis: " + campana.inscribir(luis, LocalDate.of(2026, 6, 20)));
        System.out.println("Esta inscrito Ana: " + campana.estaInscrito(ana));
        System.out.println(campana);
    }
}
