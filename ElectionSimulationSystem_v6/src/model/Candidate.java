package model;

/**
 * Represents a candidate contesting the election.
 * Implements Comparable so it can be used directly inside a PriorityQueue
 * (max-heap on vote count) for leaderboard generation.
 */
public class Candidate extends Person implements Comparable<Candidate> {
    private final String partyName;
    private final String phoneNumber;
    private final String gender;
    private final String constituency;
    private int voteCount;

    public Candidate(String id, String name, int age, String phoneNumber, String gender,
                      String constituency, String partyName) {
        super(id, name, age);
        this.phoneNumber = phoneNumber;
        this.gender = gender;
        this.constituency = constituency;
        this.partyName = partyName;
        this.voteCount = 0;
    }

    public String getPartyName() {
        return partyName;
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

    public int getVoteCount() {
        return voteCount;
    }

    public void incrementVote() {
        this.voteCount++;
    }

    @Override
    public void displayInfo() {
        System.out.println("Candidate[");
        System.out.println("  id           : " + id);
        System.out.println("  name         : " + name);
        System.out.println("  age          : " + age);
        System.out.println("  gender       : " + gender);
        System.out.println("  phone        : " + phoneNumber);
        System.out.println("  constituency : " + constituency);
        System.out.println("  party        : " + partyName);
        System.out.println("  votes        : " + voteCount);
        System.out.println("]");
    }

    @Override
    public String toString() {
        return String.format("%-10s %-20s %-8s %-12s %-15s %-15s %-5d",
                id, name, gender, phoneNumber, constituency, partyName, voteCount);
    }

    // Descending order by vote count -> makes PriorityQueue behave as a max-heap
    @Override
    public int compareTo(Candidate other) {
        return Integer.compare(other.voteCount, this.voteCount);
    }
}
