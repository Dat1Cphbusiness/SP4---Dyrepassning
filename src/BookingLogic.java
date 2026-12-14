import java.time.LocalDate;
import java.util.ArrayList;

public class BookingLogic {

    public Booking createBooking(User owner, User sitter, ArrayList<Pet> pets,
                                 LocalDate from, LocalDate to) {
        if (owner == sitter) {
            return null;                       // man kan ikke booke sig selv
        }

        if (pets == null || pets.isEmpty()) {
            return null;                       // mindst ét dyr
        }

        if (!sitter.isSitter()) {
            return null;
        }

        if (to.isBefore(from)) {
            return null;
        }

        SitterProfile profile = sitter.getSitterProfile();

        for (Pet p : pets) {
            if (!profile.canSit(p.getSpecies())) {
                return null;                   // passeren tager ikke den dyreart
            }
        }

        if (!profile.isAvailable(from, to)) {
            return null;
        }

        long days = to.toEpochDay() - from.toEpochDay() + 1;
        double totalPrice = profile.getPricePerDay() * days;

        Booking booking = new Booking(owner, sitter, pets, from, to, totalPrice);
        profile.addBooking(booking);

        return booking;
    }
}