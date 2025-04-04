package habittracker.userservice;

import io.github.cdimascio.dotenv.Dotenv;
import lombok.Generated;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication()
@EnableFeignClients
@Generated
public class UserServiceApplication {
    //@Generated(value = "Spring Boot")
    public static void main(String[] args) {
        Dotenv dotenv = Dotenv.configure()
                .filename(".env.local")
                .load();

        dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));

        SpringApplication.run(UserServiceApplication.class, args);
    }

}
