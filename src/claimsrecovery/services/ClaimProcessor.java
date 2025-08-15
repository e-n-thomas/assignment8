package claimsrecovery.services;

import claimsrecovery.models.Claim;
import claimsrecovery.enums.ClaimStatus;
import claimsrecovery.exceptions.ClaimProcessingException;

public interface ClaimProcessor {
    ClaimStatus process(Claim claim) throws ClaimProcessingException;
}
