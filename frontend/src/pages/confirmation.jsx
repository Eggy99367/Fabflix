import React, {useState, useEffect} from "react";
import API from "../services/api";
import {Link, useLocation, useSearchParams} from "react-router-dom";
import MainLayout from "../layouts/MainLayout";
import {ReactComponent as CheckIcon} from "../assets/svgs/check-icon.svg";
import style from "../styles/confirmation.module.css"

function Confirmation () {
    const [order, setOrder] = useState({})
    const location = useLocation();
    const [searchParams] = useSearchParams();

    const orderId = searchParams.get("id")

    useEffect(() => {
        API.get("api/order?id=" + orderId)
            .then(res => {
                console.log(res);
                setOrder(res.data);
            })
            .catch(err => console.error("Fetch Order Error:", err.response?.status))
    }, [location.search]);

    return (
        <MainLayout>
            <div className={style.confirmation_container}>
                <div className={style.check_mark_wrapper}>
                    <CheckIcon className={style.check_mark}/>
                </div>
                <p>Thanks for your order!</p>
                <Link to={"/"} className={style.return_btn}>Continue shopping</Link>
                <div className={style.reciept_container}>
                    <div className={style.reciept_header}>
                        <p>Order ID: {order.order_id}</p>
                        <p>Order Date: {order.date}</p>
                    </div>
                    <div className={style.reciept_info_container}>
                        {order.items && order.items.map((item) => (
                            <div className={style.item_card}>
                                <div className={style.item_title_wrapper}>
                                    <div className={style.photo}></div>
                                    <p>{item.title}</p>
                                </div>
                                <div className={style.item_info_wrapper}>
                                    <p>${item.price?.toFixed(2)}</p>
                                    <p className={style.quantity_tag}>Qty: {item.quantity}</p>
                                </div>
                            </div>
                        ))}
                        <div className={style.summary_container}>
                            <div className={style.summary_info}>
                                <div className={style.summary_row}>
                                    <p>Items:</p>
                                    <p>{order.total_amount}</p>
                                </div>
                                <div className={style.summary_row}>
                                    <p>Total:</p>
                                    <p>${order.total_price?.toFixed(2)}</p>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </MainLayout>
    );
}

export default Confirmation;