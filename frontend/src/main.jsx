import { createRoot } from "react-dom/client";
import { RouterProvider, createBrowserRouter } from "react-router-dom";
import "./index.css";
import App from "./App.jsx";
import PrivateRoute from "./components/PrivateRoute.jsx";
import LoginPage from "./pages/LoginPage.jsx";
import SignupPage from "./pages/SignupPage.jsx";
import HomePage from "./pages/HomePage.jsx";
import TaskFormPage from "./pages/TaskFormPage.jsx";
import TaskDetailPage from "./pages/TaskDetailPage.jsx";
import NotFound from "./pages/NotFound.jsx";

// 주소 → 화면 연결 (수업 step19와 같은 방식)
// PrivateRoute로 감싼 화면은 로그인(토큰)이 있어야 볼 수 있음
const router = createBrowserRouter([
  {
    path: "/",
    element: <App />, // 레이아웃 (Header + Outlet)
    errorElement: <NotFound />,
    children: [
      { index: true, element: <PrivateRoute><HomePage /></PrivateRoute> },
      { path: "tasks/new", element: <PrivateRoute><TaskFormPage /></PrivateRoute> },
      { path: "tasks/:id", element: <PrivateRoute><TaskDetailPage /></PrivateRoute> },
      { path: "login", element: <LoginPage /> },
      { path: "signup", element: <SignupPage /> },
      { path: "*", element: <NotFound /> },
    ],
  },
]);

createRoot(document.getElementById("root")).render(
  <RouterProvider router={router} />,
);
