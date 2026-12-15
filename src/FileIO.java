import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class FileIO {


    private static final String DATA_DIR = "doc/";

    private static final String USER_FILE = DATA_DIR + "User.csv"; //eksempel: "doc/User.csv"
    private static final String PET_FILE = DATA_DIR + "Pet.csv";
    private static final String SITTER_FILE = DATA_DIR + "Sitters.csv";
    private static final String AVAILABILITY_FILE = DATA_DIR + "Availability.csv";
    private static final String BOOKING_FILE = DATA_DIR + "Bookings.csv";


    public ArrayList<User> loadUsers() {
        ArrayList<User> users = new ArrayList<>();

        //indlæs brugeren
        try (BufferedReader reader = new BufferedReader(
                new FileReader(USER_FILE))) {

            String line;
            reader.readLine();

            while ((line = reader.readLine()) != null) {
                String[] data = line.split(";");

                if (data.length >= 2 && !data[0].isBlank()) {
                    users.add(new User(data[0].trim(), data[1].trim()));

                }
            }
        } catch (IOException e) {
            System.out.println("User.csv blev ikke fundet. Starter med tomme brugere.");
        }

        //indlæs kæledyr
        try (BufferedReader reader = new BufferedReader(
                new FileReader(PET_FILE))) {
            String line;
            reader.readLine();

            while ((line = reader.readLine()) != null) {
                String[] data = line.split(";");

                if (data.length >= 5) {
                    User owner = findUser(users, data[0].trim());

                    if (owner != null) {
                        Pet pet = new Pet(
                                data[0].trim(),                   // owner
                                data[1].trim(),                   // name
                                data[2].trim(),                   // species
                                data[3].trim(),                   // race
                                Integer.parseInt(data[4].trim())  // age
                        );
                        owner.addPet(pet);
                    }
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Kunne ikke indlæse Pet.csv");
        }

        //Indlæs dyrepasserprofiler
        try (BufferedReader reader = new BufferedReader(
                new FileReader(SITTER_FILE))) {

            String line;
            reader.readLine();

            while ((line = reader.readLine()) != null) {
                String[] data = line.split(";", -1);

                if (data.length >= 5) {
                    User user = findUser(users, data[0].trim());

                    if (user != null) {
                        ArrayList<String> species = new ArrayList<>();
                        for (String animal : data[2].split(",")) {
                            species.add(animal.trim());
                        }

                        SitterProfile profile = new SitterProfile(
                                Double.parseDouble(data[1].trim()),
                                species,
                                data[3].trim(),
                                data[4].trim()
                        );

                        user.becomeSitter(profile);
                    }
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Kunne ikke indlæse Sitters.csv");
        }

        // indlæs ledige perioder
        try (BufferedReader reader = new BufferedReader(
                new FileReader(AVAILABILITY_FILE))) {

            String line;
            reader.readLine();

            while ((line = reader.readLine()) != null) {
                String[] data = line.split(";");

                if (data.length >= 3) {
                    User user = findUser(users, data[0].trim());
                    if (user != null && user.isSitter()) {
                        Availability availability = new Availability(
                                LocalDate.parse(data[1].trim()),
                                LocalDate.parse(data[2].trim())
                        );

                        user.getSitterProfile().addAvailability(availability);
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Availability.csv blev ikke fundet.");
        }

        // indlæs bookinger
        try (BufferedReader reader = new BufferedReader(
                new FileReader(BOOKING_FILE))) {

            String line;
            reader.readLine();

            while ((line = reader.readLine()) != null) {
                String[] data = line.split(";", -1);

                if (data.length >= 6) {
                    User owner = findUser(users, data[0].trim());
                    User sitter = findUser(users, data[1].trim());

                    if (owner != null && sitter != null && sitter.isSitter()) {
                        ArrayList<Pet> pets = new ArrayList<>();

                        for (String petName : data[2].split(",")) {
                            Pet pet = findPet(owner, petName.trim());
                            if (pet != null) {
                                pets.add(pet);
                            }
                        }

                        Booking booking = new Booking(
                                owner,
                                sitter,
                                pets,
                                LocalDate.parse(data[3].trim()),
                                LocalDate.parse(data[4].trim()),
                                Double.parseDouble(data[5].trim())
                        );

                        sitter.getSitterProfile().addBooking(booking);
                    }
                }
            }
        } catch (IOException | RuntimeException e) {
            System.out.println("Bookings.csv blev ikke fundet eller kunne ikke indlæses.");
        }

        return users;

    }

    public void saveUsers(ArrayList<User> users) {
            new File(DATA_DIR).mkdirs();

            // ... resten som før
        // Gem brugere.
        try (PrintWriter writer = new PrintWriter(new FileWriter(USER_FILE))) {
            writer.println("username;password");

            for (User user : users) {
                writer.println(user.getUsername() + ";"
                        + user.getPasswordForFile());
            }

        } catch (IOException e) {
            System.out.println("Kunne ikke gemme User.csv.");
        }

        // Gem kæledyr.
        try (PrintWriter writer = new PrintWriter(new FileWriter(PET_FILE))) {
            writer.println("owner;name;species;race;age");

            for (User user : users) {
                for (Pet pet : user.getPets()) {
                    writer.println(user.getUsername() + ";"
                            + pet.getName() + ";"
                            + pet.getSpecies() + ";"
                            + pet.getRace() + ";"
                            + pet.getAge());
                }
            }

        } catch (IOException e) {
            System.out.println("Kunne ikke gemme Pet.csv.");
        }

        // Gem dyrepasserprofiler.
        try (PrintWriter writer = new PrintWriter(new FileWriter(SITTER_FILE))) {
            writer.println("username;pricePerDay;species;description;area");

            for (User user : users) {
                if (user.isSitter()) {
                    SitterProfile profile = user.getSitterProfile();

                    writer.println(user.getUsername() + ";"
                            + profile.getPricePerDay() + ";"
                            + String.join(",", profile.getSpecies()) + ";"
                            + profile.getDescription() + ";"
                            + profile.getArea());
                }
            }
        } catch (IOException e) {
            System.out.println("Kunne ikke gemme Sitters.csv");
        }

        //Gem ledige perioder
        try (PrintWriter writer = new PrintWriter(new FileWriter(AVAILABILITY_FILE))) {
            writer.println("username;fromDate;toDate");
            for (User user : users) {
                if (user.isSitter()) {
                    for (Availability availability : user.getSitterProfile().getAvailabilities()) {
                        writer.println(user.getUsername() + ";"
                                + availability.getFromDate() + ";"
                                + availability.getToDate());
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Kunne ikke gemme Availability.csv");
        }

        // Gem bookinger
        try (PrintWriter writer = new PrintWriter(new FileWriter(BOOKING_FILE))) {
            writer.println("owner;sitter;pets;fromDate;toDate;totalPrice");

            for (User user : users) {
                if (user.isSitter()) {
                    for (Booking booking : user.getSitterProfile().getBookings()) {

                        ArrayList<String> petNames = new ArrayList<>();
                        for (Pet pet : booking.getPets()) {
                            petNames.add(pet.getName());
                        }

                        writer.println(booking.getOwner().getUsername() + ";"
                                + booking.getSitter().getUsername() + ";"
                                + String.join(",", petNames) + ";"
                                + booking.getFromDate() + ";"
                                + booking.getToDate() + ";"
                                + booking.getTotalPrice());
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Kunne ikke gemme Bookings.csv");
        }


    }

    private User findUser(ArrayList<User> users, String username) {
        for (User user : users) {
            if (user.getUsername().equalsIgnoreCase(username)) {
                return user;
            }
        }

        return null;
    }

    private Pet findPet(User owner, String petName) {
        for (Pet pet : owner.getPets()) {
            if (pet.getName().equalsIgnoreCase(petName)) {
                return pet;
            }
        }
        return null;
    }
}

