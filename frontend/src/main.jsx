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
import TaskListPage from "./pages/TaskListPage.jsx";
import NotFound from "./pages/NotFound.jsx";

const router = createBrowserRouter([
  {
    path: "/",
    element: <App />, //레이아웃
    errorElement: <NotFound />,
    children: [
      { index: true, element: <PrivateRoute><HomePage /></PrivateRoute> },
      { path: "tasks", element: <PrivateRoute><TaskListPage /></PrivateRoute> },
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
