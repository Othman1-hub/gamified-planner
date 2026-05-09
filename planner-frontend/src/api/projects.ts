import { ENDPOINTS } from "./endpoints";
import { getJson, postJson } from "./client";
import type { Project } from "../types/api";

export type CreateProjectRequest = {
  name: string;
  description?: string;
  userId?: string;
};

export const listProjects = (username: string, token: string) =>
  getJson<Project[]>(ENDPOINTS.projects.byUser(username), token);

export const createProject = (request: CreateProjectRequest, token: string) =>
  postJson<Project>(ENDPOINTS.projects.create, request, token);
