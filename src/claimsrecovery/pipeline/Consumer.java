package claimsrecovery.pipeline;

import claimsrecovery.enums.ClaimStatus;
import claimsrecovery.exceptions.ClaimProcessingException;
import claimsrecovery.exceptions.TransientProcessingException;
import claimsrecovery.exceptions.PermanentProcessingException;
import claimsrecovery.models.Claim;
import claimsrecovery.services.ClaimProcessor;
import claimsrecovery.util.AuditLogger;
import claimsrecovery.util.State;

import java.util.concurrent.locks.Lock;

public class Consumer implements Runnable {
    private final ClaimProcessor processor;

    public Consumer(ClaimProcessor processor) {
        this.processor = processor;
    }

    @Override
    public void run() {
        while (!State.isFinished()) {
            Claim claim = State.dequeue();
            if (claim == null) continue;

            Lock lock = State.getPolicyLock(claim.policyNumber);
            lock.lock();
            try {
                if (!State.markProcessing(claim.claimId)) {
                    continue;
                }

                try {
                    ClaimStatus status = processor.process(claim);
                    AuditLogger.log(claim, status);
                    State.updateSummary(claim, status);

                } catch (TransientProcessingException e) {
                    if (claim.attempt < State.config.retryLimit) {
                        claim.attempt++;
                        State.enqueue(claim);
                    } else {
                        AuditLogger.log(claim, ClaimStatus.REJECTED);
                        State.updateSummary(claim, ClaimStatus.REJECTED);
                    }

                } catch (PermanentProcessingException e) {
                    AuditLogger.log(claim, ClaimStatus.REJECTED);
                    State.updateSummary(claim, ClaimStatus.REJECTED);

                } catch (ClaimProcessingException e) {
                    e.printStackTrace();
                    AuditLogger.log(claim, ClaimStatus.REJECTED);
                    State.updateSummary(claim, ClaimStatus.REJECTED);
                }

            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
            } finally {
                lock.unlock();
            }
        }
    }
}
