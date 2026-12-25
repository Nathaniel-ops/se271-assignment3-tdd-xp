package projects;

/** The details entered when proposing a project. Plain data: {@link ProjectSystem} checks the rules. */
public final class ProjectProposal {
    private final String name;
    private final String description;
    private final int estimatedHours;
    private final Proposer proposer;

    public ProjectProposal(String name, String description, int estimatedHours, Proposer proposer) {
        this.name = name;
        this.description = description;
        this.estimatedHours = estimatedHours;
        this.proposer = proposer;
    }

    public String getName()        { return name; }
    public String getDescription() { return description; }
    public int getEstimatedHours() { return estimatedHours; }
    public Proposer getProposer()  { return proposer; }
}
