package telescope.hardware;

public class ScaledPacer implements Pacer {

    private final double timeScale;

    public ScaledPacer(double timeScale) {
        this.timeScale = timeScale;
    }

    @Override
    public void pause(double seconds) {
        try {
            Thread.sleep((long) (seconds * timeScale * 1000));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
