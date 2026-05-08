import axios from "axios";
import { clearSession, redirectToLogin } from "./session";

export const api = axios.create({
  baseURL: "/"
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    const status = error.response?.status;
    const requestUrl = error.config?.url || "";

    if (status === 401) {
      if (requestUrl.includes("/auth/login")) {
        clearSession();
      } else {
        redirectToLogin();
      }
    }

    return Promise.reject(error);
  }
);

export async function fetchDashboard() {
  const [stats, devices, users, borrowRecords, deviceRanking, userRanking] = await Promise.all([
    api.get("/admin/stats"),
    api.get("/device"),
    api.get("/user"),
    api.get("/borrow-record"),
    api.get("/admin/stats/devices/borrow-count"),
    api.get("/admin/stats/users/borrow-count")
  ]);

  return {
    stats: stats.data,
    devices: devices.data,
    users: users.data,
    borrowRecords: borrowRecords.data,
    deviceRanking: deviceRanking.data,
    userRanking: userRanking.data
  };
}

export function createDevice(payload) {
  return api.post("/device", payload);
}

export function updateDevice(id, payload) {
  return api.put(`/device/${id}`, payload);
}

export function deleteDevice(id) {
  return api.delete(`/device/${id}`);
}

export function createUser(payload) {
  return api.post("/user", payload);
}

export function updateUser(id, payload) {
  return api.put(`/user/id/${id}`, payload);
}

export function deleteUser(id) {
  return api.delete(`/user/id/${id}`);
}

export function changePassword(id, payload) {
  return api.put(`/user/id/${id}/password`, payload);
}

export function createBorrowRecord(payload) {
  return api.post("/borrow-record", payload);
}

export function approveBorrowRecord(id) {
  return api.put(`/borrow-record/id/${id}/approve`);
}

export function rejectBorrowRecord(id) {
  return api.put(`/borrow-record/id/${id}/reject`);
}

export function returnBorrowRecord(id) {
  return api.put(`/borrow-record/id/${id}/return`);
}

export function login(payload) {
  return api.post("/auth/login", payload);
}

export function register(payload) {
  return api.post("/auth/register", payload);
}
