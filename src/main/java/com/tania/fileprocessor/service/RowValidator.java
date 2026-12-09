package com.tania.fileprocessor.service;

import com.tania.fileprocessor.model.SalesTransaction;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@Component
public class RowValidator {

    public ValidationResult validate(String line, Long fileId) {
        String[] p = line.split(",", -1);
        if (p.length != 6) {
            return fail("Expected 6 columns but found " + p.length);
        }

        String transactionId = p[0].trim();
        String customer = p[1].trim();
        String product = p[2].trim();

        if (transactionId.isEmpty()) return fail("transactionId is missing");
        if (customer.isEmpty()) return fail("customerName is missing");
        if (product.isEmpty()) return fail("productName is missing");

        int quantity;
        try {
            quantity = Integer.parseInt(p[3].trim());
        } catch (NumberFormatException e) {
            return fail("quantity is not a whole number");
        }
        if (quantity <= 0) return fail("quantity must be greater than 0");

        BigDecimal price;
        try {
            price = new BigDecimal(p[4].trim());
        } catch (NumberFormatException e) {
            return fail("unitPrice is not a number");
        }
        if (price.signum() <= 0) return fail("unitPrice must be greater than 0");

        LocalDate date;
        try {
            date = LocalDate.parse(p[5].trim());
        } catch (DateTimeParseException e) {
            return fail("transactionDate must be in yyyy-MM-dd format");
        }

        SalesTransaction t = new SalesTransaction();
        t.setTransactionId(transactionId);
        t.setCustomerName(customer);
        t.setProductName(product);
        t.setQuantity(quantity);
        t.setUnitPrice(price);
        t.setTransactionDate(date);
        t.setFileId(fileId);
        return new ValidationResult(t, null);
    }

    private ValidationResult fail(String reason) {
        return new ValidationResult(null, reason);
    }
}
