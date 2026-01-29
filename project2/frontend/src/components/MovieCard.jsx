import React from "react";
import style from "../styles/movie_card.module.css"
import { Link } from "react-router-dom";
import baseUrl from "../services/baseUrl";
import AddToCartBtn from "./AddToCartBtn";

function MovieCard ({number, movie}) {
    return (
        <div className={style.card}>
            <div className={style.number_container}>
                <p>{number + 1}</p>
            </div>
            <div className={style.poster_container}>
            </div>
            <div className={style.info_container}>
                <div className={style.row}>
                    <p className={style.movie_title}><Link to={`/movie?id=${movie.id}`}>{movie.title}</Link></p>
                    {/*<p className={style.rating}>⭐️ {movie.rating || "N/A"}</p>*/}
                </div>
                <div className={style.row}>
                    <p>{movie.year}</p>
                    <p>director: <Link>{movie.director}</Link></p>
                </div>
                <div className={style.more_info_container}>
                    <div className={style.genres_column}>
                        <div className={style.more_info_title}>
                            <p>Genres</p>
                        </div>
                        {
                            movie.genres.sort().slice(0, 3).map((genre) => (
                                <p><Link to={`/movie_list?genre=${genre}`}>{genre}</Link></p>
                            ))
                        }
                    </div>
                    <div className={style.stars_column}>
                        <div className={style.more_info_title}>
                            <p>Stars</p>
                        </div>
                        {
                            movie.stars.sort((a, b) => {
                                if(a.movie_count === b.movie_count){
                                    return a.name.localeCompare(b.name)
                                }
                                return b.movie_count - a.movie_count
                            }).slice(0, 3).map((star) => (
                                <p><Link to={`/star?id=${star.id}`}>{star.name}</Link></p>
                            ))
                        }
                    </div>
                </div>
            </div>
            <div className={style.price_container}>
                <p className={style.price}>⭐️ {movie.rating || "N/A"}</p>
                <p className={style.price}>${movie.price.toFixed(2)}</p>
                {/*<button className={style.add_to_cart_btn}>ADD TO CART</button>*/}
                <AddToCartBtn id={movie.id}/>
            </div>
        </div>
    );
}

export default MovieCard;