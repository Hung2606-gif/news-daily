import { useEffect, useRef, useState } from "react";
import { Link, NavLink, useLocation, useNavigate } from "react-router-dom";
import { useAuth } from "../hooks/useAuth";
import { TOPICS, topicToSlug } from "../utils/topics";
import NotificationsDrawer from "./NotificationsDrawer";

const Header = () => {
  const { user, logout } = useAuth();
  const [openSearch, setOpenSearch] = useState(false);
  const [keyword, setKeyword] = useState("");
  const navigate = useNavigate();
  const location = useLocation();
  const searchRef = useRef(null);
  const today = new Date().toLocaleDateString("vi-VN", {
    weekday: "long",
    day: "2-digit",
    month: "2-digit",
    year: "numeric",
  });

  useEffect(() => {
    const queryKeyword = new URLSearchParams(location.search).get("q") || "";
    setKeyword(queryKeyword);
  }, [location.search]);

  useEffect(() => {
    const handleClickOutside = (event) => {
      if (searchRef.current && !searchRef.current.contains(event.target)) {
        setOpenSearch(false);
      }
    };
    document.addEventListener("mousedown", handleClickOutside);
    return () => document.removeEventListener("mousedown", handleClickOutside);
  }, []);

  const submitSearch = (event) => {
    event.preventDefault();
    const normalized = keyword.trim();
    if (!normalized) return;
    navigate(`/?q=${encodeURIComponent(normalized)}`);
    setOpenSearch(false);
  };

  return (
    <header className="site-header">
      <div className="topbar">
        <div className="topbar-inner">
          <div className="logo-block">
            <Link to="/" className="logo">
              <span className="logo-badge">F</span>
              <span className="logo-text">ORDLY</span>
            </Link>
            <span className="today-text">{today}</span>
          </div>

          <div className="header-actions">
            <div className="search-wrap" ref={searchRef}>
              <button type="button" className="search-trigger" onClick={() => setOpenSearch((prev) => !prev)}>
                <span className="search-icon" aria-hidden="true">
                  🔍
                </span>
              </button>
              {openSearch && (
                <form className="search-popover" onSubmit={submitSearch}>
                  <input
                    className="search-input"
                    placeholder="Nhập từ khóa..."
                    value={keyword}
                    onChange={(event) => setKeyword(event.target.value)}
                  />
                  <button type="submit" className="search-submit-btn">
                    Tìm
                  </button>
                </form>
              )}
            </div>

            {user ? (
              <>
                <Link to="/profile" className="auth-btn">
                  Hồ sơ
                </Link>
                <NotificationsDrawer />
                <button
                  type="button"
                  className="auth-btn"
                  onClick={() => {
                    logout();
                    navigate("/");
                  }}
                >
                  Thoát
                </button>
              </>
            ) : (
              <Link className="auth-btn" to="/login">
                Đăng nhập
              </Link>
            )}
          </div>
        </div>
      </div>

      <nav className="category-nav">
        <div className="category-nav-inner">
          {TOPICS.map((item) => (
            <NavLink
              key={item}
              to={`/topics/${topicToSlug(item)}`}
              className={({ isActive }) => `category-link ${isActive ? "active" : ""}`}
            >
              {item}
            </NavLink>
          ))}
          {user?.role === "ADMIN" && (
            <NavLink to="/admin/create" className="category-link">
              Đăng bài
            </NavLink>
          )}
        </div>
      </nav>
    </header>
  );
};

export default Header;
