import { ENDPOINTS } from "./endpoints";
import { postJson, postText } from "./client";
import type { Task } from "../types/api";

export type CreateTaskRequest = {
  title: string;
  description?: string;
  dueDate?: string;
  xpReward: number;
};

export const createTask = (
  projectId: number,
  request: CreateTaskRequest,
  token: string
) => postJson<Task>(ENDPOINTS.tasks.createInProject(projectId), request, token);

export const completeTask = (taskId: number, token: string) =>
  postText(ENDPOINTS.tasks.complete(taskId), {}, token);
