import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Scanner;

public class TextUI {

    private Scanner scanner;
    private UserLogic userLogic;
    private SearchLogic searchLogic;
    private BookingLogic bookingLogic;
    private FileIO fileIO;
    private User currentUser;


    public TextUI(UserLogic userLogic, SearchLogic searchLogic, BookingLogic bookingLogic, FileIO fileIO) {
        this.scanner = new Scanner(System.in);
        this.userLogic = userLogic;
        this.searchLogic = searchLogic;
        this.bookingLogic = bookingLogic;
        this.fileIO = fileIO;
    }

    public void showMenu() {
        boolean running = true;

        while (running) {
            System.out.println("\n===== DYREPASNING =====");
            System.out.println("1. Opret bruger");
            System.out.println("2. Log Ind");
            System.out.println("0. Afslut");
            System.out.println("Vælg: ");

            int choice = promptInt("");

            switch (choice) {
                case 1:
                    registerMenu();
                    break;
                case 2:
                    loginMenu();
                    break;
                case 0:
                    fileIO.saveUsers(userLogic.getUsers());
                    running = false;
                    System.out.println("Programmet afsluttes.");
                    break;
                default:
                    System.out.println("Ugyldigt valg.");
            }
        }
    }

    private void registerMenu() {
        System.out.println("\n===== OPRET BRUGER =====");

        String username = promptString("Brugernavn: ");
        String password = promptString("Adgangskode: ");

        User user = userLogic.register(username, password);

        if (user != null) {
            fileIO.saveUsers(userLogic.getUsers());
            System.out.println("Din konto er oprettet!");
        } else {
            System.out.println("Brugeren kunne ikke oprettes.");
            System.out.println("Prøv igen.");
        }
    }

    private void loginMenu() {
        System.out.println("\n===== LOG IND =====");

        String username = promptString("Brugername: ");
        String password = promptString("Adgangskode: ");

        currentUser = userLogic.login(username, password);

        if(currentUser != null) {
            System.out.println("Velkommen, " + currentUser.getUsername() + "!");
            userMenu();
        } else {
            System.out.println("Forkert brugernavn eller adgangskode.");
        }
    }


    private void petMenu() {
        boolean running = true;

        while(running) {
            System.out.println("\n===== KÆLEDYR =====");
            System.out.println("1. Opret kæledyr");
            System.out.println("2. Se mine kæledyr");
            System.out.println("3. Ændr kæledyr");
            System.out.println("4. Slet kæledyr");
            System.out.println("0. Tilbage");

            int choice = promptInt("Vælg: ");

            switch(choice) {
                case 1:
                    addPet();
                    break;
                case 2:
                    showPets();
                    break;
                case 3:
                    updatePet();
                    break;
                case 4:
                    removePet();
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Ugyldigt valg.");
            }
        }
    }

    private void addPet() {
        String name = promptString("Kæledyrets navn: ");
        String species = promptString("Dyreart: ");
        String race = promptString("Race: ");
        int age = promptInt("Alder: ");

        if (age < 0) {
            System.out.println("Alderen må ikke være negativ.");
            return;
        }
        currentUser.addPet(new Pet(currentUser.getUsername(), name, species, race, age));
        System.out.println("Kæledyret er oprettet");
    }

    private void showPets() {
        ArrayList<Pet> pets = currentUser.getPets();

        if(pets.isEmpty()) {
            System.out.println("Du har ikke registreret nogle kæledyr ");
            return;
        }
        for(int i = 0; i < pets.size(); i++) {
            System.out.println((i + 1) + ". " + pets.get(i));
        }
    }

