import { AxiosError } from "axios";
import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { login, type ApiResponse } from "../api/auth";
import { AuthForm } from "../features/auth/AuthForm";
import { useAuthStore } from "../stores/authStore";
import { demoAuthResponse } from "../api/demoData";

export function LoginPage() {
  const navigate = useNavigate();
  const setSession = useAuthStore((state) => state.setSession);
  const [values, setValues] = useState({ username: "", email: "", password: "", level: "A1" });
  const [isSubmitting, setSubmitting] = useState(false);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  function onChange(name: string, value: string) {
    setValues((current) => ({ ...current, [name]: value }));
  }

  async function onSubmit() {
    setSubmitting(true);
    setErrorMessage(null);
    try {
      const response = await login({ email: values.email, password: values.password });
      setSession(response.token, response.user);
      navigate("/", { replace: true });
    } catch (error) {
      setErrorMessage(readErrorMessage(error, "Unable to sign in."));
    } finally {
      setSubmitting(false);
    }
  }

  function startDemoSession() {
    setSession(demoAuthResponse.token, demoAuthResponse.user);
    navigate("/", { replace: true });
  }

  return (
    <section className="page-stack">
      <AuthForm
        errorMessage={errorMessage}
        isSubmitting={isSubmitting}
        mode="login"
        onChange={onChange}
        onSubmit={onSubmit}
        values={values}
      />
      <div className="auth-panel demo-panel">
        <div>
          <h3>Demo mode</h3>
          <p className="section-copy">Open the app with local mock data when the API is not connected.</p>
        </div>
        <button className="primary-action" type="button" onClick={startDemoSession}>
          Enter demo workspace
        </button>
      </div>
    </section>
  );
}

function readErrorMessage(error: unknown, fallback: string) {
  if (error instanceof AxiosError) {
    const data = error.response?.data as ApiResponse<unknown> | undefined;
    return data?.error?.message ?? fallback;
  }
  return fallback;
}
