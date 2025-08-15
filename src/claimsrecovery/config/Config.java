package claimsrecovery.config;

public class Config {
    public final int workerCount;
    public final int backlogCapacity;
    public final int timeoutMs;
    public final int retryLimit;
    public final int suspiciousWindowSeconds;
    public final int suspiciousThreshold;
    public final String csvFile;

    public Config(String[] args) {
        this.workerCount = getIntArg(args, "--workers", 8);
        this.backlogCapacity = getIntArg(args, "--backlog", 100);
        this.timeoutMs = getIntArg(args, "--timeout", 2000);
        this.retryLimit = getIntArg(args, "--retries", 3);
        this.suspiciousWindowSeconds = getIntArg(args, "--suspicious_window", 30);
        this.suspiciousThreshold = getIntArg(args, "--suspicious_threshold", 5);
        this.csvFile = getStrArg(args, "--csv", "claims.csv");
    }

    private int getIntArg(String[] args, String key, int def) {
        for (int i = 0; i < args.length; i++) {
            if (args[i].equals(key) && i + 1 < args.length) {
                return Integer.parseInt(args[i + 1]);
            }
        }
        return def;
    }

    private String getStrArg(String[] args, String key, String def) {
        for (int i = 0; i < args.length; i++) {
            if (args[i].equals(key) && i + 1 < args.length) {
                return args[i + 1];
            }
        }
        return def;
    }
}
