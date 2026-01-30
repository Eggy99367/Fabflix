import React, { useState } from "react";
import style from "../styles/pagenav.module.css"
import {ReactComponent as ExpandLeft} from "../assets/svgs/expand-left-icon.svg";
import {ReactComponent as ExpandRight} from "../assets/svgs/expand-right-icon.svg";
import { useLocation, useSearchParams, Link } from "react-router-dom";
import baseUrl from "../services/baseUrl";

function PageNav ({ curPage, rpp, resultCnt, condition}) {
    const location = useLocation();
    const [searchParams] = useSearchParams();

    const lastPage = Math.ceil(resultCnt/rpp);
    const pages = Array.from({ length: 5 }, (_, i) => curPage - 2 + i).filter(p => p > 0 && p <= lastPage);

    const getHref = (page) => {
        const params = new URLSearchParams(searchParams);
        params.set("page", page);
        return `${location.pathname}?${params.toString()}`
    }

    const handleScroll = () => {
        window.scrollTo({
            top: 0,
            left: 0,
            behavior: 'instant'
        });
    };

    return (
        <div className={style.container}>
            {curPage !== 1 && <Link className={style.page_link} to={getHref(1)} onClick={handleScroll}><ExpandLeft className={style.icon}/></Link>}
            <div className={style.page_numbers_container}>
                {curPage - 2 > 1 && (
                    <>
                        <Link className={style.page_link} to={getHref(1)} onClick={handleScroll}>1</Link>
                        <p>...</p>
                    </>
                )}
                {pages.map((p) => (
                    p === curPage ? <p>{p}</p> : <Link className={style.page_link} to={getHref(p)} onClick={handleScroll}>{p}</Link>
                ))}
                {curPage + 2 < lastPage && (
                    <>
                        <p>...</p>
                        <Link className={style.page_link} to={getHref(lastPage)} onClick={handleScroll}>{lastPage}</Link>
                    </>
                )}
            </div>
            {curPage !== lastPage && <Link className={style.page_link} to={getHref(lastPage)} onClick={handleScroll}><ExpandRight className={style.icon}/></Link>}
        </div>
    );
}

export default PageNav;