import { getStoredAuth } from "./auth";

const API_BASE = import.meta.env.VITE_API_BASE_URL || "http://localhost:8080";

async function request(path, options = {}) {
  const auth = getStoredAuth();
  const headers = {
    "Content-Type": "application/json",
    ...(options.headers || {})
  };

  if (auth?.token) {
    headers.Authorization = `Bearer ${auth.token}`;
  }

  const response = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers
  });

  if (!response.ok) {
    let message = `Request failed: ${response.status}`;
    try {
      const data = await response.json();
      message = data.message || message;
    } catch {
      // ignore JSON parse errors for non-json responses
    }
    throw new Error(message);
  }

  if (response.status === 204) {
    return null;
  }

  return response.json();
}

export const authApi = {
  login: (payload) => request("/auth/login", { method: "POST", body: JSON.stringify(payload) })
};

export const modelApi = {
  getAll: () => request("/api/models"),
  getById: (id) => request(`/api/models/${id}`),
  create: (payload) => request("/api/models", { method: "POST", body: JSON.stringify(payload) }),
  update: (id, payload) => request(`/api/models/${id}`, { method: "PUT", body: JSON.stringify(payload) }),
  remove: (id) => request(`/api/models/${id}`, { method: "DELETE" })
};

export const trainingApi = {
  start: (payload) => request("/api/training/start", { method: "POST", body: JSON.stringify(payload) }),
  getAll: () => request("/api/training"),
  getById: (id) => request(`/api/training/${id}`),
  getLogs: (id) => request(`/api/training/${id}/logs`),
  stop: (id) => request(`/api/training/${id}/stop`, { method: "POST" })
};

export const analyticsApi = {
  getAll: (page = 0, size = 10, minAccuracy) => {
    const search = new URLSearchParams({ page: String(page), size: String(size) });
    if (minAccuracy !== undefined && minAccuracy !== "") {
      search.set("minAccuracy", String(minAccuracy));
    }
    return request(`/api/analytics?${search.toString()}`);
  },
  getSummary: () => request("/api/analytics/summary"),
  getTopModels: (limit = 5) => request(`/api/analytics/top-models?limit=${limit}`),
  getChartData: () => request("/api/analytics/chart-data")
};
