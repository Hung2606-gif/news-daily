import { useEffect, useMemo, useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import { deleteArticle, getAllArticles, getArticleDetail } from "../api/articleApi";
import SaveArticleButton from "../components/SaveArticleButton";
import { createComment, deleteComment, getCommentsByArticle, updateComment } from "../api/commentApi";
import { useAuth } from "../hooks/useAuth";
import { getArticleDescription, normalizeVietnameseText } from "../utils/articleContent";
import { topicToSlug } from "../utils/topics";

const ArticleDetail = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user } = useAuth();
  const [article, setArticle] = useState(null);
  const [related, setRelated] = useState([]);
  const [comments, setComments] = useState([]);
  const [commentInput, setCommentInput] = useState("");
  const [submitting, setSubmitting] = useState(false);
  const [commentsLoading, setCommentsLoading] = useState(false);
  const [commentsError, setCommentsError] = useState("");
  const [submitError, setSubmitError] = useState("");
  const [commentActionError, setCommentActionError] = useState("");
  const [editingCommentId, setEditingCommentId] = useState(null);
  const [editInput, setEditInput] = useState("");
  const [savingEditId, setSavingEditId] = useState(null);
  const [deletingCommentId, setDeletingCommentId] = useState(null);
  const [sortMode, setSortMode] = useState("newest");

  useEffect(() => {
    let mounted = true;

    getArticleDetail(id)
      .then((res) => {
        if (!mounted) return;
        setArticle(res.data);
      })
      .catch(() => {
        if (!mounted) return;
        setArticle(null);
      });

    return () => {
      mounted = false;
    };
  }, [id]);

  useEffect(() => {
    if (!article?.topic) {
      setRelated([]);
      return;
    }

    let mounted = true;
    const activeTopicSlug = topicToSlug(String(article.topic).trim());

    getAllArticles()
      .then((res) => {
        if (!mounted) return;

        const list = Array.isArray(res.data) ? res.data : [];
        const filtered = list.filter((item) => {
          if (!item || String(item.id) === String(id)) return false;
          const itemTopicSlug = topicToSlug(String(item.topic || "").trim());
          return itemTopicSlug === activeTopicSlug;
        });

        setRelated(filtered.slice(0, 5));
      })
      .catch(() => {
        if (!mounted) return;
        setRelated([]);
      });

    return () => {
      mounted = false;
    };
  }, [article?.topic, id]);

  useEffect(() => {
    const loadComments = async () => {
      setCommentsLoading(true);
      setCommentsError("");
      setCommentActionError("");
      try {
        const res = await getCommentsByArticle(id);
        setComments(Array.isArray(res.data) ? res.data : []);
      } catch {
        setComments([]);
        setCommentsError("Không thể tải bình luận. Vui lòng thử lại.");
      } finally {
        setCommentsLoading(false);
      }
    };

    loadComments();
  }, [id]);

  const sortedComments = useMemo(() => {
    const copied = [...comments];
    copied.sort((a, b) => {
      const timeA = new Date(a?.createdAt || 0).getTime();
      const timeB = new Date(b?.createdAt || 0).getTime();
      return sortMode === "newest" ? timeB - timeA : timeA - timeB;
    });
    return copied;
  }, [comments, sortMode]);

  const formatTime = (dateValue) => {
    if (!dateValue) return "Vừa xong";
    const date = new Date(dateValue);
    if (Number.isNaN(date.getTime())) return "Vừa xong";
    return date.toLocaleString("vi-VN", {
      day: "2-digit",
      month: "2-digit",
      hour: "2-digit",
      minute: "2-digit",
    });
  };

  const displayName = (comment) => comment?.displayName || comment?.username || "Ẩn danh";
  const initials = (name) => (name || "A").trim().charAt(0).toUpperCase();
  const isCommentOwner = (comment) => {
    const ownerEmail = String(comment?.username || "").trim().toLowerCase();
    const currentEmail = String(user?.email || "").trim().toLowerCase();
    if (!ownerEmail || !currentEmail) return false;
    return ownerEmail === currentEmail;
  };

  const canManageComment = (comment) => Boolean(user) && (user?.role === "ADMIN" || isCommentOwner(comment));

  const handleDeleteArticle = async () => {
    if (user?.role !== "ADMIN" || !article?.id) return;
    const confirmed = window.confirm("Bạn có chắc muốn xóa bài viết này?");
    if (!confirmed) return;

    try {
      await deleteArticle(article.id);
      navigate("/");
    } catch (error) {
      const message = error?.response?.data?.message || "Xóa bài viết thất bại.";
      alert(message);
    }
  };

  const handleSubmitComment = async (event) => {
    event.preventDefault();
    if (!commentInput.trim() || !user) return;

    setSubmitting(true);
    setSubmitError("");
    setCommentActionError("");
    try {
      const payload = {
        articleId: Number(id),
        content: commentInput.trim(),
      };
      const res = await createComment(payload);
      setComments((prev) => [res.data, ...prev]);
      setCommentInput("");
    } catch (error) {
      const message = error?.response?.data?.message || "Gửi bình luận thất bại.";
      setSubmitError(message);
    } finally {
      setSubmitting(false);
    }
  };

  const handleStartEditComment = (comment) => {
    if (!canManageComment(comment)) return;
    setCommentActionError("");
    setEditingCommentId(comment.id);
    setEditInput(comment.content || "");
  };

  const handleCancelEditComment = () => {
    setEditingCommentId(null);
    setEditInput("");
  };

  const handleSaveEditedComment = async (commentId) => {
    const targetComment = comments.find((item) => String(item.id) === String(commentId));
    if (!canManageComment(targetComment)) return;

    const nextContent = editInput.trim();
    if (!nextContent) {
      setCommentActionError("Nội dung bình luận không được để trống.");
      return;
    }

    setSavingEditId(commentId);
    setCommentActionError("");

    try {
      const res = await updateComment(commentId, { content: nextContent });
      setComments((prev) =>
        prev.map((item) => (String(item.id) === String(commentId) ? res.data : item))
      );
      setEditingCommentId(null);
      setEditInput("");
    } catch (error) {
      const message = error?.response?.data?.message || "Cập nhật bình luận thất bại.";
      setCommentActionError(message);
    } finally {
      setSavingEditId(null);
    }
  };

  const handleDeleteComment = async (comment) => {
    if (!canManageComment(comment)) return;

    const confirmed = window.confirm("Bạn có chắc muốn xóa bình luận này?");
    if (!confirmed) return;

    setDeletingCommentId(comment.id);
    setCommentActionError("");

    try {
      await deleteComment(comment.id);
      setComments((prev) => prev.filter((item) => String(item.id) !== String(comment.id)));
      if (String(editingCommentId) === String(comment.id)) {
        setEditingCommentId(null);
        setEditInput("");
      }
    } catch (error) {
      const message = error?.response?.data?.message || "Xóa bình luận thất bại.";
      setCommentActionError(message);
    } finally {
      setDeletingCommentId(null);
    }
  };

  if (!article) {
    return (
      <main className="page">
        <p>Loading story...</p>
      </main>
    );
  }

  const description = getArticleDescription(article);
  const normalizedTopic = normalizeVietnameseText(article.topic || "Tin mới");
  const normalizedTitle = normalizeVietnameseText(article.title || "");

  return (
    <main className="page">
      <section className="article-detail-layout">
        <div className="article-main">
          <article className="detail-card news-detail-card">
            <p className="detail-meta">{normalizedTopic}</p>
            <div className="title-with-save title-with-save-large title-with-save-detail">
              <h1>{normalizedTitle}</h1>
              <SaveArticleButton article={article} className="save-article-btn-large" />
            </div>
            {user?.role === "ADMIN" && (
              <button type="button" className="auth-btn" onClick={handleDeleteArticle}>
                Xóa bài viết
              </button>
            )}
            <div className="detail-body" dangerouslySetInnerHTML={{ __html: description }} />
          </article>

          <section className="comments-panel">
            <h2>Ý kiến ({comments.length})</h2>

            <form onSubmit={handleSubmitComment} className="comment-form">
              <textarea
                className="comment-input"
                placeholder={user ? "Chia sẻ ý kiến của bạn" : "Vui lòng đăng nhập để bình luận"}
                value={commentInput}
                onChange={(event) => setCommentInput(event.target.value)}
                disabled={!user || submitting}
                maxLength={2000}
              />
              <div className="comment-form-actions">
                {!user ? (
                  <Link to="/login" className="read-link">
                    Đăng nhập để bình luận
                  </Link>
                ) : (
                  <button type="submit" className="comment-submit-btn" disabled={submitting || !commentInput.trim()}>
                    {submitting ? "Đang gửi..." : "Gửi ý kiến"}
                  </button>
                )}
              </div>
              {submitError && <p className="comment-empty">{submitError}</p>}
              {commentActionError && <p className="comment-empty">{commentActionError}</p>}
            </form>

            <div className="comment-tabs">
              <span className={sortMode === "newest" ? "active" : ""} onClick={() => setSortMode("newest")}>
                Mới nhất
              </span>
              <span className={sortMode === "oldest" ? "active" : ""} onClick={() => setSortMode("oldest")}>
                Cũ nhất
              </span>
            </div>

            <div className="comment-list">
              {commentsLoading && <p className="comment-empty">Đang tải bình luận...</p>}
              {commentsError && !commentsLoading && <p className="comment-empty">{commentsError}</p>}
              {!commentsLoading &&
                !commentsError &&
                sortedComments.map((comment) => (
                  <article key={comment.id} className="comment-item">
                    <div className="comment-avatar">{initials(displayName(comment))}</div>
                    <div className="comment-content">
                      <p className="comment-line">
                        <strong>{displayName(comment)}</strong>
                      </p>

                      {String(editingCommentId) === String(comment.id) ? (
                        <div className="comment-edit-box">
                          <textarea
                            className="comment-edit-input"
                            value={editInput}
                            onChange={(event) => setEditInput(event.target.value)}
                            maxLength={2000}
                            disabled={savingEditId === comment.id}
                          />
                          <div className="comment-edit-actions">
                            <button
                              type="button"
                              className="comment-action-btn"
                              onClick={handleCancelEditComment}
                              disabled={savingEditId === comment.id}
                            >
                              Hủy
                            </button>
                            <button
                              type="button"
                              className="comment-action-btn primary"
                              onClick={() => handleSaveEditedComment(comment.id)}
                              disabled={savingEditId === comment.id || !editInput.trim()}
                            >
                              {savingEditId === comment.id ? "Đang lưu..." : "Lưu"}
                            </button>
                          </div>
                        </div>
                      ) : (
                        <p className="comment-line">{comment.content}</p>
                      )}

                      <div className="comment-meta-row">
                        <p className="comment-meta">{formatTime(comment.createdAt)}</p>
                        {canManageComment(comment) && String(editingCommentId) !== String(comment.id) && (
                          <div className="comment-action-list">
                            <button
                              type="button"
                              className="comment-action-btn"
                              onClick={() => handleStartEditComment(comment)}
                              disabled={deletingCommentId === comment.id}
                            >
                              Sửa
                            </button>
                            <button
                              type="button"
                              className="comment-action-btn danger"
                              onClick={() => handleDeleteComment(comment)}
                              disabled={deletingCommentId === comment.id}
                            >
                              {deletingCommentId === comment.id ? "Đang xóa..." : "Xóa"}
                            </button>
                          </div>
                        )}
                      </div>
                    </div>
                  </article>
                ))}
              {!commentsLoading && !commentsError && sortedComments.length === 0 && (
                <p className="comment-empty">Chưa có bình luận nào cho bài viết này.</p>
              )}
            </div>
          </section>
        </div>

        <aside className="article-sidebar">
          <div className="related-box">
            <h3>Bài viết liên quan</h3>
            <div className="related-list">
              {related.map((item) => (
                <Link key={item.id} to={`/articles/${item.id}`} className="related-item">
                  <p>{normalizeVietnameseText(item.title)}</p>
                </Link>
              ))}
              {related.length === 0 && <p className="comment-empty">Chưa có bài liên quan.</p>}
            </div>
          </div>
        </aside>
      </section>
    </main>
  );
};

export default ArticleDetail;
