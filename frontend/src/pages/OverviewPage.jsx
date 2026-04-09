import { useEffect, useState } from "react";
import { analyticsApi, modelApi, trainingApi } from "../services/api";

export default function OverviewPage() {
  const [summary, setSummary] = useState(null);
  const [topModels, setTopModels] = useState([]);
  const [chartData, setChartData] = useState(null);
  const [modelCount, setModelCount] = useState(0);
  const [activeJobs, setActiveJobs] = useState(0);
  const [recentJobs, setRecentJobs] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    loadOverview();
  }, []);

  const loadOverview = async () => {
    setLoading(true);
    setError("");
    try {
      const [summaryData, topData, chartDataRes, modelData, trainingData] = await Promise.all([
        analyticsApi.getSummary(),
        analyticsApi.getTopModels(5),
        analyticsApi.getChartData(),
        modelApi.getAll(),
        trainingApi.getAll(),
      ]);

      setSummary(summaryData);
      setTopModels(topData || []);
      setChartData(chartDataRes);
      setModelCount((modelData || []).length);

      const jobs = trainingData || [];
      setActiveJobs(jobs.filter((j) => j.status === "RUNNING").length);
      setRecentJobs(jobs.slice(0, 5));
    } catch (err) {
      setError(err.message || "Không tải được dữ liệu");
    } finally {
      setLoading(false);
    }
  };

  const maxAccuracy =
    chartData?.accuracyValues?.length ? Math.max(...chartData.accuracyValues) : 1;

  return (
    <div>
      <div className="page-header">
        <p className="chip">TỔNG QUAN</p>
        <h2>Dashboard</h2>
        <p className="page-subtitle">Thống kê hiệu suất hệ thống AI Proctoring</p>
      </div>

      {error && <div className="error-banner" style={{ marginBottom: 14 }}>{error}</div>}

      <div className="grid-4" style={{ marginBottom: 14 }}>
        <div className="card stat-card">
          <p>Tổng model</p>
          <h2>{modelCount}</h2>
        </div>
        <div className="card stat-card">
          <p>Job đang chạy</p>
          <h2>{activeJobs}</h2>
        </div>
        <div className="card stat-card">
          <p>Avg. Accuracy</p>
          <h2>{summary?.averageAccuracy?.toFixed?.(4) ?? "—"}</h2>
        </div>
        <div className="card stat-card">
          <p>Best Accuracy</p>
          <h2>{summary?.bestModelAccuracy?.toFixed?.(4) ?? "—"}</h2>
        </div>
      </div>

      <div className="grid-2" style={{ marginBottom: 14 }}>
        <div className="card">
          <h3>Top Models theo Accuracy</h3>
          <ul className="rank-list" style={{ marginTop: 12 }}>
            {topModels.length ? (
              topModels.map((m, idx) => (
                <li key={m.id}>
                  <span>#{idx + 1}</span>
                  <span className="mono tiny">{m.modelId}</span>
                  <strong>{m.accuracy?.toFixed?.(4) ?? m.accuracy}</strong>
                </li>
              ))
            ) : (
              <li style={{ gridTemplateColumns: "1fr", color: "var(--muted)" }}>
                Chưa có dữ liệu
              </li>
            )}
          </ul>
        </div>

        <div className="card">
          <h3>Accuracy Chart</h3>
          {chartData?.labels?.length ? (
            <div className="chart-bars" style={{ marginTop: 12 }}>
              {chartData.labels.map((label, i) => (
                <div key={i} className="chart-row">
                  <span className="chart-label mono tiny">
                    {label?.substring?.(0, 8) ?? `#${i + 1}`}
                  </span>
                  <div className="chart-bar-track">
                    <div
                      className="chart-bar-fill"
                      style={{
                        width: `${(
                          ((chartData.accuracyValues?.[i] ?? 0) / maxAccuracy) * 100
                        ).toFixed(1)}%`,
                      }}
                    />
                  </div>
                  <span className="chart-value mono tiny">
                    {chartData.accuracyValues?.[i]?.toFixed(3)}
                  </span>
                </div>
              ))}
            </div>
          ) : (
            <p style={{ color: "var(--muted)", marginTop: 12 }}>Chưa có dữ liệu</p>
          )}
        </div>
      </div>

      <div className="card">
        <div className="table-header">
          <h3>Training Jobs gần đây</h3>
          <button className="btn-ghost" onClick={loadOverview} disabled={loading}>
            Làm mới
          </button>
        </div>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Job ID</th>
                <th>Model</th>
                <th>Status</th>
                <th>Progress</th>
                <th>Accuracy</th>
              </tr>
            </thead>
            <tbody>
              {recentJobs.length ? (
                recentJobs.map((job) => (
                  <tr key={job.id}>
                    <td className="mono tiny">{job.id}</td>
                    <td className="mono tiny">{job.modelId}</td>
                    <td>
                      <span className={`status-badge status-${job.status?.toLowerCase()}`}>
                        {job.status}
                      </span>
                    </td>
                    <td>{job.progress ?? 0}%</td>
                    <td>{job.accuracy ?? "—"}</td>
                  </tr>
                ))
              ) : (
                <tr>
                  <td colSpan={5} style={{ color: "var(--muted)", textAlign: "center" }}>
                    Chưa có training job
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
