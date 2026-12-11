package telescope.hardware;

public class Mount {

    private double azimuth;
    private double altitude;
    private final double slewRate;

    public Mount(double slewRate) {
        this.slewRate = slewRate;
    }

    public double slewTo(Target target) {
        double angle = Math.max(Math.abs(target.azimuth() - azimuth), Math.abs(target.altitude() - altitude));
        azimuth = target.azimuth();
        altitude = target.altitude();
        return angle / slewRate;
    }

    public double home() {
        return slewTo(new Target("home", 0, 0));
    }

    public double azimuth() {
        return azimuth;
    }

    public double altitude() {
        return altitude;
    }
}
