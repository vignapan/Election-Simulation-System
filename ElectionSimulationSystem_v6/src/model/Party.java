package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a political party. Holds its candidates in an ArrayList.
 */
public class Party {
    private final String name;
    private final String symbol;
    private final List<Candidate> candidates;

    public Party(String name, String symbol) {
        this.name = name;
        this.symbol = symbol;
        this.candidates = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public String getSymbol() {
        return symbol;
    }

    public List<Candidate> getCandidates() {
        return candidates;
    }

    public void addCandidate(Candidate c) {
        candidates.add(c);
    }

    public int totalVotes() {
        int total = 0;
        for (Candidate c : candidates) {
            total += c.getVoteCount();
        }
        return total;
    }

    @Override
    public String toString() {
        return String.format("%-20s Symbol=%-8s Candidates=%d Votes=%d",
                name, symbol, candidates.size(), totalVotes());
    }
}
