import { getCsrfToken } from "./csrf";

const API_BASE = "http://localhost:8080";

export type Session = {
  id: string;
  createdAt: string;
  lastActivityAt: string;
  expiresAt: string;
  current: boolean;
};

export async function getSessions(): Promise<Session[]> {
  const response = await fetch(`${API_BASE}/api/sessions`, {
    method: "GET",
    credentials: "include",
  });
  if (!response.ok) {
    throw new Error("Failed to load sessions");
  }
  return response.json() as Promise<Session[]>;
}

export async function revokeSession(sessionId: string): Promise<void> {
  const csrf = await getCsrfToken();
  const response = await fetch(
    `${API_BASE}/api/sessions/${encodeURIComponent(sessionId)}`,
    {
      method: "DELETE",
      credentials: "include",
      headers: {
          [csrf.headerName]: csrf.token,
      },
    }
  );
  if (!response.ok) {
    throw new Error("Failed to revoke session");
  }
}