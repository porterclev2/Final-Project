package obd;

public interface ObdConnection {
    String send(String command);

    void close();
}
