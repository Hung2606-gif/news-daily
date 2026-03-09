import { useCallback, useEffect, useMemo, useState } from "react";
import { useNavigate } from "react-router-dom";
import { getNotificationsApi } from "../api/notificationApi";
import { useAuth } from "../hooks/useAuth";
import { getToken } from "../utils/token";

const NotificationsDrawer = () => {
  const { user } = useAuth();
  const navigate = useNavigate();
  const userEmail = user?.email || "";
  const [open, setOpen] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [notifications, setNotifications] = useState([]);

  const fetchNotifications = useCallback(async () => {
    if (!userEmail) return;
    setLoading(true);
    setError("");
    try {
      const res = await getNotificationsApi(false);
      setNotifications(Array.isArray(res.data) ? res.data : []);
    } catch {
      setNotifications([]);
      setError("Không thể tải thông báo.");
    } finally {
      setLoading(false);
    }
  }, [userEmail]);

  useEffect(() => {
    if (!userEmail) {
      setNotifications([]);
      return;
    }
    fetchNotifications();
  }, [userEmail, fetchNotifications]);

  useEffect(() => {
    if (!userEmail) return undefined;

    const token = getToken();
    if (!token) return undefined;

    const socket = new WebSocket(`ws://localhost:8080/ws/notifications?token=${encodeURIComponent(token)}`);
    socket.onmessage = (event) => {
      try {
        const data = JSON.parse(event.data);
        const incoming = {
          id: data.id ?? `ws-${Date.now()}`,
          message: data.message,
          articleId: data.articleId ?? null,
          createdAt: data.createdAt || new Date().toISOString(),
          isRead: Boolean(data.isRead),
        };
        setNotifications((prev) => [incoming, ...prev.filter((item) => item.id !== incoming.id)]);
      } catch {
        setNotifications((prev) => [
          {
            id: `ws-${Date.now()}`,
            message: String(event.data),
            articleId: null,
            createdAt: new Date().toISOString(),
            isRead: false,
          },
          ...prev,
        ]);
      }
    };

    return () => socket.close();
  }, [userEmail]);

  useEffect(() => {
    if (!open) return undefined;
    const onKeydown = (event) => {
      if (event.key === "Escape") {
        setOpen(false);
      }
    };
    document.addEventListener("keydown", onKeydown);
    return () => document.removeEventListener("keydown", onKeydown);
  }, [open]);

  const totalCount = useMemo(() => notifications.length, [notifications]);

  const formatTime = (dateValue) => {
    if (!dateValue) return "vừa xong";
    const date = new Date(dateValue);
    if (Number.isNaN(date.getTime())) return "vừa xong";
    return date.toLocaleString("vi-VN", {
      day: "2-digit",
      month: "2-digit",
      hour: "2-digit",
      minute: "2-digit",
    });
  };

  const openArticle = (notification) => {
    if (!notification?.articleId) return;
    setOpen(false);
    navigate(`/articles/${notification.articleId}`);
  };

  return (
    <>
      <button type="button" className="header-notif-btn" onClick={() => setOpen(true)}>
        Thông báo {totalCount > 0 ? `(${totalCount})` : ""}
      </button>

      {open && <button type="button" className="notif-backdrop" aria-label="close" onClick={() => setOpen(false)} />}

      <aside className={`notif-drawer ${open ? "open" : ""}`}>
        <div className="notif-drawer-head">
          <strong>Thông báo</strong>
          <button type="button" className="notif-drawer-close" onClick={() => setOpen(false)}>
            ×
          </button>
        </div>

        <div className="notif-drawer-tabs">
          <button type="button" className="active">
            Tất cả 
          </button>
        </div>

        <div className="notif-drawer-list">
          {!loading && error && <p className="notif-drawer-empty">{error}</p>}
          {!loading && !error && notifications.length === 0 && <p className="notif-drawer-empty">Chưa có thông báo nào.</p>}
          {!loading &&
            !error &&
            notifications.map((item) => (
              <button type="button" key={item.id} className="notif-drawer-item is-unread" onClick={() => openArticle(item)}>
                <div className="notif-drawer-item-top">
                  <span className="notif-dot" />
                  <span className="notif-drawer-message">{item.message}</span>
                </div>
                <span className="notif-drawer-time">{formatTime(item.createdAt)}</span>
              </button>
            ))}
        </div>
      </aside>
    </>
  );
};

export default NotificationsDrawer;
