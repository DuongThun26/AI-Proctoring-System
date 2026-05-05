import { useState, useEffect, useMemo } from "react";
import { analyticsApi, modelApi } from "../services/api";
import { getStoredAuth } from "../services/auth";

function toPercent(value) {
  return Number(((value || 0) * 100).toFixed(2));
}

function formatPct(value) {
  if (value === null || value === undefined) return "—";
  return `${toPercent(value).toFixed(1)}%`;
}

function avg(values) {
  if (!values.length) return 0;
  return values.reduce((sum, v) => sum + (v || 0), 0) / values.length;
}

// ── Chart: Training count per day (bar) ──────────────────────────────────────
function TrainingTrendChart({ data }) {
  if (!data.length) {
    return <p style={{ color: "var(--muted)", marginTop: 12 }}>Chưa có dữ liệu training</p>;
  }

  const W = 560;
  const H = 180;
  const PAD = 28;
  const maxJobs = Math.max(...data.map((d) => d.jobs), 1);
  const barW = Math.max(((W - PAD * 2) / Math.max(data.length, 1)) * 0.65, 4);

  return (
    <div className="timeline-wrap">
      <svg viewBox={`0 0 ${W} ${H}`} className="timeline-chart" aria-label="Số lần train theo ngày">
        <line x1={PAD} y1={H - PAD} x2={W - PAD} y2={H - PAD} stroke="var(--line)" />
        {data.map((d, i) => {
          const x = PAD + (i * (W - PAD * 2)) / Math.max(data.length - 1, 1);
          const bh = (d.jobs / maxJobs) * (H - PAD * 2);
          return (
            <g key={d.day}>
              <rect
                x={x - barW / 2}
                y={H - PAD - bh}
                width={barW}
                height={bh}
                rx="3"
                fill="rgba(217,97,43,0.45)"
              />
              <title>{d.day}: {d.jobs} lần</title>
            </g>
          );
        })}
      </svg>
      <div className="timeline-labels mono tiny">
        {data.map((d) => (
          <span key={d.day}>{d.day.slice(5)}</span>
        ))}
      </div>
    </div>
  );
}

