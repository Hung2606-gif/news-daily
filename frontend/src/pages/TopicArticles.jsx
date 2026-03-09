import { useEffect, useMemo, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { deleteArticle, getAllArticles } from "../api/articleApi";
import SaveArticleButton from "../components/SaveArticleButton";
import { useAuth } from "../hooks/useAuth";
import { descriptionPreview, normalizeVietnameseText } from "../utils/articleContent";
import { slugToTopic, topicToSlug } from "../utils/topics";

const TopicArticles = () => {
  const { user } = useAuth();
  const { topicSlug } = useParams();
  const topic = slugToTopic(topicSlug || "");
  const [articles, setArticles] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (!topic) {
      setArticles([]);
      setLoading(false);
      return;
    }

    let mounted = true;
    setLoading(true);

    getAllArticles()
      .then((res) => {
        if (!mounted) return;
        const list = Array.isArray(res.data) ? res.data : [];
        const activeTopicSlug = topicToSlug(topic);

        const filtered = list
          .filter((item) => {
            if (!item) return false;
            const itemTopicSlug = topicToSlug(String(item.topic || "").trim());
            return itemTopicSlug === activeTopicSlug;
          })
          .sort((a, b) => {
            const timeA = new Date(a?.createdAt || 0).getTime();
            const timeB = new Date(b?.createdAt || 0).getTime();
            return timeB - timeA;
          });

        setArticles(filtered);
      })
      .catch(() => {
        if (!mounted) return;
        setArticles([]);
      })
      .finally(() => {
        if (!mounted) return;
        setLoading(false);
      });

    return () => {
      mounted = false;
    };
  }, [topic, topicSlug]);

  const related = useMemo(() => articles.slice(1, 11), [articles]);

  const handleDelete = async (articleId) => {
    if (user?.role !== "ADMIN") return;
    const confirmed = window.confirm("Bạn có chắc muốn xóa bài viết này?");
    if (!confirmed) return;

    try {
      await deleteArticle(articleId);
      setArticles((prev) => prev.filter((item) => item.id !== articleId));
    } catch (error) {
      const message = error?.response?.data?.message || "Xóa bài viết thất bại.";
      alert(message);
    }
  };

  const formatTime = (dateValue) => {
    if (!dateValue) return "Mới đăng";
    const date = new Date(dateValue);
    if (Number.isNaN(date.getTime())) return "Mới đăng";
    return date.toLocaleString("vi-VN", {
      day: "2-digit",
      month: "2-digit",
      hour: "2-digit",
      minute: "2-digit",
    });
  };

  if (!topic) {
    return (
      <main className="page home-page">
        <h1 className="section-title">Chủ đề không tồn tại</h1>
        <p>Vui lòng chọn lại một chủ đề từ thanh điều hướng.</p>
      </main>
    );
  }

  return (
    <main className="page home-page topic-page">
      <h1 className="section-title">Chủ đề: {topic}</h1>

      <section className="article-detail-layout topic-layout">
        <section className="article-main topic-main">
          {loading ? (
            <p>Đang tải dữ liệu bài viết...</p>
          ) : articles.length === 0 ? (
            <p>Chưa có bài viết liên quan đến chủ đề này.</p>
          ) : (
            <section className="latest-list">
              {articles.map((item) => (
                <article key={item.id} className="latest-item topic-latest-item">
                  <div className="topic-latest-content">
                    <p className="story-kicker">{item.topic || topic}</p>
                    <div className="title-with-save">
                      <h3 className="latest-title">
                        <Link to={`/articles/${item.id}`}>{normalizeVietnameseText(item.title)}</Link>
                      </h3>
                      <SaveArticleButton article={item} />
                    </div>
                    <p className="latest-summary">{descriptionPreview(item, 230)}</p>
                    <p className="story-time">{formatTime(item.createdAt)}</p>
                    {user?.role === "ADMIN" && (
                      <div className="topic-delete-wrap">
                        <button
                          type="button"
                          className="auth-btn topic-delete-btn"
                          onClick={() => handleDelete(item.id)}
                        >
                          Xóa bài viết
                        </button>
                      </div>
                    )}
                  </div>
                </article>
              ))}
            </section>
          )}
        </section>

        <aside className="article-sidebar">
          <div className="related-box">
            <h3>Bài viết cùng chủ đề</h3>
            <div className="related-list">
              {loading ? (
                <p className="comment-empty">Đang tải bài liên quan...</p>
              ) : related.length === 0 ? (
                <p className="comment-empty">Chưa có bài liên quan.</p>
              ) : (
                related.map((item) => (
                  <Link key={item.id} to={`/articles/${item.id}`} className="related-item">
                    <p>{normalizeVietnameseText(item.title)}</p>
                  </Link>
                ))
              )}
            </div>
          </div>
        </aside>
      </section>
    </main>
  );
};

export default TopicArticles;
