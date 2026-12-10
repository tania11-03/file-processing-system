package com.tania.fileprocessor.batch;

import com.tania.fileprocessor.service.RowValidator;
import org.springframework.batch.infrastructure.item.ItemProcessor;

public class RowProcessor implements ItemProcessor<RawRow,ProcessedRow> {

    private final RowValidator validator;
    private final Long fileId;
    public RowProcessor(RowValidator validator,Long fileId){
        this.validator=validator;
        this.fileId=fileId;
    }
    public ProcessedRow process(RawRow item){
        return new ProcessedRow(item.rowNumber(),item.line(),
                validator.validate(item.line(), fileId));
    }
}
