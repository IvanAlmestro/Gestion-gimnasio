import { useState } from "react";
import { useSearchParams } from "react-router-dom";
import { useRutinas } from "../hooks/useRutinas";
import RoutineCard from "../components/routines/RoutineCard.jsx";
import "../styles/RoutinePage.css";
import CreateRoutine from "../components/routines/CreateRoutine.jsx";

//Datos estáticos y de configuración fuera del render cycle
const FILTERS = [
    { label: "Todas", value: "TODAS" },
    { label: "Adaptación", value: "ADAPTACION" },
    { label: "Hipertrofia", value: "HIPERTROFIA" },
    { label: "Fuerza", value: "FUERZA" },
    { label: "Definición", value: "DEFINICION" },
    { label: "Resistencia", value: "RESISTENCIA" },
    { label: "Rehabilitación", value: "REHABILITACION" },
    { label: "Movilidad", value: "MOVILIDAD" }
];

function RutinasPage() {
    const { rutinas,setRutinas, loading, error, deleteRutina, handleActivarRutina}= useRutinas();
    const [searchParams, setSearchParams] = useSearchParams();
    const [selectedFilter, setSelectedFilter] = useState("TODAS");
    const [isModalOpen, setIsModalOpen] = useState(() => searchParams.get("nueva") === "1");

    const cerrarModal = () => {
        setIsModalOpen(false);
        if (searchParams.has("nueva")) {
            setSearchParams({}, { replace: true });
        }
    };

    const filteredRutinas = selectedFilter === "TODAS"
        ? rutinas
        : rutinas.filter((rutina) => rutina.objetivo === selectedFilter);

    if (loading) return <div>Cargando tus rutinas...</div>;
    if (error) return <div>{error}</div>;

    return (
        <section className="rutinas-page">


            <div className="rutinas-topbar">
                {/* Grupo izquierdo: Solo los filtros */}
                <div className="rutinas-filters-group">
                    {FILTERS.map((filter) => (
                        <button
                            key={filter.value}
                            className={selectedFilter === filter.value ? "routine-filter active" : "routine-filter"}
                            onClick={() => setSelectedFilter(filter.value)}
                        >
                            {filter.label}
                        </button>
                    ))}
                </div>

                {/* Grupo derecho: El botón principal aislado */}
                <button className="new-routine-button" onClick={() => setIsModalOpen(true)}>
                    + Nueva Rutina
                </button>
            </div>

            <p className="rutinas-count">{filteredRutinas.length} {filteredRutinas.length === 1 ? "rutina encontrada" : "rutinas encontradas"}</p>

            {filteredRutinas.length === 0 ? (
                <div className="rutinas-empty">
                    <span className="rutinas-empty-icon" aria-hidden="true">🏋️</span>
                    {rutinas.length === 0 ? (
                        <>
                            <h3>Todavía no tenés rutinas</h3>
                            <p>Creá tu primera rutina, agregá ejercicios a cada día y activala para empezar a entrenar.</p>
                            <button className="new-routine-button" onClick={() => setIsModalOpen(true)}>
                                + Crear mi primera rutina
                            </button>
                        </>
                    ) : (
                        <>
                            <h3>No hay rutinas con este objetivo</h3>
                            <p>Probá con otro filtro o creá una nueva rutina.</p>
                        </>
                    )}
                </div>
            ) : (
                <div className="rutinas-grid">
                    {filteredRutinas.map((rutina) => (
                        <RoutineCard
                            key={rutina.id || rutina.idRutina}
                            rutina={rutina}
                            onDelete={deleteRutina}
                            handleActivarRutina={handleActivarRutina}
                        />
                    ))}
                </div>
            )}
            {isModalOpen && <CreateRoutine onClose={cerrarModal} onSaveOk={(nuevaRutina) =>setRutinas([...rutinas, nuevaRutina])} />}

        </section>

    );

}

export default RutinasPage;