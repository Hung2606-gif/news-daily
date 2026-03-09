import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { useAuth } from "../hooks/useAuth";

export default function OAuth2Callback() {
  const navigate = useNavigate();
  const { loginWithOAuthToken } = useAuth();
  const [error, setError] = useState("");

  useEffect(() => {
    const run = async () => {
      const params = new URLSearchParams(window.location.search);
      const token = params.get("token");

      if (!token) {
        setError("Đăng nhập Google thất bại. Vui lòng thử lại.");
        return;
      }

      try {
        await loginWithOAuthToken(token);
        navigate("/", { replace: true });
      } catch {
        setError("Không thể hoàn tất đăng nhập Google.");
      }
    };

    run();
  }, [loginWithOAuthToken, navigate]);

  return (
    <main className="auth-nyt-wrap">
      <section className="auth-nyt-shell">
        <header className="auth-nyt-header">
          <h1 className="auth-nyt-logo">Fordly</h1>
        </header>
        <div className="auth-nyt-card">
          <h2 className="auth-nyt-title">Đang xử lý đăng nhập Google</h2>
          <p className="auth-nyt-terms">
            {error || "Vui lòng đợi trong giây lát..."}
          </p>
        </div>
      </section>
    </main>
  );
}
