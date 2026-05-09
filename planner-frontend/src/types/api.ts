export type UserSummary = {
  id: number;
  username: string;
  role: string;
};

export type Task = {
  id: number;
  title: string;
  description?: string | null;
  dueDate?: string | null;
  xpReward: number;
  completed?: boolean;
  isCompleted?: boolean;
};

export type Project = {
  id: number;
  name: string;
  description?: string | null;
  userId?: string | null;
  tasks?: Task[] | null;
};

export type ProgressResponse = {
  username: string;
  totalXp: number;
  level: number;
};

export type AchievementResponse = {
  code: string;
  title: string;
  description: string;
  xpThreshold: number;
  unlockedAt?: string | null;
};

export type NotificationPreferenceResponse = {
  username: string;
  emailEnabled: boolean;
  inAppEnabled: boolean;
  pushEnabled: boolean;
};

export type NotificationHistoryItem = {
  id: number;
  channel: string;
  status: string;
  subject?: string | null;
  message?: string | null;
  createdAt?: string | null;
};

export const isTaskCompleted = (task: Task) =>
  Boolean(task.completed ?? task.isCompleted);
