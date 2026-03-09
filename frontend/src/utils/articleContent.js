const ZERO_WIDTH_PATTERN = /[\u200B-\u200D\uFEFF]/g;

export const normalizeVietnameseText = (value = "") =>
  String(value ?? "")
    .normalize("NFC")
    .replace(/\u00A0/g, " ")
    .replace(ZERO_WIDTH_PATTERN, "");

export const getArticleDescription = (article = {}) =>
  normalizeVietnameseText(article.description || article.content || "");

export const stripHtml = (html = "") =>
  normalizeVietnameseText(html)
    .replace(/<style[\s\S]*?<\/style>/gi, " ")
    .replace(/<script[\s\S]*?<\/script>/gi, " ")
    .replace(/<[^>]+>/g, " ")
    .replace(/\s+/g, " ")
    .trim();

export const descriptionPreview = (article = {}, length = 180) => {
  const plain = stripHtml(getArticleDescription(article));
  if (!plain) return "Noi dung dang duoc cap nhat.";
  return plain.length > length ? `${plain.slice(0, length)}...` : plain;
};
