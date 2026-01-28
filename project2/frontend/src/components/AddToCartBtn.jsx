import React, { useState, useEffect } from "react";
import style from "../styles/movie_card.module.css";

function AddToCartBtn () {
    const [qty, setQty] = useState(0);

    const handleAdd = () => {
        setQty(prev => prev + 1);
    }
    const handleSubtract = () => {
        setQty(prev => prev - 1);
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