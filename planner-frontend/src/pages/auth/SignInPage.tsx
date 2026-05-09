import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import TextField from "../../components/form/TextField";
import Button from "../../components/ui/Button";
import { login } from "../../api/auth";
import { isLikelyJwt } from "../../utils/jwt";
import { useAuth } from "../../hooks/useAuth";

const SignInPage = () => {
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [busy, setBusy] = useState(false);
  const [message, setMessage] = useState<{
    type: "success" | "error";
    text: string;
  } | null>(null);

  const { signIn } = useAuth();
  const navigate = useNavigate();

  const handleSubmit = async (event: React.FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    setMessage(null);

    if (!username || !password) {
      setMessage({
        type: "error",
        text: "Username and password are required.",
      });
      return;
    }

    try {
      setBusy(true);
      const token = await login({ username, password });
      if (!isLikelyJwt(token)) {
        setMessage({ type: "error", text: token || "Unable to sign in." });
        return;
      }
      signIn(token);
      navigate("/");
    } catch (error) {
      setMessage({
        type: "error",
        text: error instanceof Error ? error.message : "Login failed.",
      });
    } finally {
      setBusy(false);
    }
  };

  return (
    <form className="auth-form" onSubmit={handleSubmit}>
      <div>
        <h2>Welcome back</h2>
        <p className="auth-subtitle">Sign in to continue your quest.</p>
      </div>

      {message && (
        <div className={`message ${message.type}`}>{message.text}</div>
      )}

      <TextField
        label="Username"
        name="username"
        value={username}
        onChange={setUsername}
        autoComplete="username"
        placeholder="party-lead"
      />

      <TextField
        label="Password"
        name="password"
        type="password"
        value={password}
        onChange={setPassword}
        autoComplete="current-password"
        placeholder="Enter your secret"
      />

      <div className="auth-actions">
        <Button type="submit" disabled={busy}>
          {busy ? "Signing in..." : "Sign in"}
        </Button>
        <span className="auth-hint">
          New here? <Link to="/auth/register">Create an account</Link>
        </span>
      </div>
    </form>
  );
};

export default SignInPage;
