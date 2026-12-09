package com.tania.fileprocessor.service;

import com.tania.fileprocessor.model.SalesTransaction;

public record ValidationResult (SalesTransaction transaction,String error){
    public boolean isValid(){
        return error==null;
    }
}
