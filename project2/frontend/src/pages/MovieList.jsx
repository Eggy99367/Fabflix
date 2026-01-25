import React, { useState, useEffect } from "react";
import MainLayout from "../layouts/MainLayout";
import style from "../styles/movie_list.module.css"
import API from "../services/api";

function MovieList () {
    const [genres, setGenres] = useState([])
    const alphabets = [...Array.from({ length: 26 }, (_, i) => String.fromCharCode(65 + i)), '*'];

    useEffect(() => {
        API.post("/api/genres")
            .then(res => setGenres(res.data))
            .catch(err => {
                console.error("Fetch Genres Error:", err.response?.status);
            });
    }, [])

    return (
      <MainLayout>
        <div className={style.top_padding_container}>
            <p>return to home</p>
        </div>
        <div className={style.content_container}>
            <div className={style.browse_container}>
                <div className={style.browse_category}>
                    <h3>Browse Genres</h3>
                    {genres.map((genre) => (
                        <a key={genre} href={`/movie_list?genre=${genre}`}>{genre}</a>
                    ))}
                </div>
                <div className={style.browse_category}>
                    <h3>Browse Title</h3>
                    {alphabets.map((letter) => (
                        <a key={letter} href={`/movie_list?title=${letter}%`}>{letter}</a>
                    ))}
                </div>
            </div>
            <div className={style.list_container}>

            </div>
        </div>
      </MainLayout>
    );
}

export default MovieList;