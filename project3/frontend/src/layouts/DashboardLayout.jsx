import React from "react";
import { Link } from "react-router-dom"
import style from "../styles/layout.module.css"

function DashboardLayout ( {children} ) {
    return (
        <div className={style.h_layout_wrapper}>
            <div className={style.sidebar_container}>
                <Link to={"/_dashboard/add_star"}>Add Star</Link>
                <Link to={"/_dashboard/add_movie"}>Add Movie</Link>
                <Link to={"/_dashboard/schema"}>View Shema</Link>
            </div>
            <main>{children}</main>
        </div>
    );
}

export default DashboardLayout;