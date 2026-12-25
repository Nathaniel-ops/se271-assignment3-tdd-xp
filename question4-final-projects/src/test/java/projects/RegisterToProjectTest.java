package projects;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.Before;
import org.junit.Test;

/** User story 2: registering to a project. Extends acceptance tests 2.1 and 2.2 designed in assignment 2. */
public class RegisterToProjectTest {
    private static final String ALICE = "111111111";
    private static final String BOB = "222222222";
    private static final String CAROL = "333333333";
    private static final String DAVID = "444444444";
    private static final String NOT_A_STUDENT = "dana";
    private static final List<String> TEAM = List.of(ALICE, BOB);

    private ProjectSystem system;
    private int approvedProject;

    @Before
    public void anApprovedProjectExistsAndAliceIsLoggedIn() {
        system = new ProjectSystem(() -> LocalDate.of(2027, 1, 10));
        for (String student : List.of(ALICE, BOB, CAROL, DAVID)) {
            assertTrue(system.registerStudent(student, "pass"));
        }
        assertTrue(system.registerUser(NOT_A_STUDENT, "pass"));
        assertTrue(system.login(ALICE, "pass"));
        approvedProject = addProject("Smart Parking");
        assertTrue(system.approveProject(approvedProject));
    }

    private int addProject(String name) {
        Proposer proposer = new Proposer("Dana", "Levi", "dana@example.com", "050-0000000", null);
        return system.addProject(new ProjectProposal(name, "A short description", 250, proposer)).getCode();
    }

    private static void assertFailure(Result result) {
        assertFalse(result.isSuccess());
        assertEquals(0, result.getCode());
        assertFalse(result.getFailureReason().isBlank());
    }

    /** The request is rejected, and the approved project has exactly the state it had before. */
    private void assertRejectedWithoutChange(List<String> team, String supervisor) {
        String supervisorBefore = system.getProject(approvedProject).getSupervisor();

        assertFailure(system.registerToProject(approvedProject, team, supervisor));

        Project project = system.getProject(approvedProject);
        assertEquals(ProjectStatus.APPROVED, project.getStatus());
        assertTrue(project.getTeam().isEmpty());
        assertEquals(supervisorBefore, project.getSupervisor());
    }

    // ---------- a valid registration ----------

    @Test
    public void validRegistration_returnsAccessCodeAndSavesTeamSupervisorAndStatus() {
        Result result = system.registerToProject(approvedProject, TEAM, "Dr. Cohen");

        assertTrue(result.isSuccess());
        assertTrue(result.getCode() > 0);
        Project project = system.getProject(approvedProject);
        assertEquals(ProjectStatus.IN_PROGRESS, project.getStatus());
        assertEquals(TEAM, project.getTeam());
        assertEquals("Dr. Cohen", project.getSupervisor());
    }

    @Test
    public void theRegisteringStudentMayAppearSecondInTheTeam() {
        assertTrue(system.registerToProject(approvedProject, List.of(BOB, ALICE), "Dr. Cohen").isSuccess());
    }

    @Test
    public void differentRegistrationsGetDifferentAccessCodes() {
        int otherProject = addProject("Campus Map");
        system.approveProject(otherProject);
        int first = system.registerToProject(approvedProject, TEAM, "Dr. Cohen").getCode();

        system.login(CAROL, "pass");
        Result second = system.registerToProject(otherProject, List.of(CAROL, DAVID), "Dr. Cohen");

        assertTrue(second.isSuccess());
        assertNotEquals(first, second.getCode());
    }

    @Test
    public void changingTheListAfterwardsDoesNotChangeTheSavedTeam() {
        List<String> team = new ArrayList<>(TEAM);
        system.registerToProject(approvedProject, team, "Dr. Cohen");
        team.set(1, CAROL);

        assertEquals(TEAM, system.getProject(approvedProject).getTeam());
    }

    // ---------- identification ----------

    @Test
    public void withoutLogin_isRejected() {
        system.logout();
        assertRejectedWithoutChange(TEAM, "Dr. Cohen");
    }

    @Test
    public void aUserWhoIsNotAStudent_isRejected() {
        system.login(NOT_A_STUDENT, "pass");
        assertRejectedWithoutChange(TEAM, "Dr. Cohen");
    }

    @Test
    public void aStudentOutsideTheTeam_isRejected() {
        system.login(CAROL, "pass");
        assertRejectedWithoutChange(TEAM, "Dr. Cohen");
    }

    // ---------- the team: exactly two different registered students ----------

