package co.edu.uniajc.pathmind;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class PathMindApplication {
    public static void main(String[] args) {
        SpringApplication.run(PathMindApplication.class, args);
    }
}
