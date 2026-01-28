import React, { useEffect, useState } from 'react';
import CartProvider from "./store/CartContext";
import Router from "./router";

function App() {
    return (
        <CartProvider>
            <Router />
        </CartProvider>
    );
};

export default App;