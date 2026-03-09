import axiosClient from "./axiosClient";

export const getMyInfoApi = () => {
  return axiosClient.get("/users/me");
};

export const updateMyInfoApi = (data) => {
  return axiosClient.patch("/users/me", data);
};
