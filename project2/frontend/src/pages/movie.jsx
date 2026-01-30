import React, {useState, useEffect} from "react";
import { useLocation, useSearchParams, useNavigate, Link } from "react-router-dom";
import API from "../services/api";
import baseUrl from "../services/baseUrl";
import style from "../styles/single_result.module.css";
import MainLayout from "../layouts/MainLayout";
import StarCard from "../components/StarCard";
import AddToCartBtn from "../components/AddToCartBtn";
import { ReactComponent as ReturnIcon} from "../assets/svgs/return-icon.svg";

function Movie () {
    const [searchParams] = useSearchParams();
    const location = useLocation();

    const movieId = searchParams.get("id");
    const [movie, setMovie] = useState({})

    useEffect(() => {
        API.get("api/movie?id=" + movieId)
            .then(res => {
                console.log(res);
                setMovie(res.data);
            })
            .catch(err => console.error("Fetch Movie Error:", err.response?.status))
    }, [location.search])

    return (
        <MainLayout>
            <div className={style.top_padding_container}>
                <Link to={`/movie_list?${movie.query}`}>
                    <div className={style.return_container}>
                        <ReturnIcon className={style.return_icon}/>
                        <p>return</p>
                    </div>
                </Link>
            </div>
            <div className={style.content_container}>
                <div className={style.info_container}>
                    <div className={style.photo}></div>
                    <div className={style.left_info_container}>
                        <p className={style.title}>{movie.title}</p>
                        <div className={style.tags_container}>
                            {movie.genres?.sort().map((genre) => (
                                <Link key={genre} className={style.tag} to={`/movie_list?genre=${genre}`}>
                                    {genre}
                                </Link>
                            ))}
                        </div>
                        <p className={style.info}>Year: {movie.year}</p>
                        <p className={style.info}>Director: {movie.director}</p>
                    </div>
                    <div className={style.right_info_container}>
                        <p className={style.title}>⭐️{movie.rating}</p>
                        <p className={style.title}>${movie.price?.toFixed(2)}</p>
                        <AddToCartBtn id={movieId}/>
                    </div>
                </div>
                <div className={style.cards_container}>
                    <p className={style.cards_title}>Stars</p>
                    {
                        movie.stars?.sort((a, b) => {
                            if(a.movie_count === b.movie_count){
                                return a.name.localeCompare(b.name)
                            }
                            return b.movie_count - a.movie_count
                        }).map(((star, index) => (
                            <StarCard number={index} star={star} />
                        )))
                    }
                </div>
            </div>
        </MainLayout>
    );
}

export default Movie;