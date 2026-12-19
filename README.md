File Processing System

A Spring Boot backend that validates and loads large CSV sales files into MySQL using Spring Batch. Valid rows are saved, invalid rows are logged with the reason they failed, and a failed job can be restarted from where it stopped.

Highlights

• Processes 100,000 rows in about 38 seconds in chunks of 1,000 rows (see Results)

• Every invalid row is reported with its row number and reason

• Duplicate transaction IDs are detected and reported, never saved twice

• A failed job resumes from its last saved checkpoint

• Documented with Swagger and protected by an API key

Features

• CSV upload with file type, empty-file and header checks

• Row-level validation: missing fields, non-numeric quantity or price, zero or negative values, wrong date format, wrong column count

• Chunked processing with Spring Batch, run in the background so the upload returns immediately

• Status tracking: PENDING, PROCESSING, COMPLETED, FAILED

• Downloadable error report (CSV) for invalid and duplicate rows

• Duplicate detection on transactionId, within a file and against existing data

• Restart after failure from the last saved checkpoint

• Swagger UI for trying the API, and API key protection on all /files endpoints

• JUnit 5 and Mockito unit tests

Tech stack

Area	Technology
Language	Java 21
Framework	Spring Boot 4, Spring Batch 6, Spring Data JPA
Database	MySQL
API docs	springdoc-openapi (Swagger UI)
Testing	JUnit 5, Mockito
Build	Maven

How it works

1. A user uploads a CSV with POST /files. The file is saved to disk and a record is created with status PENDING.
2. A background job reads the file one line at a time, so memory use stays small even for large files.
3. Each row is validated. Every 1,000 rows (one chunk), valid rows are saved to sales_transactions and invalid or duplicate rows are saved to error_records.
4. The last processed row number is saved in the same database transaction as the chunk. If a chunk fails, both are rolled back together.
5. The status becomes COMPLETED or FAILED. A failed file can be resumed with POST /files/{id}/restart, which continues after the last saved row.
   Upload CSV --> save file + record (PENDING)
   |
   v
   Background batch job
   Reader (one line at a time) --> Processor (validate row)
   |
   v
   Writer, every 1,000 rows:
   valid rows      --> sales_transactions
   invalid/duplicate --> error_records
   last row number --> file_upload (checkpoint)
   |
   v
   COMPLETED  or  FAILED (restart available)

API endpoints

Method	URL	Purpose

POST	/files	Upload a CSV and start processing

GET	/files	List all uploads

GET	/files/{id}	Status and row counts for one upload

GET	/files/{id}/errors	Download the error report as CSV

POST	/files/{id}/restart	Resume a failed job

GET	/health	Health check (no key needed)


All /files endpoints need the header X-API-KEY. Swagger UI is at http://localhost:8081/swagger-ui/index.html.

CSV format

transactionId,  customerName,    productName, quantity, unitPrice,   transactionDate

T001,  Asha,    Keyboard,  2,  799.00,  2026-11-01

Column 	Rule 

transactionId	Required, must be unique

customerName	Required

productName	Required

quantity	Whole number greater than 0

unitPrice	Number greater than 0

transactionDate	Format yyyy-MM-dd

Results

Measured locally with chunk size 1,000. 

Times are the Spring Batch step duration reported in the application log.



File  	     Rows	    Valid	   Errors	  Time

Test file 1	  10,000	    10,000	    0	         14 s

Test file 2	  100,000	 99,000	   1,000	      38 s



In the 100,000-row file, every 100th row has an invalid quantity on purpose.

All 99,000 valid rows were saved with no duplicate transaction IDs, and all 1,000 invalid rows appear in the error report.

Run locally

1. Install Java 21, Maven and MySQL.
2. Create the database:
   CREATE DATABASE fileprocessor;
3. In src/main/resources/application.properties, set spring.datasource.username. Provide the database password and the API key as environment variables:
   ◦ DB_PASSWORD : your MySQL password
   ◦ API_KEY : any text you choose; send it in the X-API-KEY header
4. Run FileprocessorApplication. The app starts on port 8081 and creates its tables automatically.
5. Open Swagger UI, click Authorize, enter your API key, and try POST /files with a CSV file.

Tests

Run all tests with mvn test, or run the src/test folder in IntelliJ. The tests cover:

• Row validation rules (missing values, bad numbers, bad dates, wrong column count)

• The CSV reader, including resuming after a checkpoint

• The writer, including invalid rows and duplicates (with mocked repositories)

• The API key filter (missing key, wrong key, correct key, open health endpoint)

Limitations

• Uploaded files are stored on the local disk.

• Only one CSV layout (sales transactions) is supported.

• Built to run locally; it is not deployed.

• The API key is a simple shared secret, not per-user login.

Possible improvements

• Replace row-by-row inserts with true JDBC batch inserts for higher throughput

• Support Excel files and more than one CSV layout

• Store uploads in cloud storage and add a Docker setup

• Mark jobs left in PROCESSING after a crash as FAILED when the app starts
