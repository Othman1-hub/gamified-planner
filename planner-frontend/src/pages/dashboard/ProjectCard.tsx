import { useMemo, useState } from "react";
import TextField from "../../components/form/TextField";
import Button from "../../components/ui/Button";
import { createTask, completeTask } from "../../api/tasks";
import type { Project, Task } from "../../types/api";
import { isTaskCompleted } from "../../types/api";

type ProjectCardProps = {
  project: Project;
  token: string;
  onTaskCreated: (projectId: number, task: Task) => void;
  onTaskCompleted: (projectId: number, taskId: number) => void;
};

const ProjectCard = ({
  project,
  token,
  onTaskCreated,
  onTaskCompleted,
}: ProjectCardProps) => {
  const [title, setTitle] = useState("");
  const [description, setDescription] = useState("");
  const [dueDate, setDueDate] = useState("");
  const [xpReward, setXpReward] = useState("50");
  const [busy, setBusy] = useState(false);
  const [message, setMessage] = useState<{
    type: "success" | "error";
    text: string;
  } | null>(null);

  const tasks = useMemo(() => {
    const list = (project.tasks ?? []).filter(Boolean);
    return list.sort((a, b) => {
      const aDone = isTaskCompleted(a) ? 1 : 0;
      const bDone = isTaskCompleted(b) ? 1 : 0;
      return aDone - bDone;
    });
  }, [project.tasks]);

  const handleCreateTask = async (event: React.FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    setMessage(null);

    if (!title.trim()) {
      setMessage({ type: "error", text: "Task title is required." });
      return;
    }

    const parsedXp = Number(xpReward);
    if (!Number.isFinite(parsedXp) || parsedXp < 0) {
      setMessage({ type: "error", text: "XP reward must be a number." });
      return;
    }

    try {
      setBusy(true);
      const payload = {
        title: title.trim(),
        description: description.trim() || undefined,
        dueDate: dueDate || undefined,
        xpReward: parsedXp,
      };
      const created = await createTask(project.id, payload, token);
      onTaskCreated(project.id, created);
      setTitle("");
      setDescription("");
      setDueDate("");
      setXpReward("50");
      setMessage({ type: "success", text: "Task added." });
    } catch (err) {
      setMessage({
        type: "error",
        text: err instanceof Error ? err.message : "Create task failed.",
      });
    } finally {
      setBusy(false);
    }
  };

  const handleComplete = async (taskId: number) => {
    setMessage(null);
    try {
      setBusy(true);
      await completeTask(taskId, token);
      onTaskCompleted(project.id, taskId);
      setMessage({ type: "success", text: "Task completed." });
    } catch (err) {
      setMessage({
        type: "error",
        text: err instanceof Error ? err.message : "Complete task failed.",
      });
    } finally {
      setBusy(false);
    }
  };

  return (
    <article className="project-card">
      <header className="project-header">
        <div>
          <h3>{project.name}</h3>
          <p className="project-meta">
            {project.description?.trim() || "No description yet."}
          </p>
        </div>
        <span className="pill">{tasks.length} tasks</span>
      </header>

      {message && (
        <div className={`message ${message.type}`}>{message.text}</div>
      )}

      <div className="task-list">
        {tasks.length === 0 && (
          <div className="empty-task">No tasks created yet.</div>
        )}
        {tasks.map((task) => {
          const completed = isTaskCompleted(task);
          return (
            <div className={`task-item${completed ? " completed" : ""}`} key={task.id}>
              <div>
                <div className="task-title">{task.title}</div>
                <div className="task-meta">
                  <span>{task.dueDate ? `Due ${task.dueDate}` : "No due date"}</span>
                  <span>{task.xpReward} XP</span>
                </div>
              </div>
              <div className="task-actions">
                {completed ? (
                  <span className="pill pill-success">Completed</span>
                ) : (
                  <Button
                    type="button"
                    variant="outline"
                    disabled={busy}
                    onClick={() => handleComplete(task.id)}
                  >
                    Complete
                  </Button>
                )}
              </div>
            </div>
          );
        })}
      </div>

      <form className="task-form" onSubmit={handleCreateTask}>
        <div className="task-form-grid">
          <TextField
            label="Task title"
            name={`taskTitle-${project.id}`}
            value={title}
            onChange={setTitle}
            placeholder="Define the next step"
          />
          <TextField
            label="XP reward"
            name={`taskXp-${project.id}`}
            value={xpReward}
            onChange={setXpReward}
            type="number"
            min={0}
          />
        </div>
        <TextField
          label="Task description"
          name={`taskDescription-${project.id}`}
          value={description}
          onChange={setDescription}
          placeholder="Optional details"
        />
        <TextField
          label="Due date"
          name={`taskDue-${project.id}`}
          value={dueDate}
          onChange={setDueDate}
          type="date"
        />
        <Button type="submit" disabled={busy}>
          {busy ? "Saving..." : "Add task"}
        </Button>
      </form>
    </article>
  );
};

export default ProjectCard;
