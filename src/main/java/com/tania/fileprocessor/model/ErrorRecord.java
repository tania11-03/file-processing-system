package com.tania.fileprocessor.model;

import jakarta.persistence.*;

@Entity
@Table(name="error_records")
public class ErrorRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long field;
    @Column(name="row_num")
    private long rowNumber;
    @Column(length=1000)
    private String rawRow;
    private String reason;

    public Long getId() {
        return id;
    }



    public Long getField() {
        return field;
    }

    public void setField(Long field) {
        this.field = field;
    }

    public long getRowNumber() {
        return rowNumber;
    }

    public void setRowNumber(long rowNumber) {
        this.rowNumber = rowNumber;
    }

    public String getRawRow() {
        return rawRow;
    }

    public void setRawRow(String rawRow) {
        this.rawRow = rawRow;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
