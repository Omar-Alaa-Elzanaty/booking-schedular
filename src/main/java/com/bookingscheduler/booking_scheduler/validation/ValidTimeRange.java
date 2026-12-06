package com.bookingscheduler.booking_scheduler.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import org.hibernate.validator.internal.metadata.facets.Validatable;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = ValidTimeRangeValidator.class)
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidTimeRange {
    String message() default "End time must be before start time";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
