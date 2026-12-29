export function apiFetch(path: string, init?: RequestInit): Promise<Response> {
  const backendUrl = process.env.BACKEND_URL ?? 'http://localhost:9090';
  const url = path.startsWith('http') ? path : `${backendUrl}${path}`;
  return fetch(url, init);
}
