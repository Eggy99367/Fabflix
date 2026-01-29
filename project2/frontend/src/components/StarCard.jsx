import React from "react";
import style from "../styles/movie_card.module.css"
import { Link } from "react-router-dom";
import baseUrl from "../services/baseUrl";

function StarCard ({number, star}) {
    return (
        <div className={style.star_card}>
            <div className={style.star_number_container}>
                <p>{number + 1}</p>
            </div>
            <div className={style.info_container}>
                <p className={style.movie_title}><Link to={`/star?id=${star.id}`}>{star.name}</Link></p>
                <p>Year of Birth: <Link>{star.year || "N/A"}</Link></p>
            </div>
        </div>
    );
}

export default StarCard;