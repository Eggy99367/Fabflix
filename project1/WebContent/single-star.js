/**
 * This example is following frontend and backend separation.
 *
 * Before this .js is loaded, the html skeleton is created.
 *
 * This .js performs three steps:
 *      1. Get parameter from request URL so it know which id to look for
 *      2. Use jQuery to talk to backend API to get the json data.
 *      3. Populate the data to correct html elements.
 */


/**
 * Retrieve parameter from request URL, matching by parameter name
 * @param target String
 * @returns {*}
 */
function getParameterByName(target) {
    // Get request URL
    let url = window.location.href;
    // Encode target parameter name to url encoding
    target = target.replace(/[\[\]]/g, "\\$&");

    // Ues regular expression to find matched parameter value
    let regex = new RegExp("[?&]" + target + "(=([^&#]*)|&|#|$)"),
        results = regex.exec(url);
    if (!results) return null;
    if (!results[2]) return '';

    // Return the decoded parameter value
    return decodeURIComponent(results[2].replace(/\+/g, " "));
}

/**
 * Handles the data returned by the API, read the jsonObject and populate data into html elements
 * @param resultData jsonObject
 */

function handleResult(resultData) {
    let dob = resultData[0]['star_dob'];
    if(dob == null) dob = "unknown"
    let starNameElement = jQuery("#star_name");
    starNameElement.html("<p>" + resultData[0]["star_name"] + "</p>");
    let dateOfBirthElement = jQuery("#date_of_birth");
    dateOfBirthElement.html("<p>Date of Birth: " + dob + "</p>");

    let movieCardContainerElement = jQuery("#movie-cards-container");
    for (let i = 0; i < resultData.length; i++) {
        let movie = resultData[i];
        console.log(movie);
        let cardHTML = "";
        cardHTML += "<div class=\"card\">\n" +
            "        <div class=\"card-row-container\">\n" +
            `          <p class=\"card-row\">${i + 1}</p>\n` +
            "        </div>\n" +
            "        <div class=\"card-content-container\">\n" +
            `          <p class=\"card-title\"><a href="single-movie.html?id=${movie['movie_id']}">${movie['movie_title']}</a></p>\n` +
            `          <p class=\"card-info\">Year: ${movie['movie_year']}</p>\n` +
            `          <p class=\"card-info\">Director: ${movie['movie_director']}</p>\n` +
            "        </div>\n" +
            "      </div>";

        movieCardContainerElement.append(cardHTML);
    }
}

/**
 * Once this .js is loaded, following scripts will be executed by the browser\
 */

// Get id from URL
let starId = getParameterByName('id');

// Makes the HTTP GET request and registers on success callback function handleResult
jQuery.ajax({
    dataType: "json",  // Setting return data type
    method: "GET",// Setting request method
    url: "api/single-star?id=" + starId, // Setting request url, which is mapped by StarsServlet in Stars.java
    success: (resultData) => handleResult(resultData) // Setting callback function to handle data returned successfully by the SingleStarServlet
});