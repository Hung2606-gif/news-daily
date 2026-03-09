import { useCallback, useEffect, useState } from "react";
import { useAuth } from "../hooks/useAuth";
import { isArticleSaved, SAVED_ARTICLES_EVENT, toggleSavedArticle } from "../utils/savedArticles";

const SaveArticleButton = ({ article, className = "" }) => {
  const { user } = useAuth();
  const userEmail = user?.email || "";
  const articleId = article?.id;
  const [saved, setSaved] = useState(false);

  const syncSaved = useCallback(() => {
    if (!userEmail || articleId === undefined || articleId === null) {
      setSaved(false);
      return;
    }
    setSaved(isArticleSaved(userEmail, articleId));
  }, [articleId, userEmail]);

  useEffect(() => {
    syncSaved();
  }, [syncSaved]);

  useEffect(() => {
    const handleSavedEvent = (event) => {
      const changedEmail = String(event?.detail?.email || "").trim().toLowerCase();
      const currentEmail = String(userEmail || "").trim().toLowerCase();
      if (changedEmail && currentEmail && changedEmail !== currentEmail) return;
      syncSaved();
    };

    window.addEventListener(SAVED_ARTICLES_EVENT, handleSavedEvent);
    window.addEventListener("storage", syncSaved);
    return () => {
      window.removeEventListener(SAVED_ARTICLES_EVENT, handleSavedEvent);
      window.removeEventListener("storage", syncSaved);
    };
  }, [syncSaved, userEmail]);

  const handleToggle = (event) => {
    event.preventDefault();
    event.stopPropagation();

    if (!userEmail) {
      alert("Vui lòng đăng nhập để lưu bài viết.");
      return;
    }

    const result = toggleSavedArticle(userEmail, article);
    setSaved(result.saved);
  };

  return (
    <button
      type="button"
      className={`save-article-btn ${saved ? "saved" : ""} ${className}`.trim()}
      onClick={handleToggle}
      title={saved ? "Bỏ lưu bài viết" : "Lưu bài viết"}
      aria-label={saved ? "Bỏ lưu bài viết" : "Lưu bài viết"}
    >
      {saved ? "\u2605" : "\u2606"}
    </button>
  );
};

export default SaveArticleButton;

