package claimsrecovery.util;

import claimsrecovery.enums.ClaimStatus;
import claimsrecovery.models.Claim;

import java.io.FileWriter;
import java.io.IOException;
import java.time.Instant;
import java.util.concurrent.locks.ReentrantLock;

public class AuditLogger {

    private static final String LOG_FILE = "audit.log";
    private static final ReentrantLock lock = new ReentrantLock(true); // fair lock to preserve order

    public static void log(Claim claim, ClaimStatus newStatus) {
        lock.lock();
        try (FileWriter fw = new FileWriter(LOG_FILE, true)) {
            fw.write(String.format(
                    "%s,%s,%s,%s,%d,%s%n",
                    Instant.now(),
                    claim.claimId,
                    Thread.currentThread().getName(),
                    "PROCESSING",
                    claim.attempt,
                    newStatus
            ));
        } catch (IOException e) {
            System.err.println("Error writing to audit log: " + e.getMessage());
        } finally {
            lock.unlock();
        }
    }
}
