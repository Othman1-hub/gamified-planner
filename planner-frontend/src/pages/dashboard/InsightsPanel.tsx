import { useEffect, useMemo, useState } from "react";
import Button from "../../components/ui/Button";
import {
  getAchievements,
  getProgress,
} from "../../api/gamification";
import {
  getHistory,
  getPreferences,
  updatePreferences,
} from "../../api/notifications";
import type {
  AchievementResponse,
  NotificationHistoryItem,
  NotificationPreferenceResponse,
  ProgressResponse,
} from "../../types/api";

type InsightsPanelProps = {
  token: string;
  username: string;
};

const InsightsPanel = ({ token, username }: InsightsPanelProps) => {
  const [progress, setProgress] = useState<ProgressResponse | null>(null);
  const [achievements, setAchievements] = useState<AchievementResponse[]>([]);
  const [preferences, setPreferences] =
    useState<NotificationPreferenceResponse | null>(null);
  const [history, setHistory] = useState<NotificationHistoryItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");
  const [message, setMessage] = useState<{
    type: "success" | "error";
    text: string;
  } | null>(null);

  const sortedAchievements = useMemo(() => {
    return [...achievements].sort((a, b) => b.xpThreshold - a.xpThreshold);
  }, [achievements]);

  const loadInsights = async () => {
    setError("");
    setLoading(true);
    try {
      const [nextProgress, nextAchievements, nextPreferences, nextHistory] =
        await Promise.all([
          getProgress(username, token),
          getAchievements(username, token),
          getPreferences(username, token),
          getHistory(username, token),
        ]);
      setProgress(nextProgress ?? null);
      setAchievements(nextAchievements ?? []);
      setPreferences(nextPreferences ?? null);
      setHistory(nextHistory ?? []);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to load insights.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    void loadInsights();
  }, [username, token]);

  const handleToggle = (key: keyof NotificationPreferenceResponse) => {
    if (!preferences) {
      return;
    }
    setPreferences({ ...preferences, [key]: !preferences[key] });
  };

  const handleSave = async () => {
    if (!preferences) {
      return;
    }

    setSaving(true);
    setMessage(null);
    try {
      const updated = await updatePreferences(
        username,
        {
          emailEnabled: preferences.emailEnabled,
          inAppEnabled: preferences.inAppEnabled,
          pushEnabled: preferences.pushEnabled,
        },
        token
      );
      setPreferences(updated);
      setMessage({ type: "success", text: "Preferences updated." });
    } catch (err) {
      setMessage({
        type: "error",
        text: err instanceof Error ? err.message : "Update failed.",
      });
    } finally {
      setSaving(false);
    }
  };

  const formatDate = (value?: string | null) => {
    if (!value) {
      return "";
    }
    const date = new Date(value);
    if (Number.isNaN(date.getTime())) {
      return value;
    }
    return date.toLocaleString();
  };

  return (
    <div className="insights-grid">
      <section className="panel-card">
        <div className="panel-header">
          <div>
            <h2>Progress</h2>
            <p className="muted">Level, XP, and unlocked achievements.</p>
          </div>
          <Button variant="ghost" type="button" onClick={loadInsights}>
            Refresh
          </Button>
        </div>

        {loading && <p className="muted">Loading progress...</p>}
        {error && <div className="message error">{error}</div>}

        {!loading && !error && progress && (
          <div className="stat-grid">
            <div className="stat-card">
              <span className="stat-label">Level</span>
              <span className="stat-value">{progress.level}</span>
            </div>
            <div className="stat-card">
              <span className="stat-label">Total XP</span>
              <span className="stat-value">{progress.totalXp}</span>
            </div>
          </div>
        )}

        <div className="achievement-list">
          {sortedAchievements.length === 0 && !loading && (
            <div className="empty-task">No achievements yet.</div>
          )}
          {sortedAchievements.map((achievement) => (
            <div className="achievement-card" key={achievement.code}>
              <div>
                <div className="achievement-title">{achievement.title}</div>
                <div className="achievement-meta">
                  {achievement.description}
                </div>
              </div>
              <div className="achievement-badge">
                <span>{achievement.xpThreshold} XP</span>
                {achievement.unlockedAt && (
                  <span className="muted">
                    {formatDate(achievement.unlockedAt)}
                  </span>
                )}
              </div>
            </div>
          ))}
        </div>
      </section>

      <section className="panel-card">
        <div className="panel-header">
          <div>
            <h2>Notifications</h2>
            <p className="muted">Manage how you want to be notified.</p>
          </div>
        </div>

        {message && (
          <div className={`message ${message.type}`}>{message.text}</div>
        )}

        {preferences && (
          <div className="preferences-list">
            <label className="toggle-row">
              <input
                type="checkbox"
                checked={preferences.emailEnabled}
                onChange={() => handleToggle("emailEnabled")}
              />
              <span>Email updates</span>
            </label>
            <label className="toggle-row">
              <input
                type="checkbox"
                checked={preferences.inAppEnabled}
                onChange={() => handleToggle("inAppEnabled")}
              />
              <span>In-app alerts</span>
            </label>
            <label className="toggle-row">
              <input
                type="checkbox"
                checked={preferences.pushEnabled}
                onChange={() => handleToggle("pushEnabled")}
              />
              <span>Push notifications</span>
            </label>
            <Button type="button" disabled={saving} onClick={handleSave}>
              {saving ? "Saving..." : "Save preferences"}
            </Button>
          </div>
        )}

        <div className="history-list">
          <h3>Recent activity</h3>
          {history.length === 0 && !loading && (
            <div className="empty-task">No notifications yet.</div>
          )}
          {history.map((item) => (
            <div className="history-item" key={item.id}>
              <div>
                <div className="history-title">
                  {item.subject || "Notification"}
                </div>
                <div className="history-meta">
                  <span>{item.channel}</span>
                  <span>{item.status}</span>
                  {item.createdAt && <span>{formatDate(item.createdAt)}</span>}
                </div>
              </div>
              <div className="history-message">
                {item.message || "No message."}
              </div>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
};

export default InsightsPanel;
