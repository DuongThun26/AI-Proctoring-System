import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { authApi } from "../services/api";
import { saveAuth } from "../services/auth";

export default function LoginPage() {
  const navigate = useNavigate();
  const [username, setUsername] = useState("admin");
  const [password, setPassword] = useState("admin123");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setLoading(true);

    try {
      const data = await authApi.login({ username, password });
      saveAuth({ token: data.token, role: data.role, username });
      navigate("/", { replace: true });
    } catch (err) {
      setError(err.message || "Đăng nhập thất bại");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-shell">
      <div className="auth-bg-shape auth-bg-shape-a" />
      <div className="auth-bg-shape auth-bg-shape-b" />

      <form className="auth-card" onSubmit={handleSubmit}>
        <p className="auth-chip">AI PROCTORING ADMIN</p>
        <h1>Đăng nhập quản trị</h1>
        <p className="auth-subtitle">Tất cả chức năng hệ thống yêu cầu quyền ADMIN.</p>

        <label>Tài khoản</label>
        <input value={username} onChange={(e) => setUsername(e.target.value)} placeholder="admin" />

        <label>Mật khẩu</label>
        <input
          type="password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          placeholder="••••••••"
        />

        {error ? <div className="error-banner">{error}</div> : null}

        <button disabled={loading} type="submit">
          {loading ? "Đang xác thực..." : "Đăng nhập"}
        </button>
      </form>
    </div>
  );
}
