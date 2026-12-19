import { lazy, Suspense, useEffect, useState } from "react";
import { useAuth } from "../../hooks/useAuth";
import { Link } from "react-router-dom";
import { authApi } from "../../services/api.js";

// recharts es pesado: se carga solo cuando se muestra el panel.
const WeightChart = lazy(() => import("./WeightChart.jsx"));

function WeightProgressCard({ persona: personaProp, mostrarEditar = true }) {
    const { persona: personaContexto } = useAuth();
    const persona = personaProp ?? personaContexto;
    const [historialPesos, setHistorialPesos] = useState([]);

    // Peso inicial nullable: si no lo cargó, no lo mostramos como 0 kg
    const pesoInicial = persona?.pesoInicial ?? null;

    // 1. Calculamos la fecha de inicio una sola vez acá arriba
    const fechaInicioObj = persona?.fechaRegistro ? new Date(persona.fechaRegistro) : new Date();
    const fechaInicioFormateada = persona?.fechaRegistro
        ? fechaInicioObj.toLocaleDateString('es-AR', { day: 'numeric', month: 'short' })
        : 'Inicio';

    // 2. Priorizamos el peso actual del contexto global (se actualiza al editar el perfil)
    const ultimoPesoHistorial = historialPesos.length > 0
        ? historialPesos[historialPesos.length - 1].peso
        : null;
    const pesoActual = persona?.pesoActual ?? ultimoPesoHistorial ?? pesoInicial;

    const diferencia = pesoInicial != null && pesoActual != null
        ? pesoActual - pesoInicial
        : null;
    const progresoFormateado = diferencia != null
        ? `${diferencia > 0 ? "+" : ""}${diferencia.toFixed(1)}`
        : "—";

    const calcularProgreso = (inicial, actual, meta) => {
        if (!meta || inicial == null || actual == null || inicial === meta) return 0;

        const distanciaTotal = meta - inicial;
        const distanciaRecorrida = actual - inicial;

        let porcentaje = (distanciaRecorrida / distanciaTotal) * 100;
        return Math.min(Math.max(Math.round(porcentaje), 0), 100);
    };

    useEffect(() => {
        const fetchHistorial = async () => {
            if (!persona?.id) return;

            try {
                const response = await authApi.get(`/personas/${persona.id}/historial-peso`);

                const dataAgrupada = response.data.reduce((acc, registro) => {
                    // Sacamos la fecha de CADA registro del historial
                    const fechaObj = new Date(registro.fecha);
                    const fechaCorta = fechaObj.toLocaleDateString('es-AR', { day: 'numeric', month: 'short' });

                    const index = acc.findIndex(item => item.fecha === fechaCorta);

                    if (index !== -1) {
                        acc[index].peso = registro.peso;
                    } else {
                        acc.push({ fecha: fechaCorta, peso: registro.peso });
                    }
                    return acc;
                }, []);

                const historialCompleto = [];

                // Solo agregamos el punto inicial si realmente existe y es mayor a 0
                if (pesoInicial != null && Number(pesoInicial) > 0) {
                    historialCompleto.push({ fecha: fechaInicioFormateada, peso: pesoInicial });
                }

                historialCompleto.push(...dataAgrupada);

                setHistorialPesos(historialCompleto);

            } catch (error) {
                console.error("Error al cargar el historial de pesos:", error);
            }
        };

        // Se vuelve a pedir el historial cada vez que cambia el perfil (incluido pesoActual)
        fetchHistorial();
    }, [persona, pesoInicial, fechaInicioFormateada]);

    return (
        <article className="weight-card">
            <h2>🏋️ Seguimiento de pesos:</h2>

            <div className="weight-content">
                <div className="weight-data">
                    <p>Peso inicial: <strong className="strong-progress">{pesoInicial != null ? `${pesoInicial} kg` : "No ingresaste"}</strong></p>
                    <p>Peso actual: <strong className="strong-progress">{pesoActual != null ? `${pesoActual} kg` : "No ingresaste"}</strong></p>

                    {/* Volvemos a tu clase original para mantener la neutralidad de la métrica */}
                    <p>Diferencia de peso: <strong className="strong-progress">{diferencia != null ? `${progresoFormateado} kg` : "—"}</strong></p>

                    <p>
                        Meta: <strong className="strong-progress">
                        {persona?.pesoMeta ? `${persona.pesoMeta} kg` : "No definida"}
                    </strong>
                        {mostrarEditar && (
                            <Link to="/perfil" className="btn-edit-meta">✏️ Editar</Link>
                        )}
                    </p>
                </div>

                <Suspense fallback={<div className="custom-weight-chart" aria-hidden="true" />}>
                    <WeightChart historialPesos={historialPesos} />
                </Suspense>
            </div>

            <div className="progress-bar">
                <div className="progress-fill" style={{ width: `${calcularProgreso(pesoInicial, pesoActual, persona?.pesoMeta)}%` }}></div>
            </div>

            <span className="progress-label">
                {persona?.pesoMeta
                    ? `Progreso ${calcularProgreso(pesoInicial, pesoActual, persona.pesoMeta)}%`
                    : (mostrarEditar
                        ? "Definí una meta para ver tu progreso"
                        : "El alumno no definió una meta de peso")
                }
            </span>
        </article>
    );
}

export default WeightProgressCard;
