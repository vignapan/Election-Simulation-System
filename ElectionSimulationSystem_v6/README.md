# Election Simulation System (Console, Java)

A menu-driven console application simulating a constituency-based voting
election, with separate Admin and Voter login, built with core OOP
principles and the Java Collections Framework.

## How to Build & Run

```bash
# From the project root:
javac -d bin src/model/*.java src/exception/*.java src/service/*.java src/util/*.java src/Main.java
java -cp bin Main
```

### Default login credentials (seeded automatically)

| Role  | ID/Username   | Password  | Constituency |
|-------|---------------|-----------|--------------|
| Admin | admin         | admin123  | -            |
| Voter | Virat kohli   | Pass123   | Varanasi     |
| Voter | Rohit Sharma  | Pass456   | Guntur       |

Voter and Candidate IDs are always randomly generated 4-digit numbers
(never fixed values like "V1" or "C1"), so the two seeded voters' actual
IDs are shown by logging in as admin and choosing "5. View All Voters".

New voters can also self-register from the login screen (option 2).

## Project Structure

```
src/
├── Main.java                  Login screen + Admin Menu + Voter Menu
├── model/
│   ├── Person.java             abstract base class (ABSTRACTION)
│   ├── Admin.java               extends Person, has login credentials
│   ├── Voter.java               extends Person - now carries gender + constituency
│   ├── Candidate.java           extends Person, implements Comparable - now carries gender + constituency
│   └── Party.java               holds a List<Candidate>
├── exception/
│   ├── DuplicateVoteException.java
│   ├── VoterNotFoundException.java
│   ├── CandidateNotFoundException.java
│   ├── InvalidElectionOperationException.java
│   └── InvalidCredentialsException.java   bad login attempts
├── service/
│   └── ElectionManager.java     core engine (all Collections usage lives here)
└── util/
    ├── ConsoleColors.java        ANSI color helpers for console output
    └── Validator.java            central input-validation rules (name/age/password/party/phone/constituency)
```

## Constituency Rules (NEW)

This is now a constituency-based election, similar to a real general
election:

- **Every voter and candidate registers with a constituency** (a letters-only
  place name, e.g. "Guntur").
- **One party can field only one candidate per constituency** — that
  candidate is effectively the party's "head" for that constituency.
  Registering a second candidate for the same party in the same
  constituency is rejected.
- **Voters only ever see and vote for candidates in their own
  constituency.** The Voter Menu's candidate list and the Cast Vote screen
  are both filtered this way, and the server-side `castVote()` check
  also rejects a vote if the voter's and candidate's constituencies
  don't match — even if the candidate ID somehow came from elsewhere.
- **Winners are declared per constituency**, not one single national
  winner. Admin Menu → "8. Declare Winner (by Constituency)" lists every
  constituency that has candidates, and the admin picks one (or types
  `ALL` to declare every constituency at once).
- **Once a constituency's winner is declared, voting closes for that
  constituency** — any voter registered there is blocked from casting a
  vote afterward (`Voting is closed for your constituency ... the winner
  has already been declared.`). Other constituencies are unaffected and
  keep voting normally.
- The leaderboard (Admin Menu option 7) is grouped by constituency and
  tags any constituency that already has a declared winner.

## Input Validation

All registration screens (self-register, admin-registered voters,
candidates, parties) go through `util.Validator`:

| Field          | Rule |
|----------------|------|
| Name           | Letters only (single spaces between words), no digits/symbols |
| Age            | Whole number from 18 to 104 |
| Gender         | Chosen from a menu: Male / Female / Other (no free text) |
| Password       | At least 6 characters, must include an uppercase letter, a lowercase letter, and a digit |
| Phone number   | Exactly 10 digits, must start with 6-9 (collected for both voters and candidates) |
| Constituency   | Letters only, no digits/symbols (collected for both voters and candidates) |
| Party name     | Same letters-only rule as names |
| Party symbol   | Letters only, no digits |
| Voter/Candidate ID | Always a randomly generated 4-digit number — never typed in and never a fixed value like "V1"/"C1" |
| Candidate's party  | Must exactly match (case-insensitive) an already-registered party; the admin is shown the list of valid parties before typing |
| Candidate's party + constituency | Must be a unique combination — a party can't have two candidates in the same constituency |

