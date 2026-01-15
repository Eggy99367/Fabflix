function getParameterByName(target) {
    let url = window.location.href;
    target = target.replace(/[\[\]]/g, "\\$&");

    let regex = new RegExp("[?&]" + target + "(=([^&#]*)|&|#|$)"),
        results = regex.exec(url);
    if (!results) return null;
    if (!results[2]) return '';

    return decodeURIComponent(results[2].replace(/\+/g, " "));
}

function handleSingleMovieResult(resultData) {
    // console.log(resultData)
    let movieTitleElement = jQuery("#movie_title");
    movieTitleElement.html("<p>" + resultData["title"] + "</p>");
    let movieYearElement = jQuery("#movie_year");
    movieYearElement.html("<p>Year: " + resultData["year"] + "</p>");
    let movieDirectorElement = jQuery("#movie_director");
    movieDirectorElement.html("<p>Director: " + resultData["director"] + "</p>");
    let movieGenresElement = jQuery("#movie_genre");
    movieGenresElement.html("<p>Genres: " + JSON.parse(resultData["genres"]).join(", ") + "</p>");
    let movieRatingElement = jQuery("#movie_rating");
    movieRatingElement.html("<p>Rating: " + resultData["rating"] + "/10</p>");
    let starTableBodyElement = jQuery("#star_table_body");
    let stars = JSON.parse(resultData["stars"]);
    for (let i = 0; i < stars.length; i++) {
        let star = stars[i];
        let rowHTML = "";
        rowHTML += "<tr>";
        rowHTML += "<th>" + String(i + 1) + "</th>";
        rowHTML +=
            "<th>" +
            '<a href="single-star.html?id=' + star['id'] + '">'
            + star["name"] +
            '</a>' +
            "</th>";
        rowHTML += "<th>" + star["year"] + "</th>";
        rowHTML += "</tr>";

        starTableBodyElement.append(rowHTML);
    }
}

let movieId = getParameterByName('id')

jQuery.ajax({
    dataType: "json",
    method: "GET",
    url: "api/single-movie?id=" + movieId,
    success: (resultData) => handleSingleMovieResult(resultData)
});