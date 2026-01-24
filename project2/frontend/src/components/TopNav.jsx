import React, {useState} from "react";
import style from "../styles/topnav.module.css";
import { ReactComponent as UserIcon } from '../assets/svgs/user-circle-icon.svg';
import { ReactComponent as CartIcon } from '../assets/svgs/cart-icon.svg';

function TopNav () {
    const [itemCnt, setItemCnt] = useState(1);
    const [isHovering, setIsHovering] = useState(false);

    return (
        <div className={style.topnav}>
            <div className={style.logo_container}>
                <h1>Fablix</h1>
            </div>
            <div className={style.function_container}>
                <div className={style.icon_wrapper}
                     onMouseEnter={() => {setIsHovering(true)}}
                     onMouseLeave={() => {setIsHovering(false)}}>
                    <UserIcon className={style.icon}/>
                    {isHovering && <div className={style.user_feature_container}>
                        <p>Log out</p>
                    </div>}
                </div>
                <div className={style.icon_wrapper}>
                    {itemCnt > 0 && <p className={style.item_count}>{itemCnt}</p>}
                    <CartIcon className={style.icon}/>
                </div>
            </div>
        </div>
    );
}

export default TopNav;