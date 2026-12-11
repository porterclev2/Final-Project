package tasking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"tasking", "common.messaging"})
public class TaskingApplication {

    public static void main(String[] args) {
        SpringApplication.run(TaskingApplication.class, args);
    }
}
