import React, {useState} from "react";
import style from "../styles/login.module.css"
import { useNavigate } from "react-router-dom";
import { ReactComponent as UserIcon } from '../assets/svgs/user-icon.svg';
import { ReactComponent as PasswordIcon } from '../assets/svgs/password-icon.svg';
import API from "../services/api";

function Login () {
    let navigate = useNavigate();
    const [email, setEmail] = useState("a@email.com");
    const [password, setPassword] = useState("a2");
    const [err, setErr] = useState("");

    const handleLogin = async () => {
        try {
            const response = await API.post("/api/login", {
                email: email,
                password: password
            })
            window.location.href = process.env.NODE_ENV === 'production'
                ? "/cs122b_project2_war_exploded/"
                : "/";
        } catch (error) {
            setErr("Email or Password incorrect!");
            console.error('login error: ', error.response?.data || error.message);
        }
    };

    return (
        <div className={style.login_layout}>
            <div className={style.login_container}>
                <h1 className={style.login_title}>User Login</h1>
                <div className={style.input_wrapper}>
                    <UserIcon className={style.input_icon}/>
                    <input type={"text"} id={"email"} className={style.login_input}
                           placeholder={"enter email"} value={email}
                           onInput={(e) => {setEmail(e.target.value)}}></input>
                </div>
                <div className={style.input_wrapper}>
                    <PasswordIcon className={style.input_icon}/>
                    <input type={"password"} id={"password"} className={style.login_input}
                           placeholder={"enter password"} value={password}
                           onInput={(e) => {setPassword(e.target.value)}}></input>
                </div>
                {err && <p className={style.error}>{err}</p>}
                <hr className={style.hr}/>
                <button className={style.button} onClick={handleLogin}>Submit</button>
            </div>
        </div>
    );
}

export default Login;