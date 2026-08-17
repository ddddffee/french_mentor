import { Link } from "react-router-dom";

export function NotFoundPage() {
  return (
    <section className="page-stack">
      <div className="panel centered-panel">
        <h2>Page not found</h2>
        <p className="section-copy">The requested learning page does not exist.</p>
        <Link className="primary-link" to="/">
          Back to home
        </Link>
      </div>
    </section>
  );
}
