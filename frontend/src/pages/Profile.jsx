import { useCallback, useEffect, useMemo, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { getMyComments } from "../api/commentApi";
import { updateMyInfoApi } from "../api/userApi";
import { useAuth } from "../hooks/useAuth";
import { getSavedArticles, removeSavedArticle, SAVED_ARTICLES_EVENT } from "../utils/savedArticles";

const Profile = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [isEditing, setIsEditing] = useState(false);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [message, setMessage] = useState({ type: "", text: "" });
  const [formData, setFormData] = useState({
    fullName: "",
    email: "",
    newPassword: "",
    currentPassword: "",
  });

  const [myComments, setMyComments] = useState([]);
  const [commentsLoading, setCommentsLoading] = useState(false);
  const [commentsError, setCommentsError] = useState("");
  const [savedArticles, setSavedArticles] = useState([]);
  const userEmail = user?.email || "";
  const latestThreeComments = useMemo(() => {
    const copied = [...myComments];
    copied.sort((a, b) => {
      const timeA = new Date(a?.createdAt || 0).getTime();
      const timeB = new Date(b?.createdAt || 0).getTime();
      return timeB - timeA;
    });
    return copied.slice(0, 3);
  }, [myComments]);

  const displayName = user?.fullName || user?.email?.split("@")[0] || "Người dùng";
  const avatarInitial = displayName.charAt(0).toUpperCase();

  const joinedText = useMemo(() => {
    if (!user?.joinedAt) return "Tham gia từ 02/2026";
    const date = new Date(user.joinedAt);
    if (Number.isNaN(date.getTime())) return "Tham gia từ 02/2026";
    return `Tham gia từ ${String(date.getMonth() + 1).padStart(2, "0")}/${date.getFullYear()}`;
  }, [user?.joinedAt]);

  const refreshSavedArticles = useCallback(() => {
    if (!userEmail) {
      setSavedArticles([]);
      return;
    }
    setSavedArticles(getSavedArticles(userEmail));
  }, [userEmail]);

  useEffect(() => {
    setFormData((prev) => ({
      ...prev,
      fullName: user?.fullName || "",
      email: user?.email || "",
    }));
  }, [user?.fullName, user?.email]);

  useEffect(() => {
    if (!userEmail) {
      setMyComments([]);
      setCommentsError("");
      setCommentsLoading(false);
      return;
    }

    const loadMyComments = async () => {
      setCommentsLoading(true);
      setCommentsError("");
      try {
        const res = await getMyComments();
        setMyComments(Array.isArray(res.data) ? res.data : []);
      } catch {
        setMyComments([]);
        setCommentsError("Không thể tải ý kiến của bạn.");
      } finally {
        setCommentsLoading(false);
      }
    };

    loadMyComments();
  }, [userEmail]);

  useEffect(() => {
    refreshSavedArticles();
  }, [refreshSavedArticles]);

  useEffect(() => {
    const handleSavedEvent = (event) => {
      const changedEmail = String(event?.detail?.email || "").trim().toLowerCase();
      const currentEmail = String(userEmail || "").trim().toLowerCase();
      if (changedEmail && currentEmail && changedEmail !== currentEmail) return;
      refreshSavedArticles();
    };

    window.addEventListener(SAVED_ARTICLES_EVENT, handleSavedEvent);
    window.addEventListener("storage", refreshSavedArticles);

    return () => {
      window.removeEventListener(SAVED_ARTICLES_EVENT, handleSavedEvent);
      window.removeEventListener("storage", refreshSavedArticles);
    };
  }, [refreshSavedArticles, userEmail]);

  const handleLogout = () => {
    logout();
    navigate("/");
  };

  const handleInputChange = (event) => {
    const { name, value } = event.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  const toggleEdit = () => {
    setIsEditing((prev) => !prev);
    setMessage({ type: "", text: "" });
  };

  const handleRemoveSaved = (articleId) => {
    if (!userEmail) return;
    const nextList = removeSavedArticle(userEmail, articleId);
    setSavedArticles(nextList);
  };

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

  const handleSubmit = async (event) => {
    event.preventDefault();
    setMessage({ type: "", text: "" });

    const payload = {
      fullName: formData.fullName.trim(),
      email: formData.email.trim(),
      newPassword: formData.newPassword,
      currentPassword: formData.currentPassword,
    };

    if (!payload.currentPassword) {
      setMessage({ type: "error", text: "Vui lòng nhập mật khẩu xác nhận." });
      return;
    }

    setIsSubmitting(true);
    try {
      const res = await updateMyInfoApi(payload);
      const updatedUser = res.data?.user || {};
      const newToken = res.data?.accessToken;

      if (newToken) {
        localStorage.setItem("token", newToken);
      }
      localStorage.setItem("userFullName", updatedUser.fullName || "");
      localStorage.setItem("userEmail", updatedUser.email || "");

      setFormData((prev) => ({
        ...prev,
        fullName: updatedUser.fullName || "",
        email: updatedUser.email || "",
        newPassword: "",
        currentPassword: "",
      }));
      setIsEditing(false);
      setMessage({ type: "success", text: "Cập nhật thông tin thành công." });
    } catch (error) {
      const errorMessage = error?.response?.data?.message || "Cập nhật thất bại. Vui lòng thử lại.";
      setMessage({ type: "error", text: errorMessage });
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <main className="page profile-page">
      <section className="profile-layout">
        <aside className="profile-sidebar">
          <div className="profile-user-card">
            <div className="profile-user-head">
              <span className="profile-avatar">{avatarInitial}</span>
              <div>
                <h2>{displayName}</h2>
                <p>{joinedText}</p>
              </div>
            </div>

            <nav className="profile-menu">
              <a className="active" href="#general">
                Thông tin chung
              </a>
              <a href="#opinions">Ý kiến của bạn ({latestThreeComments.length})</a>
              <a href="#saved">Tin đã lưu ({savedArticles.length})</a>
              <button type="button" onClick={handleLogout}>
                Thoát
              </button>
            </nav>
          </div>

          <div className="profile-support">
            Cần hỗ trợ, vui lòng liên hệ:
            <br />
            <a href="mailto:bandoc@vnexpress.net">hungblockchain06@gmail.com</a>
          </div>
        </aside>

        <section className="profile-content" id="general">
          <h1>Thông tin tài khoản</h1>

          <div className="profile-row">
            <div>
              <h3>Họ tên</h3>
              <p>{user?.fullName || "Chưa có dữ liệu"}</p>
            </div>
          </div>

          <div className="profile-row">
            <div>
              <h3>Email</h3>
              <p>{user?.email || "Chưa có dữ liệu"}</p>
            </div>
          </div>

          <div className="profile-row">
            <div>
              <h3>Mật khẩu</h3>
              <p>************</p>
            </div>
          </div>

          <div className="profile-row">
            <div>
              <h3>Cập nhật thông tin</h3>
            </div>
            <button type="button" onClick={toggleEdit}>
              {isEditing ? "Đóng" : "Thay đổi"}
            </button>
          </div>

          {isEditing && (
            <form className="profile-update-form" onSubmit={handleSubmit}>
              <label htmlFor="fullName">Họ tên mới</label>
              <input
                id="fullName"
                name="fullName"
                type="text"
                value={formData.fullName}
                onChange={handleInputChange}
                className="profile-update-input"
                placeholder="Nhập họ tên mới"
              />

              <label htmlFor="email">Email mới</label>
              <input
                id="email"
                name="email"
                type="email"
                value={formData.email}
                onChange={handleInputChange}
                className="profile-update-input"
                placeholder="Nhập email mới"
              />

              <label htmlFor="newPassword">Mật khẩu mới</label>
              <input
                id="newPassword"
                name="newPassword"
                type="password"
                value={formData.newPassword}
                onChange={handleInputChange}
                className="profile-update-input"
                placeholder="Nhập mật khẩu mới (nếu cần)"
              />

              <label htmlFor="currentPassword">Mật khẩu xác nhận</label>
              <input
                id="currentPassword"
                name="currentPassword"
                type="password"
                value={formData.currentPassword}
                onChange={handleInputChange}
                className="profile-update-input"
                placeholder="Bắt buộc"
                required
              />

              <button type="submit" className="profile-update-submit" disabled={isSubmitting}>
                {isSubmitting ? "Đang cập nhật..." : "Lưu thay đổi"}
              </button>
            </form>
          )}

          {message.text && (
            <p className={`profile-update-message ${message.type === "error" ? "error" : "success"}`}>
              {message.text}
            </p>
          )}

          <div className="profile-block" id="opinions">
            <h2>Ý kiến của bạn</h2>
            {commentsLoading && <p>Đang tải dữ liệu...</p>}
            {commentsError && !commentsLoading && <p>{commentsError}</p>}
            {!commentsLoading && !commentsError && latestThreeComments.length === 0 && <p>Bạn chưa có bình luận nào.</p>}
            {!commentsLoading && !commentsError && latestThreeComments.length > 0 && (
              <div className="profile-comment-list">
                {latestThreeComments.map((comment) => (
                  <article key={comment.id} className="profile-comment-item">
                    <p className="profile-comment-text">{comment.content}</p>
                    <p className="profile-comment-meta">
                      <span>{formatTime(comment.createdAt)}</span>
                      {comment.articleId && (
                        <Link to={`/articles/${comment.articleId}`} className="profile-comment-link">
                          {comment.articleTitle || "Xem bài viết"}
                        </Link>
                      )}
                    </p>
                  </article>
                ))}
              </div>
            )}
          </div>

                    <div className="profile-block" id="saved">
            <h2>Tin đã lưu</h2>
            {savedArticles.length === 0 ? (
              <p>Chua co du lieu da luu.</p>
            ) : (
              <div className="profile-saved-list">
                {savedArticles.map((item) => (
                  <article key={item.id} className="profile-saved-item">
                    <p className="profile-saved-topic">{item.topic || "Tin moi"}</p>
                    <h3 className="profile-saved-title">
                      <Link to={`/articles/${item.id}`}>{item.title}</Link>
                    </h3>
                    <p className="profile-saved-summary">{item.summary}</p>
                    <div className="profile-saved-foot">
                      <span className="profile-saved-time">{formatTime(item.savedAt || item.createdAt)}</span>
                      <button
                        type="button"
                        className="profile-unsave-btn"
                        onClick={() => handleRemoveSaved(item.id)}
                      >
                        Bo luu
                      </button>
                    </div>
                  </article>
                ))}
              </div>
            )}
          </div>
        </section>
      </section>
    </main>
  );
};

export default Profile;


