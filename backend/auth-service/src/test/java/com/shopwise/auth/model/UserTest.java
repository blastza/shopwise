package com.shopwise.auth.model;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;


public class UserTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void shouldDefaultRoleToCustomer() {
        User user = User.builder()
                .email("jane@shopwise.com")
                .passwordHash("hashed_secret")
                .build();

        assertThat(user.getRole()).isEqualTo(User.Role.CUSTOMER);
    }

    @Test
    void shouldPassValidationWhenFieldsAreValid() {
        User user = User.builder()
                .email("jane@shopwise.com")
                .passwordHash("hashed_secret")
                .build();

        Set<ConstraintViolation<User>> violations = validator.validate(user);
        assertThat(violations).isEmpty();
    }

    @Test
    void shouldFailWhenEmailIsInvalidOrBlank() {
        User invalidEmailUser = User.builder()
                .email("not-an-email")
                .passwordHash("hashed_secret")
                .build();

        Set<ConstraintViolation<User>> violations = validator.validate(invalidEmailUser);
        assertThat(violations).extracting(v -> v.getPropertyPath().toString())
                .containsExactly("email");
    }

    @Test
    void shouldFailWhenPasswordHashIsBlank() {
        User blankPasswordUser = User.builder()
                .email("jane@shopwise.com")
                .passwordHash("   ")
                .build();

        Set<ConstraintViolation<User>> violations = validator.validate(blankPasswordUser);
        assertThat(violations).extracting(v -> v.getPropertyPath().toString())
                .containsExactly("passwordHash");
    }

    @Test
    void shouldSetAndUpdateTimestamps() throws InterruptedException {
        User user = new User();

        user.onCreate();
        assertThat(user.getCreatedAt()).isNotNull();
        assertThat(user.getUpdatedAt()).isNotNull();

        LocalDateTime initialUpdatedAt = user.getUpdatedAt();
        Thread.sleep(10);

        user.onUpdate();
        assertThat(user.getUpdatedAt()).isAfter(initialUpdatedAt);
    }
}