    private void updatePet() {
        showPets();

        if(currentUser.getPets().isEmpty()){
            return;
        }

        int index = promptInt("Vælg kæledyrets nummer: ") - 1;

        if (index < 0 || index >= currentUser.getPets().size()) {
            System.out.println("Ugyldigt valg.");
            return;
        }

        Pet pet = currentUser.getPets().get(index);

        String name = promptString("Nyt navn: ");
        String species = promptString("Ny dyreart: ");
        String race = promptString("Ny race: ");
        int age = promptInt("Ny alder: ");

        if (age < 0) {
            System.out.println("Alderen må ikke være negativ.");
            return;
        }

        currentUser.updatePet(pet, name, species, race, age);
        System.out.println("Kæledyret er ændret.");
    }

    private void removePet() {
        showPets();

        if (currentUser.getPets().isEmpty()) {
            return;
        }

        int index = promptInt("Vælg kæledyrets nummer: ") - 1;

        if (index < 0 || index >= currentUser.getPets().size()) {
            System.out.println("Ugyldigt valg.");
            return;
        }

        currentUser.removePet(currentUser.getPets().get(index));
        System.out.println("Kæledyret er slettet.");
    }

    private void createSitterProfile() {
        if(currentUser.isSitter()) {
            System.out.println("Du har allerede en passerprofil");
            return;
        }

        double price = promptDouble("Pris per dag: ");

        if(price < 0) {
            System.out.println("Prisen må ikke være negativ");
            return;
        }

        String speciesInput =
                promptString("Dyrearter: ");

        ArrayList<String> species = new ArrayList<>();

        for (String animal : speciesInput.split(",")) {
            if (!animal.isBlank()) {
                species.add(animal.trim());
            }
        }

        if(species.isEmpty()) {
            System.out.println("Du skal vælge mindst en dyreart");
            return;
        }

        String description = promptString("Beskrivelse: ");
        String area = promptString("Område: ");


        SitterProfile profile = new SitterProfile(price, species, description, area);
        currentUser.becomeSitter(profile);

        System.out.println("Din passerprofil er oprettet");
    }

    private void addAvailbility() {
        if (!currentUser.isSitter()) {
            System.out.println("Du skal først oprette en passerprofil.");
            return;
        }

        LocalDate from = promptDate("Ledig fra (yyyy-MM-dd): ");
        LocalDate to = promptDate("Ledig til (yyyy-MM-dd): ");

        if (from == null || to == null || from.isAfter(to)) {
            System.out.println("Datoerne er ugyldige.");
            return;
        }

        currentUser.getSitterProfile().addAvailability(
                new Availability(from, to)
        );

        System.out.println("Din ledige periode er tilføjet.");
    }

    private void searchSitters() {
        String species = promptString(
                "Hvilken dyreart søger du passer til? "
        );

        ArrayList<User> sitters = searchLogic.findSitters(
                userLogic.getUsers(), species
        );

        LocalDate from = promptDate("Pasning fra (yyyy-MM-dd): ");
        LocalDate to = promptDate("Pasning til (yyyy-MM-dd): ");

        if (from == null || to == null || from.isAfter(to)) {
            System.out.println("Datoerne er ugyldige.");
            return;
        }

        sitters = searchLogic.filterByDate(sitters, from, to);

        if (sitters.isEmpty()) {
            System.out.println("Ingen dyrepassere blev fundet.");
            return;
        }

        System.out.println("\n===== LEDIGE DYREPASSERE =====");

        for (int i = 0; i < sitters.size(); i++) {
            User sitter = sitters.get(i);
            SitterProfile profile = sitter.getSitterProfile();

            System.out.println((i + 1) + ". " + sitter.getUsername());
            System.out.println("Område: " + profile.getArea());
            System.out.println("Pris per dag: " + profile.getPricePerDay());
            System.out.println("Dyrearter: " + profile.getSpecies());
            System.out.println("Beskrivelse: " + profile.getDescription());
            System.out.println();
        }
    }

