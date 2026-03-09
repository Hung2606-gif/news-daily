export const TOPICS = [
  "Thời sự",
  "Thế giới",
  "Kinh doanh",
  "Khoa học công nghệ",
  "Góc nhìn",
  "Spotlight",
  "Bất động sản",
  "Sức khỏe",
  "Giải trí",
  "Thể thao",
  "Pháp luật",
  "Giáo dục",
  "Du lịch",
  "Xe",
];

const specialChars = {
  a: "áàảãạăắằẳẵặâấầẩẫậ",
  d: "đ",
  e: "éèẻẽẹêếềểễệ",
  i: "íìỉĩị",
  o: "óòỏõọôốồổỗộơớờởỡợ",
  u: "úùủũụưứừửữự",
  y: "ýỳỷỹỵ",
};

const normalizeVietnamese = (value = "") => {
  let output = value.toLowerCase();
  Object.entries(specialChars).forEach(([ascii, chars]) => {
    output = output.replace(new RegExp(`[${chars}]`, "g"), ascii);
  });
  return output;
};

export const topicToSlug = (topic = "") =>
  normalizeVietnamese(topic)
    .replace(/[^a-z0-9\s-]/g, "")
    .trim()
    .replace(/\s+/g, "-");

const topicSlugMap = new Map(TOPICS.map((topic) => [topicToSlug(topic), topic]));

export const slugToTopic = (slug = "") => topicSlugMap.get(slug) || null;
