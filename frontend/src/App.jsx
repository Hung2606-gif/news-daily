import AppRoutes from "./routes/AppRoutes";
import Header from "./components/Header";
import Footer from "./components/Footer";
import { useLocation } from "react-router-dom";

function App() {
  const location = useLocation();
  const isAuthPage =
    location.pathname === "/login" ||
    location.pathname === "/register" ||
    location.pathname === "/oauth2/callback";

  return (
    <>
      {!isAuthPage && <Header />}
      <AppRoutes />
      {!isAuthPage && <Footer />}
    </>
  );
}

export default App;