    private void createBooking() {
        if (currentUser.getPets().isEmpty()) {
            System.out.println("Du skal have mindst ét kæledyr for at booke.");
            return;
        }

        String species = promptString("Hvilken dyreart skal passes? ");

        ArrayList<User> sitters = searchLogic.findSitters(
                userLogic.getUsers(), species
        );

        LocalDate from = promptDate("Pasning fra (yyyy-MM-dd): ");
        LocalDate to = promptDate("Pasning til (yyyy-MM-dd): ");

        if (from == null || to == null || from.isAfter(to)) {
            System.out.println("Datoerne er ugyldige.");
            return;
        }

        sitters = searchLogic.filterByDate(sitters, from, to);

        if (sitters.isEmpty()) {
            System.out.println("Ingen ledige dyrepassere blev fundet.");
            return;
        }

        System.out.println("\n===== VÆLG DYREPASSER =====");

        for (int i = 0; i < sitters.size(); i++) {
            User sitter = sitters.get(i);

            System.out.println((i + 1) + ". "
                    + sitter.getUsername()
                    + " - "
                    + sitter.getSitterProfile().getArea()
                    + " - "
                    + sitter.getSitterProfile().getPricePerDay()
                    + " kr. per dag");
        }

        int sitterIndex = promptInt("Vælg dyrepasser: ") - 1;

        if (sitterIndex < 0 || sitterIndex >= sitters.size()) {
            System.out.println("Ugyldigt valg.");
            return;
        }

        User sitter = sitters.get(sitterIndex);

        showPets();

        ArrayList<Pet> selectedPets = new ArrayList<>();

        System.out.println("Vælg kæledyr ét ad gangen.");
        System.out.println("Skriv 0, når du er færdig.");

        while (true) {
            int petIndex = promptInt("Kæledyrets nummer: ");

            if (petIndex == 0) {
                break;
            }

            if (petIndex < 1 || petIndex > currentUser.getPets().size()) {
                System.out.println("Ugyldigt valg.");
                continue;
            }

            Pet selectedPet = currentUser.getPets().get(petIndex - 1);

            if (!selectedPets.contains(selectedPet)) {
                selectedPets.add(selectedPet);
            }
        }

        Booking booking = bookingLogic.createBooking(
                currentUser, sitter, selectedPets, from, to
        );

        if (booking == null) {
            System.out.println(
                    "Bookingen kunne ikke oprettes. Kontrollér dyreart, "
                            + "datoer og tilgængelighed."
            );
        } else {
            System.out.println("\nBOOKING OPRETTET!");
            System.out.println(booking);
        }
    }

    private void changePassword() {
        String newPassword = promptString("Indtast ny adgangskode: ");

        if (userLogic.changePassword(currentUser, newPassword)) {
            System.out.println("Din adgangskode er ændret.");
        } else {
            System.out.println("Adgangskoden må ikke være tom.");
        }
    }

    private void deleteAccount() {
        String confirmation = promptString(
                "Er du sikker på, at du vil slette din konto? (ja/nej): "
        );

        if (confirmation.equalsIgnoreCase("ja")) {
            userLogic.deleteUser(currentUser);
            currentUser = null;

            System.out.println("Din konto er slettet.");
        } else {
            System.out.println("Kontoen er ikke slettet.");
        }
    }

    public String promptString(String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }

    public int promptInt(String message) {
        while (true) {
            try {
                System.out.print(message);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Indtast et gyldigt heltal.");
            }
        }
    }

    private double promptDouble(String message) {
        while (true) {
            try {
                System.out.print(message);
                return Double.parseDouble(
                        scanner.nextLine().trim().replace(",", ".")
                );
            } catch (NumberFormatException e) {
                System.out.println("Indtast et gyldigt tal.");
            }
        }
    }

    private LocalDate promptDate(String message) {
        try {
            System.out.print(message);
            return LocalDate.parse(scanner.nextLine().trim());
        } catch (Exception e) {
            System.out.println("Brug datoformatet yyyy-MM-dd.");
            return null;
        }
    }

    // ============================================================
// Disse to metoder skal ind i TextUI.java.
// 1) Erstat din eksisterende userMenu() med den herunder.
// 2) Indsæt swipeSitters() et sted i klassen (fx lige efter createBooking()).
// ============================================================

