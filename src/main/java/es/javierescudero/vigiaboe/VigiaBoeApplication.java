package es.javierescudero.vigiaboe;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class VigiaBoeApplication {
    public static void main(String[] args) {
        SpringApplication.run(VigiaBoeApplication.class, args);
    }
}
