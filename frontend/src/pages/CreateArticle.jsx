import { useRef, useState } from "react";
import { useNavigate } from "react-router-dom";
import { createArticle } from "../api/articleApi";
import { TOPICS } from "../utils/topics";

const MAX_IMAGE_SIZE_MB = 5;

const CreateArticle = () => {
  const navigate = useNavigate();
  const fileInputRef = useRef(null);
  const [data, setData] = useState({
    title: "",
    topic: TOPICS[0] || "",
    description: "",
  });
  const [submitting, setSubmitting] = useState(false);
  const [uploading, setUploading] = useState(false);

  const insertImageFromDevice = () => {
    fileInputRef.current?.click();
  };

  const handleImageFileChange = async (event) => {
    const files = Array.from(event.target.files || []);
    if (files.length === 0) return;

    setUploading(true);
    try {
      const imageTags = [];

      for (const file of files) {
        if (!file.type.startsWith("image/")) {
          alert(`File "${file.name}" không phải ảnh.`);
          continue;
        }

        const sizeInMb = file.size / (1024 * 1024);
        if (sizeInMb > MAX_IMAGE_SIZE_MB) {
          alert(`Ảnh "${file.name}" vượt quá ${MAX_IMAGE_SIZE_MB}MB.`);
          continue;
        }

        const base64 = await readFileAsDataUrl(file);
        imageTags.push(`<img src="${base64}" alt="${file.name}" />`);
      }

      if (imageTags.length > 0) {
        setData((prev) => ({
          ...prev,
          description: `${prev.description}\n${imageTags.join("\n")}\n`,
        }));
      }
    } catch {
      alert("Không thể đọc file ảnh. Vui lòng thử lại.");
    } finally {
      setUploading(false);
      event.target.value = "";
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    const payload = {
      title: data.title.trim(),
      topic: data.topic.trim(),
      description: data.description.trim(),
    };

    if (!payload.title || !payload.topic || !payload.description) {
      alert("Vui lòng nhập đầy đủ tiêu đề, chủ đề và mô tả.");
      return;
    }

    setSubmitting(true);
    try {
      const res = await createArticle(payload);
      alert("Đăng bài thành công.");

      const createdId = res?.data?.id;
      if (createdId) {
        navigate(`/articles/${createdId}`);
        return;
      }

      setData({
        title: "",
        topic: TOPICS[0] || "",
        description: "",
      });
    } catch (error) {
      const message = error?.response?.data?.message || "Không thể đăng bài. Vui lòng thử lại.";
      alert(message);
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <main className="compose-wrap">
      <form className="compose-card" onSubmit={handleSubmit}>
        <h2>Đăng Bài Mới (Admin)</h2>
        <div className="form-grid">
          <input
            className="input"
            placeholder="Title"
            value={data.title}
            onChange={(e) => setData((prev) => ({ ...prev, title: e.target.value }))}
          />

          <select
            className="input"
            value={data.topic}
            onChange={(e) => setData((prev) => ({ ...prev, topic: e.target.value }))}
          >
            {TOPICS.map((topic) => (
              <option key={topic} value={topic}>
                {topic}
              </option>
            ))}
          </select>

          <button type="button" className="auth-btn" onClick={insertImageFromDevice} disabled={uploading || submitting}>
            {uploading ? "Đang chèn ảnh..." : "Thêm ảnh"}
          </button>
          <input
            ref={fileInputRef}
            type="file"
            accept="image/*"
            multiple
            onChange={handleImageFileChange}
            style={{ display: "none" }}
          />

          <textarea
            className="textarea"
            placeholder="Description (cho phép text + HTML)"
            value={data.description}
            onChange={(e) => setData((prev) => ({ ...prev, description: e.target.value }))}
            rows={14}
          />

          <button className="submit-btn" disabled={submitting || uploading}>
            {submitting ? "Đang xử lý..." : "Đăng bài"}
          </button>
        </div>
      </form>
    </main>
  );
};

const readFileAsDataUrl = (file) =>
  new Promise((resolve, reject) => {
    const reader = new FileReader();
    reader.onload = () => resolve(reader.result);
    reader.onerror = reject;
    reader.readAsDataURL(file);
  });

export default CreateArticle;
