import React from "react";
import {Outlet} from "react-router-dom";
import style from "../styles/login.module.css"

function LoginLayout () {
    return (
        <div className={style.login_layout}>
            <Outlet />
        </div>
    );
}

export default LoginLayout;