import java.lang.reflect.Array;
import java.time.LocalDate;
import java.util.ArrayList;

public class Booking {
    private User owner;
    private User sitter;
    private ArrayList<Pet> pets;
    private LocalDate fromDate;
    private LocalDate toDate;
    private double totalPrice;

    public Booking (User owner, User sitter, ArrayList<Pet> pets, LocalDate fromDate, LocalDate toDate, double totalPrice) {
        this.owner = owner;
        this.sitter = sitter;
        this.pets = new ArrayList<>(pets);
        this.fromDate = fromDate;
        this.toDate = toDate;
        this.totalPrice = totalPrice;

    }

    public User getOwner() {
        return owner;
    }

    public User getSitter() {
        return sitter;
    }

    public ArrayList<Pet> getPets() {
        return pets;
    }

    public LocalDate getFromDate() {
        return fromDate;
    }

    public LocalDate getToDate() {
        return toDate;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    @Override
    public String toString() {
        return "Dyrepasser: " + sitter.getUsername() +
                "\nDyreejer: " + owner.getUsername() +
                "\nDyr: " + pets +
                "\nFra: " + fromDate +
                "\nTil: " + toDate +
                "\nSamlet pris: " + totalPrice + " kr.";
    }




}
