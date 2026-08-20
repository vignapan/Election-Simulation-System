import model.Admin;
import model.Candidate;
import model.Party;
import model.Voter;
import exception.CandidateNotFoundException;
import exception.DuplicateVoteException;
import exception.InvalidCredentialsException;
import exception.InvalidElectionOperationException;
import exception.VoterNotFoundException;
import service.ElectionManager;
import util.ConsoleColors;
import util.Validator;

import java.util.Collection;
import java.util.List;
import java.util.Scanner;

/**
 * Console entry point for the Election Simulation System.
 * Starts at a login screen and routes the user into either the
 * Admin Menu or the Voter Menu based on who logs in.
 */
public class Main {

    private static final ElectionManager manager = new ElectionManager();
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println(ConsoleColors.header("========================================="));
        System.out.println(ConsoleColors.header("   	ELECTION SIMULATION SYSTEM   "));
        System.out.println(ConsoleColors.header("========================================="));

        seedSampleData();

        boolean running = true;
        while (running) {
            printLoginMenu();
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1": adminLogin(); break;
                case "2": voterSelfRegister(); break;
                case "3": voterLogin(); break;
                case "0":
                    running = false;
                    System.out.println(ConsoleColors.info("Exiting Election Simulation System. Goodbye!"));
                    break;
                default:
                    System.out.println(ConsoleColors.error(">> Invalid choice, please try again."));
            }
        }
        sc.close();
    }

    // =================================================================
    // LOGIN SCREEN
    // =================================================================

    private static void printLoginMenu() {
        System.out.println(ConsoleColors.header("\n------------- LOGIN -------------"));
        System.out.println("1. Admin Login");
        System.out.println("2. Register as a New Voter");
        System.out.println("3. Voter Login");
        System.out.println("0. Exit");
        System.out.print(ConsoleColors.prompt("Enter choice: "));
    }

    private static void adminLogin() {
        System.out.print(ConsoleColors.prompt("Admin username: "));
        String username = sc.nextLine().trim();
        System.out.print(ConsoleColors.prompt("Password: "));
        String password = sc.nextLine().trim();
        try {
            Admin admin = manager.loginAdmin(username, password);
            System.out.println(ConsoleColors.success(">> Welcome, " + admin.getName() + "!"));
            adminMenu(admin);
        } catch (InvalidCredentialsException e) {
            System.out.println(ConsoleColors.error(">> " + e.getMessage()));
        }
    }

    private static void voterLogin() {
        System.out.print(ConsoleColors.prompt("Voter ID: "));
        String voterId = sc.nextLine().trim();
        System.out.print(ConsoleColors.prompt("Password: "));
        String password = sc.nextLine().trim();
        try {
            Voter voter = manager.loginVoter(voterId, password);
            System.out.println(ConsoleColors.success(">> Welcome, " + voter.getName() + "!"));
            voterMenu(voter);
        } catch (InvalidCredentialsException e) {
            System.out.println(ConsoleColors.error(">> " + e.getMessage()));
            offerVoterCredentialRecovery();
        }
    }

    /**
     * After a failed voter login, offers to recover the ID/password once the
     * voter proves their identity with their registered Aadhar number.
     */
    private static void offerVoterCredentialRecovery() {
        System.out.print(ConsoleColors.prompt("Forgot your ID or password? Verify with Aadhar to recover them (y/n): "));
        String choice = sc.nextLine().trim();
        if (!choice.equalsIgnoreCase("y")) {
            return;
        }
        String aadhar = readAadhar("Enter your registered Aadhar number (12 digits): ");
        try {
            Voter voter = manager.recoverVoterCredentials(aadhar);
            System.out.println(ConsoleColors.success(">> Identity verified. Here are your login details:"));
            System.out.println(ConsoleColors.info("   Voter ID : " + voter.getVoterId()));
            System.out.println(ConsoleColors.info("   Password : " + voter.getPasswordForRecovery()));
        } catch (VoterNotFoundException e) {
            System.out.println(ConsoleColors.error(">> Error: " + e.getMessage()));
        }
    }

    private static void voterSelfRegister() {
        String name = readName("Your name: ");
        int age = readAge("Your age: ");
        String gender = readGender("Gender:");
        String phone = readPhoneNumber("Phone number (10 digits): ");
        String constituency = readConstituency("Your constituency: ");
        String aadhar = readAadhar("Aadhar number (12 digits): ");
        String password = readPassword("Choose a password: ");
        String id = manager.generateVoterId();
        try {
            manager.registerVoter(new Voter(id, name, age, password, phone, gender, constituency, aadhar));
            System.out.println(ConsoleColors.success(">> Registered successfully! Your Voter ID is: " + id));
            System.out.println(ConsoleColors.warning(">> Please save this ID - you'll need it to log in with option 3."));
        } catch (InvalidElectionOperationException e) {
            System.out.println(ConsoleColors.error(">> Error: " + e.getMessage()));
        }
    }

    // =================================================================
    // ADMIN MENU
    // =================================================================

    private static void adminMenu(Admin admin) {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println(ConsoleColors.header("\n------------- ADMIN MENU -------------"));
            System.out.println(" 1. Register Party");
            System.out.println(" 2. Register Candidate");
            System.out.println(" 3. Register Voter");
            System.out.println(" 4. View All Candidates");
            System.out.println(" 5. View All Voters");
            System.out.println(" 6. View Parties ");
            System.out.println(" 7. View Leaderboard ");
            System.out.println(" 8. Declare Winner ");
            System.out.println(" 9. Voter Turnout");
            System.out.println("10. View Audit Log");
            System.out.println("11. Change My Password");
            System.out.println(" 0. Logout");
            System.out.print(ConsoleColors.prompt("Enter choice: "));
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1": registerParty(); break;
                case "2": registerCandidate(); break;
                case "3": registerVoterByAdmin(); break;
                case "4": viewAllCandidates(); break;
                case "5": viewAllVoters(); break;
                case "6": viewPartiesSorted(); break;
                case "7": viewLeaderboard(); break;
                case "8": declareWinnerMenu(); break;
                case "9": viewTurnout(); break;
                case "10": viewAuditLog(); break;
                case "11": changeAdminPassword(admin); break;
                case "0":
                    loggedIn = false;
                    System.out.println(ConsoleColors.success(">> Logged out. Goodbye, " + admin.getName() + "."));
                    break;
                default:
                    System.out.println(ConsoleColors.error(">> Invalid choice, please try again."));
            }
        }
    }

    // =================================================================
    // VOTER MENU
    // =================================================================

    private static void voterMenu(Voter voter) {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println(ConsoleColors.header("\n------------- VOTER MENU (" + voter.getName() + ") -------------"));
            System.out.println("1. View Candidates in My Constituency");
            System.out.println("2. Cast Vote");
            System.out.println("3. View My Profile");
            System.out.println("0. Logout");
            System.out.print(ConsoleColors.prompt("Enter choice: "));
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1": viewMyConstituencyCandidates(voter); break;
                case "2": castVote(voter); break;
                case "3": viewMyProfile(voter); break;
                case "0":
                    loggedIn = false;
                    System.out.println(ConsoleColors.success(">> Logged out. Goodbye, " + voter.getName() + "."));
                    break;
                default:
                    System.out.println(ConsoleColors.error(">> Invalid choice, please try again."));
            }
        }
    }

    // =================================================================
    // SHARED ACTIONS
    // =================================================================

    private static void registerParty() {
        String name = readPartyName("Party name: ");
        String symbol = readPartySymbol("Party symbol: ");
        try {
            manager.registerParty(new Party(name, symbol));
            System.out.println(ConsoleColors.success(">> Party registered successfully."));
        } catch (InvalidElectionOperationException e) {
            System.out.println(ConsoleColors.error(">> Error: " + e.getMessage()));
        }
    }

    private static void registerCandidate() {
        Collection<Party> parties = manager.getAllPartiesSorted();
        if (parties.isEmpty()) {
            System.out.println(ConsoleColors.error(">> No parties registered yet. Register a party first (option 1)."));
            return;
        }
        String name = readName("Candidate name: ");
        int age = readAge("Candidate age: ");
        String gender = readGender("Gender:");
        String phone = readPhoneNumber("Candidate phone number (10 digits): ");
        String constituency = readConstituency("Candidate constituency: ");
        String party = readExistingPartyName("Party name: ", parties);
        String id = manager.generateCandidateId();
        try {
            manager.registerCandidate(new Candidate(id, name, age, phone, gender, constituency, party));
            System.out.println(ConsoleColors.success(">> Candidate registered successfully. Assigned Candidate ID: " + id));
        } catch (InvalidElectionOperationException e) {
            System.out.println(ConsoleColors.error(">> Error: " + e.getMessage()));
        }
    }

    private static void registerVoterByAdmin() {
        String name = readName("Voter name: ");
        int age = readAge("Voter age: ");
        String gender = readGender("Gender:");
        String phone = readPhoneNumber("Voter phone number (10 digits): ");
        String constituency = readConstituency("Voter constituency: ");
        String aadhar = readAadhar("Voter Aadhar number (12 digits): ");
        String password = readPassword("Set a password for this voter: ");
        String id = manager.generateVoterId();
        try {
            manager.registerVoter(new Voter(id, name, age, password, phone, gender, constituency, aadhar));
            System.out.println(ConsoleColors.success(">> Voter registered successfully. Assigned Voter ID: " + id));
        } catch (InvalidElectionOperationException e) {
            System.out.println(ConsoleColors.error(">> Error: " + e.getMessage()));
        }
    }

    /** Shows the voter's profile and offers the option to change their password. */
    private static void viewMyProfile(Voter voter) {
        voter.displayInfo();
        System.out.print(ConsoleColors.prompt("Change your password? (y/n): "));
        String choice = sc.nextLine().trim();
        if (!choice.equalsIgnoreCase("y")) {
            return;
        }
        System.out.print(ConsoleColors.prompt("Current password: "));
        String current = sc.nextLine().trim();
        String newPassword = readPassword("New password: ");
        try {
            manager.changeVoterPassword(voter.getVoterId(), current, newPassword);
            System.out.println(ConsoleColors.success(">> Password changed successfully."));
        } catch (VoterNotFoundException | InvalidCredentialsException e) {
            System.out.println(ConsoleColors.error(">> Error: " + e.getMessage()));
        }
    }

    /** Lets a logged-in admin change their own password after re-entering the current one. */
    private static void changeAdminPassword(Admin admin) {
        System.out.print(ConsoleColors.prompt("Current password: "));
        String current = sc.nextLine().trim();
        String newPassword = readPassword("New password: ");
        try {
            manager.changeAdminPassword(admin.getUsername(), current, newPassword);
            System.out.println(ConsoleColors.success(">> Password changed successfully."));
        } catch (InvalidCredentialsException e) {
            System.out.println(ConsoleColors.error(">> Error: " + e.getMessage()));
        }
    }

    /**
     * Shows only the candidates contesting in the voter's own constituency,
     * then lets them vote for one of them. Blocked entirely if the winner
     * has already been declared for that constituency.
     */
    private static void castVote(Voter voter) {
        if (manager.isConstituencyDeclared(voter.getConstituency())) {
            System.out.println(ConsoleColors.error(
                    ">> Voting is closed for your constituency (" + voter.getConstituency()
                            + ") - the winner has already been declared."));
            return;
        }
        List<Candidate> local = manager.getCandidatesInConstituency(voter.getConstituency());
        if (local.isEmpty()) {
            System.out.println(ConsoleColors.warning(">> No candidates registered in your constituency yet."));
            return;
        }
        System.out.println(ConsoleColors.header("\nCandidates in your constituency (" + voter.getConstituency() + "):"));
        System.out.println(ConsoleColors.header("ID         Name                 Party"));
        System.out.println("--------------------------------------------------");
        for (Candidate c : local) {
            System.out.printf("%-10s %-20s %-15s%n", c.getId(), c.getName(), c.getPartyName());
        }
        System.out.print(ConsoleColors.prompt("Candidate ID to vote for: "));
        String candidateId = sc.nextLine().trim();
        try {
            manager.castVote(voter.getVoterId(), candidateId);
            System.out.println(ConsoleColors.success(">> Vote cast successfully. Thank you for voting!"));
        } catch (VoterNotFoundException | CandidateNotFoundException | DuplicateVoteException
                | InvalidElectionOperationException e) {
            System.out.println(ConsoleColors.error(">> Error: " + e.getMessage()));
        }
    }

    private static void viewAllCandidates() {
        Collection<Candidate> candidates = manager.getAllCandidates();
        if (candidates.isEmpty()) {
            System.out.println(ConsoleColors.warning(">> No candidates registered yet."));
            return;
        }
        System.out.println(ConsoleColors.header("\nID         Name                 Gender   Phone        Constituency    Party           Votes"));
        System.out.println("---------------------------------------------------------------------------------------------");
        for (Candidate c : candidates) {
            System.out.println(c);
        }
    }

    /** Voter-facing candidate list, filtered to the voter's own constituency - deliberately omits vote counts. */
    private static void viewMyConstituencyCandidates(Voter voter) {
        List<Candidate> candidates = manager.getCandidatesInConstituency(voter.getConstituency());
        if (candidates.isEmpty()) {
            System.out.println(ConsoleColors.warning(">> No candidates registered in your constituency yet."));
            return;
        }
        System.out.println(ConsoleColors.header("\nCandidates in " + voter.getConstituency() + ":"));
        System.out.println(ConsoleColors.header("ID         Name                 Party"));
        System.out.println("--------------------------------------------------");
        for (Candidate c : candidates) {
            System.out.printf("%-10s %-20s %-15s%n", c.getId(), c.getName(), c.getPartyName());
        }
    }

    private static void viewAllVoters() {
        Collection<Voter> voters = manager.getAllVoters();
        if (voters.isEmpty()) {
            System.out.println(ConsoleColors.warning(">> No voters registered yet."));
            return;
        }
        System.out.println(ConsoleColors.header("\nID         Name                 Age   Gender   Phone        Constituency    Voted"));
        System.out.println("---------------------------------------------------------------------------------------");
        for (Voter v : voters) {
            System.out.println(v);
        }
    }

    private static void viewPartiesSorted() {
        Collection<Party> parties = manager.getAllPartiesSorted();
        if (parties.isEmpty()) {
            System.out.println(ConsoleColors.warning(">> No parties registered yet."));
            return;
        }
        System.out.println(ConsoleColors.info("\n -------Parties-------"));
	System.out.println();
        for (Party p : parties) {
            System.out.println(p);
        }
    }

    /** Leaderboard grouped by constituency, since winners are now declared per-constituency. */
    private static void viewLeaderboard() {
        List<String> constituencies = manager.getAllConstituencies();
        if (constituencies.isEmpty()) {
            System.out.println(ConsoleColors.warning(">> No candidates registered yet."));
            return;
        }
        for (String constituency : constituencies) {
            List<Candidate> ranked = manager.getConstituencyLeaderboard(constituency);
            String tag = manager.isConstituencyDeclared(constituency) ? "  [WINNER DECLARED]" : "";
            System.out.println(ConsoleColors.header("\n=== " + constituency + tag + " ==="));
            System.out.println("Rank  Name                 Party           Votes");
            System.out.println("---------------------------------------------------");
            int rank = 1;
            for (Candidate c : ranked) {
                System.out.printf("%-5d %-20s %-15s %-5d%n", rank++, c.getName(), c.getPartyName(), c.getVoteCount());
            }
        }
    }

    /** Lets the admin pick one constituency (or ALL) to declare a winner for. */
    private static void declareWinnerMenu() {
        List<String> constituencies = manager.getAllConstituencies();
        if (constituencies.isEmpty()) {
            System.out.println(ConsoleColors.warning(">> No candidates registered yet."));
            return;
        }
        System.out.println(ConsoleColors.info(">> Constituencies with candidates:"));
        for (String c : constituencies) {
            System.out.println("   - " + c + (manager.isConstituencyDeclared(c) ? "  [WINNER DECLARED]" : ""));
        }
        System.out.print(ConsoleColors.prompt("Enter a constituency to declare its winner (or type ALL): "));
        String input = sc.nextLine().trim();
        if (input.equalsIgnoreCase("ALL")) {
            for (String c : constituencies) {
                declareWinnerFor(c);
            }
        } else {
            declareWinnerFor(input);
        }
    }

    private static void declareWinnerFor(String constituency) {
        try {
            Candidate winner = manager.getWinnerForConstituency(constituency);
            System.out.println(ConsoleColors.success("\n>> Winner declared for constituency '" + constituency + "':"));
            winner.displayInfo();
            System.out.println(ConsoleColors.warning(">> Voting is now closed for this constituency."));
        } catch (InvalidElectionOperationException e) {
            System.out.println(ConsoleColors.error(">> " + constituency + ": " + e.getMessage()));
        }
    }

    private static void viewTurnout() {
        System.out.println(ConsoleColors.info(String.format(">> Total votes cast: %d", manager.totalVotesCast())));
        System.out.println(ConsoleColors.info(String.format(">> Voter turnout: %.2f%%", manager.voterTurnoutPercentage())));
    }

    private static void viewAuditLog() {
        List<String> logEntries = manager.getAuditLog();
        if (logEntries.isEmpty()) {
            System.out.println(ConsoleColors.warning(">> No activity yet."));
            return;
        }
        System.out.println(ConsoleColors.header("\n--- Audit Log ---"));
        for (String entry : logEntries) {
            System.out.println(entry);
        }
    }

    /** Keeps asking until the input is a whole number in the valid age range (18-104). */
    private static int readAge(String prompt) {
        while (true) {
            System.out.print(ConsoleColors.prompt(prompt));
            String input = sc.nextLine().trim();
            int age;
            try {
                age = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println(ConsoleColors.error(">> Please enter a valid whole number."));
                continue;
            }
            if (!Validator.isValidAge(age)) {
                System.out.println(ConsoleColors.error(">> Invalid age. " + Validator.ageRuleHint()));
                continue;
            }
            return age;
        }
    }

    /** Keeps asking until the input contains letters only (no digits or symbols). */
    private static String readName(String prompt) {
        while (true) {
            System.out.print(ConsoleColors.prompt(prompt));
            String input = sc.nextLine().trim();
            if (!Validator.isValidName(input)) {
                System.out.println(ConsoleColors.error(">> Invalid name. " + Validator.nameRuleHint()));
                continue;
            }
            return input;
        }
    }

    /** Menu-driven gender selection - avoids free-text typos, always returns Male/Female/Other. */
    private static String readGender(String prompt) {
        System.out.println(ConsoleColors.prompt(prompt));
        System.out.println("   1. Male");
        System.out.println("   2. Female");
        System.out.println("   3. Other");
        while (true) {
            System.out.print(ConsoleColors.prompt("Enter choice (1-3): "));
            String input = sc.nextLine().trim();
            switch (input) {
                case "1": return "Male";
                case "2": return "Female";
                case "3": return "Other";
                default:
                    System.out.println(ConsoleColors.error(">> Invalid choice. Please enter 1, 2, or 3."));
            }
        }
    }

    /** Keeps asking until the password is at least 6 chars and mixes upper/lower/digit. */
    private static String readPassword(String prompt) {
        while (true) {
            System.out.print(ConsoleColors.prompt(prompt));
            String input = sc.nextLine().trim();
            if (!Validator.isValidPassword(input)) {
                System.out.println(ConsoleColors.error(">> Invalid password. " + Validator.passwordRuleHint()));
                continue;
            }
            return input;
        }
    }

    /** Keeps asking until the party name contains letters only (e.g. "Unity Party"). */
    private static String readPartyName(String prompt) {
        while (true) {
            System.out.print(ConsoleColors.prompt(prompt));
            String input = sc.nextLine().trim();
            if (!Validator.isValidPartyName(input)) {
                System.out.println(ConsoleColors.error(">> Invalid party name. " + Validator.nameRuleHint()));
                continue;
            }
            return input;
        }
    }

    /** Keeps asking until the party symbol contains letters only (no digits). */
    private static String readPartySymbol(String prompt) {
        while (true) {
            System.out.print(ConsoleColors.prompt(prompt));
            String input = sc.nextLine().trim();
            if (!Validator.isValidPartySymbol(input)) {
                System.out.println(ConsoleColors.error(">> Invalid symbol. " + Validator.symbolRuleHint()));
                continue;
            }
            return input;
        }
    }

    /** Keeps asking until the constituency name contains letters only (e.g. "Guntur"). */
    private static String readConstituency(String prompt) {
        while (true) {
            System.out.print(ConsoleColors.prompt(prompt));
            String input = sc.nextLine().trim();
            if (!Validator.isValidConstituencyName(input)) {
                System.out.println(ConsoleColors.error(">> Invalid constituency. " + Validator.constituencyRuleHint()));
                continue;
            }
            return input;
        }
    }

    /**
     * Shows the currently registered parties and keeps asking until the admin
     * types a name that exactly matches one of them (case-insensitive), so a
     * candidate can never be attached to a misspelled/non-existent party.
     */
    private static String readExistingPartyName(String prompt, Collection<Party> parties) {
        System.out.println(ConsoleColors.info(">> Registered parties:"));
        for (Party p : parties) {
            System.out.println("   - " + p.getName());
        }
        while (true) {
            System.out.print(ConsoleColors.prompt(prompt));
            String input = sc.nextLine().trim();
            for (Party p : parties) {
                if (p.getName().equalsIgnoreCase(input)) {
                    return p.getName();
                }
            }
            System.out.println(ConsoleColors.error(">> No party matches '" + input + "'. Please type the exact party name shown above."));
        }
    }

    /** Keeps asking until the input is exactly 12 digits, like a real Aadhar number. */
    private static String readAadhar(String prompt) {
        while (true) {
            System.out.print(ConsoleColors.prompt(prompt));
            String input = sc.nextLine().trim();
            if (input.matches("\\d{12}")) {
                return input;
            }
            System.out.println(ConsoleColors.error(">> Invalid Aadhar number. It must be exactly 12 digits."));
        }
    }

    /** Keeps asking until the input is a valid 10-digit phone number (starts 6-9). */
    private static String readPhoneNumber(String prompt) {
        while (true) {
            System.out.print(ConsoleColors.prompt(prompt));
            String input = sc.nextLine().trim();
            if (!Validator.isValidPhoneNumber(input)) {
                System.out.println(ConsoleColors.error(">> Invalid phone number. " + Validator.phoneRuleHint()));
                continue;
            }
            return input;
        }
    }

    // =================================================================
    // Sample data so the demo has content immediately
    // =================================================================
    private static void seedSampleData() {
        try {
            manager.registerAdmin(new Admin("admin", "Election Officer", 40, "admin123"));

            manager.registerParty(new Party("Tdp", "Cycle"));
            manager.registerParty(new Party("Bjp", "Lotus"));

            manager.registerCandidate(new Candidate(manager.generateCandidateId(), "Chandrababu", 45, "9876543210", "Male", "Guntur", "Tdp"));
            manager.registerCandidate(new Candidate(manager.generateCandidateId(), "Modi", 50, "9123456780", "Male", "Varanasi", "Bjp"));

            manager.registerVoter(new Voter(manager.generateVoterId(), "Virat kohli", 29, "Pass123", "9988776655", "Male", "Varanasi", "111122223333"));
            manager.registerVoter(new Voter(manager.generateVoterId(), "Rohit Sharma", 34, "Pass456", "9871234560", "Male", "Guntur", "444455556666"));
        } catch (InvalidElectionOperationException e) {
            // Should not happen on a fresh registry; ignore silently for the demo seed.
        }
    }
}
