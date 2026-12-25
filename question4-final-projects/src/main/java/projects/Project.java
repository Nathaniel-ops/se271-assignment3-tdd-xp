package projects;

import java.time.LocalDate;
import java.util.List;

/**
 * A project in the system. Code outside this package can only read it;
 * every change goes through {@link ProjectSystem}, which enforces the rules.
 */
public final class Project {
    private final int code;
    private final ProjectProposal proposal;
    private final LocalDate creationDate;
    private ProjectStatus status = ProjectStatus.IN_REVIEW;
    private String supervisor;
    private List<String> team = List.of();

    Project(int code, ProjectProposal proposal, LocalDate creationDate) {
        this.code = code;
        this.proposal = proposal;
        this.creationDate = creationDate;
    }

    public int getCode()                 { return code; }
    public ProjectProposal getProposal() { return proposal; }
    public LocalDate getCreationDate()   { return creationDate; }
    public ProjectStatus getStatus()     { return status; }

    /** The academic supervisor's name, or null if none was assigned yet. */
    public String getSupervisor()        { return supervisor; }

    /** The ids of the registered students; empty until a team registers. The list cannot be modified. */
    public List<String> getTeam()        { return team; }

    /** Names are compared without surrounding spaces, case-sensitively, within one calendar year. */
    boolean hasSameNameAndYear(String otherName, LocalDate otherDate) {
        return proposal.getName().strip().equals(otherName.strip())
                && creationDate.getYear() == otherDate.getYear();
    }

    void setStatus(ProjectStatus status) {
        this.status = status;
    }

    void setSupervisor(String supervisor) {
        this.supervisor = supervisor.strip();
    }

    /** Saves the whole registration in one step, after all the checks have passed. */
    void startWork(List<String> team, String supervisor) {
        this.team = List.copyOf(team);
        setSupervisor(supervisor);
        this.status = ProjectStatus.IN_PROGRESS;
    }
}
