import axiosClient from "./axiosClient";

export const getNotificationsApi = (unreadOnly = false) =>
  axiosClient.get(`/notifications?unreadOnly=${unreadOnly}`);

export const getUnreadCountApi = () => axiosClient.get("/notifications/unread-count");

export const markNotificationReadApi = (id) => axiosClient.put(`/notifications/${id}/read`);

export const markAllNotificationsReadApi = () => axiosClient.put("/notifications/read-all");
