
package com.tania.fileprocessor;

import com.tania.fileprocessor.service.RowValidator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RowValidatorTest {

    private final RowValidator validator = new RowValidator();

    @Test
    void validRowPasses() {
        var r = validator.validate("T001,Asha,Keyboard,2,799.00,2026-11-01", 1L);
        assertTrue(r.isValid());
    }

    @Test
    void missingCustomerFails() {
        var r = validator.validate("T003,,Monitor,1,8999.00,2026-11-03", 1L);
        assertFalse(r.isValid());
        assertEquals("customerName is missing", r.error());
    }

    @Test
    void negativeQuantityFails() {
        var r = validator.validate("T004,Neha,Cable,-5,150.00,2026-11-04", 1L);
        assertEquals("quantity must be greater than 0", r.error());
    }

    @Test
    void wrongColumnCountFails() {
        var r = validator.validate("T001,Asha,Keyboard", 1L);
        assertEquals("Expected 6 columns but found 3", r.error());
    }

    @Test
    void badDateFails() {
        var r = validator.validate("T001,Asha,Keyboard,2,799.00,01-11-2026", 1L);
        assertEquals("transactionDate must be in yyyy-MM-dd format", r.error());
    }

    @Test
    void textQuantityFails() {
        var r = validator.validate("T001,Asha,Keyboard,two,799.00,2026-11-01", 1L);
        assertEquals("quantity is not a whole number", r.error());
    }

    @Test
    void zeroPriceFails() {
        var r = validator.validate("T001,Asha,Keyboard,2,0,2026-11-01", 1L);
        assertEquals("unitPrice must be greater than 0", r.error());
    }
}