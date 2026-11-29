package tn.esprit.autoloc;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import tn.esprit.autoloc.dto.request.AgenceRequestDTO;
import tn.esprit.autoloc.dto.request.ClientRequestDTO;
import tn.esprit.autoloc.dto.request.VehiculeRequestDTO;
import tn.esprit.autoloc.exception.ApiExceptionHandler;
import tn.esprit.autoloc.exception.ErrorResponse;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class RequestDtoValidationTests {
    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void initializeValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        validatorFactory.close();
    }

    @Test
    void invalidAgencyVehicleAndClientRequestsHaveConstraintViolations() {
        assertFalse(validator.validate(new AgenceRequestDTO("", "", "", "abc")).isEmpty());
        assertFalse(validator.validate(new VehiculeRequestDTO("", "", "", null,
                BigDecimal.ZERO, null, null)).isEmpty());
        assertFalse(validator.validate(new ClientRequestDTO("", "", "not-an-email",
                "abc", "", null)).isEmpty());
    }

    @Test
    void validationHandlerReturnsFieldErrorsInUniformResponse() {
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "request");
        bindingResult.addError(new FieldError("request", "nom", "Le nom est obligatoire"));
        MethodArgumentNotValidException exception = new MethodArgumentNotValidException(null, bindingResult);
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/agences");

        var response = new ApiExceptionHandler().handleValidation(exception, request);

        assertEquals(400, response.getStatusCode().value());
        ErrorResponse error = response.getBody();
        assertEquals("Le nom est obligatoire", error.fieldErrors().get("nom"));
        assertEquals("/api/agences", error.path());
    }
}
