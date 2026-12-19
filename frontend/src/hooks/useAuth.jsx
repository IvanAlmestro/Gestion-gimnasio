import { useState, createContext, useContext, useEffect, useCallback } from "react";
import { useNavigate } from "react-router-dom";
import { authApi } from "../services/api";

const AuthContext = createContext();

export const AuthProvider = ({ children }) => {
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");
    const navigate = useNavigate();

    const token = localStorage.getItem("token");

    // Inicializamos con lo que hay en localStorage para que la pantalla no titile
    const [persona, setPersona] = useState(() => {
        const data = localStorage.getItem("persona");
        return data ? JSON.parse(data) : null;
    });

    const esProfesor = persona?.rol === "TRAINER";

    const actualizarPersonaLocal = useCallback((nuevosDatos) => {
        setPersona(nuevosDatos);
        localStorage.setItem("persona", JSON.stringify(nuevosDatos));
    }, []);

    // 1. NUEVA FUNCIÓN: Para limpiar todo si el token muere o el usuario sale manual
    const logout = useCallback(() => {
        localStorage.removeItem("token");
        localStorage.removeItem("persona");
        localStorage.removeItem("idUsuarioLogueado");
        setPersona(null);
        navigate("/login"); // o "/" dependiendo de tus rutas
    }, [navigate]);

    // 2. NUEVO EFECTO: Valida la sesión en segundo plano al abrir la app
    useEffect(() => {
        const verificarSesion = async () => {
            const userId = localStorage.getItem("idUsuarioLogueado");
            const tokenGuardado = localStorage.getItem("token");

            if (tokenGuardado && userId) {
                try {
                    // Le pedimos al backend los datos más recientes del usuario.
                    // Si el token expiró, esto va a fallar y saltar al catch.
                    const response = await authApi.get(`/personas/${userId}`);
                    actualizarPersonaLocal(response.data);
                } catch {
                    console.error("La sesión expiró o el token es inválido.");
                    logout(); // Deslogueo automático por seguridad
                }
            }
        };

        verificarSesion();
    }, [actualizarPersonaLocal, logout]); // Se ejecuta solo una vez al cargar la app

    const login = async (email, password) => {
        setLoading(true);
        setError("");
        try {
            await new Promise(resolve => setTimeout(resolve, 800));
            const response = await authApi.post("/personas/login", { email, password });
            const perfil = response.data.perfil;
            localStorage.setItem("token", response.data.token);
            localStorage.setItem("persona", JSON.stringify(perfil));
            localStorage.setItem("idUsuarioLogueado", perfil.id);

            setPersona(perfil); // Actualizamos el estado al instante
            navigate(perfil.rol === "TRAINER" ? "/alumnos" : "/dashboard");
        } catch {
            setError("Credenciales inválidas. Por favor, intentá de nuevo.");
        } finally {
            setLoading(false);
        }
    };

    const register = async (nombre, apellido, email, password, pesoFormulario, codigoInvitacion) => {
        setLoading(true);
        setError("");

        try {
            await new Promise(resolve => setTimeout(resolve, 800));
            await authApi.post("/personas/register", {
                nombre: nombre,
                apellido: apellido,
                email: email,
                password: password,
                pesoInicial: pesoFormulario ?? null,
                codigoInvitacion: codigoInvitacion?.trim() || null
            });
            return true;
        } catch (err) {
            setError(err.response?.data?.mensaje || "Error al registrar el usuario");
            return false;
        } finally {
            setLoading(false);
        }
    };

    return (
        <AuthContext.Provider value={{ login, register, logout, loading, error, persona, token, esProfesor, setPersona: actualizarPersonaLocal }}>
            {children}
        </AuthContext.Provider>
    );
};

// El hook se exporta junto al provider a propósito: separarlo obligaría a
// partir los imports de toda la app.
// eslint-disable-next-line react-refresh/only-export-components
export const useAuth = () => {
    return useContext(AuthContext);
};