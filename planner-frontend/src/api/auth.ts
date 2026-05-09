import { postText } from "./client";
import { ENDPOINTS } from "./endpoints";

export type RegisterRequest = {
  username: string;
  password: string;
  passwordConfirm?: string;
  role?: "ADMIN" | "PROJECT_USER";
};

export type LoginRequest = {
  username: string;
  password: string;
};

export const register = (request: RegisterRequest) => {
  const payload = {
    username: request.username,
    password: request.password,
    role: request.role,
    password1: request.password,
    password2: request.passwordConfirm ?? request.password,
  };

  return postText(ENDPOINTS.auth.register, payload);
};

export const login = (request: LoginRequest) =>
  postText(ENDPOINTS.auth.login, request);
