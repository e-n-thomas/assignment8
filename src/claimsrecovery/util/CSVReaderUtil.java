package claimsrecovery.util;

import claimsrecovery.enums.ClaimType;
import claimsrecovery.enums.PriorityLevel;
import claimsrecovery.models.Claim;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CSVReaderUtil {

    public static List<Claim> readClaims(String path) throws IOException {
        List<Claim> claims = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line = br.readLine();
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split(",", -1);
                if (p.length < 6) continue;

                Claim c = new Claim();
                c.claimId       = p[0].trim();
                c.policyNumber  = p[1].trim();
                c.claimAmount   = Integer.parseInt(p[2].trim());
                c.claimType     = ClaimType.valueOf(p[3].trim().toUpperCase());
                c.timestamp     = p[4].trim();
                c.priorityLevel = PriorityLevel.valueOf(p[5].trim().toUpperCase());
                claims.add(c);
            }
        }
        return claims;
    }
}
