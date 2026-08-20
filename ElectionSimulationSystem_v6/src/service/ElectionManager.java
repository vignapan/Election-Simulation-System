package service;

import model.Admin;
import model.Candidate;
import model.Party;
import model.Voter;
import exception.CandidateNotFoundException;
import exception.DuplicateVoteException;
import exception.InvalidCredentialsException;
import exception.InvalidElectionOperationException;
import exception.VoterNotFoundException;

import java.util.*;

/**
 * Core engine of the election simulation. Centralizes all business logic
 * and demonstrates heavy use of the Java Collections Framework:
 *
 *  - HashMap<String, Voter>      -> O(1) voter lookup by ID
 *  - LinkedHashMap<String, Candidate> -> O(1) candidate lookup, preserves insertion order
 *  - TreeMap<String, Party>      -> parties kept alphabetically sorted automatically
 *  - HashSet<String>             -> fast membership check for "has this voter voted"
 *  - ArrayList<String>           -> chronological audit log
 *  - PriorityQueue<Candidate>    -> max-heap leaderboard ranked by vote count
 */
public class ElectionManager {

    private final Map<String, Admin> adminRegistry = new HashMap<>();
    private final Map<String, Voter> voterRegistry = new HashMap<>();
    private final Map<String, Candidate> candidateRegistry = new LinkedHashMap<>();
    private final Map<String, Party> partyRegistry = new TreeMap<>();
    private final Set<String> votedVoterIds = new HashSet<>();
    private final Set<String> aadharRegistry = new HashSet<>();
    private final Set<String> partyConstituencyRegistry = new HashSet<>();
    private final Set<String> declaredConstituencies = new HashSet<>();
    private final List<String> auditLog = new ArrayList<>();

    private static final int MIN_VOTING_AGE = 18;

    // ---------------------------------------------------------------
    // Registration
    // ---------------------------------------------------------------

    private final Random random = new Random();

    /**
     * Generates a random 4-digit Voter ID (1000-9999) that isn't already
     * taken. Used so voters no longer have to pick their own ID.
     */
    public String generateVoterId() {
        String id;
        do {
            id = String.valueOf(1000 + random.nextInt(9000));
        } while (voterRegistry.containsKey(id));
        return id;
    }

    /**
     * Generates a random 4-digit Candidate ID (1000-9999) that isn't already
     * taken. Used so admins no longer type free-text IDs like "C1".
     */
    public String generateCandidateId() {
        String id;
        do {
            id = String.valueOf(1000 + random.nextInt(9000));
        } while (candidateRegistry.containsKey(id));
        return id;
    }

    /** Aadhar must be exactly 12 digits, numeric only (matches the real-world format). */
    public boolean isValidAadharFormat(String aadhar) {
        return aadhar != null && aadhar.matches("\\d{12}");
    }

    public void registerVoter(Voter voter) throws InvalidElectionOperationException {
        if (voter.getAge() < MIN_VOTING_AGE) {
            throw new InvalidElectionOperationException(
                    "Voter must be at least " + MIN_VOTING_AGE + " years old to register.");
        }
        if (!isValidAadharFormat(voter.getAadharNumber())) {
            throw new InvalidElectionOperationException(
                    "Aadhar number must be exactly 12 digits.");
        }
        if (voterRegistry.containsKey(voter.getVoterId())) {
            throw new InvalidElectionOperationException(
                    "Voter ID '" + voter.getVoterId() + "' is already registered.");
        }
        if (aadharRegistry.contains(voter.getAadharNumber())) {
            throw new InvalidElectionOperationException(
                    "This Aadhar number is already linked to another voter. One Aadhar can register only once.");
        }
        voterRegistry.put(voter.getVoterId(), voter);
        aadharRegistry.add(voter.getAadharNumber());
        log("Registered voter: " + voter.getVoterId() + " (" + voter.getName() + ")");
    }

