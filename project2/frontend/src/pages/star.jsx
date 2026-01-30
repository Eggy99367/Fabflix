import React, {useState, useEffect} from "react";
import { useLocation, useSearchParams, useNavigate, Link } from "react-router-dom";
import API from "../services/api";
import baseUrl from "../services/baseUrl";
import style from "../styles/single_result.module.css";
import MainLayout from "../layouts/MainLayout";
import MovieCard from "../components/MovieCard";
import { ReactComponent as ReturnIcon } from "../assets/svgs/return-icon.svg";

function Star () {
    const [searchParams] = useSearchParams();
    const location = useLocation();

    const starId = searchParams.get("id");
    const [star, setStar] = useState({})

    useEffect(() => {
        API.get("api/star?id=" + starId)
            .then(res => {
                console.log(res);
                setStar(res.data);
            })
            .catch(err => console.error("Fetch Movie Error:", err.response?.status))
    }, [location.search])

    return (
        <MainLayout>
            <div className={style.top_padding_container}>
                <Link to={`/movie_list?${star.query}`}>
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
                        <p className={style.title}>{star.name}</p>
                        <p className={style.info}>Year of Birth: {star.year_of_birth || "N/A"}</p>
                    </div>
                </div>
                <div className={style.cards_container}>
                    <p className={style.cards_title}>Movies</p>
                    {
                        star.movies?.sort((a, b) => {
                            if(a.year === b.year){
                                return a.title.localeCompare(b.title)
                            }
                            return b.year - a.year
                        }).map(((movie, index) => (
                            <MovieCard number={index} movie={movie} />
                        )))
                    }
                </div>
            </div>
        </MainLayout>
    );
}

export default Star;