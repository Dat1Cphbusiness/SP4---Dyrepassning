import java.util.ArrayList;

public class UserLogic {

    private ArrayList<User> users;

    public UserLogic(ArrayList<User> users) {
        this.users = users;
    }

    public ArrayList<User> getUsers() {
        return users;
    }

    public User register(String username, String password) {
        if (username == null || username.isEmpty()) {
            return null;
        }

        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                return null;
            }
        }

        User newUser = new User(username, password);
        users.add(newUser);
        return newUser;
    }

    public User login(String username, String password) {
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username) && u.checkPassword(password)) {
                return u;
            }
        }
        return null;
    }

    public boolean changePassword(User user, String newPassword) {

        if (newPassword == null || newPassword.isBlank()) {
            return false;
        }

        user.changePassword(newPassword);
        return true;
    }

    public void deleteUser(User u) {
        users.remove(u);
    }


    public boolean getUsers(User currentUser, String newPassword) {
        return currentUser.isSitter();
    }
}
