import type { FormEvent } from "react";
import { Link } from "react-router-dom";

interface AuthFormProps {
  mode: "login" | "register";
  values: {
    username: string;
    email: string;
    password: string;
    level: string;
  };
  isSubmitting: boolean;
  errorMessage: string | null;
  onChange: (name: string, value: string) => void;
  onSubmit: () => void;
}

export function AuthForm({ mode, values, isSubmitting, errorMessage, onChange, onSubmit }: AuthFormProps) {
  const isRegister = mode === "register";

  function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    onSubmit();
  }

  return (
    <section className="auth-panel">
      <div className="auth-heading">
        <h2>{isRegister ? "Create account" : "Sign in"}</h2>
        <p>{isRegister ? "Start saving your French learning progress." : "Continue your French learning session."}</p>
      </div>

      <form className="auth-form" onSubmit={handleSubmit}>
        {isRegister && (
          <label>
            Username
            <input
              autoComplete="username"
              minLength={3}
              maxLength={50}
              name="username"
              onChange={(event) => onChange(event.target.name, event.target.value)}
              required
              value={values.username}
            />
          </label>
        )}

        <label>
          Email
          <input
            autoComplete="email"
            maxLength={255}
            name="email"
            onChange={(event) => onChange(event.target.name, event.target.value)}
            required
            type="email"
            value={values.email}
          />
        </label>

        <label>
          Password
          <input
            autoComplete={isRegister ? "new-password" : "current-password"}
            minLength={8}
            maxLength={100}
            name="password"
            onChange={(event) => onChange(event.target.name, event.target.value)}
            required
            type="password"
            value={values.password}
          />
        </label>

        {isRegister && (
          <label>
            Level
            <select name="level" onChange={(event) => onChange(event.target.name, event.target.value)} value={values.level}>
              <option value="A1">A1</option>
              <option value="A2">A2</option>
              <option value="B1">B1</option>
            </select>
          </label>
        )}

        {errorMessage && <div className="status error">{errorMessage}</div>}

        <button className="primary-action" disabled={isSubmitting} type="submit">
          {isSubmitting ? "Submitting..." : isRegister ? "Create account" : "Sign in"}
        </button>
      </form>

      <p className="auth-switch">
        {isRegister ? "Already have an account?" : "Need an account?"}{" "}
        <Link to={isRegister ? "/login" : "/register"}>{isRegister ? "Sign in" : "Create one"}</Link>
      </p>
    </section>
  );
}
