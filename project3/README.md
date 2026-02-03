# CS122B Project 2 – Developing Fabflix Website

## Project Information
* [**Demo Video Link**](https://youtu.be/SxZNeOlNzNQ): [https://youtu.be/SxZNeOlNzNQ]

## Contribution
- Vincent Chen: Backend structures + Frontend services
- Pearl Chang: Frontend wire framming + Styling

---

## Substring Matching Design
In this project, we implemented flexible search functionalities using substring matching for specific fields to enhance user experience.

### Implementation Details
* **SQL Operator**: We utilize the `LIKE` operator combined with the `%` wildcard for pattern matching.
* **Target Fields**:
    * **Title**: Matches keywords anywhere in the title using `LIKE '%keyword%'`.
    * **Director**: Matches keywords anywhere in the director's name using `LIKE '%keyword%'`.
    * **Star's Name**: Matches keywords anywhere in the star's name using `LIKE '%keyword%'`.
* **Exact Match Fields**:
    * **Year**: Per project requirements, this field does not support substring matching and uses the `=` operator for exact numerical matching.
* **Logic**: Multiple search conditions are combined using `AND` logic within the backend Servlet to ensure results satisfy all specified criteria.

---

## Browsing Design
Customers can browse movies by genre or by title through the Main Page.

* **Browse by Title**:
    * Provides a sorted list of alphanumeric characters (0-9, A-Z).
    * Includes a special `*` character to find titles starting with non-alphanumeric characters.
    * **SQL Implementation**: For the `*` character, we use the MySQL regex `REGEXP '^[a-z|A-Z|0-9]'` to fetch relevant titles.
* **Browse by Genre**:
    * Genres are retrieved dynamically from the database and sorted alphabetically.

---

## Pagination and Sorting
* **Sorting**:
    * Users can sort results by (Title, Rating) or (Rating, Title) in both ascending and descending orders.
    * Tie-breaking is handled by the second sorting attribute (e.g., if sorting by Rating, Title is used to break ties).
* **Pagination**:
    * Implemented using `LIMIT` and `OFFSET` in SQL queries.
    * Users can select the number of results per page (N): 10, 25, 50, or 100.
    * Data is fetched from the database per page.

---

## Jump Functionality & Session Management
* **State Maintenance**: We use **HTTP Sessions** to store the search/browse parameters (Query String).
* **Behavior**: When a user navigates from the Movie List to a Single Movie/Star page and then clicks the "return" button, the application retrieves the stored query from the session. This ensures the user returns to the exact same page, sorting order, and result set without using browser history or hardcoded URLs.

---

## Shopping Cart & Payment
* **Storage**: Items in the shopping cart are stored in the `HttpSession`, not the database.
* **Pricing**: Random prices are generated for movies.
* **Checkout & Sales**:
    * The Payment Page validates user input (First Name, Last Name, Credit Card Number, Expiration Month and Year) against the `credit_cards` table.
    * Upon a successful transaction, the order is recorded in the `sales` table.
    * The `sales` table was altered to support multiple quantities and multiple items per order.