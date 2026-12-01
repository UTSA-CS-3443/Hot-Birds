package edu.utsa.cs3443.hotbirds.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EmailValidatorTest {
    @Test
    void acceptsEmailWithDottedDomainAndSuffix() {
        assertTrue(EmailValidator.isValid("test43@gmail.com"));
    }

    @Test
    void rejectsEmailWithoutCompleteDomainSuffix() {
        assertFalse(EmailValidator.isValid("test43@gmail"));
    }

    @Test
    void rejectsMalformedEmailAddresses() {
        assertFalse(EmailValidator.isValid("test..43@gmail.com"));
        assertFalse(EmailValidator.isValid("test43@-gmail.com"));
        assertFalse(EmailValidator.isValid("test43@gmail.c"));
        assertFalse(EmailValidator.isValid("test43@gmail.com "));
        assertFalse(EmailValidator.isValid(null));
    }
}
