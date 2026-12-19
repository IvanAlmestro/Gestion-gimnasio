import { useState } from "react";
import { authApi } from "../../services/api.js";
import "../../styles/RoutinePage.css";
import "../../styles/LoginPage.css";
import "../../styles/Alumnos.css";

const OBJETIVOS = [
    { value: "HIPERTROFIA", label: "Hipertrofia" },
    { value: "FUERZA", label: "Fuerza" },
    { value: "ADAPTACION", label: "Adaptación" },
    { value: "DEFINICION", label: "Definición" },
    { value: "RESISTENCIA", label: "Resistencia" },
    { value: "REHABILITACION", label: "Rehabilitación" },
    { value: "MOVILIDAD", label: "Movilidad" },
];

function CreateAlumnoModal({ onClose, onCreated }) {
    const [nombre, setNombre] = useState("");
    const [apellido, setApellido] = useState("");
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [objetivo, setObjetivo] = useState("");
    const [pesoInicial, setPesoInicial] = useState("");
    const [pesoMeta, setPesoMeta] = useState("");
    const [altura, setAltura] = useState("");
    const [error, setError] = useState("");
    const [guardando, setGuardando] = useState(false);

    const numeroONull = (valor) => (String(valor).trim() === "" ? null : Number(valor));

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError("");
        setGuardando(true);

        const payload = {
            nombre: nombre.trim(),
            apellido: apellido.trim(),
            email: email.trim(),
            password,
            objetivo: objetivo || null,
            pesoInicial: numeroONull(pesoInicial),
            pesoMeta: numeroONull(pesoMeta),
            altura: numeroONull(altura),
        };

        try {
            const response = await authApi.post("/personas/alumnos", payload);
            onCreated(response.data);
            onClose();
        } catch (err) {
            setError(err.response?.data?.mensaje || "No se pudo crear el alumno.");
        } finally {
            setGuardando(false);
        }
    };

    return (
        <div className="modal-overlay" onClick={onClose}>
            <div
                className="modal-content alumno-modal"
                role="dialog"
                aria-modal="true"
                aria-labelledby="nuevo-alumno-title"
                onClick={(e) => e.stopPropagation()}
            >
                <button className="close-btn" onClick={onClose} aria-label="Cerrar">X</button>

                <h2 id="nuevo-alumno-title">Nuevo alumno</h2>
                <p className="alumno-modal-subtitle">
                    Creá la cuenta del alumno y compartile el email y la contraseña temporal.
                </p>

                <form className="modal-form" onSubmit={handleSubmit}>
                    <div className="alumno-form-row">
                        <div className="form-group">
                            <label>Nombre *</label>
                            <input
                                type="text"
                                className="form-input"
                                placeholder="Ej: Juan"
                                value={nombre}
                                onChange={(e) => setNombre(e.target.value)}
                                required
                                minLength={2}
                                maxLength={50}
                            />
                        </div>
                        <div className="form-group">
                            <label>Apellido *</label>
                            <input
                                type="text"
                                className="form-input"
                                placeholder="Ej: Pérez"
                                value={apellido}
                                onChange={(e) => setApellido(e.target.value)}
                                required
                                minLength={2}
                                maxLength={50}
                            />
                        </div>
                    </div>

                    <div className="form-group">
                        <label>Email *</label>
                        <input
                            type="email"
                            className="form-input"
                            placeholder="alumno@email.com"
                            value={email}
                            onChange={(e) => setEmail(e.target.value)}
                            required
                        />
                    </div>

                    <div className="form-group">
                        <label>Contraseña temporal *</label>
                        <input
                            type="password"
                            className="form-input"
                            placeholder="Mínimo 6 caracteres"
                            value={password}
                            onChange={(e) => setPassword(e.target.value)}
                            required
                            minLength={6}
                        />
                    </div>

                    <div className="alumno-form-row">
                        <div className="form-group">
                            <label>Objetivo</label>
                            <select
                                className="form-input"
                                value={objetivo}
                                onChange={(e) => setObjetivo(e.target.value)}
                            >
                                <option value="">Sin definir</option>
                                {OBJETIVOS.map((op) => (
                                    <option key={op.value} value={op.value}>{op.label}</option>
                                ))}
                            </select>
                        </div>
                        <div className="form-group">
                            <label>Altura (m)</label>
                            <input
                                type="number"
                                step="0.01"
                                min="0"
                                className="form-input"
                                placeholder="Ej: 1.75"
                                value={altura}
                                onChange={(e) => setAltura(e.target.value)}
                            />
                        </div>
                    </div>

                    <div className="alumno-form-row">
                        <div className="form-group">
                            <label>Peso inicial (kg)</label>
                            <input
                                type="number"
                                step="0.1"
                                min="0"
                                className="form-input"
                                placeholder="Ej: 72.5"
                                value={pesoInicial}
                                onChange={(e) => setPesoInicial(e.target.value)}
                            />
                        </div>
                        <div className="form-group">
                            <label>Peso meta (kg)</label>
                            <input
                                type="number"
                                step="0.1"
                                min="0"
                                className="form-input"
                                placeholder="Ej: 68"
                                value={pesoMeta}
                                onChange={(e) => setPesoMeta(e.target.value)}
                            />
                        </div>
                    </div>

                    {error && <p className="error-message">{error}</p>}

                    <button type="submit" className="save-button" disabled={guardando}>
                        {guardando ? "Creando alumno..." : "Crear alumno"}
                    </button>
                </form>
            </div>
        </div>
    );
}

export default CreateAlumnoModal;
