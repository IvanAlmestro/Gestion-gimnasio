import axios from "axios";

// 1. Instancia ÚNICA apuntando al API Gateway.
// - En desarrollo local (sin VITE_API_URL) cae a localhost:9000.
// - En la demo con Nginx, VITE_API_URL es "/api" y Nginx quita el prefijo.
// - En Vercel se define la URL pública del gateway.
const apiUrl = import.meta.env.VITE_API_URL;
const baseURL = apiUrl === undefined ? "http://localhost:9000" : apiUrl;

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