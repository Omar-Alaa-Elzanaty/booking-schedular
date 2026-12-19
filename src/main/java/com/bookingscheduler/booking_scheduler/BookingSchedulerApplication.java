package com.bookingscheduler.booking_scheduler;

import com.bookingscheduler.booking_scheduler.config.SchedulerBookingProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties({SchedulerBookingProperties.class})
public class BookingSchedulerApplication {

	public static void main(String[] args) {
		SpringApplication.run(BookingSchedulerApplication.class, args);
	}

}
