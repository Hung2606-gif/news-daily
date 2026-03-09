import { useState } from "react";
import { Link, useNavigate, useSearchParams } from "react-router-dom";
import { requestPasswordResetCodeApi } from "../api/authApi";

export default function ForgotPassword() {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const [email, setEmail] = useState(searchParams.get("email") || "");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [info, setInfo] = useState("");

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!email.trim()) {
      setError("Vui lòng nhập email.");
      return;
    }

    setLoading(true);
    setError("");
    setInfo("");
    try {
      const payload = { email: email.trim() };
      const res = await requestPasswordResetCodeApi(payload);
      const message = res?.data?.message || "Đã gửi mã xác thực tới email.";
      setInfo(message);
      navigate(`/forgot-password/verify?email=${encodeURIComponent(payload.email)}`, {
        state: { successMessage: message },
      });
    } catch (err) {
      const message =
        err?.response?.data?.message ||
        "Không thể gửi mã xác thực. Vui lòng thử lại.";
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
          <h2 className="auth-nyt-title">Quên mật khẩu</h2>
          <p className="auth-nyt-terms" style={{ marginTop: 0 }}>
            Nhập email để nhận mã xác thực.
          </p>

          <label className="auth-nyt-label" htmlFor="forgotEmail">
            Email
          </label>
          <input
            id="forgotEmail"
            className="auth-nyt-input"
            type="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            autoComplete="email"
            required
          />

          {info && (
            <p className="auth-nyt-terms" style={{ color: "#0f7a3d", marginTop: 0 }}>
              {info}
            </p>
          )}
          {error && (
            <p className="auth-nyt-terms" style={{ color: "#b00020", marginTop: 0 }}>
              {error}
            </p>
          )}

          <button className="auth-nyt-submit" type="submit" disabled={loading}>
            {loading ? "Đang gửi..." : "Gửi mã xác thực"}
          </button>

          <p className="auth-nyt-alt">
            <Link className="auth-nyt-link" to="/login">
              Quay lại đăng nhập
            </Link>
          </p>
        </form>
      </section>
    </main>
  );
}
