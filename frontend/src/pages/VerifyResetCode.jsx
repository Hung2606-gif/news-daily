import { useState } from "react";
import { Link, useLocation, useNavigate, useSearchParams } from "react-router-dom";
import { verifyPasswordResetCodeApi } from "../api/authApi";

export default function VerifyResetCode() {
  const navigate = useNavigate();
  const location = useLocation();
  const [searchParams] = useSearchParams();
  const [email, setEmail] = useState(searchParams.get("email") || "");
  const [code, setCode] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [info] = useState(location.state?.successMessage || "");

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!email.trim() || !code.trim()) {
      setError("Vui lòng nhập email và mã xác thực.");
      return;
    }

    setLoading(true);
    setError("");
    try {
      const res = await verifyPasswordResetCodeApi({
        email: email.trim(),
        code: code.trim(),
      });

      const resetToken = res?.data?.resetToken;
      if (!resetToken) {
        setError("Không nhận được mã đặt lại mật khẩu.");
        return;
      }

      const resetSession = {
        email: email.trim(),
        resetToken,
      };
      sessionStorage.setItem("passwordResetSession", JSON.stringify(resetSession));

      navigate("/reset-password", {
        state: resetSession,
      });
    } catch (err) {
      const message =
        err?.response?.data?.message ||
        "Xác thực mã thất bại. Vui lòng thử lại.";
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
          <h2 className="auth-nyt-title">Xác minh mã</h2>
          <p className="auth-nyt-terms" style={{ marginTop: 0 }}>
            Nhập mã xác thực được gửi qua email.
          </p>

          <label className="auth-nyt-label" htmlFor="verifyEmail">
            Email
          </label>
          <input
            id="verifyEmail"
            className="auth-nyt-input"
            type="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            autoComplete="email"
            required
          />

          <label className="auth-nyt-label" htmlFor="verifyCode">
            Mã xác thực
          </label>
          <input
            id="verifyCode"
            className="auth-nyt-input"
            value={code}
            onChange={(e) => setCode(e.target.value.replace(/\D/g, "").slice(0, 6))}
            autoComplete="one-time-code"
            inputMode="numeric"
            maxLength={6}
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
            {loading ? "Đang xác minh..." : "Xác minh"}
          </button>

          <p className="auth-nyt-alt">
            Chưa nhận được mã?{" "}
            <Link className="auth-nyt-link" to={`/forgot-password?email=${encodeURIComponent(email)}`}>
              Gửi lại mã
            </Link>
          </p>
        </form>
      </section>
    </main>
  );
}
