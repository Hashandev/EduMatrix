// Small helper functions to keep the login data in the browser.
// localStorage works like a small dictionary that stays after a page refresh.

export function saveLogin(token, user) {
  localStorage.setItem("token", token);
  localStorage.setItem("user", JSON.stringify(user));
}

export function getToken() {
  return localStorage.getItem("token");
}

export function getUser() {
  const text = localStorage.getItem("user");
  return text ? JSON.parse(text) : null;
}

// Used after the user edits the profile, so the new name shows in the top bar
export function saveUser(user) {
  localStorage.setItem("user", JSON.stringify(user));
}

export function logout() {
  localStorage.removeItem("token");
  localStorage.removeItem("user");
}

// Where to go after login: admins -> /admin, students -> /student
export function homePath(user) {
  return user && user.role === "ADMIN" ? "/admin" : "/student";
}
