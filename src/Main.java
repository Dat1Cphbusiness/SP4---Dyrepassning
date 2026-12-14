import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        FileIO fileIO = new FileIO();
        ArrayList<User> users = fileIO.loadUsers();

        UserLogic userLogic = new UserLogic(users);
        SearchLogic searchLogic = new SearchLogic(userLogic);
        BookingLogic bookingLogic = new BookingLogic();

        TextUI ui = new TextUI(userLogic, searchLogic, bookingLogic, fileIO);

        printBanner();

        if (users.isEmpty()) {
            String answer = ui.promptString(
                    "Ingen brugere fundet. Vil du indlæse demo-data? (ja/nej): ");
            if (answer.equalsIgnoreCase("ja")) {
                seedDemoData(userLogic);
                fileIO.saveUsers(userLogic.getUsers());
                System.out.println("Demo-brugere oprettet (adgangskode 1234): anna, bo, clara");
            }
        }

        String demo = ui.promptString(
                "Vil du se en live-demo af bookingreglerne? (ja/nej): ");
        if (demo.equalsIgnoreCase("ja")) {
            runBookingDemo(bookingLogic);
        }

        ui.showMenu();
    }

    private static void printBanner() {
        System.out.println("=======================================");
        System.out.println("   DYREPASNING - find en passer til    ");
        System.out.println("   dit kæledyr, eller bliv passer selv ");
        System.out.println("=======================================");
    }

    private static void seedDemoData(UserLogic userLogic) {
        LocalDate start = LocalDate.now().plusDays(7);

        User anna = userLogic.register("anna", "1234");
        anna.addPet(new Pet("anna", "Fido", "hund", "Labrador", 4));
        anna.addPet(new Pet("anna", "Misser", "kat", "Huskat", 2));

        User bo = userLogic.register("bo", "1234");
        bo.becomeSitter(new SitterProfile(
                150,
                new ArrayList<>(List.of("hund", "kat")),
                "Haveejer og hjemme hele dagen",
                "København"));
        bo.getSitterProfile().addAvailability(
                new Availability(start, start.plusDays(30)));

        User clara = userLogic.register("clara", "1234");
        clara.becomeSitter(new SitterProfile(
                100,
                new ArrayList<>(List.of("kanin", "marsvin", "hund")),
                "Dyrlægestuderende med erfaring med smådyr",
                "Aarhus"));
        clara.getSitterProfile().addAvailability(
                new Availability(start, start.plusDays(14)));
    }

    private static void runBookingDemo(BookingLogic logic) {
        System.out.println("\n===== LIVE-DEMO: BOOKINGREGLER =====");

        User owner = new User("demo-ejer", "x");
        Pet hund = new Pet("demo-ejer", "Fido", "hund", "Labrador", 4);
        Pet kanin = new Pet("demo-ejer", "Hoppe", "kanin", "Dværgkanin", 2);
        owner.addPet(hund);
        owner.addPet(kanin);

        User sitter = new User("demo-passer", "x");
        sitter.becomeSitter(new SitterProfile(
                150,
                new ArrayList<>(List.of("hund", "kat")),
                "Demo",
                "København"));

        LocalDate start = LocalDate.now().plusDays(7);
        sitter.getSitterProfile().addAvailability(
                new Availability(start, start.plusDays(20)));

        ArrayList<Pet> kunHund = new ArrayList<>(List.of(hund));
        ArrayList<Pet> kunKanin = new ArrayList<>(List.of(kanin));
        ArrayList<Pet> ingen = new ArrayList<>();

        tryBooking("1. Gyldig booking (5 dage, hund)", logic, owner, sitter,
                kunHund, start, start.plusDays(4));
        tryBooking("2. Overlapper booking 1", logic, owner, sitter,
                kunHund, start.plusDays(2), start.plusDays(6));
        tryBooking("3. Kanin - passeren tager kun hund/kat", logic, owner, sitter,
                kunKanin, start.plusDays(10), start.plusDays(12));
        tryBooking("4. Ingen kæledyr valgt", logic, owner, sitter,
                ingen, start.plusDays(10), start.plusDays(12));
        tryBooking("5. Book sig selv", logic, owner, owner,
                kunHund, start.plusDays(10), start.plusDays(12));
        tryBooking("6. Udenfor ledig periode", logic, owner, sitter,
                kunHund, start.plusDays(30), start.plusDays(32));
        tryBooking("7. Ny periode lige efter booking 1", logic, owner, sitter,
                kunHund, start.plusDays(5), start.plusDays(7));

        System.out.println("===== SLUT PÅ DEMO =====\n");
    }

    private static void tryBooking(String label, BookingLogic logic, User owner,
                                   User sitter, ArrayList<Pet> pets,
                                   LocalDate from, LocalDate to) {
        Booking b = logic.createBooking(owner, sitter, pets, from, to);
        String result = (b != null)
                ? "GODKENDT (" + b.getTotalPrice() + " kr.)"
                : "AFVIST";
        System.out.println(label + " -> " + result);
    }
}





