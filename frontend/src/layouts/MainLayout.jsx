import Header from "../components/Header";
import { Outlet } from "react-router-dom";

const MainLayout = () => {
  return (
    <>
      <Header />
      <div className="p-6">
        <Outlet />
      </div>
    </>
  );
};

export default MainLayout;