Declaring a winner for a constituency is also validated:
- Blocked if that constituency has no registered candidates.
- Blocked if no votes have been cast yet in that constituency.
- Blocked (with the tied candidates listed) if the top vote count in that
  constituency is shared by more than one candidate.

### Password changes
- **Voters**: Voter Menu → "3. View My Profile" shows the profile, then
  offers to change the password (current password required).
- **Admins**: Admin Menu → "11. Change My Password" (current password required).

### Forgot ID / password (voter login)
If a voter's ID/password don't match at login, they're offered a
recovery step: enter the Aadhar number used at registration, and if it
matches a registered voter, their Voter ID and password are displayed.
This is simulation-only — a production system would force a password
reset rather than reveal the plaintext password.

## Login Flow

```
Login Screen
├── 1. Admin Login             -> Admin Menu  (manage parties/candidates/voters, reports, audit log, change password)
├── 2. Register as a New Voter -> self-service, then log in with option 3
└── 3. Voter Login             -> Voter Menu  (view local candidates, cast a vote, view own profile)
```

## Voter Menu

```
1. View Candidates in My Constituency   (ID, Name, Party only - filtered to the voter's own constituency, votes hidden)
2. Cast Vote                             (also filtered to the voter's own constituency; blocked once that constituency's winner is declared)
3. View My Profile                       (also offers to change your password)
0. Logout
```

"View Parties" is an admin-only report and is not shown to voters.

- Admins **cannot vote** — the Admin Menu has no "cast vote" option.
- Voters **cannot manage the election** — the Voter Menu has no registration/reporting options.
- A wrong username/ID or wrong password shows the same generic
  "Invalid ... or password" message, so a bad actor can't tell which
  part of the login was wrong. A failed voter login offers the
  Aadhar-verified recovery flow described above.

## OOP Concepts Used

| Concept        | Where |
|-----------------|-------|
| Abstraction     | `Person` is an abstract class with an abstract `displayInfo()` |
| Inheritance     | `Voter`, `Candidate`, and `Admin` all extend `Person` |
| Polymorphism    | `displayInfo()` overridden differently per subclass; `Candidate` overrides `compareTo()` |
| Encapsulation   | All fields are `private`/`protected`; passwords are never printed by `toString()`/`displayInfo()` — the one deliberate exception is the Aadhar-verified "forgot password" recovery screen, which is called out in the code as simulation-only |
| Custom Exceptions | 5 checked exceptions (including `InvalidCredentialsException` for login failures) |

## Collections Used

| Collection | Where | Why |
|---|---|---|
| `HashMap<String, Admin>` | admin registry | O(1) lookup by username during login |
| `HashMap<String, Voter>` | voter registry | O(1) lookup by voter ID |
| `LinkedHashMap<String, Candidate>` | candidate registry | O(1) lookup, keeps registration order |
| `TreeMap<String, Party>` | party registry | Auto-sorted alphabetically for reporting |
| `HashSet<String>` | voted-voter tracker | Fast "has this ID already voted" check |
| `HashSet<String>` | party+constituency registry | Enforces "one candidate per party per constituency" |
| `HashSet<String>` | declared-constituency tracker | Marks which constituencies have a declared winner and locks voting there |
| `ArrayList<String>` | audit log | Ordered, append-only history of actions |
| `ArrayList<Candidate>` | party's candidate list | Simple ordered collection per party |
| `PriorityQueue<Candidate>` | leaderboard generation | Max-heap ranks candidates by vote count, now scoped per constituency |
| `TreeSet<String>` | distinct constituency list | Alphabetically sorted, case-insensitive list of constituencies |

## Extending It

- Password hashing (currently stored/compared as plain text — fine for a
  simulation, not for production)
- Session timeout / "remember me"
- Multiple admin accounts with different permission levels
- Persist state to a file/DB between runs
- A fixed, admin-managed list of valid constituencies (currently any
  letters-only text is accepted, so "Guntur" and "guntur " are treated
  as the same constituency via case-insensitive matching, but a typo
  like "Guntuur" would silently create a new one)
