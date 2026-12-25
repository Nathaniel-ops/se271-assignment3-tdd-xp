# SE 271 – Assignment 3: TDD + eXtreme Programming

| Folder | Content |
|---|---|
| `question1-fizzbuzz/` | Question 1: FizzBuzz, developed with TDD. The justification of the test data is in the comments of `FizzBuzzTest`. |
| `question4-final-projects/` | Question 4 (stage A): final-projects system, in memory – adding a project and registering to a project. |
| `lib/` | JUnit 4.12 and Hamcrest 1.3, for running without Maven |

In both folders the code is in `src/main/java` and the tests are in `src/test/java`.

## Run the tests
Requires JDK 11 or newer.

Windows PowerShell, no Maven needed:
```powershell
.\run-tests.ps1               # both questions
.\run-tests.ps1 -Question 1   # one question (1 or 4)
```
Or with Maven, on any system:
```sh
mvn -f question1-fizzbuzz/pom.xml test
mvn -f question4-final-projects/pom.xml test
```
Expected result: question 1 – `OK (8 tests)`, question 4 – `OK (39 tests)`.

## Question 1: the TDD steps
Every step is a separate commit: `RED` (a new test that fails), `GREEN` (the smallest change that
passes it) and `REFACTOR`. To see them in order: `git log --reverse --oneline`.

## Question 4: design
`ProjectSystem` is the only entry point; `Project`, `ProjectProposal`, `Proposer` and `ProjectStatus` hold the data.
- Adding a project and registering both return a `Result`: a positive code, or a non-empty failure reason.
- All the rules are checked before any data changes, so a rejected request leaves nothing partial.
- The date is supplied from outside: `new ProjectSystem(() -> LocalDate.of(2027, 1, 10))`.
- `approveProject`, `rejectProject` and `assignSupervisor` bring a project to the state that registration
  requires. The assignment does not define who may perform them, so they do not check permissions.
- Passwords are kept as plain text in memory, for this exercise only.
