package be.iccbxl.pid.reservations_springboot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling //active la prise en charge des tâches programmées dans Spring.
public class ReservationsSpringbootApplication {

	static void main(String[] args) {
		SpringApplication.run(ReservationsSpringbootApplication.class, args);
	}

}
