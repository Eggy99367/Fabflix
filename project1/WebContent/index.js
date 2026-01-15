function handleMovieResult(resultData) {
    let movieTableBodyElement = jQuery("#movie_table_body");
    for (let i = 0; i < resultData.length; i++) {

        let rowHTML = "";
        rowHTML += "<tr>";
        rowHTML += "<th>" + String(i + 1) + "</th>";
        rowHTML +=
            "<th>" +
            '<a href="single-movie.html?id=' + resultData[i]['id'] + '">'
            + resultData[i]["title"] +
            '</a>' +
            "</th>";
        rowHTML += "<th>" + resultData[i]["year"] + "</th>";
        rowHTML += "<th>" + resultData[i]["director"] + "</th>";
        rowHTML += "<th>" + resultData[i]["genres"] + "</th>";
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
        rowHTML += "<th>" + starsContent + "</th>";
        rowHTML += "<th>" + resultData[i]["rating"] + "</th>";
        rowHTML += "</tr>";

        // Append the row created to the table body, which will refresh the page
        movieTableBodyElement.append(rowHTML);
    }
}

jQuery.ajax({
    dataType: "json", // Setting return data type
    method: "GET", // Setting request method
    url: "api/movies", // Setting request url, which is mapped by StarsServlet in Stars.java
    success: (resultData) => handleMovieResult(resultData) // Setting callback function to handle data returned successfully by the StarsServlet
});