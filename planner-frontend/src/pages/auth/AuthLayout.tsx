import { Navigate, NavLink, Outlet } from "react-router-dom";
import { useAuth } from "../../hooks/useAuth";

const AuthLayout = () => {
  const { status } = useAuth();

  if (status === "authenticated") {
    return <Navigate to="/" replace />;
  }

  return (
    <div className="auth-page">
      <div className="auth-shell">
        <section className="auth-hero">
          <div className="hero-card">
            <p className="hero-kicker">Quest Planner</p>
            <h1>Build quests, earn momentum.</h1>
            <p className="hero-lead">
              Turn projects into adventures. Track tasks, level up, and keep the
              party moving.
            </p>
            <div className="hero-metrics">
              <div>
                <span className="metric-value">XP-ready</span>
                <span className="metric-label">Gamification hooks</span>
              </div>
              <div>
                <span className="metric-value">Team-safe</span>
                <span className="metric-label">Role-based access</span>
              </div>
            </div>
            <div className="hero-glow" aria-hidden="true" />
          </div>
        </section>
        <section className="auth-card">
          <div className="auth-card-header">
            <div className="brand">
              <span className="brand-mark" aria-hidden="true">
                *
              </span>
              <span className="brand-name">Quest Planner</span>
            </div>
            <div className="auth-tabs">
              <NavLink
                to="/auth/sign-in"
                className={({ isActive }) =>
                  `tab-link${isActive ? " active" : ""}`
                }
              >
                Sign in
              </NavLink>
              <NavLink
                to="/auth/register"
                className={({ isActive }) =>
                  `tab-link${isActive ? " active" : ""}`
                }
              >
                Create account
              </NavLink>
            </div>
          </div>
          <div className="auth-card-body">
            <Outlet />
          </div>
          <div className="auth-card-footer">
            <p>Tip: Your username is your shared identity across services.</p>
          </div>
        </section>
      </div>
    </div>
  );
};

export default AuthLayout;
