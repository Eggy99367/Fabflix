import React from "react";
import TopNav from "../components/TopNav";
import style from "../styles/layout.module.css"

function MainLayout ({children}) {
    return (
        <div className={style.layout_wrapper}>
            <TopNav />
            <div className={style.main_content_container}>
                <main>{children}</main>
            </div>
        </div>
    );
}

export default MainLayout;