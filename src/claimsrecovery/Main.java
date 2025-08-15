package claimsrecovery;

import claimsrecovery.config.Config;
import claimsrecovery.pipeline.Consumer;
import claimsrecovery.pipeline.Producer;
import claimsrecovery.services.ExternalCheckProcessor;
import claimsrecovery.services.FraudDetectionService;
import claimsrecovery.services.SlidingWindowFraudDetector;
import claimsrecovery.util.State;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Main {
    public static void main(String[] args) throws Exception {
        Config config = new Config(args);
        State.init(config);

        FraudDetectionService fraudDetector = new SlidingWindowFraudDetector();
        Thread fraudMonitor = new Thread(() -> {
            while (true) {
                try {
                    State.cleanupOldSuspicious();
                    if (State.getSuspiciousTimes().size() > config.suspiciousThreshold) {
                        System.out.println("⚠ Throttling intake for 2 seconds due to suspicious activity!");
                        Thread.sleep(2000);
                    }
                    Thread.sleep(500);
                } catch (InterruptedException ignored) { }
            }
        });
        fraudMonitor.setDaemon(true);
        fraudMonitor.start();

        Thread producerThread = new Thread(new Producer(config.csvFile));
        producerThread.start();

        ExecutorService workers = Executors.newFixedThreadPool(config.workerCount);
        ExternalCheckProcessor processor = new ExternalCheckProcessor(config.timeoutMs);
        for (int i = 0; i < config.workerCount; i++) {
            workers.submit(new Consumer(processor));
        }

        producerThread.join();

        workers.shutdown();
        workers.awaitTermination(Long.MAX_VALUE, TimeUnit.MILLISECONDS);

        State.writeSummary();
        State.writeProcessedCSV();

        System.out.println("✅ Processing complete.");
        System.out.println("   - Summary saved to summary.txt");
        System.out.println("   - Processed claims saved to processed_claims.csv");
        System.out.println("   - Detailed log saved to audit.log");
    }
}
