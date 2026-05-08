const SESSION_KEY = "lab-system-auth-session";

export function getSession() {
  const raw = window.localStorage.getItem(SESSION_KEY);
  if (!raw) {
    return null;
  }

  try {
    return JSON.parse(raw);
  } catch {
    window.localStorage.removeItem(SESSION_KEY);
    return null;
  }
}

export function saveSession(user) {
  const session = {
    id: user.id,
    username: user.username,
    realName: user.realName,
    role: user.role
  };

  window.localStorage.setItem(SESSION_KEY, JSON.stringify(session));
  return session;
}

export function clearSession() {
  window.localStorage.removeItem(SESSION_KEY);
  window.sessionStorage.clear();
}

export function redirectToLogin() {
  clearSession();
  window.location.hash = "#/login";
}
