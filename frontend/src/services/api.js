import axios from "axios";

// 1. Instancia ÚNICA apuntando al backend.
// - En desarrollo local (sin VITE_API_URL) cae a localhost:9000.
// - En la demo con Nginx, VITE_API_URL es "/api" y Nginx quita el prefijo.
// - En producción sin VITE_API_URL usa el contenedor de Render de la demo.
const apiUrl = import.meta.env.VITE_API_URL;
const esLocal = window.location.hostname === "localhost" || window.location.hostname === "127.0.0.1";
const baseURL = apiUrl ?? (esLocal ? "http://localhost:9000" : "https://limitless-rp3i.onrender.com");

const apiClient = axios.create({ baseURL });

// 2. Interceptor de REQUEST (Inyecta el token para todas las peticiones)
apiClient.interceptors.request.use(
    (config) => {
        const token = localStorage.getItem("token");
        if (token) {
            config.headers.Authorization = `Bearer ${token}`;
        }
        return config;
    },
    (error) => Promise.reject(error)
);

// 3. Interceptor de RESPONSE (Maneja sesión vencida de forma global)
apiClient.interceptors.response.use(
    (response) => response,
    (error) => {
        if (error.response && error.response.status === 401) {
            localStorage.removeItem("token");
            localStorage.removeItem("persona");
            window.location.href = "/login";
        }
        return Promise.reject(error);
    }
);

// 4. Exportamos ambas variables apuntando al MISMO cliente
// para que tus imports en los componentes sigan funcionando perfecto.
export const authApi = apiClient;
export const rutinasApi = apiClient;