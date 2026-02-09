import React, { useState, useEffect } from "react";
import style from "../styles/home.module.css"
import API from "../services/api";
import TopNav from "../components/TopNav";
import { ReactComponent as SearchIcon } from '../assets/svgs/search-icon.svg';
import { ReactComponent as ExpandUpIcon } from '../assets/svgs/expand-up-icon.svg';
import { ReactComponent as ExpandDownIcon } from '../assets/svgs/expand-down-icon.svg';
import { useLocation, useSearchParams, Link, useNavigate } from "react-router-dom";

function Home () {
    const [searchParams] = useSearchParams();
    const location = useLocation();
    const navigate = useNavigate();

    const [title, setTitle] = useState("");
    const [year, setYear] = useState("");
    const [director, setDirector] = useState("");
    const [star, setStar] = useState("");
    const [expand, setExpand] = useState(false);
    const [genres, setGenres] = useState([]);
    const [err, setErr] = useState("");

    const alphabets = [...Array.from({ length: 26 }, (_, i) => String.fromCharCode(65 + i))];
    const numbers = [...Array.from({ length: 10 }, (_, i) => String.fromCharCode(48 + i)), '*'];

    const handleExpand = () => {
        setYear("");
        setDirector("");
        setStar("");
        setExpand(true);
    };

    const handleShrink = () => {
        setYear("");
        setDirector("");
        setStar("");
        setExpand(false);
    };

    const handleSearch = () => {
        // if (title === "" && year === "" && director === "" && star === ""){
        //     setErr("Search condition can not be empty");
        // } else

        if (title.includes('%')) {
            setErr("Title can not include '%'");
        } else if (title.includes('_')) {
            setErr("Title can not include '_'");
        } else if (year !== "" && isNaN(year)) {
            setErr("year must be a number");
        } else if (director.includes('%')) {
            setErr("Director can not include '%'");
        } else if (director.includes('_')) {
            setErr("Director can not include '_'");
        } else if (star.includes('%')) {
            setErr("Star can not include '%'");
        } else if (star.includes('_')) {
            setErr("Star can not include '_'");
        } else {
            setErr("");
            const params = new URLSearchParams(searchParams);
            if (title !== "") params.set("title", title);
            if (year !== "") params.set("year", year);
            if (director !== "") params.set("director", director);
            if (star !== "") params.set("star", star);
            navigate(`/movie_list?${params.toString()}`);
        }
    }

    useEffect(() => {
        API.post("/api/genres")
            .then(res => setGenres(res.data))
            .catch(err => {
                console.error("Fetch Genres Error:", err.response?.status);
            });
    }, [])

    return (
        <>
            <TopNav />
            <div className={style.home_layout}>
                <div className={style.upper_container}>
                    <h1 className={style.welcome}>Welcome to Feblix</h1>
                    <div className={style.search_container}>
                        <div className={style.input_wrapper}>
                            <SearchIcon className={style.input_icon}/>
                            <input type={"text"} id={"title"} className={style.search_input}
                                   placeholder={"Title"} value={title}
                                   onInput={(e) => {setTitle(e.target.value)}}></input>
                        </div>
                        {expand && (
                            <div className={style.input_wrapper}>
                                <SearchIcon className={style.input_icon}/>
                                <input type={"text"} id={"year"} className={style.search_input}
                                       placeholder={"Year"} value={year}
                                       onInput={(e) => {setYear(e.target.value)}}></input>
                            </div>
                        )}
                        {expand && (
                            <div className={style.input_wrapper}>
                                <SearchIcon className={style.input_icon}/>
                                <input type={"text"} id={"director"} className={style.search_input}
                                       placeholder={"Director"} value={director}
                                       onInput={(e) => {setDirector(e.target.value)}}></input>
                            </div>
                        )}
                        {expand && (
                            <div className={style.input_wrapper}>
                                <SearchIcon className={style.input_icon}/>
                                <input type={"text"} id={"star"} className={style.search_input}
                                       placeholder={"Star"} value={star}
                                       onInput={(e) => {setStar(e.target.value)}}></input>
                            </div>
                        )}
                        {expand ? (
                            <ExpandUpIcon className={style.expand_icon} onClick={handleShrink}/>
                        ) : (
                            <ExpandDownIcon className={style.expand_icon} onClick={handleExpand}/>
                        )}
                        <hr/>
                        {err && <p className={style.err_message}>{err}</p>}
                        <button onClick={handleSearch} className={style.search_btn}>Search</button>
                    </div>
                </div>
                <div className={style.lower_container}>
                    <div className={style.browse_container}>
                        <h2>Browse by Title</h2>
                        <div className={style.option_container}>
                            {alphabets.map((letter) => (
                                <Link key={letter} to={`/movie_list?startWith=${letter}`}>
                                    {letter}
                                </Link>
                            ))}
                        </div>
                        <div className={style.option_container}>
                            {numbers.map((number) => (
                                <Link key={number} to={`/movie_list?startWith=${number}`}>
                                    {number}
                                </Link>
                            ))}
                        </div>
                    </div>
                    <div className={style.browse_container}>
                        <h2>Browse by Genre</h2>
                        <div className={style.option_container}>
                            {genres?.map((genre) => (
                                <Link key={genre} className={style.tag} to={`/movie_list?genre=${genre}`}>
                                    {genre}
                                </Link>
                            ))}
                        </div>
                    </div>
                </div>
            </div>
        </>
    );
}

export default Home;