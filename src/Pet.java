public class Pet {

    private String owner;
    private String name;
    private String species;
    private String race;
    private int age;

    public Pet(String Owner, String name, String species, String race, int age) {
        this.owner = owner;
        this.name = name;
        this.species = species;
        this.race = race;
        this.age = age;
    }

    public Pet(String Owner, String name, String species, int age) {
        this.owner = owner;
        this.name = name;
        this.species = species;
        this.age = age;
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSpecies() {
        return species;
    }

    public void setSpecies(String species) {
        this.species = species;
    }

    public String getRace () {
        return race;
    }

    public void setRace(String race) {
        this.race = race;
    }

    public int getAge () {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    @Override
    public String toString() {
        return name + " (" + species + ", " + race + ", " + age + " år)";
    }


}
