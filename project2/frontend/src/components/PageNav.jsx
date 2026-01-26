import React, { useState } from "react";
import style from "../styles/pagenav.module.css"
import {ReactComponent as ExpandLeft} from "../assets/svgs/expand-left-icon.svg";
import {ReactComponent as ExpandRight} from "../assets/svgs/expand-right-icon.svg";
import { useLocation, useSearchParams } from "react-router-dom";
import baseUrl from "../services/baseUrl";

function PageNav ({ curPage, rpp, resultCnt, condition}) {
    const location = useLocation();
    const [searchParams] = useSearchParams();

    const lastPage = Math.ceil(resultCnt/rpp);
    const pages = Array.from({ length: 5 }, (_, i) => curPage - 2 + i).filter(p => p > 0 && p <= lastPage);

    const getHref = (page) => {
        const params = new URLSearchParams(searchParams);
        params.set("page", page);
        return `${baseUrl}${location.pathname}?${params.toString()}`
    }

    return (
        <div className={style.container}>
            {curPage !== 1 && <a className={style.page_link} href={getHref(1)}><ExpandLeft className={style.icon}/></a>}
            <div className={style.page_numbers_container}>
                {curPage - 2 > 1 && (
                    <>
                        <a className={style.page_link} href={getHref(1)}>1</a>
                        <p>...</p>
                    </>
                )}
                {pages.map((p) => (
                    p === curPage ? <p>{p}</p> : <a className={style.page_link} href={getHref(p)}>{p}</a>
                ))}
                {curPage + 2 < lastPage && (
                    <>
                        <p>...</p>
                        <a className={style.page_link} href={getHref(lastPage)}>{lastPage}</a>
                    </>
                )}
            </div>
            {curPage !== lastPage && <a className={style.page_link} href={getHref(lastPage)}><ExpandRight className={style.icon}/></a>}
        </div>
    );
}

export default PageNav;