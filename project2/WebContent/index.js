function handleMovieResult(resultData) {
    let movieTableBodyElement = jQuery("#movie_table_body");
    let movieCardsContainerElement = jQuery("#top-20-movie-cards-container");
    for (let i = 0; i < resultData.length; i++) {
        let movie = resultData[i]
        let cardHTML = "";
        let starsContent = "";
        let stars = resultData[i]["stars"].split(", ");
        for(let j = 0; j < stars.length; j++){
            let star_info = stars[j].split(":");
            starsContent += '<a href="single-star.html?id=' + star_info[0] + '">'
                + star_info[1] + "</a>";
            if(j !== stars.length - 1){
                starsContent += ", ";
            }
        }
        cardHTML += "<div class=\"card\">\n" +
            "        <div class=\"card-row-container\">\n" +
            `          <p class=\"card-row\">${i + 1}</p>\n` +
            "        </div>\n" +
            "        <div class=\"card-content-container\">\n" +
            `          <p class=\"card-title\"><a href="single-movie.html?id=${movie['id']}">${movie['title']}</a> [${movie['year']}]</p>\n` +
            `          <p class=\"card-info\">Director: <b>${movie['director']}</b></p>\n` +
            `          <p class=\"card-info\">Genres: <b>${movie['genres']}</b></p>\n` +
            `          <p class=\"card-info\">Stars: <b>${starsContent}</b></p>\n` +
            "        </div>\n" +
            "        <div class=\"card-rating-container\">\n" +
            `          <p class=\"card-rating\"><b>${movie['rating']}</b> ⭐️</p>\n` +
            "        </div>\n" +
            "      </div>";

        movieCardsContainerElement.append(cardHTML);
    }
}

jQuery.ajax({
    dataType: "json", // Setting return data type
    method: "GET", // Setting request method
    url: "api/movies", // Setting request url, which is mapped by StarsServlet in Stars.java
    success: (resultData) => handleMovieResult(resultData) // Setting callback function to handle data returned successfully by the StarsServlet
});