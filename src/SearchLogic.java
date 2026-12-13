import java.time.LocalDate;
import java.util.ArrayList;

public class SearchLogic {


    public SearchLogic(UserLogic userLogic) {

    }

    public ArrayList<User> findSitters(ArrayList<User> users, String species) {
        ArrayList<User> result = new ArrayList<>();

        for (User u : users) {

            if (u.isSitter()) {
                SitterProfile profile = u.getSitterProfile();


                if (profile.canSit(species)) {
                    result.add(u);
                }
            }
        }

        return result;
    }


    public ArrayList<User> filterByDate(ArrayList<User> sitters, LocalDate from, LocalDate to) {
        ArrayList<User> result = new ArrayList<>();

        for (User sitter : sitters) {
            if (sitter.isSitter() && sitter.getSitterProfile().isAvailable(from, to)) {
                result.add(sitter);
            }
        }

        return result;
    }
}
