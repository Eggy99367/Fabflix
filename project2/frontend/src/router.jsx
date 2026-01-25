import React, { useEffect } from "react";
import { BrowserRouter, useRoutes, useLocation, useNavigate } from 'react-router-dom';
import API from "./services/api";
// import LoginLayout from "./layouts/LoginLayout";
import Login from "./pages/login";
import Home from "./pages/home";
import MovieList from "./pages/MovieList";

// const login_routes = [
//     {
//         path: '/login',
//         element: <LoginLayout />,
//         children: [
//             { index: true, element: <Login /> },
//             // { path: 'register', element: <Register /> },
//         ]
//     }
// ];

const all_routes = [
    {path: '/', element: <Home />},
    {path: '/login', element: <Login />},
    {path: '/movie_list', element: <MovieList />},
    {path: '*', element: <div>404 Not Found</div>}
]

function RoutesElement () {
    const location = useLocation();
    const navigate = useNavigate();
    useEffect(() => {
        API.get('/api/auth-check').catch(() => {
            navigate("/login");
        });
    }, [location.pathname]);
    return useRoutes(all_routes);
}

function Router () {
    return (
        // <BrowserRouter basename="/cs122b_project2_war_exploded">
        <BrowserRouter basename={process.env.PUBLIC_URL || "/"}>
            <RoutesElement />
        </BrowserRouter>
    )
}

export default Router;