# CS122B Project 3 – reCAPTCHA, HTTPS, PreparedStatement, Stored Procedure, CSV Data Loading, Full-Text Search

## Project Information
* [**Demo Page Link**](https://fabflix.yhchen.com:8443/fabflix): [https://fabflix.yhchen.com:8443/fabflix]
* [**Demo Video Link**](https://youtu.be/SxZNeOlNzNQ): [https://youtu.be/SxZNeOlNzNQ]

## Contribution
- Vincent Chen: task 1-5
- Pearl Chang: task 6-7

---

## Implemented Features

### Task 1: Google reCAPTCHA
- Bot Protection: Integrated Google reCAPTCHA v2 into the login.html and dashboard_login.html pages.
- Backend Verification: The login Servlets verify the user's reCAPTCHA response by communicating with the Google API server before allowing authentication.

### Task 2: HTTPS Implementation
- SSL Configuration: Generated a self-signed certificate using keytool and configured an SSL Connector on port 8443 in Tomcat's server.xml.
- Force HTTPS: Configured a security constraint in web.xml using <transport-guarantee>CONFIDENTIAL</transport-guarantee> to automatically redirect all HTTP traffic (Port 8080) to HTTPS (Port 8443).

### Task 3: SQL Injection Prevention (PreparedStatement)
- Security Refactor: Replaced all string-concatenation-based queries with PreparedStatement.
- Parameterization: All user inputs (Search, Login, Dashboard) are passed as parameters using ? placeholders, ensuring the database treats them as data rather than executable code.
- All the sql statements are prepared like this...
-     String query = "select * from creditcards\n" +
                "where firstName = ?\n" +
                "and lastName = ?\n" +
                "and replace(id, ' ', '') = replace(?, ' ', '')\n" +
                "and expiration like ?";

        String insert_query = "INSERT INTO sales (orderId, customerId, movieId, quantity, saleDate) VALUES (?, ?, ?, ?, ?)";
- And all the values are inserted like this...
-     statement.setString(1, first_name);
      statement.setString(2, last_name);
      statement.setString(3, card_number);
      statement.setString(4, year + "-" + month + "%");
- for more information, please view the servlet files in ./src folder.

### Task 4: Encrypted Password Storage
- Jasypt Integration: Used the Java Simplified Encryption library to store passwords as salted hashes in the customers and employees tables.
- Verification: Updated the login module to use VerifyPassword.java logic, comparing user-provided plain text against the encrypted database records.

### Task 5: Employee Dashboard & Stored Procedure
- Metadata Viewer: Displays all table names, column names, and data types for the moviedb schema.
- Stored Procedure (add_movie):
- Created a procedure that manages the insertion of a movie, star, and genre in a single atomic operation.
- Please check out the procedure file at ./load-data.sql
- Logic: Automatically generates new IDs for Stars (nm) and Movies (tt). It checks for existing Stars and Genres to prevent duplication while linking them to the new movie.
- Prevention: Prevents the addition of duplicate movies based on the unique triplet: (Title, Year, Director).

### Task 6: Data Loading Optimization Report
- Implemented a load-data.sql to import large data to the database.
- Two loading time optimization strategies are used in the process...
  - 1.Load data through bulk loading:
    - Instead of using individual INSERT statements or even batch PreparedStatement from the Java application, the program utilizes MySQL's native LOAD DATA INFILE command to stream CSV data directly into staging tables.
    - This strategy maximizes throughput by bypassing the overhead of SQL parsing and network latency, allowing the database engine to stream data directly from the file system into tables at near-wire speed.
    -     LOAD DATA INFILE '/var/lib/mysql-files/movies.csv' INTO TABLE stage_movies FIELDS TERMINATED BY ',' OPTIONALLY ENCLOSED BY '"' ESCAPED BY '' LINES TERMINATED BY '\n' IGNORE 1 LINES;
          LOAD DATA INFILE '/var/lib/mysql-files/stars.csv' INTO TABLE stage_stars FIELDS TERMINATED BY ',' OPTIONALLY ENCLOSED BY '"' ESCAPED BY '' LINES TERMINATED BY '\n' IGNORE 1 LINES;
          LOAD DATA INFILE '/var/lib/mysql-files/genres.csv' INTO TABLE stage_genres FIELDS TERMINATED BY ',' OPTIONALLY ENCLOSED BY '"' ESCAPED BY '' LINES TERMINATED BY '\n' IGNORE 1 LINES;
          LOAD DATA INFILE '/var/lib/mysql-files/stars_in_movies.csv' INTO TABLE stage_sim FIELDS TERMINATED BY ',' OPTIONALLY ENCLOSED BY '"' ESCAPED BY '' LINES TERMINATED BY '\n' IGNORE 1 LINES;
          LOAD DATA INFILE '/var/lib/mysql-files/genres_in_movies.csv' INTO TABLE stage_gim FIELDS TERMINATED BY ',' OPTIONALLY ENCLOSED BY '"' ESCAPED BY '' LINES TERMINATED BY '\n' IGNORE 1 LINES;
          LOAD DATA INFILE '/var/lib/mysql-files/ratings.csv' INTO TABLE stage_ratings FIELDS TERMINATED BY ',' OPTIONALLY ENCLOSED BY '"' ESCAPED BY '' LINES TERMINATED BY '\n' IGNORE 1 LINES;
  - 2.Global Index Suspension (Drop and Rebuild)
    - Before migrating data from staging tables to production tables, the program drops all PRIMARY KEY and FOREIGN KEY constraints. Once the migration is complete, the indexes are rebuilt in a single operation.
    - By deferring index creation, the system avoids the massive I/O cost of constant B-tree rebalancing and uniqueness checks, replacing thousands of random disk writes with a single, high-speed sequential sort.
- Please check out the inconsistency report at the bottom

### Task 7: Full-Text Search
- Boolean Mode Search: Implemented Full-Text Search on the movies.title field.
- Prefix Matching: The search logic automatically appends * to each keyword and uses MATCH...AGAINST in BOOLEAN MODE to provide fast, prefix-based results.

### Extra Credit
- We used an already owned domain name and created a subdomain name for Fabflix.

### Inconsistency Report