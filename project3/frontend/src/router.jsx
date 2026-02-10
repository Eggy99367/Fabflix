import React, { useEffect } from "react";
import { BrowserRouter, useRoutes, useLocation, useNavigate } from 'react-router-dom';
import API from "./services/api";
// import LoginLayout from "./layouts/LoginLayout";
import Login from "./pages/login";
import Home from "./pages/home";
import MovieList from "./pages/MovieList";
import Movie from "./pages/movie";
import Star from "./pages/star";
import Cart from "./pages/cart";
import Confirmation from "./pages/confirmation";
import CartProvider from "./store/CartContext";
import AdminLogin from "./pages/adminLogin";
import AddStar from "./pages/AddStar";
import ViewSchema from "./pages/ViewSchema";
import AddMovie from "./pages/AddMovie";

const all_routes = [
    {path: '/', element: <Home />},
    {path: '/login', element: <Login />},
    {path: '/movie_list', element: <MovieList />},
    {path: '/movie', element: <Movie />},
    {path: '/star', element: <Star />},
    {path: '/cart', element: <Cart />},
    {path: '/confirmation', element: <Confirmation />},
    {path: '/_dashboard/login', element: <AdminLogin />},
    {path: '/_dashboard', element: <AddStar />},
    {path: '/_dashboard/add_star', element: <AddStar />},
    {path: '/_dashboard/add_movie', element: <AddMovie />},
    {path: '/_dashboard/schema', element: <ViewSchema />},
    {path: '*', element: <div>404 Not Found</div>}
]

function RoutesElement () {
    const location = useLocation();
    const navigate = useNavigate();

    // useEffect(() => {
    //     if (process.env.NODE_ENV === 'development') {
    //         API.get('/api/auth-check').catch(() => {
    //             navigate("/login");
    //         });
    //     }
    // }, [location.pathname, location.search]);

    return useRoutes(all_routes);
}

function Router () {
    return (
        <BrowserRouter basename={process.env.PUBLIC_URL || "/"}>
            <CartProvider>
                <RoutesElement />
            </CartProvider>
        </BrowserRouter>
    )
}

export default Router;