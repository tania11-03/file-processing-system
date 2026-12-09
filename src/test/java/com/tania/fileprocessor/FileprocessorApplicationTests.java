package com.tania.fileprocessor;

import com.tania.fileprocessor.service.RowValidator;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class FileprocessorApplicationTests {

	@Test
	void contextLoads() {
	}

    static class RowValidatorTest {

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
    }
}
