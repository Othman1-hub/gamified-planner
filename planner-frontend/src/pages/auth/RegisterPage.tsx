import { useState } from "react";
import { Link } from "react-router-dom";
import TextField from "../../components/form/TextField";
import Button from "../../components/ui/Button";
import { register } from "../../api/auth";

const RegisterPage = () => {
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");
  const [role, setRole] = useState<"PROJECT_USER" | "ADMIN">("PROJECT_USER");
  const [busy, setBusy] = useState(false);
  const [message, setMessage] = useState<{
    type: "success" | "error";
    text: string;
  } | null>(null);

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

    if (password !== confirmPassword) {
      setMessage({ type: "error", text: "Passwords do not match." });
      return;
    }

    try {
      setBusy(true);
      const response = await register({
        username,
        password,
        passwordConfirm: confirmPassword,
        role,
      });
      const isSuccess = /success/i.test(response);
      setMessage({ type: isSuccess ? "success" : "error", text: response });
      if (isSuccess) {
        setPassword("");
        setConfirmPassword("");
      }
    } catch (error) {
      setMessage({
        type: "error",
        text: error instanceof Error ? error.message : "Registration failed.",
      });
    } finally {
      setBusy(false);
    }
  };

  return (
    <form className="auth-form" onSubmit={handleSubmit}>
      <div>
        <h2>Create your account</h2>
        <p className="auth-subtitle">Start a new quest line in minutes.</p>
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
        placeholder="quest-mapper"
      />

      <TextField
        label="Password"
        name="password"
        type="password"
        value={password}
        onChange={setPassword}
        autoComplete="new-password"
        placeholder="Create a secret"
      />

      <TextField
        label="Confirm password"
        name="confirmPassword"
        type="password"
        value={confirmPassword}
        onChange={setConfirmPassword}
        autoComplete="new-password"
        placeholder="Repeat your secret"
      />

      <label className="field" htmlFor="role">
        <span className="field-label">Account role</span>
        <select
          id="role"
          name="role"
          className="field-input"
          value={role}
          onChange={(event) =>
            setRole(event.target.value as "PROJECT_USER" | "ADMIN")
          }
        >
          <option value="PROJECT_USER">Project user</option>
          <option value="ADMIN">Admin</option>
        </select>
        <span className="field-helper">
          Admins can manage users and access admin-only tools.
        </span>
      </label>

      <div className="auth-actions">
        <Button type="submit" disabled={busy}>
          {busy ? "Creating..." : "Create account"}
        </Button>
        <span className="auth-hint">
          Already have an account? <Link to="/auth/sign-in">Sign in</Link>
        </span>
      </div>
    </form>
  );
};

export default RegisterPage;
