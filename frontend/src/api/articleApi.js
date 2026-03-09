import axiosClient from "./axiosClient";

export const getAllArticles = () => axiosClient.get("/articles");
export const searchArticles = (keyword) => axiosClient.get(`/articles/search?keyword=${encodeURIComponent(keyword)}`);

export const getArticleDetail = (id) =>
  axiosClient.get(`/articles/${id}`);

export const createArticle = (data) =>
  axiosClient.post("/admin/articles", data);

export const deleteArticle = (id) =>
  axiosClient.delete(`/admin/articles/${id}`);
