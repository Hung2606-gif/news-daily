import axiosClient from "./axiosClient";

export const getCommentsByArticle = (articleId) => axiosClient.get(`/comments/article/${articleId}`);

export const createComment = (data) => axiosClient.post("/comments", data);

const isNotFound = (error) => error?.response?.status === 404;

const withCompatibilityMessage = (error) => {
  if (!isNotFound(error)) return error;

  const message =
    "Backend chưa hỗ trợ endpoint sửa/xóa comment. Hãy restart backend với bản mới nhất.";

  const wrapped = new Error(message);
  wrapped.response = {
    status: 404,
    data: {
      status: 404,
      message,
    },
  };
  return wrapped;
};

export const updateComment = async (commentId, data) => {
  const requests = [
    () => axiosClient.put(`/comments/${commentId}`, data),
    () => axiosClient.put(`/comments/${commentId}/update`, data),
    () => axiosClient.patch(`/comments/${commentId}`, data),
    () => axiosClient.patch(`/comments/${commentId}/update`, data),
  ];
  let lastError = null;

  for (const send of requests) {
    try {
      return await send();
    } catch (error) {
      if (!isNotFound(error)) throw error;
      lastError = error;
    }
  }

  throw withCompatibilityMessage(lastError);
};

export const deleteComment = async (commentId) => {
  const requests = [
    () => axiosClient.delete(`/comments/${commentId}`),
    () => axiosClient.delete(`/comments/${commentId}/delete`),
    () => axiosClient.post(`/comments/${commentId}/delete`),
  ];

  let lastError = null;
  for (const send of requests) {
    try {
      return await send();
    } catch (error) {
      if (!isNotFound(error)) throw error;
      lastError = error;
    }
  }

  throw withCompatibilityMessage(lastError);
};

export const getMyComments = () => axiosClient.get("/comments/me");
