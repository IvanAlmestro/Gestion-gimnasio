import { useEffect, useState } from "react";
import { Link, Navigate, useParams } from "react-router-dom";
import { authApi } from "../services/api.js";
import { useAuth } from "../hooks/useAuth.jsx";
import StatCard from "../components/dashboard/StatCard.jsx";
import WeightProgressCard from "../components/dashboard/WeightProgressCard.jsx";
import ProfileCardInfo from "../components/profile/ProfileCardInfo.jsx";
import RoutineCard from "../components/routines/RoutineCard.jsx";
import CreateRoutine from "../components/routines/CreateRoutine.jsx";
import imgUser from "../assets/user-avatar.svg";
import "../styles/Dashboard.css";
import "../styles/Profile.css";
import "../styles/RoutinePage.css";
import "../styles/Alumnos.css";

const ETIQUETAS_OBJETIVO = {
    ADAPTACION: "Adaptación",
    HIPERTROFIA: "Hipertrofia",
    FUERZA: "Fuerza",
    DEFINICION: "Definición",
    RESISTENCIA: "Resistencia",
    REHABILITACION: "Rehabilitación",
    MOVILIDAD: "Movilidad",
};

const OBJETIVOS = [
    { value: "ADAPTACION", label: "Adaptación" },
    { value: "HIPERTROFIA", label: "Hipertrofia" },
    { value: "FUERZA", label: "Fuerza" },
    { value: "DEFINICION", label: "Definición" },
    { value: "RESISTENCIA", label: "Resistencia" },
    { value: "REHABILITACION", label: "Rehabilitación" },
    { value: "MOVILIDAD", label: "Movilidad" },
];

