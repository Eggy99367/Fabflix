import React from "react";
import style from "../styles/movie_card.module.css"

function MovieCard ({number, movie,}) {
    return (
        <div className={style.card}>
            <div className={style.number_container}>
                <p>1</p>
            </div>
            <div className={style.poster_container}>
            </div>
            <div className={style.info_container}>
                <div className={style.row}>
                    <p className={style.movie_title}>Movie Title</p>
                    <p className={style.rating}>⭐️ 9.3</p>
                </div>
                <div className={style.row}>
                    <p>2004</p>
                    <p>director: <a>director_name</a></p>
                </div>
                <div className={style.more_info_container}>
                    <div className={style.genres_column}>
                        <div className={style.more_info_title}>
                            <p>Genres</p>
                        </div>
                        <p>1</p>
                        <p>1</p>
                        <p>1</p>
                    </div>
                    <div className={style.stars_column}>
                        <div className={style.more_info_title}>
                            <p>Stars</p>
                        </div>
                        <p>1</p>
                        <p>1</p>
                        <p>1</p>
                    </div>
                </div>
            </div>
            <div className={style.price_container}>
                <p className={style.price}>$15.99</p>
                <button className={style.add_to_cart_btn}>ADD TO CART</button>
            </div>
        </div>
    );
}

export default MovieCard;