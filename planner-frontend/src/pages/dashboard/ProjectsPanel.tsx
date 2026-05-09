import { useEffect, useState } from "react";
import Button from "../../components/ui/Button";
import TextField from "../../components/form/TextField";
import { createProject, listProjects } from "../../api/projects";
import type { Project, Task } from "../../types/api";
import ProjectCard from "./ProjectCard";

type ProjectsPanelProps = {
  token: string;
  username: string;
  isAdmin: boolean;
};

const ProjectsPanel = ({ token, username, isAdmin }: ProjectsPanelProps) => {
  const [projects, setProjects] = useState<Project[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [name, setName] = useState("");
  const [description, setDescription] = useState("");
  const [ownerUsername, setOwnerUsername] = useState(username);
  const [message, setMessage] = useState<{
    type: "success" | "error";
    text: string;
  } | null>(null);
  const [creating, setCreating] = useState(false);

  const loadProjects = async () => {
    setError("");
    setLoading(true);
    try {
      const data = await listProjects(username, token);
      setProjects(data ?? []);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to load projects.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    setOwnerUsername(username);
    void loadProjects();
  }, [username, token]);

  const handleCreate = async (event: React.FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    setMessage(null);

    if (!name.trim()) {
      setMessage({ type: "error", text: "Project name is required." });
      return;
    }

    try {
      setCreating(true);
      const created = await createProject(
        {
          name: name.trim(),
          description: description.trim() || undefined,
          userId: isAdmin && ownerUsername ? ownerUsername.trim() : undefined,
        },
        token
      );
      setProjects((prev) => [created, ...prev]);
      setName("");
      setDescription("");
      setMessage({ type: "success", text: "Project created." });
    } catch (err) {
      setMessage({
        type: "error",
        text: err instanceof Error ? err.message : "Create project failed.",
      });
    } finally {
      setCreating(false);
    }
  };

  const handleTaskCreated = (projectId: number, task: Task) => {
    setProjects((prev) =>
      prev.map((project) => {
        if (project.id !== projectId) {
          return project;
        }

        const tasks = project.tasks ?? [];
        return { ...project, tasks: [...tasks, task] };
      })
    );
  };

  const handleTaskCompleted = (projectId: number, taskId: number) => {
    setProjects((prev) =>
      prev.map((project) => {
        if (project.id !== projectId) {
          return project;
        }

        const tasks = (project.tasks ?? []).map((task) =>
          task.id === taskId
            ? { ...task, completed: true, isCompleted: true }
            : task
        );
        return { ...project, tasks };
      })
    );
  };

  return (
    <div className="projects-grid">
      <section className="panel-card">
        <div className="panel-header">
          <div>
            <h2>Plan a new project</h2>
            <p className="muted">Break big goals into trackable quests.</p>
          </div>
          <Button variant="ghost" type="button" onClick={loadProjects}>
            Refresh
          </Button>
        </div>

        {message && (
          <div className={`message ${message.type}`}>{message.text}</div>
        )}

        <form className="panel-form" onSubmit={handleCreate}>
          <TextField
            label="Project name"
            name="projectName"
            value={name}
            onChange={setName}
            placeholder="Launch the guild hub"
          />
          <TextField
            label="Description"
            name="projectDescription"
            value={description}
            onChange={setDescription}
            placeholder="What are you trying to accomplish?"
          />
          {isAdmin && (
            <TextField
              label="Owner username"
              name="ownerUsername"
              value={ownerUsername}
              onChange={setOwnerUsername}
              placeholder="Assign to a teammate"
              helper="Admins can create projects for other users."
            />
          )}
          <Button type="submit" disabled={creating}>
            {creating ? "Creating..." : "Create project"}
          </Button>
        </form>
      </section>

      <section className="panel-card">
        <div className="panel-header">
          <div>
            <h2>Your projects</h2>
            <p className="muted">
              {isAdmin
                ? "Track projects by account owner."
                : "Manage active quests and tasks."}
            </p>
          </div>
        </div>

        {loading && <p className="muted">Loading projects...</p>}
        {error && <div className="message error">{error}</div>}

        {!loading && !error && projects.length === 0 && (
          <div className="empty-state">
            <h3>No projects yet</h3>
            <p>Create your first project to unlock tasks.</p>
          </div>
        )}

        <div className="project-list">
          {projects.map((project) => (
            <ProjectCard
              key={project.id}
              project={project}
              token={token}
              onTaskCreated={handleTaskCreated}
              onTaskCompleted={handleTaskCompleted}
            />
          ))}
        </div>
      </section>
    </div>
  );
};

export default ProjectsPanel;
