import { useState } from "react";
import { useAuth } from "../hooks/useAuth";
import { useNavigate, Link } from "react-router-dom";
import { getGoogleOAuth2Url } from "../api/authApi";

export default function Register() {
  const { register } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({
    fullName: "",
    email: "",
    password: "",
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const handleGoogleLogin = () => {
    window.location.href = getGoogleOAuth2Url();
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    if (!form.fullName || !form.email || !form.password) {
      setError("Vui lòng nhập đầy đủ thông tin.");
      return;
    }

    setLoading(true);
    setError("");
    try {
      await register(form);
      navigate("/login", {
        replace: true,
        state: { successMessage: "Đăng ký thành công. Vui lòng đăng nhập." },
      });
    } catch (err) {
      const message =
        err?.response?.data?.message ||
        err?.response?.data?.error ||
        "Đăng ký thất bại. Vui lòng thử lại.";
      setError(message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <main className="auth-nyt-wrap">
      <section className="auth-nyt-shell">
        <header className="auth-nyt-header">
          <h1 className="auth-nyt-logo">Fordly</h1>
        </header>

        <form className="auth-nyt-card" onSubmit={handleSubmit}>
          <h2 className="auth-nyt-title">Tạo tài khoản</h2>

          <label className="auth-nyt-label" htmlFor="fullName">
            Họ và tên
          </label>
          <input
            id="fullName"
            className="auth-nyt-input"
            value={form.fullName}
            onChange={(e) => setForm({ ...form, fullName: e.target.value })}
            autoComplete="name"
            required
          />

          <label className="auth-nyt-label" htmlFor="registerEmail">
            Địa chỉ email
          </label>
          <input
            id="registerEmail"
            className="auth-nyt-input"
            type="email"
            value={form.email}
            onChange={(e) => setForm({ ...form, email: e.target.value })}
            autoComplete="email"
            required
          />

          <label className="auth-nyt-label" htmlFor="registerPassword">
            Mật khẩu
          </label>
          <input
            id="registerPassword"
            className="auth-nyt-input"
            type="password"
            value={form.password}
            onChange={(e) => setForm({ ...form, password: e.target.value })}
            autoComplete="new-password"
            required
          />

          {error && (
            <p className="auth-nyt-terms" style={{ color: "#b00020", marginTop: 0 }}>
              {error}
            </p>
          )}

          <button className="auth-nyt-submit" type="submit" disabled={loading}>
            {loading ? "Đang đăng ký..." : "Đăng ký"}
          </button>

          <div className="auth-nyt-divider">
            <span>hoặc</span>
          </div>

          <button type="button" className="auth-nyt-social" onClick={handleGoogleLogin}>
            Tiếp tục với Google
          </button>

          <p className="auth-nyt-alt">
            Đã có tài khoản?{" "}
            <Link className="auth-nyt-link" to="/login">
              Đăng nhập
            </Link>
          </p>
        </form>
      </section>
    </main>
  );
}
