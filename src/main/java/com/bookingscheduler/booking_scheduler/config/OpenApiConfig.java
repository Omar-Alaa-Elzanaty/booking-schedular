package com.bookingscheduler.booking_scheduler.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    public OpenAPI bookingScehdulerOpenApi(){
        return new OpenAPI()
                .info(new Info()
                .title("Booking Scheduler")
                        .version("1.0")
                        .description("session capacity and booking management service."));
    }
}
