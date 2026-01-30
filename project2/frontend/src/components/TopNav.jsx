import React, {useState} from "react";
import style from "../styles/topnav.module.css";
import { ReactComponent as UserIcon } from '../assets/svgs/user-circle-icon.svg';
import { ReactComponent as CartIcon } from '../assets/svgs/cart-icon.svg';
import { Link, useNavigate } from "react-router-dom";
import API from "../services/api";
import baseUrl from "../services/baseUrl";
import { useCart } from "../store/CartContext";

function TopNav () {
    const { getTotalAmount } = useCart();
    const itemCnt = getTotalAmount;
    const [isHovering, setIsHovering] = useState(false);
    const navigate = useNavigate();

    const handelLogout = async () => {
        try {
            const response = API.post('/api/logout');
            console.log(response);
            // window.location.href = `${baseUrl}/login`;
            navigate("/login");
        } catch (error) {
            console.error('log out error: ', error.response?.data || error.message);
        }
    }

    return (
        <div className={style.topnav}>
            <div className={style.logo_container}>
                <h1><Link to={`/`}>Fablix</Link></h1>
            </div>
            <div className={style.function_container}>
                <div className={style.icon_wrapper}
                     onMouseEnter={() => {setIsHovering(true)}}
                     onMouseLeave={() => {setIsHovering(false)}}>
                    <UserIcon className={style.icon}/>
                    {isHovering && <div className={style.user_feature_container}>
                        <p onClick={handelLogout}>Log out</p>
                    </div>}
                </div>
                <Link to={"/cart"}>
                    <div className={style.icon_wrapper}>
                        {itemCnt > 0 && <p className={style.item_count}>{itemCnt}</p>}
                        <CartIcon className={style.icon}/>
                    </div>
                </Link>
            </div>
        </div>
    );
}

export default TopNav;