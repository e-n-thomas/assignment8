package claimsrecovery.models;

import claimsrecovery.enums.ClaimType;
import claimsrecovery.enums.PriorityLevel;
import claimsrecovery.enums.*;

public class Claim implements Comparable<Claim> {
    public String claimId;
    public String policyNumber;
    public int claimAmount;
    public ClaimType claimType;
    public String timestamp;
    public PriorityLevel priorityLevel;
    public int attempt = 1;

    @Override
    public int compareTo(Claim other) {
        int cmp = priorityLevel.compareTo(other.priorityLevel);
        if (cmp != 0) return cmp;
        return timestamp.compareTo(other.timestamp);
    }
}
