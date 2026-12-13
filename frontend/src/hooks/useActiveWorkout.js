import { useState, useEffect } from "react";
import { authApi } from "../services/api.js";

// Arma el payload que espera el microservicio de rutinas.
// Solo se envían las series que tienen peso y repeticiones cargados.
const armarPayloadSeries = (series, ejercicioDiaId) => {
    if (!ejercicioDiaId) return [];

    return series
        .filter(
            (serie) =>
                String(serie.peso).trim() !== "" && String(serie.reps).trim() !== ""
        )
        .map((serie) => ({
            ejercicioDiaId,
            numeroSerie: serie.id,
            peso: Number(serie.peso),
            reps: Number(serie.reps),
            rir: String(serie.rir).trim() === "" ? null : Number(serie.rir),
        }));
};

export const useActiveWorkout = (rutinaId, diaId) => {
    const [exercises, setExercises] = useState([]);
    const [currentIndex, setCurrentIndex] = useState(0);
    const [loading, setLoading] = useState(true);
    const [isFinished, setIsFinished] = useState(false);
    const [series, setSeries] = useState([]);

    // Estados del temporizador
    const [isResting, setIsResting] = useState(false);
    const [timeLeft, setTimeLeft] = useState(0);

    const generarSeriesVacias = (cantidadSeriesObjetivo) => {
        const cantidad = cantidadSeriesObjetivo || 3;
        const nuevasSeries = Array.from({ length: cantidad }, (_, i) => ({
            id: i + 1,
            peso: "",
            reps: "",
            rir: "",
            completada: false
        }));
        setSeries(nuevasSeries);
    };

    // Persiste las series del ejercicio actual contra el registro activo
    const registrarSeries = async (seriesAGuardar) => {
        const registroId = localStorage.getItem("registroActualId");
        const ejercicioActual = exercises[currentIndex];

        if (!registroId || !ejercicioActual) return;

        const payload = armarPayloadSeries(seriesAGuardar, ejercicioActual.id);
        if (payload.length === 0) return;

        try {
            await authApi.post(`/registros/${registroId}/series`, payload);
        } catch (error) {
            console.error("Error al guardar las series:", error);
        }
    };

    // Motor del temporizador: solo descuenta mientras haya descanso activo.
    // El descanso se considera terminado cuando la cuenta llega a cero.
    useEffect(() => {
        if (!isResting || timeLeft <= 0) return undefined;

        const timer = setInterval(() => {
            setTimeLeft((prev) => (prev > 0 ? prev - 1 : 0));
        }, 1000);

        return () => clearInterval(timer);
    }, [isResting, timeLeft]);

    const descansando = isResting && timeLeft > 0;

    useEffect(() => {
        const fetchRutina = async () => {
            try {
                // authApi ya inyecta el token y maneja el 401 de forma global
                const response = await authApi.get(`/rutinas/${rutinaId}`);
                const data = response.data;
                const diaActual = data.diasRutina?.find(d => d.id === Number(diaId));

                if (diaActual && diaActual.ejercicios) {
                    setExercises(diaActual.ejercicios);
                    generarSeriesVacias(diaActual.ejercicios[0].series);
                } else {
                    setExercises([]);
                }
            } catch (error) {
                console.error("Error al cargar rutina:", error.message);
            } finally {
                setLoading(false);
            }
        };

        if (rutinaId && diaId) fetchRutina();
    }, [rutinaId, diaId]);

    const puedeAvanzar = series.length > 0 && series.every(serie =>
        String(serie.peso).trim() !== "" &&
        String(serie.reps).trim() !== ""
    );

    const handleSiguiente = async () => {
        if (!puedeAvanzar) return;

        // Guardamos todas las series del ejercicio antes de avanzar
        await registrarSeries(series);

        setIsResting(false); // Apaga el reloj si pasa de ejercicio

        if (currentIndex < exercises.length - 1) {
            const nextIndex = currentIndex + 1;
            setCurrentIndex(nextIndex);
            generarSeriesVacias(exercises[nextIndex].series);
        } else {
            setIsFinished(true);
        }
    };

    const handleFinalizar = async () => {
        if (!puedeAvanzar) return;

        // Guardamos las series del último ejercicio antes de cerrar la sesión
        await registrarSeries(series);

        const registroId = localStorage.getItem("registroActualId");
        if (registroId) {
            try {
                await authApi.put(`/registros/${registroId}/finalizar`);
                localStorage.removeItem("registroActualId");
            } catch (error) {
                console.error("Error al finalizar en el backend:", error);
            }
        }
        setIsResting(false);
        setIsFinished(true);
    };

    const handleInputChange = (id, campo, valor) => {
        setSeries(
            series.map((serie) =>
                serie.id === id ? { ...serie, [campo]: valor } : serie
            )
        );
    };

    // Marca/desmarca serie, lanza el timer y guarda la serie completada
    const handleCompletarSerie = (id, descansoSugeridoSegundos) => {
        const serieActual = series.find((serie) => serie.id === id);
        if (!serieActual) return;

        const ahoraCompletada = !serieActual.completada;
        const seriesActualizadas = series.map((serie) =>
            serie.id === id ? { ...serie, completada: ahoraCompletada } : serie
        );

        setSeries(seriesActualizadas);

        if (ahoraCompletada) {
            setIsResting(true);
            setTimeLeft(descansoSugeridoSegundos);
            registrarSeries(seriesActualizadas);
        }
    };

    const handleAgregarSerie = () => {
        setSeries([...series, { id: series.length + 1, peso: "", reps: "", rir: "", completada: false }]);
    };

    // Controles del temporizador
    const handleAdjustTime = (segundos) => setTimeLeft(prev => Math.max(0, prev + segundos));
    const handleSkipRest = () => { setIsResting(false); setTimeLeft(0); };

    const progreso = exercises.length > 0 ? Math.round(((currentIndex + 1) / exercises.length) * 100) : 0;

    return {
        exercises, currentIndex, loading, series, progreso, isFinished, puedeAvanzar,
        isResting: descansando, timeLeft, // Expone los estados del timer
        handleSiguiente, handleFinalizar, handleInputChange, handleAgregarSerie,
        handleCompletarSerie, handleAdjustTime, handleSkipRest // Expone los métodos del timer
    };
};
