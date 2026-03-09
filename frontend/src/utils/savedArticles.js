import { descriptionPreview } from "./articleContent";

export const SAVED_ARTICLES_EVENT = "saved-articles-updated";

const STORAGE_PREFIX = "savedArticles:";

const makeStorageKey = (email = "") => `${STORAGE_PREFIX}${String(email || "").trim().toLowerCase()}`;

const toArray = (value) => (Array.isArray(value) ? value : []);

const readStorage = (email = "") => {
  if (!email) return [];
  try {
    const raw = localStorage.getItem(makeStorageKey(email));
    if (!raw) return [];
    return toArray(JSON.parse(raw));
  } catch {
    return [];
  }
};

const writeStorage = (email = "", list = []) => {
  if (!email) return;
  localStorage.setItem(makeStorageKey(email), JSON.stringify(toArray(list)));
};

const normalizeArticle = (article = {}) => {
  const id = article?.id;
  if (id === undefined || id === null) return null;

  return {
    id: String(id),
    title: article.title || "",
    topic: article.topic || "",
    summary: descriptionPreview(article, 170),
    createdAt: article.createdAt || null,
    savedAt: new Date().toISOString(),
  };
};

export const emitSavedArticlesChanged = (email = "") => {
  window.dispatchEvent(
    new CustomEvent(SAVED_ARTICLES_EVENT, {
      detail: { email: String(email || "").trim().toLowerCase() },
    })
  );
};

export const getSavedArticles = (email = "") =>
  readStorage(email).sort((a, b) => {
    const timeA = new Date(a?.savedAt || a?.createdAt || 0).getTime();
    const timeB = new Date(b?.savedAt || b?.createdAt || 0).getTime();
    return timeB - timeA;
  });

export const isArticleSaved = (email = "", articleId) => {
  if (!email || articleId === undefined || articleId === null) return false;
  const normalizedId = String(articleId);
  return readStorage(email).some((item) => String(item?.id) === normalizedId);
};

export const toggleSavedArticle = (email = "", article = {}) => {
  if (!email) return { saved: false, list: [] };

  const normalized = normalizeArticle(article);
  if (!normalized) return { saved: false, list: getSavedArticles(email) };

  const current = readStorage(email);
  const exists = current.some((item) => String(item?.id) === normalized.id);
  const next = exists
    ? current.filter((item) => String(item?.id) !== normalized.id)
    : [normalized, ...current.filter((item) => String(item?.id) !== normalized.id)];

  writeStorage(email, next);
  emitSavedArticlesChanged(email);

  return {
    saved: !exists,
    list: getSavedArticles(email),
  };
};

export const removeSavedArticle = (email = "", articleId) => {
  if (!email || articleId === undefined || articleId === null) return [];
  const normalizedId = String(articleId);
  const current = readStorage(email);
  const next = current.filter((item) => String(item?.id) !== normalizedId);
  writeStorage(email, next);
  emitSavedArticlesChanged(email);
  return getSavedArticles(email);
};
