import { Outlet } from "react-router-dom";
import { useEffect, useState } from "react";
import Sidebar from "../components/Sidebar.jsx";
import Header from "../components/Header.jsx";
import "../styles/AppLayout.css";

function AppLayout() {
    const [menuAbierto, setMenuAbierto] = useState(false);

    useEffect(() => {
        if (!menuAbierto) return undefined;

        const overflowAnterior = document.body.style.overflow;
        document.body.style.overflow = "hidden";

        return () => {
            document.body.style.overflow = overflowAnterior;
        };
    }, [menuAbierto]);

    return (
        <div className="app-layout">
            <Sidebar abierto={menuAbierto} onCerrar={() => setMenuAbierto(false)} />

            <div
                className={`sidebar-overlay ${menuAbierto ? "sidebar-overlay-visible" : ""}`}
                onClick={() => setMenuAbierto(false)}
                aria-hidden="true"
            />

            <div className="app-main">
                <Header
                    menuAbierto={menuAbierto}
                    onMenuToggle={() => setMenuAbierto((abierto) => !abierto)}
                />

                <main className="app-content">
                    <Outlet />
                </main>
            </div>
        </div>
    );
}

export default AppLayout;