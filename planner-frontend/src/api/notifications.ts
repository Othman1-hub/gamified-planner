import { ENDPOINTS } from "./endpoints";
import { getJson, putJson } from "./client";
import type {
  NotificationHistoryItem,
  NotificationPreferenceResponse,
} from "../types/api";

export type UpdateNotificationPreferenceRequest = {
  emailEnabled: boolean;
  inAppEnabled: boolean;
  pushEnabled: boolean;
};

export const getPreferences = (username: string, token: string) =>
  getJson<NotificationPreferenceResponse>(
    ENDPOINTS.notifications.preferences(username),
    token
  );

export const updatePreferences = (
  username: string,
  request: UpdateNotificationPreferenceRequest,
  token: string
) =>
  putJson<NotificationPreferenceResponse>(
    ENDPOINTS.notifications.preferences(username),
    request,
    token
  );

export const getHistory = (username: string, token: string) =>
  getJson<NotificationHistoryItem[]>(
    ENDPOINTS.notifications.history(username),
    token
  );
