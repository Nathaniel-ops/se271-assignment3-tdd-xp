package projects;

/** Contact details of the person proposing a project. Organization is optional, all the rest are mandatory. */
public final class Proposer {
    private final String firstName;
    private final String lastName;
    private final String email;
    private final String phone;
    private final String organization;

    public Proposer(String firstName, String lastName, String email, String phone, String organization) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.organization = organization;
    }

    public String getFirstName()    { return firstName; }
    public String getLastName()     { return lastName; }
    public String getEmail()        { return email; }
    public String getPhone()        { return phone; }
    public String getOrganization() { return organization; }
}
