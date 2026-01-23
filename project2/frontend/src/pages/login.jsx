import React, {useState} from "react";
import style from "../styles/login.module.css"
import { ReactComponent as UserIcon } from '../assets/svgs/user-icon.svg';
import { ReactComponent as PasswordIcon } from '../assets/svgs/password-icon.svg';
import API from "../services/api";

function Login () {
    const [username, setUsername] = useState("");
    const [password, setPassword] = useState("");

    const handleLogin = async () => {
        try {
            const response = await API.post("/api/login", {
                username: username,
                password: password
            })
            console.log(response)
        } catch (error) {
            console.error('login error: ', error.response?.data || error.message);
        }
    };

    return (
        <div className={style.login_container}>
            <h1 className={style.login_title}>User Login</h1>
            <div className={style.input_wrapper}>
                <UserIcon className={style.input_icon}/>
                <input type={"text"} id={"username"} className={style.login_input}
                       placeholder={"enter username"} value={username}
                       onInput={(e) => {setUsername(e.target.value)}}></input>
            </div>
            <div className={style.input_wrapper}>
                <PasswordIcon className={style.input_icon}/>
                <input type={"password"} id={"password"} className={style.login_input}
                       placeholder={"enter password"} value={password}
                       onInput={(e) => {setPassword(e.target.value)}}></input>
            </div>
            <hr className={style.hr}/>
            <button className={style.button} onClick={handleLogin}>Submit</button>
        </div>
    );
}

export default Login;