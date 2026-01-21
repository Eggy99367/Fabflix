import React from "react";
import { BrowserRouter, Routes, Route, Link } from 'react-router-dom';
import Login from "./pages/login";

function Router () {
    return (
        <BrowserRouter>
            <Routes>
                <Route path="/" element={<Login />} />
                <Route path="*" element={<div>404 Not Found</div>} />
            </Routes>
        </BrowserRouter>
    )
};

export default Router;