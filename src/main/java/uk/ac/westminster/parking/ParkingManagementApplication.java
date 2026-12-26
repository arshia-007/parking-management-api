package uk.ac.westminster.parking;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@OpenAPIDefinition(
        info = @Info(
                title = "Parking Management API",
                version = "1.0.0",
                description = "5COSC019W Object Oriented Programming - Domain 7 (Parking Management), Variant A (Tiered Hourly Charging)."
        )
)
@SpringBootApplication
public class ParkingManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(ParkingManagementApplication.class, args);
    }
}
