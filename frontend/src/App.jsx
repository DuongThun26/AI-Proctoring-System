import { Navigate, Route, Routes } from "react-router-dom";
import LoginPage from "./pages/LoginPage";
import AppLayout from "./components/AppLayout";
import OverviewPage from "./pages/OverviewPage";
import ModelsPage from "./pages/ModelsPage";
import TrainingPage from "./pages/TrainingPage";
import AnalyticsPage from "./pages/AnalyticsPage";
import ProtectedRoute from "./components/ProtectedRoute";

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route
        path="/"
        element={
          <ProtectedRoute>
            <AppLayout />
          </ProtectedRoute>
        }
      >
        <Route index element={<OverviewPage />} />
        <Route path="models">
          <Route index element={<ModelsPage mode="list" />} />
          <Route path="new" element={<ModelsPage mode="create" />} />
          <Route path=":modelId" element={<ModelsPage mode="detail" />} />
          <Route path=":modelId/edit" element={<ModelsPage mode="edit" />} />
        </Route>
        <Route path="training" element={<TrainingPage />} />
        <Route path="analytics" element={<AnalyticsPage />} />
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
