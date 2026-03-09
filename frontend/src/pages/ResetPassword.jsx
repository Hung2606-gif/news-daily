import { useState } from "react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { resetPasswordApi } from "../api/authApi";

const getStoredResetSession = () => {
  try {
    const raw = sessionStorage.getItem("passwordResetSession");
    return raw ? JSON.parse(raw) : {};
  } catch {
    return {};
  }
};

export default function ResetPassword() {
  const navigate = useNavigate();
  const location = useLocation();
  const storedResetSession = getStoredResetSession();

  const stateEmail = location.state?.email || storedResetSession.email || "";
  const stateResetToken = location.state?.resetToken || storedResetSession.resetToken || "";

  const [form, setForm] = useState({
    email: stateEmail,
    newPassword: "",
    confirmPassword: "",
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const missingState = !stateEmail || !stateResetToken;

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (missingState) {
      setError("Phiên đặt lại mật khẩu không hợp lệ. Vui lòng xác thực lại.");
      return;
    }
    if (!form.newPassword || !form.confirmPassword) {
      setError("Vui lòng nhập đầy đủ mật khẩu mới.");
      return;
    }
    if (form.newPassword !== form.confirmPassword) {
      setError("Xác nhận mật khẩu không khớp.");
      return;
    }

    setLoading(true);
    setError("");

    try {
      await resetPasswordApi({
        email: form.email.trim(),
        verificationToken: stateResetToken,
        newPassword: form.newPassword,
        confirmPassword: form.confirmPassword,
      });

      sessionStorage.removeItem("passwordResetSession");
      navigate("/login", {
        replace: true,
        state: { successMessage: "Đổi mật khẩu thành công. Vui lòng đăng nhập lại." },
      });
    } catch (err) {
      const message =
        err?.response?.data?.message ||
        "Đặt lại mật khẩu thất bại. Vui lòng thử lại.";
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
          <h2 className="auth-nyt-title">Đặt lại mật khẩu</h2>

          <label className="auth-nyt-label" htmlFor="resetEmail">
            Email
          </label>
          <input
            id="resetEmail"
            className="auth-nyt-input"
            type="email"
            value={form.email}
            disabled
            readOnly
          />

          <label className="auth-nyt-label" htmlFor="newPassword">
            Mật khẩu mới
          </label>
          <input
            id="newPassword"
            className="auth-nyt-input"
            type="password"
            value={form.newPassword}
            onChange={(e) => setForm((prev) => ({ ...prev, newPassword: e.target.value }))}
            autoComplete="new-password"
            required
          />

          <label className="auth-nyt-label" htmlFor="confirmPassword">
            Xác nhận mật khẩu mới
          </label>
          <input
            id="confirmPassword"
            className="auth-nyt-input"
            type="password"
            value={form.confirmPassword}
            onChange={(e) => setForm((prev) => ({ ...prev, confirmPassword: e.target.value }))}
            autoComplete="new-password"
            required
          />

          {error && (
            <p className="auth-nyt-terms" style={{ color: "#b00020", marginTop: 0 }}>
              {error}
            </p>
          )}

          <button className="auth-nyt-submit" type="submit" disabled={loading || missingState}>
            {loading ? "Đang cập nhật..." : "Cập nhật mật khẩu"}
          </button>

          <p className="auth-nyt-alt">
            <Link className="auth-nyt-link" to="/forgot-password">
              Quay lại quên mật khẩu
            </Link>
          </p>
        </form>
      </section>
    </main>
  );
}
