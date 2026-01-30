import axios from 'axios';

const API = axios.create({
    baseURL: "/cs122b-project2",

    withCredentials: true,

    headers: {
        'Content-Type': 'application/json'
    }
});

export default API;