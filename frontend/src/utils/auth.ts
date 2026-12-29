export interface JwtPayload {
  exp: number;
  role: string;
  sub?: string;
  [key: string]: unknown;
}

export function parseJwt(token: string): JwtPayload | null {
  try {
    const base64Url = token.split('.')[1];
    const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
    const jsonPayload = decodeURIComponent(
      atob(base64)
        .split('')
        .map((c) => '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2))
        .join(''),
    );
    return JSON.parse(jsonPayload);
  } catch {
    return null;
  }
}

export function isTokenExpired(token: string | null | undefined): boolean {
  if (!token) return true;
  const payload = parseJwt(token);
  if (!payload) return true;
  return payload.exp * 1000 < Date.now();
}

interface AstroCookies {
  get(key: string): { value: string } | undefined;
}

export function getAuthData(cookies: AstroCookies) {
  const token = cookies.get('token')?.value;
  const role = cookies.get('userRole')?.value;
  const valid = !!(token && !isTokenExpired(token));
  return { token, role, valid };
}
