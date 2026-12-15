package com.tania.fileprocessor;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "1. Health Check", description = "Check if the server is up and running")
public class HealthController {
    @Operation(
            summary = "Check application health",
            description = "Returns a simple status message confirming the API is online."
    )
    @GetMapping
    public String health(){
        return "OK";
    }
}
