import React from "react";
import { BrowserRouter, useRoutes, Navigate } from 'react-router-dom';
import LoginLayout from "./layouts/LoginLayout";
import Login from "./pages/login";
import Register from "./pages/register";

const login_routes = [
    {
        path: '/',
        element: <LoginLayout />,
        children: [
            { index: true, element: <Navigate to="/login" replace />, },
            { path: 'login', element: <Login /> },
            { path: 'register', element: <Register /> },
        ]
    }
];

const all_routes = [
    ...login_routes,
    {path: '*', element: <div>404 Not Found</div>}
]

function RoutesElement () {
    return useRoutes(all_routes);
}

function Router () {
    return (
        <BrowserRouter>
            <RoutesElement />
        </BrowserRouter>
    )
}

export default Router;