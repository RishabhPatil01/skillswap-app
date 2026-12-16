
const base = import.meta.env.VITE_API_URL ?? '';
export const token = () => localStorage.getItem('ss_token');
export async function api(path: string, opts: RequestInit = {}) {
  const res = await fetch(base + path, { ...opts, headers: { 'Content-Type': 'application/json',
    ...(token() ? { Authorization: 'Bearer ' + token() } : {}), ...(opts.headers ?? {}) } });
  const data = await res.json().catch(() => ({}));
  if (!res.ok) throw new Error(data.message ?? data.error ?? ('Request failed: ' + res.status));
  return data;
}
export const post = (p: string, body?: unknown) => api(p, { method: 'POST', body: body ? JSON.stringify(body) : undefined });
