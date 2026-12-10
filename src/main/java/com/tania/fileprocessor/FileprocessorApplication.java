package com.tania.fileprocessor;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;


import org.springframework.boot.SpringApplication;


@SpringBootApplication
@EnableAsync
public class FileprocessorApplication {

	public static void main(String[] args) {
		SpringApplication.run(FileprocessorApplication.class, args);
	}

}
