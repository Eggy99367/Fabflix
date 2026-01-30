import React, {useState, createContext, useContext, useMemo, useEffect} from "react";
import {useLocation} from "react-router-dom";
import API from "../services/api";

const CartContext = createContext(null);

export function useCart() {
    return useContext(CartContext);
}

function CartProvider ({ children }) {
    const [cart, setCart] = useState({})
    const location = useLocation();

    const handleUpdate = async (id, type, price=15.99) => {
        try {
            const response = await API.post(`/api/cart?type=${type}&id=${id}&price=${price}`);
            console.log(response);
            setCart(response.data.cart)
;        } catch (err) {
            console.log(err.response?.value)
        }
    }

    const addToCart = (id, qty = 1, price = 15.99) => {
        setCart(prev => ({
            ...prev,
            [id]: {qty: (prev[id]?.qty || 0) + qty, price}
        }));

        handleUpdate(id, "add", price);
    };

    const subtractFromCart = (id, qty = 1) => {
        setCart(prev => {
            const currentQty = prev[id]?.qty || 0;
            const nextQty = currentQty - qty;

            if (nextQty <= 0) {
                const { [id]: _, ...rest } = prev;
                return rest;
            }

            return { ...prev, [id]: {price: prev[id].price, qty: nextQty}};
        });
        handleUpdate(id, "subtract");
    };

    const removeFromCart = (id) => {
        setCart(prev => {
            const { [id]: _, ...rest } = prev;
            return rest;
        });
        handleUpdate(id, "remove");
    };

    const getAmount = (id) => {
        return cart[id]?.qty || 0
    }

    const emptyCart = () => {
        console.log("empty cart")
        setCart({})
        handleUpdate("", "empty");
    }

    const getTotalAmount = useMemo(
        () => Object.values(cart).reduce((sum, item) => sum + item.qty, 0)
    )

    const getTotalPrice = useMemo(
        () => Object.values(cart).reduce((sum, item) => sum + (item.price * item.qty), 0).toFixed(2)
    )


    const value = useMemo(
        () => {
            console.log(cart);
            return { cart,
                addToCart,
                subtractFromCart,
                removeFromCart,
                emptyCart,
                getAmount,
                getTotalAmount,
                getTotalPrice }
        },
        [cart]
    )

    useEffect(() => {
        if(location.pathname != "/login") handleUpdate("", "fetch");
    }, []);

    return (
        <CartContext.Provider value={value}>
            {children}
        </CartContext.Provider>
    )
}

export default CartProvider;