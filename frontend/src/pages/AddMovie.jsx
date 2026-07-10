import React, {useState, useEffect} from "react";
import DashboardLayout from "../layouts/DashboardLayout";
import API from "../services/api";

function AddMovie () {
    const [title, setTitle] = useState("");
    const [year, setYear] = useState("");
    const [director, setDirector] = useState("");
    const [price, setPrice] = useState("");
    const [star, setStar] = useState("");
    const [genre, setGenre] = useState("");
    const [message, setMessage] = useState("");

    const containerStyle = {
        display: "flex",
        flexDirection: "column",
        margin: "auto",
        gap: "20px"
    };

    const handleAdd = () => {
        API.post(`/api/movie?title=${title}&year=${year}&director=${director}&price=${price}&star=${star}&genre=${genre}`)
            .then(res => setMessage(`Movie [${res.data?.movie_id}] ${title}:${year}:${director}:${price}:${star}[${res.data?.star_id}]:${genre}[${res.data?.genre_id}] added successfully!`))
            .catch(err => {
                console.error("Add Movie Error:", err.response);
                setMessage(`Add Movie Error: ${err.response?.data?.errorMessage}`);
            });
    }

    return (
        <DashboardLayout>
            <div style={containerStyle}>
                <p1>Add new movie</p1>
                <input placeholder={"title"} value={title} onChange={(e) => {setTitle(e.target.value)}}></input>
                <input placeholder={"year"} value={year} onChange={(e) => {setYear(e.target.value)}}></input>
                <input placeholder={"director"} value={director} onChange={(e) => {setDirector(e.target.value)}}></input>
                <input placeholder={"price"} value={price} onChange={(e) => {setPrice(e.target.value)}}></input>
                <input placeholder={"star"} value={star} onChange={(e) => {setStar(e.target.value)}}></input>
                <input placeholder={"genre"} value={genre} onChange={(e) => {setGenre(e.target.value)}}></input>
                <button onClick={handleAdd}>ADD</button>
                {message && <p>{message}</p>}
            </div>
        </DashboardLayout>
    )
}

export default AddMovie;