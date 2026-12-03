const API_BASE = "http://localhost:8080";

export type CsrfToken = {
  headerName: string;
  parameterName: string;
  token: string;
};

export async function getCsrfToken(): Promise<CsrfToken> {
  const response = await fetch(`${API_BASE}/api/csrf`, {
    method: "GET",
    credentials: "include",
    cache: "no-store",
  });

  if (!response.ok) {
    throw new Error("Failed to obtain CSRF token");
  }

  return response.json() as Promise<CsrfToken>;
}