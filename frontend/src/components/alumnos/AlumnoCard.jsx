import { Link } from "react-router-dom";
import imgUser from "../../assets/user-avatar.svg";

const ETIQUETAS_OBJETIVO = {
    ADAPTACION: "Adaptación",
    HIPERTROFIA: "Hipertrofia",
    FUERZA: "Fuerza",
    DEFINICION: "Definición",
    RESISTENCIA: "Resistencia",
    REHABILITACION: "Rehabilitación",
    MOVILIDAD: "Movilidad",
};

function AlumnoCard({ alumno }) {
    const objetivoTexto = alumno.objetivo
        ? (ETIQUETAS_OBJETIVO[alumno.objetivo] || alumno.objetivo)
        : "Sin objetivo";

    return (
        <article className="alumno-card">
            <img
                src={alumno.fotoPerfil || imgUser}
                alt={`Foto de ${alumno.nombre || "alumno"}`}
                className="alumno-avatar"
            />

            <h3>{alumno.nombre} {alumno.apellido}</h3>
            <span className="alumno-email">{alumno.email}</span>
            <span className="alumno-objetivo">{objetivoTexto}</span>

            <div className="alumno-info">
                <p>⚖️ Peso actual: {alumno.pesoActual != null ? `${alumno.pesoActual} kg` : "—"}</p>
                <p>🎯 Meta: {alumno.pesoMeta != null ? `${alumno.pesoMeta} kg` : "—"}</p>
            </div>

            <Link to={`/alumnos/${alumno.id}`} className="routine-button">
                Ver alumno
            </Link>
        </article>
    );
}

export default AlumnoCard;
