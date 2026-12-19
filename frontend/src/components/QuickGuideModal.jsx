import { useEffect } from "react";
import { createPortal } from "react-dom";
import { CircleHelp } from "lucide-react";
import "../styles/QuickGuide.css";

const PASOS_ALUMNO = [
    {
        titulo: "Completá tu perfil",
        texto: "Elegí tu objetivo y cargá tu peso y meta para seguir tu progreso.",
    },
    {
        titulo: "Creá tu rutina",
        texto: "Armá los días que quieras y agregá ejercicios del catálogo.",
    },
    {
        titulo: "Activala",
        texto: "La rutina activa aparece como próximo entrenamiento en el dashboard.",
    },
    {
        titulo: "Entrená y registrá",
        texto: "Completá cada serie con su ✓: se guarda solo y activa el descanso.",
    },
];

const PASOS_PROFESOR = [
    {
        titulo: "Creá tus alumnos",
        texto: "Desde Alumnos cargá la cuenta de cada alumno con una contraseña temporal.",
    },
    {
        titulo: "Asignale una rutina",
        texto: "Entrá al alumno y usá Asignar rutina para armar sus días y ejercicios.",
    },
    {
        titulo: "Activala",
        texto: "Marcá con 🔥 la rutina que el alumno debe seguir.",
    },
    {
        titulo: "Seguí su progreso",
        texto: "Revisá su peso, entrenamientos y racha desde el detalle del alumno.",
    },
];

function QuickGuideModal({ onClose, esProfesor = false }) {
    const pasos = esProfesor ? PASOS_PROFESOR : PASOS_ALUMNO;
    const intro = esProfesor
        ? "Así gestionás a tus alumnos en cuatro pasos:"
        : "Así funciona Limitless en cuatro pasos:";
    const consejo = esProfesor
        ? "El alumno inicia sesión con el email y la contraseña que le creaste."
        : "Podés cambiar tu objetivo, tus datos y tu foto desde Perfil.";

    useEffect(() => {
        const overflowAnterior = document.body.style.overflow;
        document.body.style.overflow = "hidden";

        const onKeyDown = (e) => {
            if (e.key === "Escape") onClose();
        };
        window.addEventListener("keydown", onKeyDown);
        return () => {
            window.removeEventListener("keydown", onKeyDown);
            document.body.style.overflow = overflowAnterior;
        };
    }, [onClose]);

    return createPortal(
        <div className="guide-overlay" onClick={onClose}>
            <div
                className="guide-modal"
                role="dialog"
                aria-modal="true"
                aria-labelledby="guide-title"
                onClick={(e) => e.stopPropagation()}
            >
                <button className="guide-close" onClick={onClose} aria-label="Cerrar guía">
                    ✕
                </button>

                <h2 id="guide-title" className="guide-title">
                    <CircleHelp size={22} />
                    Guía rápida
                </h2>
                <p className="guide-intro">{intro}</p>

                <ol className="guide-steps">
                    {pasos.map((paso, index) => (
                        <li key={paso.titulo}>
                            <span className="guide-step-number">{index + 1}</span>
                            <div>
                                <strong>{paso.titulo}</strong>
                                <span>{paso.texto}</span>
                            </div>
                        </li>
                    ))}
                </ol>

                <div className="guide-tip">
                    <strong>Consejo:</strong> {consejo}
                </div>

                <p className="guide-demo-note">
                    Demo con datos de prueba: las cuentas y rutinas se reinician cuando se reinicia el servicio.
                </p>

                <button className="guide-accept" onClick={onClose}>
                    Entendido
                </button>
            </div>
        </div>,
        document.body
    );
}

export default QuickGuideModal;
