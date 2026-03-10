import React, { useState, useEffect } from "react";
import style from "../styles/movie_card.module.css";
import {useCart} from "../store/CartContext";

function AddToCartBtn ({ id, price }) {
    const { addToCart, subtractFromCart, getAmount } = useCart();
    const qty = getAmount(id);
    // const [qty, setQty] = useState(getAmount);

    const handleAdd = () => {
        addToCart(id, price);
    }
    const handleSubtract = () => {
        subtractFromCart(id)
    }
    return (
        <>
            {qty > 0 ? (
                <div className={style.select_qty_container}>
                    <button className={style.circle_btn} onClick={handleSubtract}>➖</button>
                    <div className={style.qty_container}><p>{qty}</p></div>
                    <button className={style.circle_btn} onClick={handleAdd}>➕</button>
                </div>
            ) : (
                <button className={style.add_to_cart_btn} onClick={handleAdd}>ADD TO CART</button>
            )}
        </>
    );
}

export default AddToCartBtn;