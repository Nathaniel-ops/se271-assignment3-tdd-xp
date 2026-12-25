package projects;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/**
 * The final-projects system: the single entry point to all its operations. All data is in memory.
 *
 * Both user stories follow the same order: first check every rule, and only then change the data.
 * A rejected request therefore never leaves a partial project or a partial registration.
 */
public class ProjectSystem {
    private static final int MIN_HOURS = 200;
    private static final int MAX_HOURS = 300;
    private static final int TEAM_SIZE = 2;

    private final Supplier<LocalDate> today;
    private final Map<String, String> passwordsByUserId = new HashMap<>();
    private final Set<String> studentIds = new HashSet<>();
    private final Map<Integer, Project> projectsByCode = new LinkedHashMap<>();
    private int lastProjectCode = 0;
    private int lastAccessCode = 0;
    private String currentUserId;

    public ProjectSystem() {
        this(LocalDate::now);
    }

    /** @param today supplies the current date, so that tests can set it without changing the computer's clock */
    public ProjectSystem(Supplier<LocalDate> today) {
        this.today = today;
    }

    // ---------- users ----------

    /** Registers a user who is not a student. Returns false if a detail is blank or the id is taken. */
    public boolean registerUser(String id, String password) {
        if (isBlank(id) || isBlank(password) || passwordsByUserId.containsKey(id)) {
            return false;
        }
        passwordsByUserId.put(id, password);
        return true;
    }

    /** Registers a student, who can do everything a user can and also register to a project. */
    public boolean registerStudent(String id, String password) {
        if (!registerUser(id, password)) {
            return false;
        }
        studentIds.add(id);
        return true;
    }

    /** Identifies the user for the operations that follow. A failed login leaves nobody logged in. */
    public boolean login(String id, String password) {
        boolean valid = password != null && password.equals(passwordsByUserId.get(id));
        currentUserId = valid ? id : null;
        return valid;
    }

    public void logout() {
        currentUserId = null;
    }

    // ---------- user story 1: adding a project ----------

    /** Adds a project in review. Returns its code, or the reason it was rejected. */
    public Result addProject(ProjectProposal proposal) {
        LocalDate creationDate = today.get();
        String problem = findProblemInProposal(proposal, creationDate);
        if (problem != null) {
            return Result.failure(problem);
        }
        Project project = new Project(++lastProjectCode, proposal, creationDate);
        projectsByCode.put(project.getCode(), project);
        return Result.success(project.getCode());
    }

    private String findProblemInProposal(ProjectProposal proposal, LocalDate creationDate) {
        if (currentUserId == null) {
            return "Only a logged-in user can propose a project";
        }
        if (proposal == null || proposal.getProposer() == null) {
            return "Project and proposer details are required";
        }
        Proposer proposer = proposal.getProposer();
        if (isBlank(proposal.getName()))        return "Project name is required";
        if (isBlank(proposal.getDescription())) return "Project description is required";
        if (isBlank(proposer.getFirstName()))   return "Proposer's first name is required";
        if (isBlank(proposer.getLastName()))    return "Proposer's last name is required";
        if (isBlank(proposer.getEmail()))       return "Proposer's email is required";
        if (isBlank(proposer.getPhone()))       return "Proposer's phone is required";
        if (proposal.getEstimatedHours() < MIN_HOURS || proposal.getEstimatedHours() > MAX_HOURS) {
            return "Estimated hours must be between " + MIN_HOURS + " and " + MAX_HOURS;
        }
        for (Project existing : projectsByCode.values()) {
            if (existing.hasSameNameAndYear(proposal.getName(), creationDate)) {
                return "A project with this name was already proposed this year";
            }
        }
        return null;
    }

    /** The project page: all the details of a project, or null if there is no project with this code. */
    public Project getProject(int projectCode) {
        return projectsByCode.get(projectCode);
    }

    /** The status of a project, or null if there is no project with this code. */
    public ProjectStatus getProjectStatus(int projectCode) {
        Project project = getProject(projectCode);
        return project == null ? null : project.getStatus();
    }

    // ---------- administration: brings a project to the state that registration requires ----------

    /** Approves a project. Returns false if it does not exist or a team is already working on it. */
    public boolean approveProject(int projectCode) {
        return review(projectCode, ProjectStatus.APPROVED);
    }

    /** Rejects a project. Returns false if it does not exist or a team is already working on it. */
    public boolean rejectProject(int projectCode) {
        return review(projectCode, ProjectStatus.REJECTED);
    }

    private boolean review(int projectCode, ProjectStatus decision) {
        Project project = getProject(projectCode);
        if (project == null || project.getStatus() == ProjectStatus.IN_PROGRESS) {
            return false;
        }
        project.setStatus(decision);
        return true;
    }

    /** Assigns a supervisor before registration. Returns false if the name is blank or it is too late. */
    public boolean assignSupervisor(int projectCode, String supervisor) {
        Project project = getProject(projectCode);
        if (project == null || project.getStatus() == ProjectStatus.IN_PROGRESS || isBlank(supervisor)) {
            return false;
        }
        project.setSupervisor(supervisor);
        return true;
    }

    // ---------- user story 2: registering to a project ----------

    /** Registers a team to an approved project. Returns an access code, or the reason it was rejected. */
    public Result registerToProject(int projectCode, List<String> team, String supervisor) {
        Project project = getProject(projectCode);
        String problem = findProblemInRegistration(project, team, supervisor);
        if (problem != null) {
            return Result.failure(problem);
        }
        project.startWork(team, supervisor);
        return Result.success(++lastAccessCode);
    }

    private String findProblemInRegistration(Project project, List<String> team, String supervisor) {
        if (!studentIds.contains(currentUserId)) {
            return "Only a logged-in student can register to a project";
        }
        if (project == null) {
            return "The project does not exist";
        }
        if (project.getStatus() == ProjectStatus.IN_PROGRESS) {
            return "Another team is already registered to this project";
        }
        if (project.getStatus() != ProjectStatus.APPROVED) {
            return "The project is not approved";
        }
        if (team == null || team.size() != TEAM_SIZE || new HashSet<>(team).size() != TEAM_SIZE) {
            return "A team must have exactly " + TEAM_SIZE + " different students";
        }
        if (!studentIds.containsAll(team)) {
            return "All team members must be registered students";
        }
        if (!team.contains(currentUserId)) {
            return "The student who registers must be a member of the team";
        }
        if (isBlank(supervisor)) {
            return "An academic supervisor is required";
        }
        if (project.getSupervisor() != null && !project.getSupervisor().equals(supervisor.strip())) {
            return "The project already has a different supervisor";
        }
        return null;
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }
}
