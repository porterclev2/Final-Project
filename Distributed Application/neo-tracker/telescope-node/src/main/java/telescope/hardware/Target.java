package telescope.hardware;

public record Target(String name, double azimuth, double altitude) {

    public static Target forName(String name) {
        int hash = Math.abs(name.hashCode());
        return new Target(name, hash % 360, 20 + (hash / 360) % 70);
    }
}
