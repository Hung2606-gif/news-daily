import { useCallback } from "react";
import { loginApi, registerApi } from "../api/authApi";
import { getMyInfoApi } from "../api/userApi";

export const useAuth = () => {
  const token = localStorage.getItem("token");
  const storedName = localStorage.getItem("userFullName");
  const storedEmail = localStorage.getItem("userEmail");
  const storedJoinedAt = localStorage.getItem("userJoinedAt");
  const storedRole = localStorage.getItem("userRole");
  const user = token
    ? {
        fullName: storedName || "",
        email: storedEmail || "",
        joinedAt: storedJoinedAt || "",
        role: storedRole || "",
      }
    : null;

  const saveUserToStorage = useCallback((profile = {}, fallbackEmail = "") => {
    localStorage.setItem("userEmail", profile.email || fallbackEmail || "");
    localStorage.setItem("userFullName", profile.fullName || "");
    localStorage.setItem("userRole", profile.role || "");
    if (!localStorage.getItem("userJoinedAt")) {
      localStorage.setItem("userJoinedAt", new Date().toISOString());
    }
  }, []);

  const fetchAndSaveMyInfo = useCallback(async (fallbackEmail = "") => {
    try {
      const res = await getMyInfoApi();
      saveUserToStorage(res.data, fallbackEmail);
    } catch {
      saveUserToStorage({}, fallbackEmail);
    }
  }, [saveUserToStorage]);

  const login = useCallback(async (data) => {
    const res = await loginApi(data);
    localStorage.setItem("token", res.data.accessToken);
    await fetchAndSaveMyInfo(data.email);
  }, [fetchAndSaveMyInfo]);

  const loginWithOAuthToken = useCallback(async (token) => {
    localStorage.setItem("token", token);
    await fetchAndSaveMyInfo();
  }, [fetchAndSaveMyInfo]);

  const register = useCallback(async (data) => {
    await registerApi(data);
  }, []);

  const logout = useCallback(() => {
    localStorage.removeItem("token");
    localStorage.removeItem("userEmail");
    localStorage.removeItem("userFullName");
    localStorage.removeItem("userJoinedAt");
    localStorage.removeItem("userRole");
  }, []);

  return { user, login, register, logout, loginWithOAuthToken };
};