function AlumnoDetallePage() {
    const { id } = useParams();
    const { esProfesor } = useAuth();

    const [alumno, setAlumno] = useState(null);
    const [rutinas, setRutinas] = useState([]);
    const [totalEntrenamientos, setTotalEntrenamientos] = useState(0);
    const [rachaActual, setRachaActual] = useState(0);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [modalAbierto, setModalAbierto] = useState(false);

    useEffect(() => {
        if (!esProfesor || !id) {
            return;
        }

        let activo = true;

        async function fetchDetalle() {
            setLoading(true);
            try {
                const [perfilRes, rutinasRes, diasRes, rachaRes] = await Promise.all([
                    authApi.get(`/personas/${id}`),
                    authApi.get(`/rutinas/usuario/${id}`),
                    authApi.get(`/registros/usuario/${id}/diasEntrenados`),
                    authApi.get(`/registros/usuario/${id}/racha`),
                ]);

                if (!activo) return;
                setAlumno(perfilRes.data);
                setRutinas(rutinasRes.data);
                setTotalEntrenamientos(diasRes.data);
                setRachaActual(rachaRes.data);
            } catch (err) {
                if (!activo) return;
                setError(err.response?.data?.mensaje || "No se pudo cargar el alumno.");
            } finally {
                if (activo) setLoading(false);
            }
        }

        fetchDetalle();
        return () => {
            activo = false;
        };
    }, [id, esProfesor]);

    const actualizarCampo = async (campo, valor) => {
        const camposNumericos = ["pesoActual", "pesoMeta", "pesoInicial", "altura"];
        const valorEnviado = camposNumericos.includes(campo)
            ? (String(valor).trim() === "" ? null : Number(valor))
            : valor;

        try {
            const response = await authApi.put(`/personas/${id}`, { [campo]: valorEnviado });
            setAlumno(response.data);
        } catch (err) {
            alert(err.response?.data?.mensaje || "No se pudo actualizar el perfil del alumno.");
        }
    };

    const eliminarRutina = async (idRutina) => {
        const confirmacion = window.confirm("¿Estás seguro de que querés eliminar esta rutina?");
        if (!confirmacion) return;

        try {
            await authApi.delete(`/rutinas/${idRutina}`);
            setRutinas((actuales) => actuales.filter((r) => r.id !== idRutina));
        } catch (err) {
            alert(err.response?.data?.mensaje || "No se pudo eliminar la rutina.");
        }
    };

    const activarRutina = async (idRutina) => {
        try {
            await authApi.put(`/rutinas/${idRutina}/activar`);
            setRutinas((actuales) =>
                actuales.map((rutina) => ({
                    ...rutina,
                    activa: (rutina.id || rutina.idRutina) === idRutina,
                }))
            );
        } catch (err) {
            alert(err.response?.data?.mensaje || "No se pudo activar la rutina.");
        }
    };

    if (!esProfesor) {
        return <Navigate to="/dashboard" replace />;
    }
    if (loading) return <div>Cargando alumno...</div>;
    if (error) return <div>{error}</div>;
    if (!alumno) return <div>No se encontró el alumno.</div>;

    const objetivoTexto = alumno.objetivo
        ? (ETIQUETAS_OBJETIVO[alumno.objetivo] || alumno.objetivo)
        : "Sin definir";

    return (
        <section className="alumno-detalle-page">
            <div className="alumno-detalle-topbar">
                <Link to="/alumnos" className="btn-back">⬅ Volver a alumnos</Link>
                <button className="new-routine-button" onClick={() => setModalAbierto(true)}>
                    + Asignar rutina
                </button>
            </div>

            <article className="alumno-hero">
                <img
                    src={alumno.fotoPerfil || imgUser}
                    alt={`Foto de ${alumno.nombre || "alumno"}`}
                    className="alumno-hero-avatar"
                />
                <div className="alumno-hero-info">
                    <div className="alumno-hero-title">
                        <h2>{alumno.nombre} {alumno.apellido}</h2>
                        <span className="profile-role-badge">Alumno</span>
                    </div>
                    <p>{alumno.email}</p>
                    <p>🎯 Objetivo: <strong>{objetivoTexto}</strong></p>
                </div>
            </article>

            <div className="dashboard-stats">
                <StatCard
                    icon="📋"
                    title="Rutinas"
                    text="Asignadas al alumno:"
                    value={rutinas.length}
                    label={rutinas.length === 1 ? "rutina" : "rutinas"}
                />
                <StatCard
                    icon="🗓️"
                    title="Días entrenados"
                    text="Historial del alumno:"
                    value={totalEntrenamientos}
                    label={totalEntrenamientos === 1 ? "día" : "días"}
                />
                <StatCard
                    icon="🔥"
                    title="Racha actual"
                    text="Días consecutivos:"
                    value={rachaActual}
                    label={rachaActual === 1 ? "día" : "días"}
                />
            </div>

            <WeightProgressCard persona={alumno} mostrarEditar={false} />

            <div className="alumno-datos">
                <h2>Ajustes del alumno</h2>
                <div className="alumno-datos-grid">
                    <ProfileCardInfo
                        title="Objetivo:"
                        info={alumno.objetivo
                            ? (ETIQUETAS_OBJETIVO[alumno.objetivo] || alumno.objetivo)
                            : "No ingresaste objetivo"}
                        onSave={(nuevoValor) => actualizarCampo("objetivo", nuevoValor)}
                        inputType="select"
                        options={OBJETIVOS}
                        className="setting-full-width"
                    />
                    <ProfileCardInfo
                        title="Peso actual:"
                        info={alumno.pesoActual != null ? `${alumno.pesoActual}` : "No ingresaste peso"}
                        infoExtra={"kg"}
                        onSave={(nuevoValor) => actualizarCampo("pesoActual", nuevoValor)}
                    />
                    <ProfileCardInfo
                        title="Meta de peso:"
                        info={alumno.pesoMeta != null ? `${alumno.pesoMeta}` : "No ingresaste peso meta"}
                        infoExtra={"kg"}
                        onSave={(nuevoValor) => actualizarCampo("pesoMeta", nuevoValor)}
                    />
                </div>
            </div>

            <div className="alumno-rutinas">
                <h2>Rutinas del alumno</h2>

                {rutinas.length === 0 ? (
                    <div className="rutinas-empty">
                        <span className="rutinas-empty-icon" aria-hidden="true">🏋️</span>
                        <h3>Este alumno todavía no tiene rutinas</h3>
                        <p>Asignale su primera rutina para que pueda empezar a entrenar.</p>
                        <button className="new-routine-button" onClick={() => setModalAbierto(true)}>
                            + Asignar primera rutina
                        </button>
                    </div>
                ) : (
                    <div className="rutinas-grid">
                        {rutinas.map((rutina) => (
                            <RoutineCard
                                key={rutina.id || rutina.idRutina}
                                rutina={rutina}
                                onDelete={eliminarRutina}
                                handleActivarRutina={activarRutina}
                            />
                        ))}
                    </div>
                )}
            </div>

            {modalAbierto && (
                <CreateRoutine
                    idAlumno={alumno.id}
                    onClose={() => setModalAbierto(false)}
                    onSaveOk={(nuevaRutina) => setRutinas((actuales) => [...actuales, nuevaRutina])}
                />
            )}
        </section>
    );
}

export default AlumnoDetallePage;
