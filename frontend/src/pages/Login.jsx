import { useState } from "react";
import { useAuth } from "../hooks/useAuth";
import { useNavigate, Link, useLocation } from "react-router-dom";
import { getGoogleOAuth2Url } from "../api/authApi";

export default function Login() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const successMessage = location.state?.successMessage || "";
  const [form, setForm] = useState({
    email: "",
    password: "",
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [showForgotPasswordLink, setShowForgotPasswordLink] = useState(false);
  const oauth2Status = new URLSearchParams(location.search).get("oauth2");

  const handleSubmit = async (e) => {
    e.preventDefault();

    if (!form.email || !form.password) {
      setError("Vui lòng nhập đầy đủ email và mật khẩu.");
      setShowForgotPasswordLink(false);
      return;
    }

    setLoading(true);
    setError("");
    setShowForgotPasswordLink(false);

    try {
      await login(form);
      navigate("/", { replace: true });
    } catch (err) {
      const backendMessage =
        err?.response?.data?.message ||
        err?.response?.data?.error ||
        "Đăng nhập thất bại. Vui lòng kiểm tra lại thông tin.";

      if (err?.response?.status === 401) {
        setError("");
        setShowForgotPasswordLink(true);
      } else {
        setError(backendMessage);
      }
    } finally {
      setLoading(false);
    }
  };

  const handleGoogleLogin = () => {
    window.location.href = getGoogleOAuth2Url();
  };

  return (
    <main className="auth-nyt-wrap">
      <section className="auth-nyt-shell">
        <header className="auth-nyt-header">
          <h1 className="auth-nyt-logo">Fordly</h1>
        </header>

        <form className="auth-nyt-card" onSubmit={handleSubmit}>
          <h2 className="auth-nyt-title">Đăng nhập hoặc tạo tài khoản</h2>

          <label className="auth-nyt-label" htmlFor="email">
            Địa chỉ email
          </label>
          <input
            id="email"
            className="auth-nyt-input"
            type="email"
            value={form.email}
            onChange={(e) => setForm({ ...form, email: e.target.value })}
            autoComplete="email"
            required
          />

          <label className="auth-nyt-label" htmlFor="password">
            Mật khẩu
          </label>
          <input
            id="password"
            className="auth-nyt-input"
            type="password"
            value={form.password}
            onChange={(e) => setForm({ ...form, password: e.target.value })}
            autoComplete="current-password"
            required
          />

          {successMessage && (
            <p className="auth-nyt-terms" style={{ color: "#0f7a3d", marginTop: 0 }}>
              {successMessage}
            </p>
          )}

          {error && (
            <p className="auth-nyt-terms" style={{ color: "#b00020", marginTop: 0 }}>
              {error}
            </p>
          )}

          {showForgotPasswordLink && (
            <p className="auth-nyt-terms" style={{ marginTop: 0 }}>
              <span>Sai thông tin đăng nhập. </span>
              <Link className="auth-nyt-link" to={`/forgot-password?email=${encodeURIComponent(form.email || "")}`}>
                Quên mật khẩu?
              </Link>
            </p>
          )}

          {oauth2Status && !error && (
            <p className="auth-nyt-terms" style={{ color: "#b00020", marginTop: 0 }}>
              Đăng nhập Google thất bại. Vui lòng thử lại.
            </p>
          )}

          <button className="auth-nyt-submit" type="submit" disabled={loading}>
            {loading ? "Đang đăng nhập..." : "Tiếp tục"}
          </button>

          <div className="auth-nyt-divider">
            <span>hoặc</span>
          </div>

          <p className="auth-nyt-terms">
            Bằng cách tiếp tục, bạn đồng ý với Điều khoản Bán hàng, Điều khoản Dịch vụ và Chính sách Bảo mật.
          </p>

          <button type="button" className="auth-nyt-social" onClick={handleGoogleLogin}>
            Tiếp tục với Google
          </button>

          <p className="auth-nyt-alt">
            Bạn chưa có tài khoản?{" "}
            <Link className="auth-nyt-link" to="/register">
              Đăng ký
            </Link>
          </p>
        </form>
      </section>
    </main>
  );
}
