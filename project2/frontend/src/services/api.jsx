import axios from 'axios';

const API = axios.create({
    baseURL: "/cs122b_project2_war_exploded",

    withCredentials: true,

    headers: {
        'Content-Type': 'application/json'
    }
});

export default API;