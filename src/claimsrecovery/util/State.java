package claimsrecovery.util;

import claimsrecovery.config.Config;
import claimsrecovery.enums.ClaimStatus;
import claimsrecovery.enums.ClaimType;
import claimsrecovery.enums.*;
import claimsrecovery.models.Claim;
import claimsrecovery.models.ProcessedClaimRecord;

import java.io.FileWriter;
import java.util.List;
import java.util.Set;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.locks.Lock;

public class State {
    public static Config config;

    private static PriorityBlockingQueue<Claim> queue;

    private static Set<String> processedIds;

    private static ConcurrentHashMap<String, ReentrantLock> policyLocks = new ConcurrentHashMap<>();

    private static CopyOnWriteArrayList<Long> suspiciousTimes = new CopyOnWriteArrayList<>();
    private static int suspiciousCount = 0;

    private static int approvedCount = 0;
    private static int rejectedCount = 0;
    private static int totalPaid = 0;

    private static ConcurrentLinkedQueue<ProcessedClaimRecord> processedRecords = new ConcurrentLinkedQueue<>();

    private static volatile boolean producerDone = false;

    public static void init(Config cfg) {
        config = cfg;
        queue = new PriorityBlockingQueue<>(cfg.backlogCapacity);
        processedIds = ConcurrentHashMap.newKeySet();
    }

    public static void enqueue(Claim claim) throws InterruptedException {
        if (isSuspicious(claim)) {
            suspiciousCount++;
            suspiciousTimes.add(System.currentTimeMillis());
            System.out.println(" Suspicious claim detected: " + claim.claimId);
        }
        queue.put(claim);
    }

    public static Claim dequeue() {
        try {
            return queue.poll(500, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }
    }

    public static boolean markProcessing(String claimId) {
        return processedIds.add(claimId);
    }

    public static Lock getPolicyLock(String policyNumber) {
        policyLocks.putIfAbsent(policyNumber, new ReentrantLock());
        return policyLocks.get(policyNumber);
    }

    public static void setProducerDone() {
        producerDone = true;
    }

    public static boolean isFinished() {
        return producerDone && queue.isEmpty();
    }

    public static boolean isSuspicious(Claim c) {
        return c.claimType == ClaimType.ACCIDENT && c.claimAmount >= 400000;
    }

    public static List<Long> getSuspiciousTimes() {
        return suspiciousTimes;
    }

    public static void cleanupOldSuspicious() {
        long now = System.currentTimeMillis();
        suspiciousTimes.removeIf(t -> now - t > config.suspiciousWindowSeconds * 1000L);
    }

    public static synchronized void updateSummary(Claim claim, ClaimStatus status) {
        if (status == ClaimStatus.APPROVED) {
            approvedCount++;
            totalPaid += claim.claimAmount;
        } else if (status == ClaimStatus.REJECTED) {
            rejectedCount++;
        }
        processedRecords.add(
                new ProcessedClaimRecord(
                        claim.claimId,
                        claim.policyNumber,
                        claim.claimAmount,
                        claim.claimType,
                        claim.priorityLevel,
                        status,
                        claim.attempt
                )
        );
    }

    public static void writeSummary() throws Exception {
        try (FileWriter fw = new FileWriter("summary.txt")) {
            fw.write("Total unique claims processed: " + processedIds.size() + "\n");
            fw.write("Approved: " + approvedCount + "\n");
            fw.write("Rejected: " + rejectedCount + "\n");
            fw.write("Suspicious detected: " + suspiciousCount + "\n");
            fw.write("Total paid: " + totalPaid + "\n");
        }
    }

    public static void writeProcessedCSV() throws Exception {
        try (FileWriter fw = new FileWriter("processed_claims.csv")) {
            fw.write("ClaimID,PolicyNumber,ClaimAmount,ClaimType,Priority,FinalStatus,Attempts\n");
            for (ProcessedClaimRecord rec : processedRecords) {
                fw.write(String.format("%s,%s,%d,%s,%s,%s,%d\n",
                        rec.claimId, rec.policyNumber, rec.claimAmount,
                        rec.claimType, rec.priorityLevel, rec.finalStatus, rec.attempts));
            }
        }
    }

    public static void recordSuspicious() {
        suspiciousCount++;
        suspiciousTimes.add(System.currentTimeMillis());
    }

}
