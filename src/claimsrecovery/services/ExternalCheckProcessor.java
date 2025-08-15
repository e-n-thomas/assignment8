package claimsrecovery.services;

import claimsrecovery.enums.ClaimStatus;
import claimsrecovery.exceptions.ClaimProcessingException;
import claimsrecovery.exceptions.PermanentProcessingException;
import claimsrecovery.exceptions.TransientProcessingException;
import claimsrecovery.exceptions.*;
import claimsrecovery.models.Claim;

import java.util.Random;
import java.util.concurrent.*;

public class ExternalCheckProcessor implements ClaimProcessor {
    private final int timeoutMs;
    private static final Random random = new Random();

    public ExternalCheckProcessor(int timeoutMs) {
        this.timeoutMs = timeoutMs;
    }

    @Override
    public ClaimStatus process(Claim claim) throws ClaimProcessingException {
        ExecutorService exec = Executors.newSingleThreadExecutor();
        try {
            String result = exec.submit(() -> {
                Thread.sleep(random.nextInt(1000) + 200);
                int r = random.nextInt(100);
                if (r < 70) return "APPROVED";
                else if (r < 85) throw new TransientProcessingException("Transient failure");
                else return "REJECTED";
            }).get(timeoutMs, TimeUnit.MILLISECONDS);

            return ClaimStatus.valueOf(result);
        } catch (TimeoutException e) {
            throw new TransientProcessingException("Timeout");
        } catch (ExecutionException e) {
            if (e.getCause() instanceof TransientProcessingException)
                throw (TransientProcessingException) e.getCause();
            else
                throw new PermanentProcessingException("Permanent failure");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new TransientProcessingException("Interrupted");
        } finally {
            exec.shutdownNow();
        }
    }
}
