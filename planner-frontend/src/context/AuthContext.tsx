import React, { createContext, useCallback, useMemo, useState } from "react";
import { decodeJwt, isTokenExpired, type JwtPayload } from "../utils/jwt";

export type AuthUser = {
  username: string;
  role: string;
  token: string;
};

export type AuthStatus = "authenticated" | "anonymous";

export type AuthContextValue = {
  status: AuthStatus;
  user: AuthUser | null;
  token: string | null;
  signIn: (token: string) => void;
  signOut: () => void;
};

const AuthContext = createContext<AuthContextValue | undefined>(undefined);

const STORAGE_KEY = "planner.auth";

const loadStoredAuth = (): AuthUser | null => {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) {
      return null;
    }

    const parsed = JSON.parse(raw) as AuthUser;
    if (!parsed?.token || !parsed?.username) {
      localStorage.removeItem(STORAGE_KEY);
      return null;
    }

    const payload: JwtPayload | null = decodeJwt(parsed.token);
    if (!payload || isTokenExpired(payload)) {
      localStorage.removeItem(STORAGE_KEY);
      return null;
    }

    return parsed;
  } catch {
    localStorage.removeItem(STORAGE_KEY);
    return null;
  }
};

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({
  children,
}) => {
  const [user, setUser] = useState<AuthUser | null>(() => loadStoredAuth());

  const signIn = useCallback((token: string) => {
    const payload = decodeJwt(token);
    if (!payload || !payload.sub) {
      throw new Error("Invalid token payload.");
    }

    const nextUser: AuthUser = {
      token,
      username: payload.sub,
      role: payload.role ?? "PROJECT_USER",
    };

    localStorage.setItem(STORAGE_KEY, JSON.stringify(nextUser));
    setUser(nextUser);
  }, []);

  const signOut = useCallback(() => {
    localStorage.removeItem(STORAGE_KEY);
    setUser(null);
  }, []);

  const value = useMemo<AuthContextValue>(
    () => ({
      status: user ? "authenticated" : "anonymous",
      user,
      token: user?.token ?? null,
      signIn,
      signOut,
    }),
    [user, signIn, signOut]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
};

export default AuthContext;
