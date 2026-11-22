package br.edu.rpg.model;

import br.edu.rpg.exception.ValidationException;

import java.util.regex.Pattern;

public class GameMaster extends BaseEntity {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private String name;
    private String email;
    private int yearsOfExperience;

    public GameMaster(String name, String email, int yearsOfExperience) {
        setName(name);
        setEmail(email);
        setYearsOfExperience(yearsOfExperience);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = Validate.requiredText(name, "name", 100);
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        String value = Validate.requiredText(email, "email", 150);
        if (!EMAIL.matcher(value).matches()) {
            throw new ValidationException("email is not valid");
        }
        this.email = value;
    }

    public int getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(int yearsOfExperience) {
        this.yearsOfExperience = Validate.atLeast(yearsOfExperience, 0, "yearsOfExperience");
    }
}
