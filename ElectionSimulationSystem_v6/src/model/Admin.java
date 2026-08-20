package model;

/**
 * Represents an election administrator. Extends Person (INHERITANCE).
 * Admins manage parties, candidates, and voters, and view reports —
 * they never cast a vote themselves.
 */
public class Admin extends Person {
    private final String username;
    private String password;

    public Admin(String username, String name, int age, String password) {
        super(username, name, age);
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    /** Checks a login attempt against this admin's stored password. */
    public boolean checkPassword(String attempt) {
        return password.equals(attempt);
    }

    /** Replaces the stored password. Caller is responsible for verifying the old one first. */
    public void changePassword(String newPassword) {
        this.password = newPassword;
    }

    @Override
    public void displayInfo() {
        System.out.println("Admin[");
        System.out.println("  username : " + username);
        System.out.println("  name     : " + name);
        System.out.println("  age      : " + age);
        System.out.println("]");
    }

    @Override
    public String toString() {
        return String.format("%-10s %-20s %-5d", username, name, age);
    }
}
