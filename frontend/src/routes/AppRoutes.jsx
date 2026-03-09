import { Routes, Route } from "react-router-dom";
import Login from "../pages/Login";
import Register from "../pages/Register";
import ForgotPassword from "../pages/ForgotPassword";
import VerifyResetCode from "../pages/VerifyResetCode";
import ResetPassword from "../pages/ResetPassword";
import Home from "../pages/Home";
import ArticleDetail from "../pages/ArticleDetail";
import CreateArticle from "../pages/CreateArticle";
import Profile from "../pages/Profile";
import OAuth2Callback from "../pages/OAuth2Callback";
import TopicArticles from "../pages/TopicArticles";
import ProtectedRoute from "./ProtectedRoute";

export default function AppRoutes() {
  return (
    <Routes>

      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Register />} />
      <Route path="/forgot-password" element={<ForgotPassword />} />
      <Route path="/forgot-password/verify" element={<VerifyResetCode />} />
      <Route path="/reset-password" element={<ResetPassword />} />
      <Route path="/oauth2/callback" element={<OAuth2Callback />} />

      <Route path="/" element={<Home />} />
      <Route path="/topics/:topicSlug" element={<TopicArticles />} />
      <Route path="/articles/:id" element={<ArticleDetail />} />
      <Route
        path="/profile"
        element={
          <ProtectedRoute>
            <Profile />
          </ProtectedRoute>
        }
      />

      <Route
        path="/admin/create"
        element={
          <ProtectedRoute requireAdmin>
            <CreateArticle />
          </ProtectedRoute>
        }
      />

    </Routes>
  );
}

