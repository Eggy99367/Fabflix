import React, {useState, useRef} from "react";
import style from "../styles/login.module.css"
import ReCAPTCHA from "react-google-recaptcha";
import { useNavigate } from "react-router-dom";
import { ReactComponent as UserIcon } from '../assets/svgs/user-icon.svg';
import { ReactComponent as PasswordIcon } from '../assets/svgs/password-icon.svg';
import API from "../services/api";

function AdminLogin () {
    let navigate = useNavigate();
    const [email, setEmail] = useState("classta@email.edu");
    const [password, setPassword] = useState("classta");
    const [err, setErr] = useState("");
    const [capVal, setCapVal] = useState("")

    const dev = true;

    const handleLogin = async () => {
        if (!dev && !capVal) {
            setErr("Please complete the reCAPTCHA!");
            return;
        }
        try {
            const response = await API.post("/api/admin_login", {
                email: email,
                password: password,
                recaptcha: capVal,
                dev: dev
            })
            navigate('/_dashboard');
        } catch (error) {
            setErr("Email or Password incorrect!");
            console.error('login error: ', error.response?.data || error.message);
        }
    };

    return (
        <div className={style.login_layout}>
            <div className={style.login_container}>
                <h1 className={style.login_title}>Admin Login</h1>
                <div className={style.input_wrapper}>
                    <UserIcon className={style.input_icon}/>
                    <input type={"text"} id={"email"} className={style.login_input}
                           placeholder={"enter email"} value={email}
                           onInput={(e) => {
                               setEmail(e.target.value)
                           }}></input>
                </div>
                <div className={style.input_wrapper}>
                    <PasswordIcon className={style.input_icon}/>
                    <input type={"password"} id={"password"} className={style.login_input}
                           placeholder={"enter password"} value={password}
                           onInput={(e) => {
                               setPassword(e.target.value)
                           }}></input>
                </div>
                <ReCAPTCHA
                    sitekey={process.env.REACT_APP_RECAPTCHA_SITE_KEY}
                    onChange={val => {setCapVal(val)}}
                />
                {err && <p className={style.error}>{err}</p>}
                <hr className={style.hr}/>
                <button className={style.button} onClick={handleLogin}>Submit</button>
            </div>
        </div>
    );
}

export default AdminLogin;