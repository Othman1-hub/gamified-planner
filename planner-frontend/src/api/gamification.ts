import { ENDPOINTS } from "./endpoints";
import { getJson } from "./client";
import type { AchievementResponse, ProgressResponse } from "../types/api";

export const getProgress = (username: string, token: string) =>
  getJson<ProgressResponse>(ENDPOINTS.gamification.progress(username), token);

export const getAchievements = (username: string, token: string) =>
  getJson<AchievementResponse[]>(
    ENDPOINTS.gamification.achievements(username),
    token
  );
