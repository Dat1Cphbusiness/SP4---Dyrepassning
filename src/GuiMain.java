import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.function.IntConsumer;
import java.util.function.Supplier;

public class GuiMain {

    private static final String START_SCREEN = "start";
    private static final String BAD_CHAR_MESSAGE = "Tegnet ; må ikke bruges i tekstfelterne.";

    private final FileIO fileIO;
    private final UserLogic userLogic;
    private final SearchLogic searchLogic;
    private final BookingLogic bookingLogic;

    private User currentUser;

    private JFrame frame;
    private CardLayout cards;
    private JPanel root;

    private MenuScreen mainMenu;
    private MenuScreen userMenu;
    private MenuScreen petMenu;
    private MenuScreen bookingMenu;

    public GuiMain() {
        fileIO = new FileIO();
        ArrayList<User> users = fileIO.loadUsers();
        userLogic = new UserLogic(users);
        searchLogic = new SearchLogic(userLogic);
        bookingLogic = new BookingLogic();
    }

    public static void main(String[] args) {
        // Swing skal altid startes på "event-tråden"
        SwingUtilities.invokeLater(() -> new GuiMain().createWindow());
    }

    private void createWindow() {
        frame = new JFrame("Dyrepasning");
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.setSize(640, 560);
        frame.setLocationRelativeTo(null);

        // Hvis man lukker vinduet med X, skal vi stadig gemme
        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                quit();
            }
        });

        cards = new CardLayout();
        root = new JPanel(cards);
        root.add(buildStartScreen(), START_SCREEN);

        mainMenu = new MenuScreen("main",
                () -> "===== DYREPASNING =====",
                new String[]{"1. Opret bruger", "2. Log ind", "0. Afslut"},
                this::chooseMain);

        userMenu = new MenuScreen("user",
                () -> "===== BRUGERMENU =====\nLogget ind som: "
                        + (currentUser != null ? currentUser.getUsername() : ""),
                new String[]{
                        "1. Administrer kæledyr",
                        "2. Opret / ret passerprofil",
                        "3. Tilføj ledige perioder",
                        "4. Søg efter dyrepassere",
                        "5. Swipe efter dyrepasser (X = nej, Y = ja)",
                        "6. Mine bookinger (se / slet)",
                        "7. Skift adgangskode",
                        "8. Slet konto",
                        "9. Log ud"},
                this::chooseUser);

        petMenu = new MenuScreen("pets",
                () -> "===== KÆLEDYR =====",
                new String[]{
                        "1. Opret kæledyr",
                        "2. Se mine kæledyr",
                        "3. Ændr kæledyr",
                        "4. Slet kæledyr",
                        "0. Tilbage"},
                this::choosePetMenu);

        bookingMenu = new MenuScreen("bookings",
                () -> "===== BOOKINGER =====",
                new String[]{
                        "1. Se mine bookinger",
                        "2. Slet en booking",
                        "0. Tilbage"},
                this::chooseBookingMenu);

        frame.setContentPane(root);
        frame.setVisible(true);

        cards.show(root, START_SCREEN);
    }

    // =====================================================
    // Startskærm (kun mus)
    // =====================================================

    private JPanel buildStartScreen() {
        JPanel panel = new JPanel(new GridBagLayout());

        JLabel title = new JLabel("DYREPASNING", SwingConstants.CENTER);
        title.setFont(new Font(Font.MONOSPACED, Font.BOLD, 28));

        JLabel subtitle = new JLabel(
                "Find en passer til dit kæledyr, eller bliv passer selv",
                SwingConstants.CENTER);

        JButton startButton = new JButton("Start");
        startButton.setFont(new Font(Font.MONOSPACED, Font.BOLD, 18));

        // Enter/mellemrum kan ikke trykke knappen - kun musen virker
        startButton.setFocusable(false);
        startButton.addActionListener(e -> mainMenu.show(""));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.insets = new Insets(10, 10, 10, 10);

        c.gridy = 0;
        panel.add(title, c);
        c.gridy = 1;
        panel.add(subtitle, c);
        c.gridy = 2;
        c.insets = new Insets(30, 10, 10, 10);
        panel.add(startButton, c);

        // Kaninen står i højre hjørne
        JPanel page = new JPanel(new BorderLayout());
        page.add(panel, BorderLayout.CENTER);
        page.add(new RabbitPanel(), BorderLayout.EAST);

        return page;
    }

    // =====================================================
    // Generel menuside: tekst + tal-taster
    // =====================================================

    private class MenuScreen {
        private final String name;
        private final Supplier<String> title;
        private final String[] lines;
        private final JPanel panel = new JPanel(new BorderLayout());
        private final JTextArea area = new JTextArea();

        MenuScreen(String name, Supplier<String> title, String[] lines, IntConsumer onChoose) {
            this.name = name;
            this.title = title;
            this.lines = lines;

            area.setEditable(false);
            area.setFocusable(false);
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
            area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 15));
            area.setMargin(new Insets(15, 15, 15, 15));

            JScrollPane scroll = new JScrollPane(area);
            scroll.setBorder(null);
            panel.add(scroll, BorderLayout.CENTER);

            // Kaninen står i højre hjørne, med samme baggrund som teksten
            RabbitPanel rabbit = new RabbitPanel();
            rabbit.setOpaque(true);
            rabbit.setBackground(area.getBackground());
            panel.add(rabbit, BorderLayout.EAST);

            // Hver linje starter med sit tal: "1. Opret bruger"
            for (String line : lines) {
                int digit = line.charAt(0) - '0';
                bindKey(panel, String.valueOf(digit), () -> onChoose.accept(digit));
                bindKey(panel, "NUMPAD" + digit, () -> onChoose.accept(digit));
            }

            root.add(panel, name);
        }

        void show(String message) {
            area.setText(title.get() + "\n\n"
                    + String.join("\n", lines)
                    + "\n\nTryk på et tal på tastaturet.\n\n"
                    + message);
            area.setCaretPosition(0);
            cards.show(root, name);
            panel.requestFocusInWindow();
        }
    }

    // Binder en tast til en handling, mens panelet er i vinduet
    private void bindKey(JComponent comp, String key, Runnable action) {
        String name = "key-" + key;
        comp.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(key), name);
        comp.getActionMap().put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                action.run();
            }
        });
    }

    // =====================================================
    // Menuvalg
    // =====================================================

    private void chooseMain(int choice) {
        switch (choice) {
            case 1:
                register();
                break;
            case 2:
                login();
                break;
            case 0:
                quit();
                break;
        }
    }

    private void chooseUser(int choice) {
        switch (choice) {
            case 1:
                petMenu.show("");
                break;
            case 2:
                sitterProfile();
                break;
            case 3:
                addAvailability();
                break;
            case 4:
                searchSitters();
                break;
            case 5:
                swipeSitters();
                break;
            case 6:
                bookingMenu.show("");
                break;
            case 7:
                changePassword();
                break;
            case 8:
                deleteAccount();
                break;
            case 9:
                currentUser = null;
                mainMenu.show("Du er logget ud.");
                break;
        }
    }

    private void choosePetMenu(int choice) {
        switch (choice) {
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
                userMenu.show("");
                break;
        }
    }

    private void chooseBookingMenu(int choice) {
        switch (choice) {
            case 1:
                showBookings();
                break;
            case 2:
                removeBooking();
                break;
            case 0:
                userMenu.show("");
                break;
        }
    }

    // =====================================================
    // Bruger og konto
    // =====================================================

    private void register() {
        String[] v = form("Opret bruger",
                new String[]{"Brugernavn", "Adgangskode"}, null);
        if (v == null) {
            return;
        }

        if (v[0].isBlank() || v[1].isBlank()) {
            mainMenu.show("Brugernavn og adgangskode må ikke være tomme.");
            return;
        }
        if (hasBadChar(v)) {
            mainMenu.show(BAD_CHAR_MESSAGE);
            return;
        }

        User user = userLogic.register(v[0], v[1]);

        if (user == null) {
            mainMenu.show("Brugernavnet er optaget. Prøv et andet.");
        } else {
            save();
            mainMenu.show("Din konto er oprettet! Tryk 2 for at logge ind.");
        }
    }

    private void login() {
        String[] v = form("Log ind",
                new String[]{"Brugernavn", "Adgangskode"}, null);
        if (v == null) {
            return;
        }

        currentUser = userLogic.login(v[0], v[1]);

        if (currentUser != null) {
            userMenu.show("Velkommen, " + currentUser.getUsername() + "!");
        } else {
            mainMenu.show("Forkert brugernavn eller adgangskode.");
        }
    }

    private void changePassword() {
        String[] v = form("Skift adgangskode",
                new String[]{"Ny adgangskode"}, null);
        if (v == null) {
            return;
        }

        if (hasBadChar(v)) {
            userMenu.show(BAD_CHAR_MESSAGE);
            return;
        }

        if (userLogic.changePassword(currentUser, v[0])) {
            save();
            userMenu.show("Din adgangskode er ændret.");
        } else {
            userMenu.show("Adgangskoden må ikke være tom.");
        }
    }

    private void deleteAccount() {
        if (confirm("Er du sikker på, at du vil slette din konto?", "Slet konto")) {
            userLogic.deleteUser(currentUser);
            currentUser = null;
            save();
            mainMenu.show("Din konto er slettet.");
        } else {
            userMenu.show("Kontoen er ikke slettet.");
        }
    }

    // =====================================================
    // Kæledyr
    // =====================================================

    private void addPet() {
        String[] v = form("Opret kæledyr",
                new String[]{"Navn", "Dyreart", "Race", "Alder"}, null);
        if (v == null) {
            return;
        }

        String error = validatePet(v, null);
        if (error != null) {
            petMenu.show(error);
            return;
        }

        currentUser.addPet(new Pet(currentUser.getUsername(),
                v[0], v[1], v[2], Integer.parseInt(v[3])));
        save();
        petMenu.show("Kæledyret " + v[0] + " er oprettet.");
    }

    private void showPets() {
        ArrayList<Pet> pets = currentUser.getPets();

        if (pets.isEmpty()) {
            petMenu.show("Du har ikke registreret nogle kæledyr.");
            return;
        }

        StringBuilder sb = new StringBuilder("Dine kæledyr:\n");
        for (int i = 0; i < pets.size(); i++) {
            sb.append(i + 1).append(". ").append(pets.get(i)).append("\n");
        }
        petMenu.show(sb.toString());
    }

    private void updatePet() {
        if (currentUser.getPets().isEmpty()) {
            petMenu.show("Du har ikke registreret nogle kæledyr.");
            return;
        }

        Pet pet = choosePet("Ændr kæledyr");
        if (pet == null) {
            return;
        }

        String[] v = form("Ændr " + pet.getName(),
                new String[]{"Navn", "Dyreart", "Race", "Alder"},
                new String[]{pet.getName(), pet.getSpecies(), pet.getRace(),
                        String.valueOf(pet.getAge())});
        if (v == null) {
            return;
        }

        String error = validatePet(v, pet);
        if (error != null) {
            petMenu.show(error);
            return;
        }

        currentUser.updatePet(pet, v[0], v[1], v[2], Integer.parseInt(v[3]));
        save();
        petMenu.show("Kæledyret er ændret.");
    }

    private void removePet() {
        if (currentUser.getPets().isEmpty()) {
            petMenu.show("Du har ikke registreret nogle kæledyr.");
            return;
        }

        Pet pet = choosePet("Slet kæledyr");
        if (pet == null) {
            return;
        }

        if (confirm("Vil du slette " + pet.getName() + "?", "Slet kæledyr")) {
            currentUser.removePet(pet);
            save();
            petMenu.show("Kæledyret er slettet.");
        } else {
            petMenu.show("Kæledyret er ikke slettet.");
        }
    }

    /** Returnerer en fejltekst, eller null hvis oplysningerne er gyldige. */
    private String validatePet(String[] v, Pet editing) {
        if (v[0].isBlank() || v[1].isBlank()) {
            return "Navn og dyreart må ikke være tomme.";
        }
        if (hasBadChar(v)) {
            return BAD_CHAR_MESSAGE;
        }
        if (v[0].contains(",")) {
            return "Kæledyrets navn må ikke indeholde komma.";
        }

        int age;
        try {
            age = Integer.parseInt(v[3]);
        } catch (NumberFormatException e) {
            return "Alderen skal være et helt tal.";
        }
        if (age < 0) {
            return "Alderen må ikke være negativ.";
        }

        // Navnet bruges til at finde dyret igen i Bookings.csv, så det skal være unikt
        for (Pet other : currentUser.getPets()) {
            if (other != editing && other.getName().equalsIgnoreCase(v[0])) {
                return "Du har allerede et kæledyr med det navn.";
            }
        }

        return null;
    }

    private Pet choosePet(String title) {
        ArrayList<Pet> pets = currentUser.getPets();

        String[] labels = new String[pets.size()];
        for (int i = 0; i < pets.size(); i++) {
            labels[i] = pets.get(i).toString();
        }

        int index = chooseIndex(title, "Vælg kæledyr:", labels);

        if (index < 0) {
            return null;   // Annuller
        }
        return pets.get(index);
    }

    /** Afkrydsningsliste. Returnerer null ved Annuller. */
    private ArrayList<Pet> choosePets() {
        ArrayList<Pet> pets = currentUser.getPets();

        JPanel boxes = new JPanel();
        boxes.setLayout(new BoxLayout(boxes, BoxLayout.Y_AXIS));

        ArrayList<JCheckBox> checks = new ArrayList<>();
        for (Pet pet : pets) {
            JCheckBox box = new JCheckBox(pet.toString());
            checks.add(box);
            boxes.add(box);
        }

        JScrollPane scroll = new JScrollPane(boxes);
        scroll.setPreferredSize(new Dimension(380, 160));

        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.add(new JLabel("Hvilke kæledyr skal passes?"), BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        int result = showWithRabbit(panel, "Vælg kæledyr",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) {
            return null;
        }

        ArrayList<Pet> selected = new ArrayList<>();
        for (int i = 0; i < checks.size(); i++) {
            if (checks.get(i).isSelected()) {
                selected.add(pets.get(i));
            }
        }
        return selected;
    }

    // =====================================================
    // Dyrepasser
    // =====================================================

    private void sitterProfile() {
        boolean exists = currentUser.isSitter();
        String[] defaults = null;

        if (exists) {
            SitterProfile p = currentUser.getSitterProfile();
            defaults = new String[]{
                    String.valueOf(p.getPricePerDay()),
                    String.join(", ", p.getSpecies()),
                    p.getDescription(),
                    p.getArea()};
        }

        String[] v = form(exists ? "Ret passerprofil" : "Opret passerprofil",
                new String[]{"Pris per dag (kr.)", "Dyrearter (komma mellem)",
                        "Beskrivelse", "Område"},
                defaults);
        if (v == null) {
            return;
        }

        double price;
        try {
            price = Double.parseDouble(v[0].replace(",", "."));
        } catch (NumberFormatException e) {
            userMenu.show("Prisen skal være et tal.");
            return;
        }
        if (Double.isNaN(price) || Double.isInfinite(price) || price < 0) {
            userMenu.show("Prisen må ikke være negativ.");
            return;
        }

        ArrayList<String> species = new ArrayList<>();
        for (String animal : v[1].split(",")) {
            if (!animal.isBlank()) {
                species.add(animal.trim());
            }
        }
        if (species.isEmpty()) {
            userMenu.show("Du skal vælge mindst én dyreart.");
            return;
        }

        if (v[2].isBlank() || v[3].isBlank()) {
            userMenu.show("Beskrivelse og område må ikke være tomme.");
            return;
        }
        if (hasBadChar(v)) {
            userMenu.show(BAD_CHAR_MESSAGE);
            return;
        }

        if (exists) {
            currentUser.getSitterProfile().updateProfile(price, species, v[2], v[3]);
        } else {
            currentUser.becomeSitter(new SitterProfile(price, species, v[2], v[3]));
        }

        save();
        userMenu.show(exists ? "Din passerprofil er opdateret."
                : "Din passerprofil er oprettet. Tilføj nu ledige perioder (valg 3).");
    }

    private void addAvailability() {
        if (!currentUser.isSitter()) {
            userMenu.show("Du skal først oprette en passerprofil (valg 2).");
            return;
        }

        String[] v = form("Tilføj ledig periode",
                new String[]{"Ledig fra (yyyy-MM-dd)", "Ledig til (yyyy-MM-dd)"}, null);
        if (v == null) {
            return;
        }

        LocalDate from = parseDate(v[0]);
        LocalDate to = parseDate(v[1]);

        if (from == null || to == null || from.isAfter(to)) {
            userMenu.show("Datoerne er ugyldige. Brug formatet yyyy-MM-dd, fx 2026-12-24.");
            return;
        }

        SitterProfile profile = currentUser.getSitterProfile();
        profile.addAvailability(new Availability(from, to));
        save();

        StringBuilder sb = new StringBuilder("Din ledige periode er tilføjet.\n\nDine ledige perioder:\n");
        for (Availability a : profile.getAvailabilities()) {
            sb.append("- ").append(a).append("\n");
        }
        userMenu.show(sb.toString());
    }

    // =====================================================
    // Søgning, swipe og bookinger
    // =====================================================

    private void searchSitters() {
        String[] v = form("Søg efter dyrepassere",
                new String[]{"Dyreart", "Pasning fra (yyyy-MM-dd)", "Pasning til (yyyy-MM-dd)"},
                null);
        if (v == null) {
            return;
        }

        LocalDate from = parseDate(v[1]);
        LocalDate to = parseDate(v[2]);

        if (v[0].isBlank() || from == null || to == null || from.isAfter(to)) {
            userMenu.show("Udfyld dyreart og gyldige datoer (yyyy-MM-dd).");
            return;
        }

        ArrayList<User> sitters = searchLogic.findSitters(userLogic.getUsers(), v[0]);
        sitters.remove(currentUser);
        sitters = searchLogic.filterByDate(sitters, from, to);

        if (sitters.isEmpty()) {
            userMenu.show("Ingen ledige dyrepassere blev fundet.");
            return;
        }

        StringBuilder sb = new StringBuilder("Ledige dyrepassere:\n\n");
        for (int i = 0; i < sitters.size(); i++) {
            User sitter = sitters.get(i);
            SitterProfile p = sitter.getSitterProfile();

            sb.append(i + 1).append(". ").append(sitter.getUsername()).append("\n");
            sb.append("   Område: ").append(p.getArea()).append("\n");
            sb.append("   Pris per dag: ").append(p.getPricePerDay()).append(" kr.\n");
            sb.append("   Dyrearter: ").append(String.join(", ", p.getSpecies())).append("\n");
            sb.append("   Beskrivelse: ").append(p.getDescription()).append("\n\n");
        }
        userMenu.show(sb.toString());
    }

    private void swipeSitters() {
        if (currentUser.getPets().isEmpty()) {
            userMenu.show("Du skal have mindst ét kæledyr for at booke (valg 1).");
            return;
        }

        ArrayList<Pet> selectedPets = choosePets();
        if (selectedPets == null) {
            return;
        }
        if (selectedPets.isEmpty()) {
            userMenu.show("Du skal vælge mindst ét kæledyr.");
            return;
        }

        String[] v = form("Swipe - vælg periode",
                new String[]{"Pasning fra (yyyy-MM-dd)", "Pasning til (yyyy-MM-dd)"}, null);
        if (v == null) {
            return;
        }

        LocalDate from = parseDate(v[0]);
        LocalDate to = parseDate(v[1]);

        if (from == null || to == null || from.isAfter(to)) {
            userMenu.show("Datoerne er ugyldige. Brug formatet yyyy-MM-dd.");
            return;
        }

        // Passere, der kan passe ALLE de valgte dyrearter (og ikke er en selv)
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
            userMenu.show("Ingen ledige dyrepassere blev fundet.");
            return;
        }

        SwipeUI swipe = new SwipeUI(candidates, currentUser, selectedPets,
                from, to, bookingLogic);
        Booking booking = swipe.show();   // blokerer, til swipe-vinduet lukkes

        save();

        if (booking == null) {
            userMenu.show("Ingen booking blev oprettet.");
        } else {
            userMenu.show("BOOKING OPRETTET!\n\n" + booking);
        }
    }

    private void showBookings() {
        StringBuilder sb = new StringBuilder();

        sb.append("--- Dine bookinger som dyreejer ---\n\n");
        int asOwner = 0;
        for (User user : userLogic.getUsers()) {
            if (!user.isSitter()) {
                continue;
            }
            for (Booking booking : user.getSitterProfile().getBookings()) {
                if (booking.getOwner() == currentUser) {
                    sb.append(booking).append("\n\n");
                    asOwner++;
                }
            }
        }
        if (asOwner == 0) {
            sb.append("Ingen.\n\n");
        }

        sb.append("--- Dine bookinger som dyrepasser ---\n\n");
        int asSitter = 0;
        if (currentUser.isSitter()) {
            for (Booking booking : currentUser.getSitterProfile().getBookings()) {
                sb.append(booking).append("\n\n");
                asSitter++;
            }
        }
        if (asSitter == 0) {
            sb.append("Ingen.\n");
        }

        bookingMenu.show(sb.toString());
    }

    private void removeBooking() {
        ArrayList<Booking> bookings =
                bookingLogic.getBookingsFor(currentUser, userLogic.getUsers());

        if (bookings.isEmpty()) {
            bookingMenu.show("Du har ingen bookinger at slette.");
            return;
        }

        String[] labels = new String[bookings.size()];
        for (int i = 0; i < bookings.size(); i++) {
            labels[i] = bookingLabel(bookings.get(i));
        }

        int index = chooseIndex("Slet booking", "Vælg booking:", labels);
        if (index < 0) {
            return;   // Annuller
        }

        Booking booking = bookings.get(index);

        if (!confirm("Vil du slette denne booking?\n"
                + "(Den forsvinder også hos den anden part.)\n\n" + booking, "Slet booking")) {
            bookingMenu.show("Bookingen er ikke slettet.");
            return;
        }

        if (bookingLogic.deleteBooking(booking, currentUser)) {
            save();
            bookingMenu.show("Bookingen er slettet. Perioden er ledig igen.");
        } else {
            bookingMenu.show("Bookingen kunne ikke slettes.");
        }
    }

    // En kort linje til listen, fx "2026-12-24 til 2026-12-28 hos bo - Fido"
    private String bookingLabel(Booking booking) {
        String who;
        if (booking.getOwner() == currentUser) {
            who = "hos " + booking.getSitter().getUsername();
        } else {
            who = "for " + booking.getOwner().getUsername();
        }

        ArrayList<String> petNames = new ArrayList<>();
        for (Pet pet : booking.getPets()) {
            petNames.add(pet.getName());
        }

        return booking.getFromDate() + " til " + booking.getToDate()
                + " " + who + " - " + String.join(", ", petNames);
    }

    // =====================================================
    // Hjælpere
    // =====================================================

    /**
     * Viser en formular med ét tekstfelt pr. label. Felter med "adgangskode" i
     * navnet bliver til skjulte felter. Returnerer værdierne, eller null ved Annuller.
     */
    private String[] form(String title, String[] labels, String[] defaults) {
        JPanel panel = new JPanel(new GridLayout(labels.length, 2, 8, 8));
        JTextField[] fields = new JTextField[labels.length];

        for (int i = 0; i < labels.length; i++) {
            panel.add(new JLabel(labels[i]));

            boolean secret = labels[i].toLowerCase().contains("adgangskode");
            fields[i] = secret ? new JPasswordField(18) : new JTextField(18);

            if (defaults != null && defaults[i] != null) {
                fields[i].setText(defaults[i]);
            }
            panel.add(fields[i]);
        }

        int result = JOptionPane.showConfirmDialog(frame, panel, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) {
            return null;
        }

        String[] values = new String[labels.length];
        for (int i = 0; i < fields.length; i++) {
            if (fields[i] instanceof JPasswordField) {
                values[i] = new String(((JPasswordField) fields[i]).getPassword()).trim();
            } else {
                values[i] = fields[i].getText().trim();
            }
        }
        return values;
    }

    /** Ja/nej-popup. Returnerer true ved Ja. */
    private boolean confirm(String message, String title) {
        JTextArea text = new JTextArea(message);
        text.setEditable(false);
        text.setFocusable(false);
        text.setOpaque(false);
        text.setFont(UIManager.getFont("Label.font"));

        int answer = showWithRabbit(text, title,
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        return answer == JOptionPane.YES_OPTION;
    }

    /** Popup med en rulleliste. Returnerer nummeret på det valgte (fra 0), eller -1 ved Annuller. */
    private int chooseIndex(String title, String label, String[] options) {
        JComboBox<String> box = new JComboBox<>(options);

        JPanel content = new JPanel(new BorderLayout(5, 5));
        content.add(new JLabel(label), BorderLayout.NORTH);
        content.add(box, BorderLayout.CENTER);

        int result = showWithRabbit(content, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (result != JOptionPane.OK_OPTION) {
            return -1;
        }
        return box.getSelectedIndex();
    }

    /**
     * Viser en popup (som JOptionPane.showConfirmDialog), men med en kanin til højre for
     * indholdet. Kaninen gøres større, til den fylder mindst 15 % af hele popup-vinduet.
     * Bruges IKKE til popups med tekstfelter (dem klarer form() uden kanin).
     * Returnerer JOptionPane.YES_OPTION, OK_OPTION osv. - eller CLOSED_OPTION.
     */
    private int showWithRabbit(JComponent content, String title, int optionType, int messageType) {
        RabbitPanel rabbit = new RabbitPanel(40);

        JPanel message = new JPanel(new BorderLayout(10, 0));
        message.add(content, BorderLayout.CENTER);
        message.add(rabbit, BorderLayout.EAST);

        JOptionPane pane = new JOptionPane(message, messageType, optionType);
        JDialog dialog = pane.createDialog(frame, title);

        int width = 40;
        dialog.pack();
        while (width < 600 && !rabbit.fillsEnough(dialog.getContentPane().getSize())) {
            width += 4;
            rabbit.setFixedWidth(width);
            dialog.pack();
        }

        dialog.setLocationRelativeTo(frame);
        dialog.setVisible(true);   // venter her, til brugeren trykker på en knap
        dialog.dispose();

        Object value = pane.getValue();
        if (value instanceof Integer) {
            return (Integer) value;
        }
        return JOptionPane.CLOSED_OPTION;   // lukket med krydset
    }

    private LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text.trim());
        } catch (Exception e) {
            return null;
        }
    }

    // Semikolon bruges som skilletegn i CSV-filerne
    private boolean hasBadChar(String[] values) {
        for (String value : values) {
            if (value.contains(";")) {
                return true;
            }
        }
        return false;
    }

    private void save() {
        fileIO.saveUsers(userLogic.getUsers());
    }

    private void quit() {
        save();
        frame.dispose();
        System.exit(0);
    }
}