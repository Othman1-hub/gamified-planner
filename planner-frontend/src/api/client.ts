const API_BASE_URL =
  (import.meta.env.VITE_API_BASE_URL as string | undefined) ?? "";

class ApiError extends Error {
  status: number;

  constructor(status: number, message: string) {
    super(message);
    this.status = status;
  }
}

const buildHeaders = (token?: string) => {
  const headers: Record<string, string> = {
    "Content-Type": "application/json",
  };

  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }

  return headers;
};

const parseJson = <T>(text: string): T => {
  if (!text) {
    return null as T;
  }

  try {
    return JSON.parse(text) as T;
  } catch {
    throw new ApiError(500, "Invalid JSON response.");
  }
};

const requestJson = async <T>(
  path: string,
  options: RequestInit,
  token?: string
): Promise<T> => {
  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...options,
    headers: buildHeaders(token),
  });

  const text = await response.text();

  if (!response.ok) {
    throw new ApiError(
      response.status,
      text || `Request failed with status ${response.status}.`
    );
  }

  return parseJson<T>(text);
};

export const getJson = async <T>(path: string, token?: string) =>
  requestJson<T>(path, { method: "GET" }, token);

export const postJson = async <T>(
  path: string,
  body: unknown,
  token?: string
) =>
  requestJson<T>(
    path,
    {
      method: "POST",
      body: JSON.stringify(body ?? {}),
    },
    token
  );

export const putJson = async <T>(
  path: string,
  body: unknown,
  token?: string
) =>
  requestJson<T>(
    path,
    {
      method: "PUT",
      body: JSON.stringify(body ?? {}),
    },
    token
  );

export const postText = async (
  path: string,
  body: unknown,
  token?: string
): Promise<string> => {
  const options: RequestInit = {
    method: "POST",
    headers: buildHeaders(token),
  };

  if (body !== undefined) {
    options.body = JSON.stringify(body);
  }

  const response = await fetch(`${API_BASE_URL}${path}`, options);

  const text = await response.text();

  if (!response.ok) {
    throw new ApiError(
      response.status,
      text || `Request failed with status ${response.status}.`
    );
  }

  return text;
};
