import { useEffect, useState } from "react";
import { analyticsApi } from "../services/api";

export default function AnalyticsPage() {
  const [analyticsPage, setAnalyticsPage] = useState(null);
  const [summary, setSummary] = useState(null);
  const [topModels, setTopModels] = useState([]);
  const [chartData, setChartData] = useState(null);
  const [page, setPage] = useState(0);
  const [size] = useState(10);
  const [minAccuracy, setMinAccuracy] = useState("");
  const [filterInput, setFilterInput] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    loadAll(0, 10, "");
  }, []);

  const loadAll = async (nextPage, nextSize, nextMin) => {
    setLoading(true);
    setError("");
    try {
      const [analyticsData, summaryData, topData, chartDataRes] = await Promise.all([
        analyticsApi.getAll(nextPage, nextSize, nextMin),
        analyticsApi.getSummary(),
        analyticsApi.getTopModels(10),
        analyticsApi.getChartData(),
      ]);
      setAnalyticsPage(analyticsData);
      setSummary(summaryData);
      setTopModels(topData || []);
      setChartData(chartDataRes);
      setPage(nextPage);
      setMinAccuracy(nextMin);
    } catch (err) {
      setError(err.message || "Không tải được dữ liệu");
    } finally {
      setLoading(false);
    }
  };

  const handleFilter = () => loadAll(0, size, filterInput);
  const handleReset = () => {
    setFilterInput("");
    loadAll(0, size, "");
  };

  const maxAccuracy =
    chartData?.accuracyValues?.length ? Math.max(...chartData.accuracyValues) : 1;

  return (
    <div>
      <div className="page-header">
        <p className="chip">THỐNG KÊ CHI TIẾT</p>
        <h2>Analytics</h2>
        <p className="page-subtitle">Phân tích hiệu suất model theo các chỉ số đánh giá</p>
      </div>

      {error && <div className="error-banner" style={{ marginBottom: 14 }}>{error}</div>}

      <div className="grid-4" style={{ marginBottom: 14 }}>
        <div className="card stat-card">
          <p>Model đã train</p>
          <h2>{summary?.totalModelsTrained ?? 0}</h2>
        </div>
        <div className="card stat-card">
          <p>Avg. Accuracy</p>
          <h2>{summary?.averageAccuracy?.toFixed?.(4) ?? "—"}</h2>
        </div>
        <div className="card stat-card">
          <p>Best Accuracy</p>
          <h2>{summary?.bestModelAccuracy?.toFixed?.(4) ?? "—"}</h2>
        </div>
        <div className="card stat-card">
          <p>Best Model ID</p>
          <h2 className="mono" style={{ fontSize: "0.8rem", wordBreak: "break-all" }}>
            {summary?.bestModelId?.toString().substring(0, 8) ?? "—"}…
          </h2>
        </div>
      </div>

      <div className="grid-2" style={{ marginBottom: 14 }}>
        <div className="card">
          <h3>Top 10 Models</h3>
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
          <h3>Accuracy Trend</h3>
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

          {chartData?.lossValues?.length ? (
            <>
              <h4 style={{ marginTop: 16, marginBottom: 8, color: "var(--muted)", fontWeight: 600 }}>
                Loss Values
              </h4>
              <div className="chart-bars">
                {chartData.labels.map((label, i) => {
                  const maxLoss = Math.max(...chartData.lossValues);
                  return (
                    <div key={i} className="chart-row">
                      <span className="chart-label mono tiny">
                        {label?.substring?.(0, 8) ?? `#${i + 1}`}
                      </span>
                      <div className="chart-bar-track">
                        <div
                          className="chart-bar-fill chart-bar-loss"
                          style={{
                            width: `${(
                              ((chartData.lossValues?.[i] ?? 0) / (maxLoss || 1)) * 100
                            ).toFixed(1)}%`,
                          }}
                        />
                      </div>
                      <span className="chart-value mono tiny">
                        {chartData.lossValues?.[i]?.toFixed(3)}
                      </span>
                    </div>
                  );
                })}
              </div>
            </>
          ) : null}
        </div>
      </div>

      <div className="card">
        <div className="table-header">
          <h3>Chi tiết Metrics</h3>
          <div className="inline-group" style={{ margin: 0 }}>
            <input
              value={filterInput}
              onChange={(e) => setFilterInput(e.target.value)}
              placeholder="Min accuracy (vd: 0.8)"
              style={{ width: 180 }}
              onKeyDown={(e) => e.key === "Enter" && handleFilter()}
            />
            <button onClick={handleFilter} disabled={loading}>
              Lọc
            </button>
            <button className="btn-ghost" onClick={handleReset} disabled={loading}>
              Reset
            </button>
          </div>
        </div>

        {minAccuracy && (
          <p style={{ color: "var(--muted)", fontSize: 13, marginBottom: 8 }}>
            Đang lọc: accuracy ≥ {minAccuracy}
          </p>
        )}

        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Model ID</th>
                <th>Accuracy</th>
                <th>Precision</th>
                <th>Recall</th>
                <th>Loss</th>
                <th>Created</th>
              </tr>
            </thead>
            <tbody>
              {(analyticsPage?.content || []).length ? (
                analyticsPage.content.map((item) => (
                  <tr key={item.id}>
                    <td className="mono tiny">{item.modelId}</td>
                    <td>
                      <span className="metric-value">{item.accuracy}</span>
                    </td>
                    <td>{item.precision}</td>
                    <td>{item.recall}</td>
                    <td>{item.loss}</td>
                    <td>
                      {item.createdAt ? new Date(item.createdAt).toLocaleString() : "—"}
                    </td>
                  </tr>
                ))
              ) : (
                <tr>
                  <td colSpan={6} style={{ color: "var(--muted)", textAlign: "center" }}>
                    Không có dữ liệu
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>

        <div className="pagination">
          <button
            disabled={page <= 0 || loading}
            onClick={() => loadAll(page - 1, size, minAccuracy)}
          >
            ← Prev
          </button>
          <span>
            Trang {page + 1} / {Math.max(analyticsPage?.totalPages || 1, 1)}
          </span>
          <button
            disabled={page + 1 >= (analyticsPage?.totalPages || 1) || loading}
            onClick={() => loadAll(page + 1, size, minAccuracy)}
          >
            Next →
          </button>
        </div>
      </div>
    </div>
  );
}