    @Test
    public void wrongTeamSize_isRejected() {
        assertRejectedWithoutChange(null, "Dr. Cohen");
        assertRejectedWithoutChange(List.of(), "Dr. Cohen");
        assertRejectedWithoutChange(List.of(ALICE), "Dr. Cohen");
        assertRejectedWithoutChange(List.of(ALICE, BOB, CAROL), "Dr. Cohen");
    }

    @Test
    public void theSameStudentTwice_isRejected() {
        assertRejectedWithoutChange(List.of(ALICE, ALICE), "Dr. Cohen");
    }

    @Test
    public void aTeamMemberWhoIsNotARegisteredStudent_isRejected() {
        assertRejectedWithoutChange(List.of(ALICE, "999999999"), "Dr. Cohen");
        assertRejectedWithoutChange(List.of(ALICE, NOT_A_STUDENT), "Dr. Cohen");
        assertRejectedWithoutChange(Arrays.asList(ALICE, null), "Dr. Cohen");
    }

    // ---------- the supervisor ----------

    @Test
    public void missingSupervisor_isRejected() {
        for (String blank : new String[] {null, "", "   "}) {
            assertRejectedWithoutChange(TEAM, blank);
        }
    }

    /** The name must be given even when the project already has a supervisor. */
    @Test
    public void missingSupervisor_isRejectedAlsoWhenOneIsAssigned() {
        system.assignSupervisor(approvedProject, "Dr. Cohen");
        assertRejectedWithoutChange(TEAM, null);
    }

    @Test
    public void theAssignedSupervisor_isAccepted() {
        assertTrue(system.assignSupervisor(approvedProject, "Dr. Cohen"));

        assertTrue(system.registerToProject(approvedProject, TEAM, "Dr. Cohen").isSuccess());
        assertEquals("Dr. Cohen", system.getProject(approvedProject).getSupervisor());
    }

    @Test
    public void replacingTheAssignedSupervisor_isRejected() {
        system.assignSupervisor(approvedProject, "Dr. Cohen");
        assertRejectedWithoutChange(TEAM, "Dr. Mizrahi");
    }

    // ---------- the project: exists, approved and without a team ----------

    @Test
    public void aProjectThatDoesNotExist_isRejected() {
        assertFailure(system.registerToProject(999, TEAM, "Dr. Cohen"));
        assertNull(system.getProject(999));
    }

    @Test
    public void aProjectInReview_isRejected() {
        int inReview = addProject("Campus Map");

        assertFailure(system.registerToProject(inReview, TEAM, "Dr. Cohen"));
        assertEquals(ProjectStatus.IN_REVIEW, system.getProjectStatus(inReview));
        assertTrue(system.getProject(inReview).getTeam().isEmpty());
    }

    @Test
    public void aRejectedProject_isRejected() {
        int rejected = addProject("Campus Map");
        assertTrue(system.rejectProject(rejected));

        assertFailure(system.registerToProject(rejected, TEAM, "Dr. Cohen"));
        assertEquals(ProjectStatus.REJECTED, system.getProjectStatus(rejected));
        assertTrue(system.getProject(rejected).getTeam().isEmpty());
    }

    @Test
    public void aProjectThatAlreadyHasATeam_isRejectedAndKeepsItsTeam() {
        system.registerToProject(approvedProject, TEAM, "Dr. Cohen");
        system.login(CAROL, "pass");

        assertFailure(system.registerToProject(approvedProject, List.of(CAROL, DAVID), "Dr. Cohen"));

        Project project = system.getProject(approvedProject);
        assertEquals(ProjectStatus.IN_PROGRESS, project.getStatus());
        assertEquals(TEAM, project.getTeam());
        assertEquals("Dr. Cohen", project.getSupervisor());
    }

    // ---------- no partial registration ----------

    @Test
    public void afterARejectedRequest_aCorrectedRequestSucceeds() {
        assertRejectedWithoutChange(List.of(ALICE), "Dr. Mizrahi");

        assertTrue(system.registerToProject(approvedProject, TEAM, "Dr. Cohen").isSuccess());
        assertEquals("Dr. Cohen", system.getProject(approvedProject).getSupervisor());
    }

    // ---------- administration cannot undo a registration ----------

    @Test
    public void aProjectInProgress_cannotBeReviewedOrGivenAnotherSupervisor() {
        system.registerToProject(approvedProject, TEAM, "Dr. Cohen");

        assertFalse(system.approveProject(approvedProject));
        assertFalse(system.rejectProject(approvedProject));
        assertFalse(system.assignSupervisor(approvedProject, "Dr. Mizrahi"));
        assertEquals(ProjectStatus.IN_PROGRESS, system.getProjectStatus(approvedProject));
        assertEquals("Dr. Cohen", system.getProject(approvedProject).getSupervisor());
    }
}