// ── Chart: Accuracy over time (line, from filtered models) ───────────────────
function AccuracyTimelineChart({ models }) {
  const grouped = new Map();
  models.forEach((m) => {
    if (!m.createdAt) return;
    const d = new Date(m.createdAt);
    if (Number.isNaN(d.getTime())) return;
    const key = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}`;
    const bucket = grouped.get(key) || [];
    if (m.accuracy != null) bucket.push(m.accuracy);
    grouped.set(key, bucket);
  });

  const data = [...grouped.entries()]
    .sort((a, b) => a[0].localeCompare(b[0]))
    .map(([month, accs]) => ({ month, avgAcc: avg(accs) }));

  if (!data.length) {
    return <p style={{ color: "var(--muted)", marginTop: 12 }}>Chưa có dữ liệu</p>;
  }

  const W = 540;
  const H = 180;
  const PAD = 28;

  const points = data
    .map((d, i) => {
      const x = PAD + (i * (W - PAD * 2)) / Math.max(data.length - 1, 1);
      const y = H - PAD - d.avgAcc * (H - PAD * 2);
      return `${x},${y}`;
    })
    .join(" ");

  return (
    <div className="timeline-wrap">
      <svg viewBox={`0 0 ${W} ${H}`} className="timeline-chart" aria-label="Accuracy theo thời gian">
        <line x1={PAD} y1={H - PAD} x2={W - PAD} y2={H - PAD} stroke="var(--line)" />
        <polyline fill="none" stroke="var(--accent-2)" strokeWidth="2.5" points={points} />
        {data.map((d, i) => {
          const x = PAD + (i * (W - PAD * 2)) / Math.max(data.length - 1, 1);
          const y = H - PAD - d.avgAcc * (H - PAD * 2);
          return (
            <circle key={d.month} cx={x} cy={y} r="4" fill="var(--accent)">
              <title>{d.month}: {toPercent(d.avgAcc).toFixed(1)}%</title>
            </circle>
          );
        })}
      </svg>
      <div className="timeline-labels mono tiny">
        {data.map((d) => (
          <span key={d.month}>{d.month.slice(5)}</span>
        ))}
      </div>
    </div>
  );
}

// ── Chart: Model comparison (horizontal bar, top 10 by accuracy) ──────────────
function ModelComparisonChart({ models }) {
  const top = [...models]
    .sort((a, b) => (b.accuracy || 0) - (a.accuracy || 0))
    .slice(0, 10);

  if (!top.length) {
    return <p style={{ color: "var(--muted)", marginTop: 12 }}>Chưa có dữ liệu</p>;
  }

  const maxAcc = Math.max(...top.map((m) => m.accuracy || 0), 0.01);

  return (
    <div className="chart-bars" style={{ marginTop: 4 }}>
      {top.map((m) => {
        const pct = toPercent(m.accuracy || 0);
        const w = ((m.accuracy || 0) / maxAcc) * 100;
        return (
          <div key={m.id} className="chart-row analytics-chart-row">
            <span className="chart-label mono tiny">{m.name} {m.version}</span>
            <div className="chart-bar-track">
              <div
                className="chart-bar-fill"
                style={{ width: `${w.toFixed(1)}%`, background: "var(--accent-2)" }}
              />
            </div>
            <span className="chart-value mono tiny">{pct.toFixed(1)}%</span>
          </div>
        );
      })}
    </div>
  );
}

export default function AnalyticsPage() {
  const [models, setModels] = useState([]);
  const [trainingTrend, setTrainingTrend] = useState([]);
  const [totalTrainingRuns, setTotalTrainingRuns] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  // Filter state
  const [filterDateFrom, setFilterDateFrom] = useState("");
  const [filterDateTo, setFilterDateTo] = useState("");
  const [filterTaskType, setFilterTaskType] = useState("");
  const [filterName, setFilterName] = useState("");
  const [filterDataset, setFilterDataset] = useState("");

  // Pagination state
  const [currentPage, setCurrentPage] = useState(1);
  const PAGE_SIZE = 10;

  useEffect(() => {
    (async () => {
      try {
        setLoading(true);
        const auth = getStoredAuth();
        if (!auth?.token) {
          setError("Vui lòng đăng nhập để xem thống kê");
          setLoading(false);
          return;
        }

        const [modelData, metricsData] = await Promise.all([
          modelApi.getAll(),
          analyticsApi.getAll(0, 1000)
        ]);

        const arr = Array.isArray(modelData) ? modelData : [];
        const metrics = Array.isArray(metricsData?.content) ? metricsData.content : [];

        setModels(arr);
        setTotalTrainingRuns(metrics.length);

        // Build daily training trend from metrics
        const grouped = new Map();
        metrics.forEach((m) => {
          if (!m.createdAt) return;
          const d = new Date(m.createdAt);
          if (Number.isNaN(d.getTime())) return;
          const key = d.toISOString().slice(0, 10);
          grouped.set(key, (grouped.get(key) || 0) + 1);
        });

        const trend = [...grouped.entries()]
          .sort((a, b) => a[0].localeCompare(b[0]))
          .map(([day, jobs]) => ({ day, jobs }))
          .slice(-30);

        setTrainingTrend(trend);
        setLoading(false);
      } catch (e) {
        setError(`Lỗi tải dữ liệu: ${e.message}`);
        setLoading(false);
      }
    })();
  }, []);

  // Dashboard stats (all models, unfiltered)
  const totalModels = models.length;
  const accVals = models.map((m) => m.accuracy).filter((v) => v != null);
  const avgAccuracy = avg(accVals);
  const bestModel = models.length
    ? models.reduce((a, b) => ((b.accuracy || 0) > (a.accuracy || 0) ? b : a))
    : null;

  // Unique task types for filter dropdown
  const taskTypes = [...new Set(models.map((m) => m.taskType).filter(Boolean))];

  // Filtered models
  const filteredModels = useMemo(() => {
    return models.filter((m) => {
      if (filterDateFrom) {
        const d = new Date(m.createdAt || 0);
        if (d < new Date(filterDateFrom)) return false;
      }
      if (filterDateTo) {
        const d = new Date(m.createdAt || 0);
        if (d > new Date(`${filterDateTo}T23:59:59`)) return false;
      }
      if (filterTaskType && m.taskType !== filterTaskType) return false;
      if (filterName && !String(m.name || "").toLowerCase().includes(filterName.toLowerCase())) return false;
      if (filterDataset && !String(m.filePath || "").toLowerCase().includes(filterDataset.toLowerCase())) return false;
      return true;
    });
  }, [models, filterDateFrom, filterDateTo, filterTaskType, filterName, filterDataset]);

  const hasFilter = filterDateFrom || filterDateTo || filterTaskType || filterName || filterDataset;

  function clearFilters() {
    setFilterDateFrom("");
    setFilterDateTo("");
    setFilterTaskType("");
    setFilterName("");
    setFilterDataset("");
    setCurrentPage(1);
  }

  // Reset page when filters change
  const sortedFiltered = useMemo(() => {
    return [...filteredModels].sort((a, b) => new Date(b.createdAt || 0) - new Date(a.createdAt || 0));
  }, [filteredModels]);

  const totalPages = Math.max(1, Math.ceil(sortedFiltered.length / PAGE_SIZE));
  const pagedModels = sortedFiltered.slice((currentPage - 1) * PAGE_SIZE, currentPage * PAGE_SIZE);

  // Reset to page 1 whenever filters change
  useEffect(() => {
    setCurrentPage(1);
  }, [filterDateFrom, filterDateTo, filterTaskType, filterName, filterDataset]);

  return (
    <div>
      <div className="page-header">
        <p className="chip">ANALYTICS</p>
        <h2>Thống Kê Mô Hình Học</h2>
        <p className="page-subtitle">Theo dõi hiệu suất, lọc và so sánh các mô hình AI</p>
      </div>

      {error ? <div className="error-banner" style={{ marginBottom: 14 }}>{error}</div> : null}
      {loading ? (
        <div className="card" style={{ marginBottom: 14, color: "var(--muted)" }}>
          Đang tải dữ liệu thống kê...
        </div>
      ) : null}

      {!loading && !error && (
        <>
          {/* ── BỘ LỌC ── */}
          <div className="card" style={{ marginBottom: 14 }}>
            <h3>Bộ lọc</h3>
            <div className="filter-grid" style={{ marginTop: 12 }}>
              <div>
                <label className="filter-label">Ngày train (từ)</label>
                <input
                  type="date"
                  value={filterDateFrom}
                  onChange={(e) => setFilterDateFrom(e.target.value)}
                />
              </div>
              <div>
                <label className="filter-label">Ngày train (đến)</label>
                <input
                  type="date"
                  value={filterDateTo}
                  onChange={(e) => setFilterDateTo(e.target.value)}
                />
              </div>
              <div>
                <label className="filter-label">Loại hành vi gian lận</label>
                <select value={filterTaskType} onChange={(e) => setFilterTaskType(e.target.value)}>
                  <option value="">Tất cả loại</option>
                  {taskTypes.map((t) => (
                    <option key={t} value={t}>{t}</option>
                  ))}
                </select>
              </div>
              <div>
                <label className="filter-label">Tên model</label>
                <input
                  type="text"
                  placeholder="Tìm theo tên model..."
                  value={filterName}
                  onChange={(e) => setFilterName(e.target.value)}
                />
              </div>
              <div style={{ gridColumn: "span 2" }}>
                <label className="filter-label">Dataset</label>
                <input
                  type="text"
                  placeholder="Tìm theo đường dẫn dataset..."
                  value={filterDataset}
                  onChange={(e) => setFilterDataset(e.target.value)}
                />
              </div>
            </div>

            {hasFilter && (
              <div className="filter-status">
                <span className="tiny">
                  Đang hiển thị <strong>{filteredModels.length}</strong> / {totalModels} model
                </span>
                <button
                  className="btn-ghost"
                  style={{ padding: "4px 12px", fontSize: 13 }}
                  onClick={clearFilters}
                >
                  Xóa bộ lọc
                </button>
              </div>
            )}
          </div>

          {/* ── DASHBOARD ── */}
          <div className="grid-4" style={{ marginBottom: 14 }}>
            <div className="card stat-card analytics-stat-card">
              <p>Tổng số model</p>
              <h2>{totalModels}</h2>
            </div>

            <div className="card stat-card analytics-stat-card">
              <p>Accuracy trung bình</p>
              <h2>{toPercent(avgAccuracy).toFixed(1)}%</h2>
            </div>

            <div className="card stat-card analytics-stat-card" style={{ gridColumn: "span 2" }}>
              <p>Model tốt nhất</p>
              <h2>{bestModel ? bestModel.name : "—"}</h2>
              {bestModel && (
                <span className="tiny analytics-stat-helper">
                  {formatPct(bestModel.accuracy)} accuracy · {bestModel.taskType || "UNKNOWN"} · v{bestModel.version}
                </span>
              )}
            </div>
          </div>

          <div className="card" style={{ marginBottom: 14 }}>
            <h3>Số lần train theo thời gian</h3>
            <p className="section-note">
              Số lượng training job mỗi ngày (30 ngày gần nhất) — tổng {totalTrainingRuns} lần train
            </p>
            <TrainingTrendChart data={trainingTrend} />
          </div>

          {/* ── KẾT QUẢ CHI TIẾT ── */}
          <div className="card" style={{ marginBottom: 14 }}>
            <div className="table-header">
              <h3>Bảng model</h3>
              <span className="tiny">{filteredModels.length} model</span>
            </div>
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Tên model</th>
                    <th>Version</th>
                    <th>Loại hành vi</th>
                    <th>Trạng thái</th>
                    <th>Accuracy</th>
                    <th>Precision</th>
                    <th>Recall</th>
                    <th>F1</th>
                    <th>Dataset</th>
                    <th>Ngày tạo</th>
                  </tr>
                </thead>
                <tbody>
                  {pagedModels.length === 0 ? (
                    <tr>
                      <td colSpan={10} style={{ textAlign: "center", color: "var(--muted)", padding: 24 }}>
                        Không có model nào phù hợp với bộ lọc
                      </td>
                    </tr>
                  ) : (
                    pagedModels.map((m) => (
                      <tr key={m.id}>
                        <td>{m.name}</td>
                        <td className="mono tiny">{m.version}</td>
                        <td>{m.taskType || "—"}</td>
                        <td>
                          <span className={`status-badge status-${String(m.status || "unknown").toLowerCase()}`}>
                            {m.status || "UNKNOWN"}
                          </span>
                        </td>
                        <td>{formatPct(m.accuracy)}</td>
                        <td>{formatPct(m.precision)}</td>
                        <td>{formatPct(m.recall)}</td>
                        <td>{formatPct(m.f1Score)}</td>
                        <td className="mono tiny dataset-cell" title={m.filePath || ""}>
                          {m.filePath || "—"}
                        </td>
                        <td className="mono tiny">
                          {m.createdAt ? new Date(m.createdAt).toLocaleDateString("vi-VN") : "—"}
                        </td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>

            {/* Phân trang */}
            {totalPages > 1 && (
              <div className="pagination">
                <button
                  className="btn-ghost"
                  disabled={currentPage === 1}
                  onClick={() => setCurrentPage((p) => p - 1)}
                >
                  ← Trước
                </button>
                <span className="tiny">
                  Trang <strong>{currentPage}</strong> / {totalPages}
                  &nbsp;·&nbsp;{filteredModels.length} model
                </span>
                <button
                  className="btn-ghost"
                  disabled={currentPage === totalPages}
                  onClick={() => setCurrentPage((p) => p + 1)}
                >
                  Tiếp →
                </button>
              </div>
            )}
          </div>

          {/* ── BIỂU ĐỒ ── */}
          <div className="grid-2">
            <div className="card">
              <h3>Accuracy theo thời gian</h3>
              <p className="section-note">Accuracy trung bình theo tháng (dựa trên bộ lọc)</p>
              <AccuracyTimelineChart models={filteredModels} />
            </div>

            <div className="card">
              <h3>So sánh các model</h3>
              <p className="section-note">Top 10 model có accuracy cao nhất (dựa trên bộ lọc)</p>
              <ModelComparisonChart models={filteredModels} />
            </div>
          </div>
        </>
      )}
    </div>
  );
}

