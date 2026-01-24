import React from "react";
import style from "../styles/topnav.module.css";
import { ReactComponent as UserIcon } from '../assets/svgs/user-circle-icon.svg';
import { ReactComponent as CartIcon } from '../assets/svgs/cart-icon.svg';

function TopNav () {
    return (
        <div className={style.topnav}>
            <div className={style.logo_container}>
                <h1>Fablix</h1>
            </div>
            <div className={style.function_container}>
                <div className={style.icon_wrapper}>
                    <UserIcon className={style.icon}/>
                </div>
                <div className={style.icon_wrapper}>
                    <CartIcon className={style.icon}/>
                </div>
            </div>
        </div>
    );
}

export default TopNav;