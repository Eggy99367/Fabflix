import React from "react";
import style from "../styles/cart.module.css";
import {Link} from "react-router-dom";
import {useCart} from "../store/CartContext";
import AddToCartBtn from "./AddToCartBtn";
import { ReactComponent as BinIcon } from "../assets/svgs/bin-icon.svg";

function CartCard ({ item, lock=false }) {
    const {removeFromCart} = useCart();
    return (
        <div className={style.card}>
            <div className={style.card_item_wrapper}>
                <div className={style.photo}></div>
                <p><Link to={`/movie?id=${item[0]}`}>{item[1].title}</Link></p>
            </div>
            <div className={style.card_price_wrapper}>
                <p>${item[1].price?.toFixed(2)}</p>
            </div>
            <div className={style.card_amount_wrapper}>
                {lock ? <p>{item[1].qty}</p> : <AddToCartBtn id={item[0]}/>}
            </div>
            <div className={style.card_total_wrapper}>
                <p>${(item[1].price * item[1].qty)?.toFixed(2)}</p>
            </div>
            {!lock && <BinIcon className={style.icon} onClick={() => removeFromCart(item[0])}/>}
        </div>
    );
}

export default CartCard