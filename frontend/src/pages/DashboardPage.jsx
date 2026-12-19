import { Link, Navigate } from "react-router-dom";
import { useDashboard } from "../hooks/useDashboard";
import "../styles/Dashboard.css";

import StatCard from "../components/dashboard/StatCard.jsx";
import NextWorkoutCard from "../components/dashboard/NextWorkoutCard.jsx";
import SmallInfoCard from "../components/dashboard/SmallInfoCard.jsx";
import WeightProgressCard from "../components/dashboard/WeightProgressCard.jsx";

const ETIQUETAS_OBJETIVO = {
    ADAPTACION: "Adaptación",
    HIPERTROFIA: "Hipertrofia",
    FUERZA: "Fuerza",
    DEFINICION: "Definición",
    RESISTENCIA: "Resistencia",
    REHABILITACION: "Rehabilitación",
    MOVILIDAD: "Movilidad",
};

function DashboardPage() {
    const { rutinas,ejercicios, persona, rutinaActiva,totalEntrenamientos, rachaActual, loading, error } = useDashboard();

    const objetivo = persona?.objetivo;
    const objetivoTexto = objetivo ? (ETIQUETAS_OBJETIVO[objetivo] || objetivo) : "Sin objetivo asignado";

    // El profesor trabaja desde Alumnos, no desde el dashboard de alumno.
    if (persona?.rol === "TRAINER") {
        return <Navigate to="/alumnos" replace />;
    }

    if (loading) return <div>Cargando tu panel...</div>;
    if (error) return <div>Ocurrió un error: {error}</div>;

    return (
        <section className="dashboard-page">

            {rutinas.length === 0 && (
                <article className="onboarding-card">
                    <div className="onboarding-head">
                        <span className="onboarding-icon" aria-hidden="true">🚀</span>
                        <div>
                            <h2>¿Cómo empezar?</h2>
                            <p>En cuatro pasos ya estás entrenando.</p>
                        </div>
                    </div>

                    <ol className="onboarding-steps">
                        <li>
                            <strong>Completá tu perfil</strong>
                            <span>Elegí tu objetivo y tu peso meta.</span>
                        </li>
                        <li>
                            <strong>Creá una rutina</strong>
                            <span>Agregá ejercicios a cada día.</span>
                        </li>
                        <li>
                            <strong>Activala</strong>
                            <span>Va a aparecer como próximo entrenamiento.</span>
                        </li>
                        <li>
                            <strong>Entrená y registrá</strong>
                            <span>Completá tus series y seguí tu racha.</span>
                        </li>
                    </ol>

                    <div className="onboarding-actions">
                        <Link to="/rutinas?nueva=1" className="primary-button">
                            Crear mi primera rutina
                        </Link>
                        <Link to="/perfil" className="onboarding-link">
                            Completar mi perfil →
                        </Link>
                    </div>
                </article>
            )}

            <div className="dashboard-stats">
                <StatCard
                    icon="📋"
                    title="Mis Rutinas"
                    text="Actualmente tenés:"
                    value={rutinas.length}
                    label={rutinas.length === 1 ? "rutina" : "rutinas"}
                    linkTo="/rutinas"
                />

                <StatCard
                    icon="💪"
                    title="Ejercicios"
                    text="Actualmente tenés:"
                    value={ejercicios.length}
                    label={ejercicios.length === 1 ? "ejercicio" : "ejercicios"}
                    linkTo="/ejercicios"
                />

                <StatCard
                    icon="🗓️"
                    title="Días entrenados"
                    value={totalEntrenamientos}
                    text="Actualmente vas:"
                    label = {totalEntrenamientos === 1 ? "día" : "días"}
                />
            </div>

            <div className="dashboard-main-grid">
                <NextWorkoutCard rutina={rutinaActiva} />

                <div className="side-cards">
                    <SmallInfoCard
                        icon="🎯"
                        title="Objetivo"
                        value={objetivoTexto}
                        empty={!objetivo}
                        linkTo="/perfil"
                        hint={objetivo ? "Cambiar en tu perfil →" : "Definí tu objetivo en tu perfil →"}
                    />

                    <SmallInfoCard
                        icon="🔥"
                        title="Racha actual"
                        value={rachaActual}
                        label={rachaActual === 1 ? "día" : "días"}
                    />
                </div>
            </div>

            <WeightProgressCard/>

        </section>
    );
}

export default DashboardPage;