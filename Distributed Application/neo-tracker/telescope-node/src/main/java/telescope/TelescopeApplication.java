package telescope;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"telescope", "common.messaging"})
public class TelescopeApplication {

    public static void main(String[] args) {
        SpringApplication.run(TelescopeApplication.class, args);
    }
}
