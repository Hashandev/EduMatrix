import axios from "axios";
import { getToken, logout } from "./auth";

// One axios object for the whole app.
// Every page uses it like: api.get("/classes"), api.post("/enrollments", data)
const api = axios.create({
  baseURL: "http://localhost:8080/api",
});

// Before every request: add the JWT token (if we have one)
api.interceptors.request.use((config) => {
  const token = getToken();
  if (token) {
    config.headers.Authorization = "Bearer " + token;
  }
  return config;
});

// After every response: if the token is old (401), log out and go to login
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response && error.response.status === 401 && getToken()) {
      logout();
      window.location.href = "/login";
    }
    return Promise.reject(error);
  }
);

// Link to an uploaded file (class image, tute PDF). Use it in <img src> or <a href>.
export function fileUrl(fileId) {
  return "http://localhost:8080/api/files/" + fileId;
}

// Upload one file (admin). Returns { id, fileName, contentType, size }
export async function uploadFile(file) {
  const formData = new FormData();
  formData.append("file", file);
  const response = await api.post("/files", formData);
  return response.data;
}

// Get a simple error message to show on the page
export function errorMessage(error) {
  if (!error.response) {
    return "Cannot reach the server. Is the backend running on port 8080?";
  }
  const status = error.response.status;
  const data = error.response.data;
  if (status === 400) {
    // @Valid errors: Spring puts each field error in "errors", e.g. "Title is required"
    if (data && data.errors && data.errors.length > 0 && data.errors[0].defaultMessage) {
      return data.errors[0].defaultMessage;
    }
    // Our own errors, e.g. "A lesson needs a video link"
    if (data && data.message) return data.message;
    return "Please check the form. Some fields are wrong or empty.";
  }
  if (status === 403) return "You do not have permission for this.";
  if (data && data.message) return data.message;
  return "Something went wrong (error " + status + ").";
}

export default api;
