import { useEffect, useState } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { deleteArticle, getAllArticles, searchArticles } from "../api/articleApi";
import SaveArticleButton from "../components/SaveArticleButton";
import { useAuth } from "../hooks/useAuth";
import { descriptionPreview, normalizeVietnameseText } from "../utils/articleContent";

const DISPLAY_COUNT = 8;

const Home = () => {
  const { user } = useAuth();
  const [articles, setArticles] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchParams] = useSearchParams();
  const query = (searchParams.get("q") || "").trim();

  useEffect(() => {
    let mounted = true;
    setLoading(true);

    const request = query ? searchArticles(query) : getAllArticles();
    request
      .then((res) => {
        if (!mounted) return;
        const list = Array.isArray(res.data) ? res.data : [];
        const sorted = [...list].sort((a, b) => {
          const timeA = new Date(a?.createdAt || 0).getTime();
          const timeB = new Date(b?.createdAt || 0).getTime();
          return timeB - timeA;
        });
        setArticles(sorted);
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
  }, [query]);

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

  const visibleArticles = articles.slice(0, DISPLAY_COUNT);
  const lead = visibleArticles[0];
  const side = visibleArticles.slice(1, 4);
  const latest = visibleArticles.slice(4);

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

  return (
    <main className="page home-page">
      <h1 className="section-title">{query ? `Kết quả tìm kiếm: "${query}"` : "Tin mới nhất"}</h1>

      {loading ? (
        <p>Đang tải dữ liệu bài viết...</p>
      ) : lead ? (
        <>
          <section className="lead-grid home-lead-grid">
            <article className="lead-story">
              <p className="story-kicker">{lead.topic || "Nổi bật"}</p>
              <div className="title-with-save title-with-save-large">
                <h2 className="story-title">{normalizeVietnameseText(lead.title)}</h2>
                <SaveArticleButton article={lead} className="save-article-btn-large" />
              </div>
              <p className="story-summary">{descriptionPreview(lead, 340)}</p>
              <p className="story-time">{formatTime(lead.createdAt)}</p>
              <Link to={`/articles/${lead.id}`} className="read-link">
                Xem chi tiết
              </Link>
              {user?.role === "ADMIN" && (
                <button type="button" className="auth-btn" onClick={() => handleDelete(lead.id)}>
                  Xóa bài viết
                </button>
              )}
            </article>
          </section>

          {side.length > 0 && (
            <aside className="side-list">
              {side.map((item) => (
                <article className="list-story" key={item.id}>
                  <p className="story-kicker">{item.topic || "Tin nhanh"}</p>
                  <div className="title-with-save">
                    <h3 className="list-title">{normalizeVietnameseText(item.title)}</h3>
                    <SaveArticleButton article={item} />
                  </div>
                  <p className="list-summary">{descriptionPreview(item, 120)}</p>
                  <p className="story-time">{formatTime(item.createdAt)}</p>
                  <Link to={`/articles/${item.id}`} className="read-link">
                    Mở bài viết
                  </Link>
                  {user?.role === "ADMIN" && (
                    <button type="button" className="auth-btn" onClick={() => handleDelete(item.id)}>
                      Xóa bài viết
                    </button>
                  )}
                </article>
              ))}
            </aside>
          )}

          {latest.length > 0 && (
            <section className="latest-list">
              {latest.map((item) => (
                <article key={item.id} className="latest-item">
                  <div>
                    <p className="story-kicker">{item.topic || "Mới cập nhật"}</p>
                    <div className="title-with-save">
                      <h3 className="latest-title">
                        <Link to={`/articles/${item.id}`}>{normalizeVietnameseText(item.title)}</Link>
                      </h3>
                      <SaveArticleButton article={item} />
                    </div>
                    <p className="latest-summary">{descriptionPreview(item, 230)}</p>
                  </div>
                  <div>
                    <p className="story-time">{formatTime(item.createdAt)}</p>
                    {user?.role === "ADMIN" && (
                      <button type="button" className="auth-btn" onClick={() => handleDelete(item.id)}>
                        Xóa bài viết
                      </button>
                    )}
                  </div>
                </article>
              ))}
            </section>
          )}
        </>
      ) : (
        <p>{query ? "Không tìm thấy bài viết phù hợp." : "Chưa có bài viết nào."}</p>
      )}
    </main>
  );
};

export default Home;
