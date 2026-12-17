import { Link } from "react-router-dom";
import AnimatedNumber from "./AnimatedNumber.jsx";

function SmallInfoCard({ icon, title, value, label, linkTo, hint, empty = false }) {
    const contenido = (
        <>
            <h3>{icon} {title}</h3>

            <strong className={empty ? "small-card-empty" : undefined}>
                {typeof value === "number" ? <AnimatedNumber value={value} /> : value}
            </strong>

            {label && <span>{label}</span>}
            {hint && <span className="small-card-hint">{hint}</span>}
        </>
    );

    if (linkTo) {
        return (
            <Link to={linkTo} className="small-card small-card-link">
                {contenido}
            </Link>
        );
    }

    return <article className="small-card">{contenido}</article>;
}

export default SmallInfoCard;
