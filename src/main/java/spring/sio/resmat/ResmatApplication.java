package spring.sio.resmat;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;
import spring.sio.resmat.services.InscriptionService;

@SpringBootApplication
@Import(InscriptionService.class)
public class ResmatApplication {

    public static void main(String[] args) {
        SpringApplication.run(ResmatApplication.class, args);
    }

}
