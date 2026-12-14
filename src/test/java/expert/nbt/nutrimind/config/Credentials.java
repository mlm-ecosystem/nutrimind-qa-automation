package expert.nbt.nutrimind.config;

public final class Credentials {
    private final String alias;
    private final String username;
    private final String password;

    public Credentials(String alias, String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Both credential fields must be configured");
        }
        this.alias = alias;
        this.username = username;
        this.password = password;
    }
    private Credentials leased;
    private Credentials(String alias) {
        this.alias = alias;
        this.username = null;
        this.password = null;
    }
    public static Credentials role(String alias) { return new Credentials(alias); }
    public void bind(Credentials account) { leased = account; }
    public String rawUsername() { return username; }
    public String rawPassword() { return password; }
    public String username() { return leased == null ? username : leased.rawUsername(); }
    public String password() { return leased == null ? password : leased.rawPassword(); }
    @Override public String toString() { return alias; }
}
