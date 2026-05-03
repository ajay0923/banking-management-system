export function decodeJwt(token) {
  if (!token) {
    return null;
  }

  try {
    const [, payload] = token.split('.');
    const normalized = payload.replace(/-/g, '+').replace(/_/g, '/');
    const padding = '='.repeat((4 - (normalized.length % 4)) % 4);
    const decoded = JSON.parse(window.atob(normalized + padding));
    return decoded;
  } catch {
    return null;
  }
}

export function isTokenExpired(token) {
  const decoded = decodeJwt(token);
  if (!decoded?.exp) {
    return true;
  }
  return decoded.exp * 1000 < Date.now();
}

export function dashboardForRole(role) {
  if (role === 'ADMIN') {
    return '/admin';
  }
  if (role === 'STAFF') {
    return '/staff';
  }
  if (role === 'MANAGER') {
    return '/manager';
  }
  return '/user';
}
