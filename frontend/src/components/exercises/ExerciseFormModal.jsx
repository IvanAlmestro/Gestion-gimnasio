import { useEffect, useState } from "react";
import { rutinasApi } from "../../services/api.js";

function ExerciseFormModal({ ejercicio, gruposExistentes = [], onClose, onSaved }) {
    const esEdicion = Boolean(ejercicio?.id);

    const [nombre, setNombre] = useState(ejercicio?.nombre || "");
    const [grupoMuscular, setGrupoMuscular] = useState(ejercicio?.grupoMuscular || "");
    const [series, setSeries] = useState(ejercicio?.series ?? 3);
    const [repeticiones, setRepeticiones] = useState(ejercicio?.repeticiones ?? 10);
    const [descanso, setDescanso] = useState(ejercicio?.descanso || "60s");
    const [rir, setRir] = useState(ejercicio?.rir ?? 2);
    const [descripcion, setDescripcion] = useState(ejercicio?.descripcion || "");
    const [imagenUrl, setImagenUrl] = useState(ejercicio?.imagenUrl || "");
    const [error, setError] = useState("");
    const [guardando, setGuardando] = useState(false);

    useEffect(() => {
        const onKeyDown = (e) => {
            if (e.key === "Escape") onClose();
        };
        window.addEventListener("keydown", onKeyDown);
        return () => window.removeEventListener("keydown", onKeyDown);
    }, [onClose]);

    const limpiar = (valor) => {
        const limpio = valor.trim();
        return limpio === "" ? null : limpio;
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError("");
        setGuardando(true);

        const payload = {
            nombre: nombre.trim(),
            grupoMuscular: grupoMuscular.trim(),
            series: Number(series),
            repeticiones: Number(repeticiones),
            descanso: limpiar(descanso),
            rir: rir === "" ? null : Number(rir),
            descripcion: limpiar(descripcion),
            imagenUrl: limpiar(imagenUrl),
        };

        try {
            const response = esEdicion
                ? await rutinasApi.put(`/ejercicios/${ejercicio.id}`, payload)
                : await rutinasApi.post("/ejercicios", payload);
            onSaved(response.data);
            onClose();
        } catch (err) {
            setError(
                err.response?.data?.mensaje ||
                "No se pudo guardar el ejercicio. Intentá nuevamente."
            );
        } finally {
            setGuardando(false);
        }
    };

    return (
        <div className="modal-overlay" onClick={onClose}>
            <div
                className="modal-content exercise-form-modal"
                role="dialog"
                aria-modal="true"
                aria-labelledby="ejercicio-form-title"
                onClick={(e) => e.stopPropagation()}
            >
                <button className="close-btn" onClick={onClose} aria-label="Cerrar">X</button>

                <h2 id="ejercicio-form-title">
                    {esEdicion ? "Editar ejercicio" : "Nuevo ejercicio"}
                </h2>

                <form className="modal-form" onSubmit={handleSubmit}>
                    <div className="form-group">
                        <label htmlFor="ejercicio-nombre">Nombre *</label>
                        <input
                            id="ejercicio-nombre"
                            type="text"
                            className="form-input"
                            placeholder="Ej: Press de banca inclinado"
                            value={nombre}
                            onChange={(e) => setNombre(e.target.value)}
                            required
                            maxLength={120}
                            autoFocus
                        />
                    </div>

                    <div className="form-group">
                        <label htmlFor="ejercicio-grupo">Grupo muscular *</label>
                        <input
                            id="ejercicio-grupo"
                            type="text"
                            className="form-input"
                            placeholder="Ej: Pecho"
                            value={grupoMuscular}
                            onChange={(e) => setGrupoMuscular(e.target.value)}
                            list="grupos-musculares-disponibles"
                            required
                            maxLength={60}
                        />
                        <datalist id="grupos-musculares-disponibles">
                            {gruposExistentes.map((grupo) => (
                                <option key={grupo} value={grupo} />
                            ))}
                        </datalist>
                    </div>

                    <div className="exercise-form-row">
                        <div className="form-group">
                            <label htmlFor="ejercicio-series">Series *</label>
                            <input
                                id="ejercicio-series"
                                type="number"
                                className="form-input"
                                min="1"
                                max="50"
                                value={series}
                                onChange={(e) => setSeries(e.target.value)}
                                required
                            />
                        </div>
                        <div className="form-group">
                            <label htmlFor="ejercicio-reps">Repeticiones *</label>
                            <input
                                id="ejercicio-reps"
                                type="number"
                                className="form-input"
                                min="1"
                                max="500"
                                value={repeticiones}
                                onChange={(e) => setRepeticiones(e.target.value)}
                                required
                            />
                        </div>
                        <div className="form-group">
                            <label htmlFor="ejercicio-rir">RIR</label>
                            <input
                                id="ejercicio-rir"
                                type="number"
                                className="form-input"
                                min="0"
                                max="10"
                                value={rir}
                                onChange={(e) => setRir(e.target.value)}
                            />
                        </div>
                    </div>

                    <div className="form-group">
                        <label htmlFor="ejercicio-descanso">Descanso recomendado</label>
                        <input
                            id="ejercicio-descanso"
                            type="text"
                            className="form-input"
                            placeholder="Ej: 90s"
                            value={descanso}
                            onChange={(e) => setDescanso(e.target.value)}
                            maxLength={40}
                        />
                    </div>

                    <div className="form-group">
                        <label htmlFor="ejercicio-descripcion">Técnica recomendada</label>
                        <textarea
                            id="ejercicio-descripcion"
                            className="form-input exercise-form-textarea"
                            placeholder="Explicación breve de cómo ejecutar el ejercicio..."
                            value={descripcion}
                            onChange={(e) => setDescripcion(e.target.value)}
                            maxLength={2000}
                            rows={4}
                        />
                    </div>

                    <div className="form-group">
                        <label htmlFor="ejercicio-imagen">URL de imagen (opcional)</label>
                        <input
                            id="ejercicio-imagen"
                            type="url"
                            className="form-input"
                            placeholder="https://..."
                            value={imagenUrl}
                            onChange={(e) => setImagenUrl(e.target.value)}
                            maxLength={255}
                        />
                    </div>

                    {error && <p className="error-message" role="alert">{error}</p>}

                    <button type="submit" className="save-button" disabled={guardando}>
                        {guardando
                            ? "Guardando..."
                            : esEdicion ? "Guardar cambios" : "Crear ejercicio"}
                    </button>
                </form>
            </div>
        </div>
    );
}

export default ExerciseFormModal;
