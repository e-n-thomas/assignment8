package claimsrecovery.services;

import claimsrecovery.models.Claim;
import claimsrecovery.enums.ClaimType;
import claimsrecovery.util.State;

public class SlidingWindowFraudDetector implements FraudDetectionService {
    @Override
    public boolean isSuspicious(Claim claim) {
        boolean suspicious = claim.claimType == ClaimType.ACCIDENT && claim.claimAmount >= 400000;
        if (suspicious) {
            State.recordSuspicious();
            System.out.println("🚨 Suspicious claim detected: " + claim.claimId);
        }
        return suspicious;
    }
}