    public void registerAdmin(Admin admin) throws InvalidElectionOperationException {
        if (adminRegistry.containsKey(admin.getUsername())) {
            throw new InvalidElectionOperationException(
                    "Admin username '" + admin.getUsername() + "' is already taken.");
        }
        adminRegistry.put(admin.getUsername(), admin);
        log("Registered admin: " + admin.getUsername() + " (" + admin.getName() + ")");
    }

    public void registerParty(Party party) throws InvalidElectionOperationException {
        if (findPartyByNameIgnoreCase(party.getName()) != null) {
            throw new InvalidElectionOperationException(
                    "Party '" + party.getName() + "' already exists.");
        }
        partyRegistry.put(party.getName(), party);
        log("Registered party: " + party.getName());
    }

    /**
     * Looks up a party by name, ignoring case, so that "unity party",
     * "Unity Party" and "UNITY PARTY" are all treated as the same party.
     * Returns null if no party matches.
     */
    public Party findPartyByNameIgnoreCase(String name) {
        if (name == null) return null;
        for (Party p : partyRegistry.values()) {
            if (p.getName().equalsIgnoreCase(name.trim())) {
                return p;
            }
        }
        return null;
    }

    public void registerCandidate(Candidate candidate) throws InvalidElectionOperationException {
        if (candidate.getAge() < MIN_VOTING_AGE) {
            throw new InvalidElectionOperationException(
                    "Candidate must be at least " + MIN_VOTING_AGE + " years old to contest.");
        }
        if (candidateRegistry.containsKey(candidate.getId())) {
            throw new InvalidElectionOperationException(
                    "Candidate ID '" + candidate.getId() + "' already exists.");
        }
        Party party = findPartyByNameIgnoreCase(candidate.getPartyName());
        if (party == null) {
            throw new InvalidElectionOperationException(
                    "Party '" + candidate.getPartyName() + "' does not exist. Register the party first.");
        }
        String key = partyConstituencyKey(candidate.getPartyName(), candidate.getConstituency());
        if (partyConstituencyRegistry.contains(key)) {
            throw new InvalidElectionOperationException(
                    "Party '" + candidate.getPartyName() + "' already has a candidate (head) for constituency '"
                            + candidate.getConstituency() + "'. Each party may field only one candidate per constituency.");
        }
        candidateRegistry.put(candidate.getId(), candidate);
        party.addCandidate(candidate);
        partyConstituencyRegistry.add(key);
        log("Registered candidate: " + candidate.getId() + " (" + candidate.getName() + ") - "
                + candidate.getPartyName() + " [" + candidate.getConstituency() + "]");
    }

    private String partyConstituencyKey(String partyName, String constituency) {
        return partyName.trim().toLowerCase() + "|" + constituency.trim().toLowerCase();
    }

    // ---------------------------------------------------------------
    // Voting
    // ---------------------------------------------------------------

    public void castVote(String voterId, String candidateId)
            throws VoterNotFoundException, CandidateNotFoundException, DuplicateVoteException, InvalidElectionOperationException {

        Voter voter = voterRegistry.get(voterId);
        if (voter == null) {
            throw new VoterNotFoundException("No voter found with ID: " + voterId);
        }

        Candidate candidate = candidateRegistry.get(candidateId);
        if (candidate == null) {
            throw new CandidateNotFoundException("No candidate found with ID: " + candidateId);
        }

        if (votedVoterIds.contains(voterId)) {
            throw new DuplicateVoteException("Voter '" + voterId + "' has already cast a vote.");
        }

        if (!voter.getConstituency().equalsIgnoreCase(candidate.getConstituency())) {
            throw new InvalidElectionOperationException(
                    "You can only vote for candidates in your own constituency (" + voter.getConstituency() + ").");
        }

        if (isConstituencyDeclared(voter.getConstituency())) {
            throw new InvalidElectionOperationException(
                    "Voting is closed for constituency '" + voter.getConstituency()
                            + "' - the winner has already been declared.");
        }

        candidate.incrementVote();
        voter.markAsVoted();
        votedVoterIds.add(voterId);
        log("Vote cast: Voter " + voterId + " -> Candidate " + candidateId);
    }

