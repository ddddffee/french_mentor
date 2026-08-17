import { Component, type ErrorInfo, type ReactNode } from "react";
import { Link } from "react-router-dom";

interface AppErrorBoundaryProps {
  children: ReactNode;
}

interface AppErrorBoundaryState {
  hasError: boolean;
}

export class AppErrorBoundary extends Component<AppErrorBoundaryProps, AppErrorBoundaryState> {
  state: AppErrorBoundaryState = { hasError: false };

  static getDerivedStateFromError(): AppErrorBoundaryState {
    return { hasError: true };
  }

  componentDidCatch(error: Error, errorInfo: ErrorInfo) {
    console.error("Unhandled application error", error, errorInfo);
  }

  render() {
    if (this.state.hasError) {
      return (
        <section className="page-stack">
          <div className="panel centered-panel">
            <h2>Something went wrong</h2>
            <p className="section-copy">Refresh the page or return to the learning home.</p>
            <Link className="primary-link" to="/" onClick={() => this.setState({ hasError: false })}>
              Back to home
            </Link>
          </div>
        </section>
      );
    }

    return this.props.children;
  }
}
