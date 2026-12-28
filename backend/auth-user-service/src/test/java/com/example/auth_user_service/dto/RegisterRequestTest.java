package com.example.auth_user_service.dto;

import com.example.auth_user_service.entity.PreferredChannel;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RegisterRequestTest {

    private static final ValidatorFactory FACTORY = Validation.buildDefaultValidatorFactory();
    private static final Validator VALIDATOR = FACTORY.getValidator();

    @AfterAll
    static void closeFactory() {
        FACTORY.close();
    }

    @Test
    void validRequestPasses() {
        assertEquals(Set.of(), invalidFields(
                new RegisterRequest("Ivan", "ivan@example.com", "test-password", null, null)));
    }

    @Test
    void blankNameBadEmailShortPasswordAndBadPhoneAreRejected() {
        assertEquals(Set.of("fullName", "email", "password", "phone"),
                invalidFields(new RegisterRequest(" ", "not-an-email", "short", "12ab", null)));
    }

    @Test
    void passwordOverBcryptByteLimitIsRejected() {
        // 37 Cyrillic letters are 74 bytes.
        String password = "я".repeat(37);

        assertEquals(Set.of("passwordWithinBcryptLimit"),
                invalidFields(new RegisterRequest("Ivan", "ivan@example.com", password, null, null)));
    }

    @Test
    void phoneChannelRequiresPhone() {
        assertEquals(Set.of("phonePresentForPhoneChannel"), invalidFields(new RegisterRequest(
                "Ivan", "ivan@example.com", "test-password", null, PreferredChannel.PHONE)));
    }

    private Set<String> invalidFields(RegisterRequest request) {
        return VALIDATOR.validate(request).stream()
                .map(ConstraintViolation::getPropertyPath)
                .map(Object::toString)
                .collect(Collectors.toSet());
    }
}
