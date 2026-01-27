import React, {useState, useEffect} from "react";
import MainLayout from "../layouts/MainLayout";
import API from "../services/api";
import baseUrl from "../services/baseUrl";
import style from "../styles/single_result.module.css";
import { ReactComponent as ReturnIcon} from "../assets/svgs/return-icon.svg";

function Movie () {
    return (
        <MainLayout>
            <div className={style.top_padding_container}>
                <a href={`${baseUrl}/`}>
                    <div className={style.return_container}>
                        <ReturnIcon className={style.return_icon}/>
                        <p>return to home</p>
                    </div>
                </a>
            </div>
            <div className={style.content_container}>
                <div className={style.info_container}>
                    <div className={style.photo}></div>
                    <div className={style.left_info_container}>
                        <p className={style.title}>Movie Title</p>
                        <div className={style.tags_container}>
                            <p>tag</p>
                        </div>
                        <p className={style.info}>Year: 2000</p>
                        <p className={style.info}>Director: name</p>
                    </div>
                    <div className={style.right_info_container}>
                        <p className={style.title}>⭐️9.3</p>
                        <button className={style.add_to_cart_btn}>ADD TO CART</button>
                    </div>
                </div>
                <div className={style.cards_container}>
                    <p className={style.cards_title}>Stars</p>
                </div>
            </div>
        </MainLayout>
    );
}

export default Movie;