    // ---------------------------------------------------------------
    // Authentication / Login
    // ---------------------------------------------------------------

    /**
     * Validates admin login credentials.
     * Deliberately uses the same error message whether the username doesn't
     * exist or the password is wrong, so a bad actor can't tell which part
     * of the login was incorrect.
     */
    public Admin loginAdmin(String username, String password) throws InvalidCredentialsException {
        Admin admin = adminRegistry.get(username);
        if (admin == null || !admin.checkPassword(password)) {
            throw new InvalidCredentialsException("Invalid admin username or password.");
        }
        log("Admin login: " + username);
        return admin;
    }

    /** Validates voter login credentials (same not-found-vs-wrong-password protection as above). */
    public Voter loginVoter(String voterId, String password) throws InvalidCredentialsException {
        Voter voter = voterRegistry.get(voterId);
        if (voter == null || !voter.checkPassword(password)) {
            throw new InvalidCredentialsException("Invalid voter ID or password.");
        }
        log("Voter login: " + voterId);
        return voter;
    }

    /**
     * Lets a logged-in voter change their own password. The current password
     * must be supplied and verified first so a stray unlocked session can't
     * be hijacked into a password change.
     */
    public void changeVoterPassword(String voterId, String currentPassword, String newPassword)
            throws VoterNotFoundException, InvalidCredentialsException {
        Voter voter = voterRegistry.get(voterId);
        if (voter == null) {
            throw new VoterNotFoundException("No voter found with ID: " + voterId);
        }
        if (!voter.checkPassword(currentPassword)) {
            throw new InvalidCredentialsException("Current password is incorrect.");
        }
        voter.changePassword(newPassword);
        log("Voter changed password: " + voterId);
    }

    /**
     * Lets a logged-in admin change their own password. The current password
     * must be supplied and verified first, same protection as voter password
     * changes.
     */
    public void changeAdminPassword(String username, String currentPassword, String newPassword)
            throws InvalidCredentialsException {
        Admin admin = adminRegistry.get(username);
        if (admin == null || !admin.checkPassword(currentPassword)) {
            throw new InvalidCredentialsException("Current password is incorrect.");
        }
        admin.changePassword(newPassword);
        log("Admin changed password: " + username);
    }

    /**
     * Recovers a voter's ID and password after they've been verified by
     * Aadhar number - used when a voter can't remember their ID/password.
     * Simulation-only: a real system would reset the password rather than
     * reveal it.
     */
    public Voter recoverVoterCredentials(String aadharNumber) throws VoterNotFoundException {
        for (Voter v : voterRegistry.values()) {
            if (v.getAadharNumber().equals(aadharNumber)) {
                log("Voter credential recovery via Aadhar: " + v.getVoterId());
                return v;
            }
        }
        throw new VoterNotFoundException("No voter is registered with that Aadhar number.");
    }

    // ---------------------------------------------------------------
    // Queries / Reporting
    // ---------------------------------------------------------------

    public Collection<Voter> getAllVoters() {
        return voterRegistry.values();
    }

    public Collection<Candidate> getAllCandidates() {
        return candidateRegistry.values();
    }

    public Collection<Party> getAllPartiesSorted() {
        return partyRegistry.values(); // TreeMap keeps these alphabetically sorted
    }

    public Voter findVoter(String voterId) throws VoterNotFoundException {
        Voter v = voterRegistry.get(voterId);
        if (v == null) {
            throw new VoterNotFoundException("No voter found with ID: " + voterId);
        }
        return v;
    }

    public Candidate findCandidate(String candidateId) throws CandidateNotFoundException {
        Candidate c = candidateRegistry.get(candidateId);
        if (c == null) {
            throw new CandidateNotFoundException("No candidate found with ID: " + candidateId);
        }
        return c;
    }

