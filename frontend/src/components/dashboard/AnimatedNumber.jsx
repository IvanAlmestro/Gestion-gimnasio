import { useEffect, useRef, useState } from "react";

const prefiereMovimientoReducido = () =>
    typeof window !== "undefined" &&
    window.matchMedia("(prefers-reduced-motion: reduce)").matches;

function AnimatedNumber({ value, duration = 700 }) {
    const target = Number(value) || 0;
    const reducido = prefiereMovimientoReducido();
    const [display, setDisplay] = useState(() => (reducido ? target : 0));
    const desdeRef = useRef(0);

    useEffect(() => {
        if (reducido) {
            desdeRef.current = target;
            return;
        }

        const desde = desdeRef.current;
        desdeRef.current = target;
        const inicio = performance.now();
        let frame;

        const tick = (ahora) => {
            const progreso = Math.min((ahora - inicio) / duration, 1);
            const suavizado = 1 - Math.pow(1 - progreso, 3);
            setDisplay(Math.round(desde + (target - desde) * suavizado));
            if (progreso < 1) {
                frame = requestAnimationFrame(tick);
            }
        };

        frame = requestAnimationFrame(tick);
        return () => cancelAnimationFrame(frame);
    }, [target, duration, reducido]);

    return reducido ? target : display;
}

export default AnimatedNumber;
