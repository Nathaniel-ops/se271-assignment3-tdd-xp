package projects;

/**
 * The outcome of adding a project or registering to one: a positive code on success
 * (project code or access code), or a non-empty reason on failure.
 */
public final class Result {
    private final int code;
    private final String failureReason;

    private Result(int code, String failureReason) {
        this.code = code;
        this.failureReason = failureReason;
    }

    static Result success(int code) {
        return new Result(code, null);
    }

    static Result failure(String reason) {
        return new Result(0, reason);
    }

    public boolean isSuccess() {
        return failureReason == null;
    }

    /** The project code or access code; 0 if the request was rejected. */
    public int getCode() {
        return code;
    }

    /** Why the request was rejected; null if it succeeded. */
    public String getFailureReason() {
        return failureReason;
    }

    @Override
    public String toString() {
        return isSuccess() ? "SUCCESS(" + code + ")" : "FAILURE(" + failureReason + ")";
    }
}
