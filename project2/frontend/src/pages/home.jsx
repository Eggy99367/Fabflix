import React, { useState } from "react";
import style from "../styles/home.module.css"
import { ReactComponent as SearchIcon } from '../assets/svgs/search-icon.svg';

function Home () {
    const [title, setTitle] = useState("");
    const [year, setYear] = useState("");
    const [director, setDirector] = useState("");
    const [star, setStar] = useState("");
    const alphabets = [...Array.from({ length: 26 }, (_, i) => String.fromCharCode(65 + i)), '*'];
    const genres = ["Action", "Adult", "Adventure", "Animation", "Biography", "Comedy", "Crime", "Documentary", "Drama", "Family", "Fantasy", "History", "Horror", "Music", "Musical", "Mystery", "Reality-TV", "Romance", "Sci-Fi", "Sport", "Thriller", "War", "Western"]

    return (
        <div className={style.home_layout}>
            <div className={style.upper_container}>
                <h1 className={style.welcome}>Welcome to Feblix</h1>
                <div className={style.search_container}>
                    <div className={style.input_wrapper}>
                        <SearchIcon className={style.input_icon}/>
                        <input type={"text"} id={"title"} className={style.login_input}
                               placeholder={"Title"} value={title}
                               onInput={(e) => {setTitle(e.target.value)}}></input>
                    </div>
                    <div className={style.input_wrapper}>
                        <SearchIcon className={style.input_icon}/>
                        <input type={"text"} id={"year"} className={style.login_input}
                               placeholder={"Year"} value={year}
                               onInput={(e) => {setYear(e.target.value)}}></input>
                    </div>
                    <div className={style.input_wrapper}>
                        <SearchIcon className={style.input_icon}/>
                        <input type={"text"} id={"director"} className={style.login_input}
                               placeholder={"Director"} value={director}
                               onInput={(e) => {setDirector(e.target.value)}}></input>
                    </div>
                    <div className={style.input_wrapper}>
                        <SearchIcon className={style.input_icon}/>
                        <input type={"text"} id={"star"} className={style.login_input}
                               placeholder={"Star"} value={star}
                               onInput={(e) => {setStar(e.target.value)}}></input>
                    </div>
                    <hr/>
                    <button>Search</button>
                </div>
            </div>
            <div className={style.lower_container}>
                <div className={style.browse_container}>
                    <h2>Browse by Title</h2>
                    <div className={style.option_container}>
                        {alphabets.map((letter) => (
                            <a key={letter}>
                                {letter}
                            </a>
                        ))}
                    </div>
                </div>
                <div className={style.browse_container}>
                    <h2>Browse by Genre</h2>
                    <div className={style.option_container}>
                        {genres.map((letter) => (
                            <a key={letter} className={style.tag}>
                                {letter}
                            </a>
                        ))}
                    </div>
                </div>
            </div>
        </div>
    );
}

export default Home;