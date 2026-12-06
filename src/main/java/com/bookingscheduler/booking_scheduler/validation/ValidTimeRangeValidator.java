package com.bookingscheduler.booking_scheduler.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.Instant;

public class ValidTimeRangeValidator implements ConstraintValidator<ValidTimeRange, TimeRangeRequest> {

    @Override
    public boolean isValid(TimeRangeRequest value, ConstraintValidatorContext context) {
        if(value == null){
            return true;
        }

        Instant start= value.startTime();
        Instant end= value.endTime();
        if(start==null || end==null){
            return true;
        }

        return end.isAfter(start);
    }
}
