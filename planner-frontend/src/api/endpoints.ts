export const ENDPOINTS = {
  auth: {
    register: "/api/auth/register",
    login: "/api/auth/login",
  },
  users: {
    list: "/api/users",
    update: (id: string | number) => `/api/users/${id}`,
  },
  projects: {
    create: "/api/projects",
    byUser: (userId: string) => `/api/projects/player/${userId}`,
  },
  tasks: {
    createInProject: (projectId: string | number) =>
      `/api/tasks/project/${projectId}`,
    complete: (taskId: string | number) => `/api/tasks/${taskId}/complete`,
  },
  gamification: {
    addXp: "/api/gamification/xp/add",
    progress: (username: string) => `/api/gamification/progress/${username}`,
    achievements: (username: string) =>
      `/api/gamification/achievements/${username}`,
  },
  notifications: {
    send: "/api/notifications/send",
    sendTemplate: "/api/notifications/send-template",
    preferences: (username: string) =>
      `/api/notifications/preferences/${username}`,
    history: (username: string) => `/api/notifications/history/${username}`,
  },
};
