package org.example.validation;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

@ApplicationScoped
public class ValidationProducer {
    @Produces
    public Validator validator() {
        return Validation.buildDefaultValidatorFactory().getValidator();
    }
}

