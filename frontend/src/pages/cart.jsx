import React, {useEffect, useState} from "react";
import {Link, useNavigate} from "react-router-dom";
import API from "../services/api";
import {useCart} from "../store/CartContext";
import MainLayout from "../layouts/MainLayout";
import style from "../styles/cart.module.css";
import CartCard from "../components/CartCard";
import { ReactComponent as ReturnIcon} from "../assets/svgs/return-icon.svg";
import { ReactComponent as UserIcon} from "../assets/svgs/user-icon.svg";
import { ReactComponent as CreditCardIcon} from "../assets/svgs/credit-card-icon.svg";
import { ReactComponent as CalendarIcon} from "../assets/svgs/calendar-icon.svg";

function Cart () {
    const navigate = useNavigate();
    const { cart, getTotalAmount, getTotalPrice, emptyCart } = useCart();
    const [searchCondition, setSearchCondition] = useState("");
    const [checkout, setCheckout] = useState(false);
    const [card, setCard] = useState({first_name:"", last_name:"", card_number:"", month:"", year:""});
    const [err, setErr] = useState("");

    const months = Array.from({ length: 12 }, (_, i) => String(i + 1).padStart(2, "0"));
    const thisYear = new Date().getFullYear() - 30;
    const years = Array.from({ length: 45 }, (_, i) => String(thisYear + i));

    function isExpiryValid(mm, yyyy) {
        if (!mm || !yyyy) return false;
        const m = Number(mm);
        const y = Number(yyyy);
        if (m < 1 || m > 12) return false;

        const now = new Date();
        const expiry = new Date(y, m, 1);
        return expiry > new Date(now.getFullYear(), now.getMonth(), 1);
    }

    const handlePlaceOrder = async () => {
        if (!card.first_name || card.first_name === ""){
            setErr("First Name can not be empty");
        } else if (!card.last_name || card.last_name === "") {
            setErr("Last Name can not be empty");
        } else if (!card.card_number || card.card_number === "") {
            setErr("Card Number can not be empty");
        } else if (!card.month || card.month === "") {
            setErr("Please select expiration month");
        } else if (!card.year || card.year === "") {
            setErr("Please select expiration year");
        } else {
            setErr("");
            try {
                const response = await API.post(`api/order`, {
                    first_name: card.first_name,
                    last_name: card.last_name,
                    card_number: card.card_number,
                    month: card.month,
                    year: card.year
                })
                console.log(response)
                emptyCart();
                navigate(`/confirmation?id=${response.data.order_id}`)
            } catch (error) {
                setErr(error.response.data.errorMessage);
                console.error('place order error: ', error.response?.data || error.message);
            }
        }
    }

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
                {checkout ? (
                    <Link onClick={() => {setCheckout(false)}}>
                        <div className={style.return_container}>
                            <ReturnIcon className={style.return_icon}/>
                            <p>return to cart</p>
                        </div>
                    </Link>
                ) : (
                    <Link to={`/movie_list?${searchCondition}`}>
                        <div className={style.return_container}>
                            <ReturnIcon className={style.return_icon}/>
                            <p>return</p>
                        </div>
                    </Link>
                )}
            </div>
            <div className={style.content_container}>
                <div className={style.cart_container}>
                    <div className={style.title_wrapper}>
                        <h1>Shopping Cart</h1>
                        <h1 className={style.title_right}>{getTotalAmount} Items</h1>
                    </div>
                    <div className={style.card_container}>
                        {getTotalAmount === 0 ? (
                            <p className={style.no_item_sign}>nothing added to cart yet</p>
                        ) : (
                            <div className={style.column_title}>
                                <p>Item</p>
                                <p>Price</p>
                                <p>Amount</p>
                                <p>Total</p>
                            </div>
                        )}
                        {cart && Object.entries(cart).map((item) => <CartCard item={item} lock={checkout}/>)}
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
                    {!checkout ? (
                        <button className={style.checkout_btn}
                            disabled={getTotalAmount === 0}
                            onClick={() => {setCheckout(true)}}>
                            CHECKOUT
                        </button>
                    ) : (
                        <div className={style.card_input_container}>
                            <p style={{fontSize: "0.8rem", color: "#888"}}>Test card: Vincent Chen, 0000 0000 0000 0000, exp 12/2030</p>
                            <div className={style.input_wrapper}>
                                <UserIcon className={style.input_icon}/>
                                <input type={"text"} id={"title"} className={style.search_input}
                                       placeholder={"First Name"} value={card.first_name}
                                       onInput={(e) => {setCard(prev => ({...prev, first_name: e.target.value}))}}></input>
                            </div>
                            <div className={style.input_wrapper}>
                                <UserIcon className={style.input_icon}/>
                                <input type={"text"} id={"title"} className={style.search_input}
                                       placeholder={"Last Name"} value={card.last_name}
                                       onInput={(e) => {setCard(prev => ({...prev, last_name: e.target.value}))}}></input>
                            </div>
                            <div className={style.input_wrapper}>
                                <CreditCardIcon className={style.input_icon}/>
                                <input type={"text"} id={"title"} className={style.search_input}
                                       placeholder={"Card Number"} value={card.card_number}
                                       onInput={(e) => {setCard(prev => ({...prev, card_number: e.target.value}))}}></input>
                            </div>
                            <div className={style.expiration_wrapper}>
                                <div className={style.input_wrapper}>
                                    <CalendarIcon className={style.input_icon}/>
                                    <select
                                        value={card.month}
                                        onChange={(e) => {setCard(prev => ({...prev, month: e.target.value}))}}
                                    >
                                        <option value="">MM</option>
                                        {months.map((mm) => (
                                            <option key={mm} value={mm}>{mm}</option>
                                        ))}
                                    </select>
                                </div>
                                <div className={style.input_wrapper}>
                                    <CalendarIcon className={style.input_icon}/>
                                    <select
                                        value={card.year}
                                        onChange={(e) => {setCard(prev => ({...prev, year: e.target.value}))}}
                                    >
                                        <option value="">YYYY</option>
                                        {years.map((yy) => (
                                            <option key={yy} value={yy}>{yy}</option>
                                        ))}
                                    </select>
                                </div>
                            </div>
                            {err && <p className={style.err_message}>{err}</p>}
                            <button className={style.checkout_btn} onClick={handlePlaceOrder}>PLACE ORDER</button>
                        </div>
                    )}
                </div>
            </div>
        </MainLayout>
    );
}

export default Cart