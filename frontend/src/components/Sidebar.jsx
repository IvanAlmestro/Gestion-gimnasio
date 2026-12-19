import { useState } from "react";
import { NavLink, useNavigate } from "react-router-dom";
// Importamos los íconos de Lucide
import { LayoutDashboard, ClipboardList, Dumbbell, User, LogOut, HelpCircle, Users, X } from "lucide-react";
import { useAuth } from "../hooks/useAuth.jsx";
import QuickGuideModal from "./QuickGuideModal.jsx";
import "../styles/Sidebar.css";


function Sidebar({ abierto = false, onCerrar }) {
    const navigate = useNavigate();
    const { esProfesor } = useAuth();
    const [guiaAbierta, setGuiaAbierta] = useState(false);

    const logout = () => {
        localStorage.removeItem("token");
        localStorage.removeItem("persona");
        navigate("/login");
    };

    return (
        <aside className={`sidebar ${abierto ? "open" : ""}`}>
            <button
                type="button"
                className="sidebar-close"
                onClick={onCerrar}
                aria-label="Cerrar menú"
            >
                <X size={22} />
            </button>

            <nav className="sidebar-nav">

                <NavLink
                    to={esProfesor ? "/alumnos" : "/dashboard"}
                    className="brand-link"
                    onClick={onCerrar}
                >
                    <h2 className="limitless-logo">
                        LIMIT<span>LESS</span>
                    </h2>
                </NavLink>

                {esProfesor ? (
                    <NavLink
                        to="/alumnos"
                        onClick={onCerrar}
                        className={({ isActive }) =>
                            isActive ? "sidebar-link active" : "sidebar-link"
                        }
                    >
                        <Users size={20} />
                        Alumnos
                    </NavLink>
                ) : (
                    <>
                        <NavLink
                            to="/dashboard"
                            onClick={onCerrar}
                            className={({ isActive }) =>
                                isActive ? "sidebar-link active" : "sidebar-link"
                            }
                        >
                            {/* El size=20 asegura que el ícono tenga el tamaño perfecto al lado del texto */}
                            <LayoutDashboard size={20} />
                            Dashboard
                        </NavLink>

                        <NavLink
                            to="/rutinas"
                            onClick={onCerrar}
                            className={({ isActive }) =>
                                isActive ? "sidebar-link active" : "sidebar-link"
                            }
                        >
                            <ClipboardList size={20} />
                            Rutinas
                        </NavLink>
                    </>
                )}

                <NavLink
                    to="/ejercicios"
                    onClick={onCerrar}
                    className={({ isActive }) =>
                        isActive ? "sidebar-link active" : "sidebar-link"
                    }
                >
                    <Dumbbell size={20} />
                    Ejercicios
                </NavLink>

                <NavLink
                    to="/perfil"
                    onClick={onCerrar}
                    className={({ isActive }) =>
                        isActive ? "sidebar-link active" : "sidebar-link"
                    }
                >
                    <User size={20} />
                    Perfil
                </NavLink>

                <button
                    type="button"
                    className="sidebar-link sidebar-guide-button"
                    onClick={() => {
                        setGuiaAbierta(true);
                        onCerrar?.();
                    }}
                >
                    <HelpCircle size={20} />
                    Guía rápida
                </button>
            </nav>

            <button className="logout-button" onClick={logout}>
                <LogOut size={20} />
                Cerrar Sesión
            </button>

            {guiaAbierta && (
                <QuickGuideModal esProfesor={esProfesor} onClose={() => setGuiaAbierta(false)} />
            )}
        </aside>
    );
}

export default Sidebar;