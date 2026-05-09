import { ENDPOINTS } from "./endpoints";
import { getJson, putJson } from "./client";
import type { UserSummary } from "../types/api";

export type UpdateUserRequest = {
  username?: string;
  password?: string;
  role?: string;
};

export const listUsers = (token: string) =>
  getJson<UserSummary[]>(ENDPOINTS.users.list, token);

export const updateUser = (
  userId: number,
  request: UpdateUserRequest,
  token: string
) => putJson<UserSummary>(ENDPOINTS.users.update(userId), request, token);
