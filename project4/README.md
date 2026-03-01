- # General
  - #### Team#: ig_piggy_bobby_chen

  - #### Names: Vincent Chen, Pearl Chang

  - #### Project 5 Video Demo Link: [Part 1 + 2 Demo Video](https://drive.google.com/file/d/1owMF8CTzckdMkzlq150hC90rtfyDbeIT/view?usp=sharing) [https://drive.google.com/file/d/1owMF8CTzckdMkzlq150hC90rtfyDbeIT/view?usp=sharing]

  - #### Collaborations and Work Distribution:
    - Vincent Chen: task 1-2 & 4
    - Pearl Chang: task 3-5


- # Connection Pooling
  - #### Include the filename/path of all code/configuration files in GitHub of using JDBC Connection Pooling.
    - [context.xml](./WebContent/META-INF/context.xml)
  - #### Explain how Connection Pooling is utilized in the Fabflix code.
    - Connection Pooling is managed by Tomcat. The DataSource is initialized in the Servlets init() method. When getConnection() is called, a pre-allocated connection is retrieved from the pool, reducing the latency caused by manual connection establishment.
  - #### Explain how Connection Pooling works with two backend SQL.
    - In the scaled version, separate pools are used for Master (write) and Slave (read) nodes to ensure efficient resource management across multiple database instances.

- # Master/Slave
  - #### Include the filename/path of all code/configuration files in GitHub of routing queries to Master/Slave SQL.
    - [context.xml](./WebContent/META-INF/context.xml)
    - [AdminLoginServlet.java](./src/AdminLoginServlet.java)
    - [AutoCompleteServlet.java](./src/AutoCompleteServlet.java)
    - [CartItem.java](./src/CartItem.java)
    - [GenresServlet.java](./src/GenresServlet.java)
    - [LoginServlet.java](./src/LoginServlet.java)
    - [MoviesServlet.java](./src/MoviesServlet.java)
    - [OrderServlet.java](./src/OrderServlet.java)
    - [SchemaServlet.java](./src/SchemaServlet.java)
    - [SingleMovieServlet.java](./src/SingleMovieServlet.java)
    - [SingleStarServlet.java](./src/SingleStarServlet.java)
  - #### How read/write requests were routed to Master/Slave SQL?
    - Read and write requests were routed using MySQL Router, which directed write operations to the Master node and read queries to the Slave node. This was implemented in the code by configuring the Servlet to use a specific Resource that pointed to the appropriate router port based on whether the transaction was a read or a write.


- # JMeter TS/TJ Time Logs
  - #### Instructions of how to use the `log_processing.*` script to process the JMeter logs.
    - You may need to modify the log file path in [LogProcessor.java](./src/LogProcessor.java) first, then run...
    - cd ./src
    - javac LogProcessor.java
    - sudo java LogProcessor

- # JMeter TS/TJ Time Measurement Report

| **Single-instance Version Test Plan**          | **Graph Results Screenshot** | **Average Query Time(ms)** | **Average Search Servlet Time(ms)** | **Average JDBC Time(ms)** | **Analysis** |
|------------------------------------------------|------------------------------|----------------------------|-------------------------------------|---------------------------|--------------|
| Case 1: HTTP/1 thread                          | ![](/img/case1.png)          | 69                         | 2.81                                | 2.68                      | Baseline performance. Network latency accounts for the majority of query time.           |
| Case 2: HTTP/10 threads                        | ![](/img/case2.png)          | 69                         | 4.17                                | 3.89                      | Higher concurrency causes a slight increase in TS due to resource contention.           |
| Case 3: HTTPS/10 threads                       | ![](/img/case3.png)          | 103                        | 3.58                                | 3.35                      | Significant increase in Query Time due to SSL/TLS encryption/decryption overhead.           |
| Case 4: HTTP/10 threads/No connection pooling  | ![](/img/case4.png)          | 74                         | 5.65                                | 5.27                      | TS and TJ increased because creating new DB connections for every request is expensive.           |

| **Scaled Version Test Plan**                   | **Graph Results Screenshot** | **Average Query Time(ms)** | **Average Search Servlet Time(ms)** | **Average JDBC Time(ms)** | **Analysis** |
|------------------------------------------------|------------------------------|----------------------------|-------------------------------------|---------------------------|--------------|
| Case 1: HTTP/1 thread                          | ![](/img/case5.png)          | 71                         | 3.56                                | 3.40                      | Similar to single-instance; slight overhead from Apache proxying.           |
| Case 2: HTTP/10 threads                        | ![](/img/case6.png)          | 81                         | 5.63                                | 5.31                      | Scaled version handles concurrency but introduces proxy and coordination overhead.           |
| Case 3: HTTP/10 threads/No connection pooling  | ![](/img/case7.png)          | 73                         | 5.49                                | 5.18                      | Connection establishment latency is the primary bottleneck without pooling.           |