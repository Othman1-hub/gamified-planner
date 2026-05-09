import { useMemo, useState } from "react";
import Button from "../../components/ui/Button";
import { useAuth } from "../../hooks/useAuth";
import AdminPanel from "./AdminPanel";
import InsightsPanel from "./InsightsPanel";
import ProjectsPanel from "./ProjectsPanel";

const DashboardPage = () => {
  const { user, token, signOut } = useAuth();
  const [activeTab, setActiveTab] = useState<
    "projects" | "insights" | "admin"
  >("projects");

  const isAdmin = useMemo(() => {
    const role = user?.role?.toUpperCase() ?? "";
    return role === "ADMIN" || role === "ROLE_ADMIN";
  }, [user?.role]);

  if (!user || !token) {
    return null;
  }

  return (
    <div className="dashboard-shell">
      <header className="dashboard-header">
        <div className="brand">
          <span className="brand-mark" aria-hidden="true">
            *
          </span>
          <span className="brand-name">Quest Planner</span>
        </div>
        <div className="dashboard-meta">
          <span className="pill">{user.role}</span>
          <span className="dashboard-user">{user.username}</span>
          <Button variant="ghost" onClick={signOut}>
            Sign out
          </Button>
        </div>
      </header>

      <nav className="dashboard-tabs">
        <button
          type="button"
          className={`tab-button${activeTab === "projects" ? " active" : ""}`}
          onClick={() => setActiveTab("projects")}
        >
          Projects
        </button>
        <button
          type="button"
          className={`tab-button${activeTab === "insights" ? " active" : ""}`}
          onClick={() => setActiveTab("insights")}
        >
          Insights
        </button>
        {isAdmin && (
          <button
            type="button"
            className={`tab-button${activeTab === "admin" ? " active" : ""}`}
            onClick={() => setActiveTab("admin")}
          >
            Admin
          </button>
        )}
      </nav>

      <section className="dashboard-content">
        {activeTab === "projects" && (
          <ProjectsPanel
            token={token}
            username={user.username}
            isAdmin={isAdmin}
          />
        )}
        {activeTab === "insights" && (
          <InsightsPanel token={token} username={user.username} />
        )}
        {activeTab === "admin" && isAdmin && <AdminPanel token={token} />}
      </section>
    </div>
  );
};

export default DashboardPage;
