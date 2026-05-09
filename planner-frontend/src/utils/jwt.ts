export type JwtPayload = {
  sub?: string;
  role?: string;
  exp?: number;
  [key: string]: unknown;
};

const base64UrlToBase64 = (input: string) => {
  let output = input.replace(/-/g, "+").replace(/_/g, "/");
  const padding = output.length % 4;
  if (padding) {
    output += "=".repeat(4 - padding);
  }
  return output;
};

export const decodeJwt = (token: string): JwtPayload | null => {
  const parts = token.split(".");
  if (parts.length !== 3) {
    return null;
  }

  try {
    const decoded = atob(base64UrlToBase64(parts[1]));
    return JSON.parse(decoded) as JwtPayload;
  } catch {
    return null;
  }
};

export const isLikelyJwt = (token: string) =>
  token.split(".").length === 3 && token.length > 20;

export const isTokenExpired = (payload: JwtPayload | null) => {
  if (!payload?.exp) {
    return false;
  }
  return Date.now() >= payload.exp * 1000;
};
