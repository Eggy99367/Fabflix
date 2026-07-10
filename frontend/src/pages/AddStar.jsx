import React, {useState, useEffect} from "react";
import DashboardLayout from "../layouts/DashboardLayout";
import API from "../services/api";

function AddStar () {
    const [name, setName] = useState("");
    const [birthYear, setBirthYear] = useState("");
    const [message, setMessage] = useState("");

    const containerStyle = {
        display: "flex",
        flexDirection: "column",
        margin: "auto",
        gap: "20px"
    };

    const handleAdd = () => {
        API.post(`/api/star?name=${name}&birthYear=${birthYear}`)
            .then(res => setMessage(`Star [${res.data?.id}] ${name}:${birthYear} added successfully!`))
            .catch(err => {
                console.error("Add Star Error:", err.response?.status);
                setMessage(`Add Star Error: ${err.response?.status}`);
            });
    }

    return (
        <DashboardLayout>
            <div style={containerStyle}>
                <p1>Add new star</p1>
                <input placeholder={"Name"} value={name} onChange={(e) => {setName(e.target.value)}}></input>
                <input placeholder={"Year of Birth"} value={birthYear} onChange={(e) => {setBirthYear(e.target.value)}}></input>
                <button onClick={handleAdd}>ADD</button>
                {message && <p>{message}</p>}
            </div>
        </DashboardLayout>
    )
}

export default AddStar;