package claimsrecovery.services;

import claimsrecovery.models.Claim;

public interface FraudDetectionService {
    boolean isSuspicious(Claim claim);
}
