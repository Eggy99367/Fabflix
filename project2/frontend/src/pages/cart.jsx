import React, {useEffect, useState} from "react";
import {Link} from "react-router-dom";
import API from "../services/api";
import {useCart} from "../store/CartContext";
import MainLayout from "../layouts/MainLayout";
import style from "../styles/cart.module.css";
import CartCard from "../components/CartCard";
import { ReactComponent as ReturnIcon} from "../assets/svgs/return-icon.svg";

function Cart () {
    const { cart, getTotalAmount, getTotalPrice } = useCart()
    const [searchCondition, setSearchCondition] = useState("")

    useEffect(() => {
        API.get("api/movie?id=tt0395642")
            .then(res => {
                console.log(res);
                setSearchCondition(res.data.query);
            })
            .catch(err => console.error("Fetch Movie Error:", err.response?.status))
    }, [])

    return (
        <MainLayout>
            <div className={style.top_padding_container}>
                <Link to={`/movie_list?${searchCondition}`}>
                    <div className={style.return_container}>
                        <ReturnIcon className={style.return_icon}/>
                        <p>return</p>
                    </div>
                </Link>
            </div>
            <div className={style.content_container}>
                <div className={style.cart_container}>
                    <div className={style.title_wrapper}>
                        <h1>Shopping Cart</h1>
                        <h1 className={style.title_right}>{getTotalAmount} Items</h1>
                    </div>
                    <div className={style.card_container}>
                        {getTotalAmount === 0 && <p className={style.no_item_sign}>nothing added to cart yet</p>}
                        {Object.entries(cart).sort((a, b) => {return a[1].title.localeCompare(b[1].title)}).map((item) => <CartCard item={item}/>)}
                    </div>
                </div>
                <div className={style.summary_container}>
                    <h1>Order Summary</h1>
                    <div className={style.summary_row}>
                        <p>Item Count:</p>
                        <p>{getTotalAmount} items</p>
                    </div>
                    <div className={style.summary_row}>
                        <p>Subtotal:</p>
                        <p>${getTotalPrice}</p>
                    </div>
                    <div className={style.summary_row}>
                        <p>Sales Tax:</p>
                        <p>$0</p>
                    </div>
                    <div className={style.summary_row}>
                        <p><b>Total:</b></p>
                        <p><b>${getTotalPrice}</b></p>
                    </div>
                    <button className={style.checkout_btn} disabled={getTotalAmount === 0}>CHECKOUT</button>
                </div>
            </div>
        </MainLayout>
    );
}

export default Cart