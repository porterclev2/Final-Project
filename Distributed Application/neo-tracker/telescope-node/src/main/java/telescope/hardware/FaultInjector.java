package telescope.hardware;

import java.util.Random;

public class FaultInjector {

    private final double faultRate;
    private final Random random;

    public FaultInjector(double faultRate, Random random) {
        this.faultRate = faultRate;
        this.random = random;
    }

    public void check(String operation) {
        if (random.nextDouble() < faultRate) {
            throw new TelescopeFaultException("Fault during " + operation);
        }
    }
}
