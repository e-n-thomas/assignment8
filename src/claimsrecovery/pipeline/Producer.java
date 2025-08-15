package claimsrecovery.pipeline;

import claimsrecovery.models.Claim;
import claimsrecovery.util.CSVReaderUtil;
import claimsrecovery.util.State;

import java.util.List;

public class Producer implements Runnable {
    private final String csvFile;

    public Producer(String csv) {
        this.csvFile = csv;
    }

    @Override
    public void run() {
        try {
            List<Claim> claims = CSVReaderUtil.readClaims(csvFile);
            for (Claim c : claims) {
                State.enqueue(c);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            State.setProducerDone();
        }
    }
}
