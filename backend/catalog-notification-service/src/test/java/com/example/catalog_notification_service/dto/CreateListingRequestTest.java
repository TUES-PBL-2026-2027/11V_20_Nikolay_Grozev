package com.example.catalog_notification_service.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CreateListingRequestTest {

    private static final ValidatorFactory FACTORY = Validation.buildDefaultValidatorFactory();
    private static final Validator VALIDATOR = FACTORY.getValidator();

    @AfterAll
    static void closeFactory() {
        FACTORY.close();
    }

    @Test
    void freeListingWithoutMeetingDetailsPasses() {
        assertEquals(Set.of(), invalidFields(
                new CreateListingRequest("Bike", "Red bike", BigDecimal.ZERO, null, null)));
    }

    @Test
    void blankTextsAndNegativePriceAreRejected() {
        assertEquals(Set.of("title", "description", "price"), invalidFields(
                new CreateListingRequest(" ", "", new BigDecimal("-1"), null, null)));
    }

    @Test
    void missingPriceIsRejected() {
        assertEquals(Set.of("price"), invalidFields(
                new CreateListingRequest("Bike", "Red bike", null, null, null)));
    }

    private Set<String> invalidFields(CreateListingRequest request) {
        return VALIDATOR.validate(request).stream()
                .map(ConstraintViolation::getPropertyPath)
                .map(Object::toString)
                .collect(Collectors.toSet());
    }
}