    private void userMenu() {
        boolean loggedIn = true;

        while (loggedIn && currentUser != null) {
            System.out.println("\n===== BRUGERMENU =====");
            System.out.println("1. Administrer kæledyr");
            System.out.println("2. Opret passerprofil");
            System.out.println("3. Tilføj ledige perioder");
            System.out.println("4. Søg efter dyrepassere");
            System.out.println("5. Swipe efter dyrepasser (X = nej, Y = ja)");
            System.out.println("6. Book dyrepasser fra liste");
            System.out.println("7. Skift adgangskode");
            System.out.println("8. Slet konto");
            System.out.println("9. Log ud");

            int choice = promptInt("Vælg: ");

            switch (choice) {
                case 1:
                    petMenu();
                    break;
                case 2:
                    createSitterProfile();
                    break;
                case 3:
                    addAvailbility();
                    break;
                case 4:
                    searchSitters();
                    break;
                case 5:
                    swipeSitters();
                    break;
                case 6:
                    createBooking();
                    break;
                case 7:
                    changePassword();
                    break;
                case 8:
                    deleteAccount();
                    loggedIn = (currentUser != null);
                    break;
                case 9:
                    currentUser = null;
                    loggedIn = false;
                    break;
                default:
                    System.out.println("Ugyldigt valg.");
            }
            fileIO.saveUsers(userLogic.getUsers());
        }
    }

    private void swipeSitters() {
        if (currentUser.getPets().isEmpty()) {
            System.out.println("Du skal have mindst ét kæledyr for at booke.");
            return;
        }

        // 1) Vælg kæledyr
        showPets();

        ArrayList<Pet> selectedPets = new ArrayList<>();

        System.out.println("Vælg kæledyr ét ad gangen.");
        System.out.println("Skriv 0, når du er færdig.");

        while (true) {
            int petIndex = promptInt("Kæledyrets nummer: ");

            if (petIndex == 0) {
                break;
            }

            if (petIndex < 1 || petIndex > currentUser.getPets().size()) {
                System.out.println("Ugyldigt valg.");
                continue;
            }

            Pet pet = currentUser.getPets().get(petIndex - 1);

            if (!selectedPets.contains(pet)) {
                selectedPets.add(pet);
            }
        }

        if (selectedPets.isEmpty()) {
            System.out.println("Du skal vælge mindst ét kæledyr.");
            return;
        }

        // 2) Vælg periode
        LocalDate from = promptDate("Pasning fra (yyyy-MM-dd): ");
        LocalDate to = promptDate("Pasning til (yyyy-MM-dd): ");

        if (from == null || to == null || from.isAfter(to)) {
            System.out.println("Datoerne er ugyldige.");
            return;
        }

        // 3) Find passere, der kan passe ALLE de valgte dyrearter (og ikke er en selv)
        ArrayList<User> candidates = new ArrayList<>();

        for (User user : userLogic.getUsers()) {
            if (user == currentUser || !user.isSitter()) {
                continue;
            }

            boolean canSitAll = true;
            for (Pet pet : selectedPets) {
                if (!user.getSitterProfile().canSit(pet.getSpecies())) {
                    canSitAll = false;
                    break;
                }
            }

            if (canSitAll) {
                candidates.add(user);
            }
        }

        candidates = searchLogic.filterByDate(candidates, from, to);

        if (candidates.isEmpty()) {
            System.out.println("Ingen ledige dyrepassere blev fundet.");
            return;
        }

        // 4) Swipe!
        System.out.println("\nSwipe-vinduet åbner nu.");
        System.out.println("X = nej tak (swipe venstre), Y = ja tak (swipe højre).");

        SwipeUI swipe = new SwipeUI(candidates, currentUser, selectedPets,
                from, to, bookingLogic);
        Booking booking = swipe.show();

        if (booking == null) {
            System.out.println("Ingen booking blev oprettet.");
        } else {
            System.out.println("\nBOOKING OPRETTET!");
            System.out.println(booking);
        }
    }


}