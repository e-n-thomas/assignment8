package claimsrecovery.pipeline;

import claimsrecovery.models.Claim;

public interface ClaimQueue {
    void enqueue(Claim claim) throws InterruptedException;
    Claim dequeue() throws InterruptedException;
}
