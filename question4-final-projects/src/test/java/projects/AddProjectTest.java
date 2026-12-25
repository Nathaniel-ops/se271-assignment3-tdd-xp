package projects;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.time.LocalDate;

import org.junit.Before;
import org.junit.Test;

/** User story 1: adding a project. Extends acceptance tests 1.1 and 1.2 designed in assignment 2. */
public class AddProjectTest {
    private static final Proposer DANA =
            new Proposer("Dana", "Levi", "dana@example.com", "050-0000000", "Example Ltd");
    private static final String[] BLANK_VALUES = {null, "", "   "};

    private LocalDate today = LocalDate.of(2027, 1, 10);
    private ProjectSystem system;

    @Before
    public void aRegisteredUserIsLoggedIn() {
        system = new ProjectSystem(() -> today);
        assertTrue(system.registerUser("dana", "pass"));
        assertTrue(system.login("dana", "pass"));
    }

    private static ProjectProposal named(String name) {
        return new ProjectProposal(name, "A short description", 250, DANA);
    }

    private static ProjectProposal withHours(int hours) {
        return new ProjectProposal("Smart Parking", "A short description", hours, DANA);
    }

    private static ProjectProposal by(Proposer proposer) {
        return new ProjectProposal("Smart Parking", "A short description", 250, proposer);
    }

    private void assertRejected(ProjectProposal proposal) {
        Result result = system.addProject(proposal);
        assertFalse(result.isSuccess());
        assertEquals(0, result.getCode());
        assertFalse(result.getFailureReason().isBlank());
    }

    // ---------- a valid proposal ----------

    @Test
    public void validProposal_getsPositiveCodeAndIsInReview() {
        Result result = system.addProject(named("Smart Parking"));

        assertTrue(result.isSuccess());
        assertTrue(result.getCode() > 0);
        assertEquals(ProjectStatus.IN_REVIEW, system.getProjectStatus(result.getCode()));
    }

    @Test
    public void validProposal_isSavedWithAllItsDetailsAndCreationDate() {
        int code = system.addProject(named("Smart Parking")).getCode();

        Project project = system.getProject(code);
        assertEquals(code, project.getCode());
        assertEquals("Smart Parking", project.getProposal().getName());
        assertEquals("A short description", project.getProposal().getDescription());
        assertEquals(250, project.getProposal().getEstimatedHours());
        assertEquals("Dana", project.getProposal().getProposer().getFirstName());
        assertEquals("Levi", project.getProposal().getProposer().getLastName());
        assertEquals("dana@example.com", project.getProposal().getProposer().getEmail());
        assertEquals("050-0000000", project.getProposal().getProposer().getPhone());
        assertEquals("Example Ltd", project.getProposal().getProposer().getOrganization());
        assertEquals(LocalDate.of(2027, 1, 10), project.getCreationDate());
        assertNull(project.getSupervisor());
        assertTrue(project.getTeam().isEmpty());
    }

    @Test
    public void everyProjectGetsADifferentCode() {
        int first = system.addProject(named("Smart Parking")).getCode();
        int second = system.addProject(named("Campus Map")).getCode();

        assertNotEquals(first, second);
    }

    @Test
    public void unknownCode_hasNoProjectAndNoStatus() {
        assertNull(system.getProject(999));
        assertNull(system.getProjectStatus(999));
    }

    // ---------- identification ----------

    @Test
    public void withoutLogin_isRejected() {
        system.logout();
        assertRejected(named("Smart Parking"));
    }

    @Test
    public void afterFailedLogin_isRejected() {
        assertFalse(system.login("dana", "wrong"));
        assertRejected(named("Smart Parking"));

        assertFalse(system.login("nobody", null));
        assertRejected(named("Smart Parking"));
    }

    @Test
    public void aUserIdCannotBeRegisteredTwice() {
        assertFalse(system.registerUser("dana", "other"));
        assertFalse(system.registerStudent("dana", "other"));
        assertTrue("the original password still works", system.login("dana", "pass"));
    }

    // ---------- mandatory and optional fields: null, empty and spaces only ----------

    @Test
    public void missingMandatoryField_isRejected() {
        for (String blank : BLANK_VALUES) {
            assertRejected(named(blank));
            assertRejected(new ProjectProposal("Smart Parking", blank, 250, DANA));
            assertRejected(by(new Proposer(blank, "Levi", "dana@example.com", "050-0000000", "Example Ltd")));
            assertRejected(by(new Proposer("Dana", blank, "dana@example.com", "050-0000000", "Example Ltd")));
            assertRejected(by(new Proposer("Dana", "Levi", blank, "050-0000000", "Example Ltd")));
            assertRejected(by(new Proposer("Dana", "Levi", "dana@example.com", blank, "Example Ltd")));
        }
        assertRejected(by(null));
        assertRejected(null);
    }

    @Test
    public void organizationIsOptional() {
        int number = 1;
        for (String blank : BLANK_VALUES) {
            Proposer independent = new Proposer("Dana", "Levi", "dana@example.com", "050-0000000", blank);
            Result result = system.addProject(
                    new ProjectProposal("Project " + number++, "A short description", 250, independent));
            assertTrue(result.isSuccess());
        }
    }

    // ---------- estimated hours: boundaries 199 | 200 and 300 | 301 ----------

    @Test
    public void hoursBelowRange_areRejected() {
        assertRejected(withHours(199));
    }

    @Test
    public void minimumHours_areAccepted() {
        assertTrue(system.addProject(withHours(200)).isSuccess());
    }

    @Test
    public void maximumHours_areAccepted() {
        assertTrue(system.addProject(withHours(300)).isSuccess());
    }

    @Test
    public void hoursAboveRange_areRejected() {
        assertRejected(withHours(301));
    }

    // ---------- unique name within a calendar year ----------

    @Test
    public void sameNameInSameYear_isRejectedEvenFromAnotherProposer() {
        system.addProject(named("Smart Parking"));
        today = LocalDate.of(2027, 12, 31);

        assertRejected(by(new Proposer("Noa", "Cohen", "noa@example.com", "052-0000000", "Other Org")));
    }

    @Test
    public void surroundingSpacesDoNotMakeANameDifferent() {
        system.addProject(named("Smart Parking"));
        assertRejected(named("  Smart Parking "));
    }

    @Test
    public void nameWithSurroundingSpacesAlsoBlocksThePlainName() {
        system.addProject(named(" Smart Parking  "));
        assertRejected(named("Smart Parking"));
    }

    @Test
    public void nameComparisonIsCaseSensitive() {
        system.addProject(named("Smart Parking"));
        assertTrue(system.addProject(named("smart parking")).isSuccess());
    }

    /** The calendar year decides, not the time that passed: one day apart is already another year. */
    @Test
    public void sameNameInAnotherYear_isAccepted() {
        today = LocalDate.of(2027, 12, 31);
        system.addProject(named("Smart Parking"));
        today = LocalDate.of(2028, 1, 1);

        assertTrue(system.addProject(named("Smart Parking")).isSuccess());
    }

    /** A failure does not create a partial project: the name is still free after the rejection. */
    @Test
    public void rejectedProposal_doesNotReserveItsName() {
        assertRejected(withHours(199));
        assertTrue(system.addProject(withHours(200)).isSuccess());
    }
}
