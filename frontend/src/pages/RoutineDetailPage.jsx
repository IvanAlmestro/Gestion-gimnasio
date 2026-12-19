import { Link, useParams } from "react-router-dom";
import { useAuth } from "../hooks/useAuth.jsx";
import { useRoutineDetail } from "../hooks/useRoutineDetail";
import RoutineIdCard from "../components/routines/RoutineIdCard.jsx";
import "../styles/RoutinePage.css";

function RoutineDetailPage() {
    const { id } = useParams();
    const { esProfesor } = useAuth();
    const { nombre, objetivo, duracion, routineId, diasRutina, idUsuario, loading, error } = useRoutineDetail(id);

    if (loading) return <div>Cargando detalle de la rutina...</div>;
    if (error) return <div>{error}</div>;

    const volverA = esProfesor && idUsuario ? `/alumnos/${idUsuario}` : "/rutinas";

    return (
        <section className="routine-detail-page">
            <Link to={volverA} className="btn-volver">
                {esProfesor ? "⬅ Volver al alumno" : "⬅ Volver a mis rutinas"}
            </Link>

            <div className="routine-header">
                <h1 className="title-rutine">{nombre}</h1>
            </div>

            <RoutineIdCard
                title={nombre}
                objective={objetivo}
                duration={duracion}
                dias={diasRutina}
                routineId={routineId}
                soloLectura={esProfesor}
            />
        </section>
    );
}

export default RoutineDetailPage;