function ExerciseCard({ exercise, onView, onEdit, onDelete }) {
    const puedeGestionar = Boolean(onEdit || onDelete);

    return (
        <article className="exercise-card">
            <h3>{exercise.nombre}</h3>
            <p>{exercise.grupoMuscular}</p>

            <div className={`exercise-card-actions ${puedeGestionar ? "is-manager" : ""}`}>
                <button
                    className="exercise-card-button"
                    onClick={() => onView(exercise)}
                >
                    Ver
                </button>

                {onEdit && (
                    <button
                        type="button"
                        className="exercise-card-icon-button"
                        onClick={() => onEdit(exercise)}
                        title="Editar ejercicio"
                        aria-label={`Editar ${exercise.nombre}`}
                    >
                        ✏️
                    </button>
                )}

                {onDelete && (
                    <button
                        type="button"
                        className="exercise-card-icon-button danger"
                        onClick={() => onDelete(exercise)}
                        title="Eliminar ejercicio"
                        aria-label={`Eliminar ${exercise.nombre}`}
                    >
                        🗑️
                    </button>
                )}
            </div>
        </article>
    );
}

export default ExerciseCard;
