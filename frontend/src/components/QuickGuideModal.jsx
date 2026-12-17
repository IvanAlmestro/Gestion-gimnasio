import { useEffect } from "react";
import { CircleHelp } from "lucide-react";
import "../styles/QuickGuide.css";

const PASOS = [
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

function QuickGuideModal({ onClose }) {
    useEffect(() => {
        const onKeyDown = (e) => {
            if (e.key === "Escape") onClose();
        };
        window.addEventListener("keydown", onKeyDown);
        return () => window.removeEventListener("keydown", onKeyDown);
    }, [onClose]);

    return (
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
                <p className="guide-intro">Así funciona Limitless en cuatro pasos:</p>

                <ol className="guide-steps">
                    {PASOS.map((paso, index) => (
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
                    <strong>Consejo:</strong> podés cambiar tu objetivo, tus datos y tu foto desde Perfil.
                </div>

                <p className="guide-demo-note">
                    Demo con datos de prueba: las cuentas y rutinas se reinician cuando se reinicia el servicio.
                </p>

                <button className="guide-accept" onClick={onClose}>
                    Entendido
                </button>
            </div>
        </div>
    );
}

export default QuickGuideModal;
