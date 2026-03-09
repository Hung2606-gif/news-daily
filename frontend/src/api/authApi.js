import axiosClient from "./axiosClient";

export const loginApi = (data) => {
  return axiosClient.post("/auth/login", data);
};

export const registerApi = (data) => {
  return axiosClient.post("/auth/register", data);
};

export const requestPasswordResetCodeApi = (data) => {
  return axiosClient.post("/auth/forgot-password/request-code", data);
};

export const verifyPasswordResetCodeApi = (data) => {
  return axiosClient.post("/auth/forgot-password/verify-code", data);
};

export const resetPasswordApi = (data) => {
  return axiosClient.post("/auth/forgot-password/reset", data);
};

export const getGoogleOAuth2Url = () => {
  const baseApi = axiosClient.defaults.baseURL || "http://localhost:8080/api";
  const serverBase = baseApi.replace(/\/api\/?$/, "");
  return `${serverBase}/oauth2/authorization/google`;
};
