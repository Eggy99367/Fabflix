import React, {useState, useEffect, use} from "react";
import { useLocation, useSearchParams, useNavigate, Link } from "react-router-dom";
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
    const navigate = useNavigate();

    const page = parseInt(searchParams.get("page")) || 1;

    const rpp = parseInt(searchParams.get("rpp")) || 25;
    const order = parseInt(searchParams.get("order")) || 0;
    const [resultCnt, setResultCnt] = useState(0);
    const [genres, setGenres] = useState([])
    const [movies, setMovies] = useState([])

    const alphabets = [...Array.from({ length: 26 }, (_, i) => String.fromCharCode(65 + i)), ...Array.from({ length: 10 }, (_, i) => String.fromCharCode(48 + i)), '*'];

    const rppOptions = [
        {key: 10, value: 10},
        {key: 25, value: 25},
        {key: 50, value: 50},
        {key: 100, value: 100},
    ]

    const orderOptions = [
        {key: "rating ↓, title ↑", value: 0},
        {key: "rating ↓, title ↓", value: 1},
        {key: "rating ↑, title ↑", value: 2},
        {key: "rating ↑, title ↓", value: 3},
        {key: "title ↓, rating ↑", value: 4},
        {key: "title ↓, rating ↓", value: 5},
        {key: "title ↑, rating ↑", value: 6},
        {key: "title ↑, rating ↓", value: 7},
    ]

    const getHref = (param_name, value) => {
        const params = new URLSearchParams(searchParams);
        params.set(param_name, value);
        params.delete("page");
        return `${location.pathname}?${params.toString()}`
    }

    const handleRppChange = (value) => {
        console.log(value);
        navigate(getHref("rpp", value));
    }

    const handleOrderChange = (value) => {
        console.log(value);
        navigate(getHref("order", value));
    }

    useEffect(() => {
        API.post("/api/genres")
            .then(res => setGenres(res.data))
            .catch(err => {
                console.error("Fetch Genres Error:", err.response?.status);
            });
    }, []);

    useEffect(() => {
        API.get("api/movies" + location.search)
            .then(res => {
                setMovies(res.data.movies);
                setResultCnt(res.data.result_count);
                console.log(res);
            })
            .catch(err => console.error("Fetch Movies Error:", err.response?.status))
    }, [location.search])

    return (
      <MainLayout>
        <div className={style.top_padding_container}>
            <Link to={`/`}>
                <div className={style.return_container}>
                    <ReturnIcon className={style.return_icon}/>
                    <p>return to home</p>
                </div>
            </Link>
        </div>
        <div className={style.content_container}>
            <div className={style.browse_container}>
                <div className={style.browse_category}>
                    <h3>Browse Genres</h3>
                    {genres.map((genre) => (
                        <Link key={genre} to={`/movie_list?genre=${genre}`}>{genre}</Link>
                    ))}
                </div>
                <div className={style.browse_category}>
                    <h3>Browse Title</h3>
                    {alphabets.map((letter) => (
                        <Link key={letter} to={`/movie_list?startWith=${letter}`}>{letter}</Link>
                    ))}
                </div>
            </div>
            <div className={style.list_container}>
                <div className={style.display_options_container}>
                    <div className={style.display_setting_container}>
                        <p>{(page - 1) * rpp + 1}-{Math.min(page * rpp, resultCnt)} of {resultCnt} results</p>
                        <p>display
                            <select value={rpp} className={style.rpp_select} onChange={(e) => {handleRppChange(e.target.value)}}>
                                {rppOptions.map((option) => (
                                    <option key={option.value} value={option.value}>
                                        {option.value}
                                    </option>
                                ))}
                            </select>
                            results per page
                        </p>
                    </div>
                    <select value={order} onChange={(e) => {handleOrderChange(e.target.value)}}>
                        {orderOptions.map((option) => (
                            <option key={option.key} value={option.value}>
                                {option.key}
                            </option>
                        ))}
                    </select>
                </div>
                <div className={style.movie_cards_container}>
                    {movies.map((movie, index) => (
                        <MovieCard number={(page - 1) * rpp + index} movie={movie}/>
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