import React from "react";
import style from "../styles/movie_card.module.css"
import baseUrl from "../services/baseUrl";

function StarCard ({number, star}) {
    return (
        <div className={style.star_card}>
            <div className={style.star_number_container}>
                <p>{number + 1}</p>
            </div>
            <div className={style.info_container}>
                <p className={style.movie_title}><a href={`${baseUrl}/star?id=${star.id}`}>{star.name}</a></p>
                <p>Year of Birth: <a>{star.year || "N/A"}</a></p>
            </div>
        </div>
    );
}

export default StarCard;