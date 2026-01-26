import React, {useState, useEffect} from "react";
import { useLocation, useSearchParams } from "react-router-dom";
import style from "../styles/movie_list.module.css"
import API from "../services/api";
import baseUrl from "../services/baseUrl";
import MainLayout from "../layouts/MainLayout";
import PageNav from "../components/PageNav";
import MovieCard from "../components/MovieCard";

import { ReactComponent as ReturnIcon} from "../assets/svgs/return-icon.svg";

function MovieList () {
    const [searchParams] = useSearchParams();
    const location = useLocation();

    const page = parseInt(searchParams.get("page")) || 1;

    const [rpp, setRpp] = useState(parseInt(searchParams.get("rpp")) || 25);
    const [resultCnt, setResultCnt] = useState(103);
    const [genres, setGenres] = useState([])
    const [movies, setMovies] = useState([])

    const alphabets = [...Array.from({ length: 26 }, (_, i) => String.fromCharCode(65 + i)), '*'];

    const rppOptions = [
        {key: 10, value: 10},
        {key: 25, value: 25},
        {key: 50, value: 50},
        {key: 100, value: 100},
    ]

    const orderOptions = [
        {key: "first rating then title - high to low", value: 0},
        {key: "first rating then title - low to high", value: 1},
        {key: "first title then rating - high to low", value: 2},
        {key: "first title then rating - low to high", value: 3},
    ]

    useEffect(() => {
        API.post("/api/genres")
            .then(res => setGenres(res.data))
            .catch(err => {
                console.error("Fetch Genres Error:", err.response?.status);
            });
        API.get("api/movies" + location.search)
            .then(res => {
                setMovies(res.data);
                console.log(res);
                console.log(res.data[1].stars.sort((a, b) => {
                    if(a.movie_count === b.movie_count){
                        return a.name.localeCompare(b.name)
                    }
                    return b.movie_count - a.movie_count
                }));
            })
            .catch(err => console.error("Fetch Movies Error:", err.response?.status))
    }, [])

    return (
      <MainLayout>
        <div className={style.top_padding_container}>
            <a href={`${baseUrl}/`}>
                <div className={style.return_container}>
                    <ReturnIcon className={style.return_icon}/>
                    <p>return to home</p>
                </div>
            </a>
        </div>
        <div className={style.content_container}>
            <div className={style.browse_container}>
                <div className={style.browse_category}>
                    <h3>Browse Genres</h3>
                    {genres.map((genre) => (
                        <a key={genre} href={`${baseUrl}/movie_list?genre=${genre}`}>{genre}</a>
                    ))}
                </div>
                <div className={style.browse_category}>
                    <h3>Browse Title</h3>
                    {alphabets.map((letter) => (
                        <a key={letter} href={`${baseUrl}/movie_list?startWith=${letter}`}>{letter}</a>
                    ))}
                </div>
            </div>
            <div className={style.list_container}>
                <div className={style.display_options_container}>
                    <div className={style.display_setting_container}>
                        <p>{(page - 1) * rpp + 1}-{Math.min(page * rpp, resultCnt)} of 100 results</p>
                        <p>display
                            <select value={rpp} className={style.rpp_select} onChange={(e) => {setRpp(e.target.value)}}>
                                {rppOptions.map((option) => (
                                    <option key={option.value} value={option.value}>
                                        {option.value}
                                    </option>
                                ))}
                            </select>
                            results per page
                        </p>
                    </div>
                    <select value={rpp} onChange={(e) => {setRpp(e.target.value)}}>
                        <option value="" disabled>Select an option</option>
                        {orderOptions.map((option) => (
                            <option key={option.key} value={option.value}>
                                {option.key}
                            </option>
                        ))}
                    </select>
                </div>
                <div className={style.movie_cards_container}>
                    {movies.map((movie, index) => (
                        <MovieCard number={index} movie={movie}/>
                    ))}
                </div>
                <PageNav
                    curPage={page}
                    rpp={rpp}
                    resultCnt={resultCnt}
                    condition={{test: "test"}}
                />
            </div>
        </div>
      </MainLayout>
    );
}

export default MovieList;