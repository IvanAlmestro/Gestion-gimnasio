import { useCallback, useEffect, useMemo, useState } from "react";
import ExerciseCard from "../components/exercises/ExerciseCard.jsx";
import ExerciseModal from "../components/exercises/ExerciseModal.jsx";
import ExerciseFormModal from "../components/exercises/ExerciseFormModal.jsx";
import "../styles/ExercisesPage.css";
import { rutinasApi } from "../services/api";
import { useAuth } from "../hooks/useAuth.jsx";

function ExercisesPage() {
    const { persona } = useAuth();
    const puedeGestionar = persona?.rol === "TRAINER" || persona?.rol === "ADMIN";

    const [exercises, setExercises] = useState([]);
    const [selectedCategory, setSelectedCategory] = useState("Todos");
    const [searchTerm, setSearchTerm] = useState("");
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [actionError, setActionError] = useState("");

    // Estado para saber qué ejercicio está mirando el usuario
    const [selectedExercise, setSelectedExercise] = useState(null);
    // Estado del modal de alta/edición: null = cerrado, { ejercicio: null } = nuevo
    const [formModal, setFormModal] = useState(null);

    useEffect(() => {
        async function fetchExercises() {
            try {
                const response = await rutinasApi.get("/ejercicios");
                setExercises(response.data);
            } catch (error) {
                setError(error.message || "Error al obtener ejercicios");
            } finally {
                setLoading(false);
            }
        }
        fetchExercises();
    }, []);

    const categories = useMemo(() => {
        const grupos = [...new Set(
            exercises
                .map((exercise) => exercise.grupoMuscular)
                .filter(Boolean)
        )].sort((a, b) => a.localeCompare(b, "es"));

        return ["Todos", ...grupos];
    }, [exercises]);

    const gruposExistentes = useMemo(
        () => categories.filter((category) => category !== "Todos"),
        [categories]
    );

    const filteredExercises = useMemo(() => {
        const term = searchTerm.trim().toLowerCase();
        return exercises.filter((exercise) => {
            const matchesCategory =
                selectedCategory === "Todos" || exercise.grupoMuscular === selectedCategory;
            const matchesSearch =
                (exercise.nombre || "").toLowerCase().includes(term);
            return matchesCategory && matchesSearch;
        });
    }, [exercises, selectedCategory, searchTerm]);

    const abrirNuevo = () => {
        setActionError("");
        setFormModal({ ejercicio: null });
    };

    const abrirEdicion = useCallback((exercise) => {
        setActionError("");
        setSelectedExercise(null);
        setFormModal({ ejercicio: exercise });
    }, []);

    const handleSaved = useCallback((saved) => {
        setActionError("");
        setExercises((actuales) => {
            const existe = actuales.some((exercise) => exercise.id === saved.id);
            if (existe) {
                return actuales.map((exercise) =>
                    exercise.id === saved.id ? saved : exercise
                );
            }
            return [...actuales, saved];
        });
    }, []);

    const handleDelete = useCallback(async (exercise) => {
        const confirmacion = window.confirm(
            `¿Eliminar el ejercicio "${exercise.nombre}" del catálogo?`
        );
        if (!confirmacion) return;

        setActionError("");
        try {
            await rutinasApi.delete(`/ejercicios/${exercise.id}`);
            setExercises((actuales) =>
                actuales.filter((item) => item.id !== exercise.id)
            );
            setSelectedExercise((actual) =>
                actual?.id === exercise.id ? null : actual
            );
        } catch (err) {
            setActionError(
                err.response?.data?.mensaje || "No se pudo eliminar el ejercicio."
            );
        }
    }, []);

    if (loading) return <div>Cargando biblioteca de ejercicios...</div>;
    if (error) return <div>Ocurrió un error: {error}</div>;

    return (
        <section className="exercises-page">
            <div className="exercises-topbar">
                <div className="exercise-filters-group">
                    {categories.map((category) => (
                        <button
                            key={category}
                            type="button"
                            className={selectedCategory === category ? "filter-button active" : "filter-button"}
                            onClick={() => setSelectedCategory(category)}
                        >
                            {category}
                        </button>
                    ))}
                </div>

                <div className="exercise-toolbar-actions">
                    <div className="exercise-search">
                        <input
                            type="text"
                            placeholder="🔍 Buscar ejercicio..."
                            value={searchTerm}
                            onChange={(e) => setSearchTerm(e.target.value)}
                            className="search-input"
                        />
                    </div>

                    {puedeGestionar && (
                        <button
                            type="button"
                            className="new-routine-button"
                            onClick={abrirNuevo}
                        >
                            + Nuevo ejercicio
                        </button>
                    )}
                </div>
            </div>

            <p className="exercise-count">
                {filteredExercises.length} {filteredExercises.length === 1 ? "ejercicio encontrado." : "ejercicios encontrados."}
            </p>

            {actionError && (
                <p className="exercises-action-error" role="alert">
                    {actionError}
                </p>
            )}

            {filteredExercises.length === 0 ? (
                <div className="rutinas-empty">
                    <span className="rutinas-empty-icon" aria-hidden="true">💪</span>
                    {exercises.length === 0 ? (
                        <>
                            <h3>Todavía no hay ejercicios</h3>
                            <p>
                                {puedeGestionar
                                    ? "Creá el primer ejercicio del catálogo para que puedas incluirlo en tus rutinas."
                                    : "El profesor todavía no cargó ejercicios en el catálogo."}
                            </p>
                            {puedeGestionar && (
                                <button
                                    type="button"
                                    className="new-routine-button"
                                    onClick={abrirNuevo}
                                >
                                    + Crear mi primer ejercicio
                                </button>
                            )}
                        </>
                    ) : (
                        <>
                            <h3>No hay ejercicios con ese filtro</h3>
                            <p>Probá con otro grupo muscular o cambiá la búsqueda.</p>
                        </>
                    )}
                </div>
            ) : (
                <div className="exercise-grid">
                    {filteredExercises.map((exercise) => (
                        <ExerciseCard
                            key={exercise.id}
                            exercise={exercise}
                            onView={setSelectedExercise}
                            onEdit={puedeGestionar ? abrirEdicion : undefined}
                            onDelete={puedeGestionar ? handleDelete : undefined}
                        />
                    ))}
                </div>
            )}

            {selectedExercise && (
                <ExerciseModal
                    ejercicio={selectedExercise}
                    onClose={() => setSelectedExercise(null)}
                    onEdit={puedeGestionar ? abrirEdicion : undefined}
                    onDelete={puedeGestionar ? handleDelete : undefined}
                />
            )}

            {formModal && (
                <ExerciseFormModal
                    ejercicio={formModal.ejercicio}
                    gruposExistentes={gruposExistentes}
                    onClose={() => setFormModal(null)}
                    onSaved={handleSaved}
                />
            )}
        </section>
    );
}

export default ExercisesPage;
