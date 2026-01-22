import React from "react";
import style from "../styles/login.module.css"
import { ReactComponent as UserIcon } from '../assets/svgs/user-icon.svg';
import { ReactComponent as PasswordIcon } from '../assets/svgs/password-icon.svg';

function Login () {
    return (
        <div className={style.login_container}>
            <h1 className={style.login_title}>User Login</h1>
            <div className={style.input_wrapper}>
                <UserIcon className={style.input_icon}/>
                <input type={"text"} id={"username"} className={style.login_input}
                       placeholder={"enter username"}></input>
            </div>
            <div className={style.input_wrapper}>
                <PasswordIcon className={style.input_icon}/>
                <input type={"password"} id={"password"} className={style.login_input}
                       placeholder={"enter password"}></input>
            </div>
            <a href={"/register"} className={style.link}>create an account</a>
            <hr className={style.hr}/>
            <button className={style.button}>Submit</button>
        </div>
    );
}

export default Login;