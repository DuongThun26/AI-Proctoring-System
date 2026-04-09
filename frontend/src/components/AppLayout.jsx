import { NavLink, Outlet } from "react-router-dom";
import { clearAuth, getStoredAuth } from "../services/auth";

export default function AppLayout() {
  const auth = getStoredAuth();

  const logout = () => {
    clearAuth();
    window.location.href = "/login";
  };

  return (
    <div className="app-shell">
      <nav className="sidebar">
        <div className="sidebar-brand">
          <p className="chip">AI PROCTORING</p>
          <span className="sidebar-title">Admin Panel</span>
        </div>

        <ul className="nav-list">
          <li>
            <NavLink to="/" end>
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
                <rect x="3" y="3" width="7" height="7" rx="1" />
                <rect x="14" y="3" width="7" height="7" rx="1" />
                <rect x="3" y="14" width="7" height="7" rx="1" />
                <rect x="14" y="14" width="7" height="7" rx="1" />
              </svg>
              Dashboard
            </NavLink>
          </li>
          <li>
            <NavLink to="/models">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
                <ellipse cx="12" cy="5" rx="9" ry="3" />
                <path d="M21 12c0 1.657-4.03 3-9 3S3 13.657 3 12" />
                <path d="M3 5v14c0 1.657 4.03 3 9 3s9-1.343 9-3V5" />
              </svg>
              Models
            </NavLink>
          </li>
          <li>
            <NavLink to="/training">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
                <polyline points="23 4 23 10 17 10" />
                <path d="M20.49 15a9 9 0 1 1-2.12-9.36L23 10" />
              </svg>
              Training
            </NavLink>
          </li>
          <li>
            <NavLink to="/analytics">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
                <line x1="18" y1="20" x2="18" y2="10" />
                <line x1="12" y1="20" x2="12" y2="4" />
                <line x1="6" y1="20" x2="6" y2="14" />
              </svg>
              Analytics
            </NavLink>
          </li>
        </ul>

        <div className="sidebar-footer">
          <span className="sidebar-user mono">{auth?.username || "admin"}</span>
          <button className="btn-ghost sidebar-logout" onClick={logout}>
            Đăng xuất
          </button>
        </div>
      </nav>

      <main className="main-content">
        <Outlet />
      </main>
    </div>
  );
}