    /**
     * Builds a ranked leaderboard (highest votes first) using a PriorityQueue
     * as a max-heap, then drains it into an ordered list.
     */
    public List<Candidate> getLeaderboard() {
        PriorityQueue<Candidate> heap = new PriorityQueue<>(candidateRegistry.values());
        List<Candidate> ranked = new ArrayList<>();
        while (!heap.isEmpty()) {
            ranked.add(heap.poll());
        }
        return ranked;
    }

    /** Same as getLeaderboard(), but scoped to a single constituency. */
    public List<Candidate> getConstituencyLeaderboard(String constituency) {
        PriorityQueue<Candidate> heap = new PriorityQueue<>();
        for (Candidate c : candidateRegistry.values()) {
            if (c.getConstituency().equalsIgnoreCase(constituency)) {
                heap.add(c);
            }
        }
        List<Candidate> ranked = new ArrayList<>();
        while (!heap.isEmpty()) {
            ranked.add(heap.poll());
        }
        return ranked;
    }

    /** All candidates contesting in a given constituency, in registration order. */
    public List<Candidate> getCandidatesInConstituency(String constituency) {
        List<Candidate> list = new ArrayList<>();
        for (Candidate c : candidateRegistry.values()) {
            if (c.getConstituency().equalsIgnoreCase(constituency)) {
                list.add(c);
            }
        }
        return list;
    }

    /** Distinct, alphabetically-sorted list of every constituency that has at least one candidate. */
    public List<String> getAllConstituencies() {
        Set<String> set = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Candidate c : candidateRegistry.values()) {
            set.add(c.getConstituency());
        }
        return new ArrayList<>(set);
    }

    public boolean isConstituencyDeclared(String constituency) {
        return constituency != null && declaredConstituencies.contains(constituency.trim().toLowerCase());
    }

    /**
     * Declares the winner for a single constituency (highest votes among
     * candidates contesting there), then locks further voting in that
     * constituency. Validates that the constituency has candidates, that
     * votes have actually been cast there, and that the top spot isn't tied.
     */
    public Candidate getWinnerForConstituency(String constituency) throws InvalidElectionOperationException {
        List<Candidate> ranked = getConstituencyLeaderboard(constituency);
        if (ranked.isEmpty()) {
            throw new InvalidElectionOperationException(
                    "No candidates registered in constituency '" + constituency + "'.");
        }
        int totalVotesInConstituency = 0;
        for (Candidate c : ranked) {
            totalVotesInConstituency += c.getVoteCount();
        }
        if (totalVotesInConstituency == 0) {
            throw new InvalidElectionOperationException(
                    "No votes have been cast yet in constituency '" + constituency + "'. Winner cannot be declared.");
        }
        Candidate top = ranked.get(0);
        if (ranked.size() > 1 && ranked.get(1).getVoteCount() == top.getVoteCount()) {
            StringBuilder tied = new StringBuilder();
            for (Candidate c : ranked) {
                if (c.getVoteCount() == top.getVoteCount()) {
                    if (tied.length() > 0) tied.append(", ");
                    tied.append(c.getName()).append(" (").append(c.getPartyName()).append(")");
                }
            }
            throw new InvalidElectionOperationException(
                    "Constituency '" + constituency + "' is tied between: " + tied + " with " + top.getVoteCount()
                            + " vote(s) each. Winner cannot be declared until the tie is broken.");
        }
        declaredConstituencies.add(constituency.trim().toLowerCase());
        log("Winner declared for constituency '" + constituency + "': " + top.getName()
                + " (" + top.getPartyName() + ") with " + top.getVoteCount()
                + " vote(s). Voting is now closed for this constituency.");
        return top;
    }

    public int totalVotesCast() {
        return votedVoterIds.size();
    }

    public double voterTurnoutPercentage() {
        if (voterRegistry.isEmpty()) return 0.0;
        return (votedVoterIds.size() * 100.0) / voterRegistry.size();
    }

    public List<String> getAuditLog() {
        return auditLog;
    }

    private void log(String entry) {
        auditLog.add("[" + (auditLog.size() + 1) + "] " + entry);
    }
}
