import axios from 'axios'

const api = axios.create({

    baseURL: 'http://localhost:8080/api',

    headers: {
        'Content-Type': 'application/json',
    },

    timeout: 10000,

})

// Request Interceptor
api.interceptors.request.use(

    (config) => {

        // Get JWT token from browser storage
        const token =
            localStorage.getItem('token') ||
            sessionStorage.getItem('token')

        // Attach JWT token to request headers
        if (token) {
            config.headers.Authorization = `Bearer ${token}`
        }

        return config

    },

    (error) => {
        return Promise.reject(error)
    }

)

export default api