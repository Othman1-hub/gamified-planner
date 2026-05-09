import { useEffect, useState } from "react";
import Button from "../../components/ui/Button";
import { listUsers, updateUser } from "../../api/users";
import type { UserSummary } from "../../types/api";

type AdminPanelProps = {
  token: string;
};

const AdminPanel = ({ token }: AdminPanelProps) => {
  const [users, setUsers] = useState<UserSummary[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [savingId, setSavingId] = useState<number | null>(null);
  const [roleEdits, setRoleEdits] = useState<Record<number, string>>({});
  const [message, setMessage] = useState<{
    type: "success" | "error";
    text: string;
  } | null>(null);

  const loadUsers = async () => {
    setError("");
    setLoading(true);
    try {
      const data = await listUsers(token);
      setUsers(data ?? []);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to load users.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    void loadUsers();
  }, [token]);

  const handleRoleChange = (userId: number, role: string) => {
    setRoleEdits((prev) => ({ ...prev, [userId]: role }));
  };

  const handleSave = async (user: UserSummary) => {
    const nextRole = roleEdits[user.id] ?? user.role;
    setMessage(null);

    if (nextRole === user.role) {
      setMessage({ type: "success", text: "Role already up to date." });
      return;
    }

    try {
      setSavingId(user.id);
      const updated = await updateUser(user.id, { role: nextRole }, token);
      setUsers((prev) =>
        prev.map((item) => (item.id === updated.id ? updated : item))
      );
      setMessage({ type: "success", text: "User updated." });
    } catch (err) {
      setMessage({
        type: "error",
        text: err instanceof Error ? err.message : "Update failed.",
      });
    } finally {
      setSavingId(null);
    }
  };

  return (
    <section className="panel-card admin-panel">
      <div className="panel-header">
        <div>
          <h2>Admin console</h2>
          <p className="muted">Update roles and manage access.</p>
        </div>
        <Button variant="ghost" type="button" onClick={loadUsers}>
          Refresh
        </Button>
      </div>

      {message && (
        <div className={`message ${message.type}`}>{message.text}</div>
      )}

      {loading && <p className="muted">Loading users...</p>}
      {error && <div className="message error">{error}</div>}

      <div className="admin-list">
        {users.map((user) => (
          <div className="admin-row" key={user.id}>
            <div>
              <div className="admin-name">{user.username}</div>
              <div className="admin-meta">ID: {user.id}</div>
            </div>
            <select
              className="field-input"
              value={roleEdits[user.id] ?? user.role}
              onChange={(event) => handleRoleChange(user.id, event.target.value)}
            >
              <option value="PROJECT_USER">Project user</option>
              <option value="ADMIN">Admin</option>
            </select>
            <Button
              type="button"
              variant="outline"
              disabled={savingId === user.id}
              onClick={() => handleSave(user)}
            >
              {savingId === user.id ? "Saving..." : "Save"}
            </Button>
          </div>
        ))}
      </div>
    </section>
  );
};

export default AdminPanel;
