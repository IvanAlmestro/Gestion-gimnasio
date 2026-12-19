import { useEffect, useMemo, useState } from "react";
import { Navigate } from "react-router-dom";
import { authApi } from "../services/api.js";
import { useAuth } from "../hooks/useAuth.jsx";
import AlumnoCard from "../components/alumnos/AlumnoCard.jsx";
import CreateAlumnoModal from "../components/alumnos/CreateAlumnoModal.jsx";
import "../styles/RoutinePage.css";
import "../styles/Alumnos.css";

function AlumnosPage() {
    const { esProfesor } = useAuth();
    const [alumnos, setAlumnos] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [busqueda, setBusqueda] = useState("");
    const [modalAbierto, setModalAbierto] = useState(false);

    useEffect(() => {
        if (!esProfesor) {
            return;
        }

        async function fetchAlumnos() {
            try {
                const response = await authApi.get("/personas/alumnos");
                setAlumnos(response.data);
            } catch (err) {
                setError(err.response?.data?.mensaje || "No se pudieron cargar tus alumnos.");
            } finally {
                setLoading(false);
            }
        }

        fetchAlumnos();
    }, [esProfesor]);

    const filtrados = useMemo(() => {
        const term = busqueda.trim().toLowerCase();
        if (!term) return alumnos;
        return alumnos.filter((alumno) => {
            const nombreCompleto = `${alumno.nombre || ""} ${alumno.apellido || ""}`.toLowerCase();
            const email = (alumno.email || "").toLowerCase();
            return nombreCompleto.includes(term) || email.includes(term);
        });
    }, [alumnos, busqueda]);

    if (!esProfesor) {
        return <Navigate to="/dashboard" replace />;
    }
    if (loading) return <div>Cargando tus alumnos...</div>;
    if (error) return <div>{error}</div>;

    return (
        <section className="alumnos-page">
            <div className="alumnos-topbar">
                <input
                    type="text"
                    className="search-input alumnos-search"
                    placeholder="🔍 Buscar alumno por nombre o email..."
                    value={busqueda}
                    onChange={(e) => setBusqueda(e.target.value)}
                />

                <button className="new-routine-button" onClick={() => setModalAbierto(true)}>
                    + Nuevo alumno
                </button>
            </div>

            <p className="alumnos-count">
                {filtrados.length} {filtrados.length === 1 ? "alumno" : "alumnos"}
            </p>

            {filtrados.length === 0 ? (
                <div className="rutinas-empty">
                    <span className="rutinas-empty-icon" aria-hidden="true">🧑‍🤝‍🧑</span>
                    {alumnos.length === 0 ? (
                        <>
                            <h3>Todavía no tenés alumnos</h3>
                            <p>Creá la cuenta de tu primer alumno y asignale una rutina para empezar.</p>
                            <button className="new-routine-button" onClick={() => setModalAbierto(true)}>
                                + Crear mi primer alumno
                            </button>
                        </>
                    ) : (
                        <>
                            <h3>No hay alumnos con esa búsqueda</h3>
                            <p>Probá con otro nombre, apellido o email.</p>
                        </>
                    )}
                </div>
            ) : (
                <div className="alumnos-grid">
                    {filtrados.map((alumno) => (
                        <AlumnoCard key={alumno.id} alumno={alumno} />
                    ))}
                </div>
            )}

            {modalAbierto && (
                <CreateAlumnoModal
                    onClose={() => setModalAbierto(false)}
                    onCreated={(nuevo) => setAlumnos((actuales) => [...actuales, nuevo])}
                />
            )}
        </section>
    );
}

export default AlumnosPage;
