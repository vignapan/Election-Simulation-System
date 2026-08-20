package model;

/**
 * Represents a registered voter. Extends Person (INHERITANCE).
 */
public class Voter extends Person {
    private final String voterId;
    private String password;
    private final String phoneNumber;
    private final String gender;
    private final String constituency;
    private final String aadharNumber;
    private boolean hasVoted;

    public Voter(String voterId, String name, int age, String password, String phoneNumber,
                 String gender, String constituency, String aadharNumber) {
        super(voterId, name, age);
        this.voterId = voterId;
        this.password = password;
        this.phoneNumber = phoneNumber;
        this.gender = gender;
        this.constituency = constituency;
        this.aadharNumber = aadharNumber;
        this.hasVoted = false;
    }

    public String getVoterId() {
        return voterId;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getGender() {
        return gender;
    }

    public String getConstituency() {
        return constituency;
    }

    public String getAadharNumber() {
        return aadharNumber;
    }

    public boolean hasVoted() {
        return hasVoted;
    }

    public void markAsVoted() {
        this.hasVoted = true;
    }

    /** Checks a login attempt against this voter's stored password. */
    public boolean checkPassword(String attempt) {
        return password.equals(attempt);
    }

    /** Replaces the stored password. Caller is responsible for verifying the old one first. */
    public void changePassword(String newPassword) {
        this.password = newPassword;
    }

    /**
     * Exposes the plaintext password so it can be shown back to the voter
     * during Aadhar-verified credential recovery. Simulation-only: a real
     * system would never store or reveal plaintext passwords - it would
     * force a reset instead.
     */
    public String getPasswordForRecovery() {
        return password;
    }

    @Override
    public void displayInfo() {
        System.out.println("Voter[");
        System.out.println("  id           : " + voterId);
        System.out.println("  name         : " + name);
        System.out.println("  age          : " + age);
        System.out.println("  gender       : " + gender);
        System.out.println("  phone        : " + phoneNumber);
        System.out.println("  constituency : " + constituency);
        System.out.println("  aadhar       : " + maskedAadhar());
        System.out.println("  voted        : " + (hasVoted ? "Yes" : "No"));
        System.out.println("]");
    }

    /** Shows only the last 4 digits of Aadhar, e.g. XXXX-XXXX-3333, like real systems do. */
    private String maskedAadhar() {
        if (aadharNumber == null || aadharNumber.length() != 12) {
            return "N/A";
        }
        return "XXXX-XXXX-" + aadharNumber.substring(8);
    }

    @Override
    public String toString() {
        return String.format("%-10s %-20s %-5d %-8s %-12s %-15s %-6s",
                voterId, name, age, gender, phoneNumber, constituency, hasVoted ? "Yes" : "No");
    }
}
