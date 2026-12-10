import java.util.ArrayList;

public class User {

    private String username;
    private String password;

    private ArrayList<Pet> pets;
    private SitterProfile sitterProfile;

    public User (String username, String password) {
        this.username = username;
        this.password = password;
        this.pets = new ArrayList<>();
        this.sitterProfile = null;
    }

    public boolean checkPassword(String pw) {
        return password.equals(pw);
    }

    public void changePassword(String newPw) {
        this.password = newPw;
    }

    public void addPet (Pet p) {
        pets.add(p);
    }

    public void updatePet(Pet p, String name, String species, String race, int age){
        if (pets.contains(p)){
            p.setName(name);
            p.setSpecies(species);
            p.setRace(race);
            p.setAge(age);
        }
    }

    public void removePet(Pet p) {
        pets.remove(p);
    }

    public ArrayList<Pet> getPets () {
        return pets;
    }

    public void becomeSitter(SitterProfile sp) {
        this.sitterProfile = sp;
    }

    public void deleteProfile() {
        this.sitterProfile = null;
    }

    public boolean isSitter() {
        return sitterProfile != null;
    }

    public String getUsername() {
        return username;
    }

    public SitterProfile getSitterProfile() {
        return sitterProfile;
    }

    public String getPasswordForFile() {
        return password;
    }

    public void saveUsers() {

    }




    @Override
    public String toString() {
        return "Username: " + username;
    }

}
