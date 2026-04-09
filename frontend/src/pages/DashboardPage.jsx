import { useEffect, useMemo, useState } from "react";
import { analyticsApi, modelApi, trainingApi } from "../services/api";
import { clearAuth, getStoredAuth } from "../services/auth";

export default function DashboardPage() {
  const auth = getStoredAuth();

  const [models, setModels] = useState([]);
  const [trainingJobs, setTrainingJobs] = useState([]);
  const [analyticsPage, setAnalyticsPage] = useState(null);
  const [summary, setSummary] = useState(null);
  const [topModels, setTopModels] = useState([]);
  const [chartData, setChartData] = useState(null);
  const [selectedJobId, setSelectedJobId] = useState("");
  const [jobLogs, setJobLogs] = useState([]);
  const [editingModelId, setEditingModelId] = useState("");

  const [modelForm, setModelForm] = useState({
    name: "",
    version: "v1",
    status: "READY",
    accuracy: "0.95",
    filePath: "minio/models/model.bin"
  });

  const [datasetPath, setDatasetPath] = useState("datasets/train-v1");
  const [modelId, setModelId] = useState("");
  const [modelType, setModelType] = useState("CNN");

  const [page, setPage] = useState(0);
  const [size, setSize] = useState(10);
  const [minAccuracy, setMinAccuracy] = useState("");

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const modelOptions = useMemo(
    () => (models || []).map((m) => ({ id: m.id, name: `${m.name || "Model"} - ${m.id}` })),
    [models]
  );

  useEffect(() => {
    loadAll();
  }, []);

  const loadAll = async () => {
    setLoading(true);
    setError("");
    try {
      const [modelData, trainingData, analyticsData, summaryData, topData, chartDataRes] = await Promise.all([
        modelApi.getAll(),
        trainingApi.getAll(),
        analyticsApi.getAll(page, size, minAccuracy),
        analyticsApi.getSummary(),
        analyticsApi.getTopModels(5),
        analyticsApi.getChartData()
      ]);

      setModels(modelData || []);
      setTrainingJobs(trainingData || []);
      setAnalyticsPage(analyticsData);
      setSummary(summaryData);
      setTopModels(topData || []);
      setChartData(chartDataRes);

      if (!modelId && modelData?.length) {
        setModelId(modelData[0].id);
      }
    } catch (err) {
      setError(err.message || "Không tải được dữ liệu");
    } finally {
      setLoading(false);
    }
  };

  const resetModelForm = () => {
    setEditingModelId("");
    setModelForm({
      name: "",
      version: "v1",
      status: "READY",
      accuracy: "0.95",
      filePath: "minio/models/model.bin"
    });
  };

  const loadAnalyticsPage = async (nextPage = page, nextSize = size, nextMin = minAccuracy) => {
    setLoading(true);
    setError("");
    try {
      const data = await analyticsApi.getAll(nextPage, nextSize, nextMin);
      setAnalyticsPage(data);
      setPage(nextPage);
      setSize(nextSize);
    } catch (err) {
      setError(err.message || "Lỗi tải analytics");
    } finally {
      setLoading(false);
    }
  };

  const handleStartTraining = async (e) => {
    e.preventDefault();
    setError("");
    setLoading(true);

    try {
      await trainingApi.start({ modelId, datasetPath, modelType });
      const data = await trainingApi.getAll();
      setTrainingJobs(data || []);
    } catch (err) {
      setError(err.message || "Không thể bắt đầu training");
    } finally {
      setLoading(false);
    }
  };

  const handleShowLogs = async () => {
    if (!selectedJobId) {
      return;
    }
    setLoading(true);
    setError("");

    try {
      const data = await trainingApi.getLogs(selectedJobId);
      setJobLogs(data?.logs || []);
    } catch (err) {
      setError(err.message || "Không tải được logs");
    } finally {
      setLoading(false);
    }
  };

  const handleStopTraining = async (id) => {
    setLoading(true);
    setError("");
    try {
      await trainingApi.stop(id);
      const data = await trainingApi.getAll();
      setTrainingJobs(data || []);
    } catch (err) {
      setError(err.message || "Không dừng được training");
    } finally {
      setLoading(false);
    }
  };

  const handleModelFormChange = (field, value) => {
    setModelForm((prev) => ({ ...prev, [field]: value }));
  };

  const handleEditModel = (model) => {
    setEditingModelId(model.id);
    setModelForm({
      name: model.name || "",
      version: model.version || "v1",
      status: model.status || "READY",
      accuracy: String(model.accuracy ?? 0),
      filePath: model.filePath || ""
    });
    window.scrollTo({ top: 0, behavior: "smooth" });
  };

  const handleSaveModel = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError("");

    try {
      const payload = {
        name: modelForm.name.trim(),
        version: modelForm.version.trim(),
        status: modelForm.status,
        accuracy: Number(modelForm.accuracy),
        filePath: modelForm.filePath.trim()
      };

      if (editingModelId) {
        await modelApi.update(editingModelId, payload);
      } else {
        await modelApi.create(payload);
      }

      const modelData = await modelApi.getAll();
      setModels(modelData || []);
      if (!modelId && modelData?.length) {
        setModelId(modelData[0].id);
      }
      resetModelForm();
    } catch (err) {
      setError(err.message || "Không lưu được model");
    } finally {
      setLoading(false);
    }
  };

  const handleDeleteModel = async (id) => {
    const shouldDelete = window.confirm("Xóa model này?");
    if (!shouldDelete) {
      return;
    }

    setLoading(true);
    setError("");
    try {
      await modelApi.remove(id);
      const modelData = await modelApi.getAll();
      setModels(modelData || []);

      if (editingModelId === id) {
        resetModelForm();
      }

      if (modelId === id) {
        setModelId(modelData?.[0]?.id || "");
      }
    } catch (err) {
      setError(err.message || "Không xóa được model");
    } finally {
      setLoading(false);
    }
  };

  const logout = () => {
    clearAuth();
    window.location.href = "/login";
  };

  return (
    <div className="dashboard-shell">
      <div className="dashboard-glow dashboard-glow-a" />
      <div className="dashboard-glow dashboard-glow-b" />

      <header className="topbar">
        <div>
          <p className="chip">ADMIN CONTROL PANEL</p>
          <h1>AI Proctoring Dashboard</h1>
        </div>
        <div className="topbar-right">
          <span className="mono">{auth?.username || "admin"}</span>
          <button className="btn-ghost" onClick={logout}>
            Đăng xuất
          </button>
        </div>
      </header>

      {error ? <div className="error-banner">{error}</div> : null}

      <section className="grid-3">
        <div className="card stat-card">
          <p>Tổng model đã train</p>
          <h2>{summary?.totalModelsTrained ?? 0}</h2>
        </div>
        <div className="card stat-card">
          <p>Average accuracy</p>
          <h2>{summary?.averageAccuracy?.toFixed?.(4) ?? "0.0000"}</h2>
        </div>
        <div className="card stat-card">
          <p>Best model accuracy</p>
          <h2>{summary?.bestModelAccuracy?.toFixed?.(4) ?? "N/A"}</h2>
        </div>
      </section>

      <section className="grid-2">
        <div className="card">
          <div className="table-header">
            <h3>{editingModelId ? "Cập nhật Model" : "Tạo Model mới"}</h3>
            {editingModelId ? (
              <button className="btn-ghost" onClick={resetModelForm}>
                Hủy sửa
              </button>
            ) : null}
          </div>

          <form className="form-grid" onSubmit={handleSaveModel}>
            <label>Tên model</label>
            <input
              value={modelForm.name}
              onChange={(e) => handleModelFormChange("name", e.target.value)}
              placeholder="ProctorNet"
              required
            />

            <label>Version</label>
            <input
              value={modelForm.version}
              onChange={(e) => handleModelFormChange("version", e.target.value)}
              placeholder="v1"
              required
            />

            <label>Trạng thái</label>
            <select value={modelForm.status} onChange={(e) => handleModelFormChange("status", e.target.value)}>
              <option value="TRAINING">TRAINING</option>
              <option value="READY">READY</option>
              <option value="FAILED">FAILED</option>
            </select>

            <label>Accuracy</label>
            <input
              type="number"
              step="0.0001"
              min="0"
              max="1"
              value={modelForm.accuracy}
              onChange={(e) => handleModelFormChange("accuracy", e.target.value)}
              required
            />

            <label>File path</label>
            <input
              value={modelForm.filePath}
              onChange={(e) => handleModelFormChange("filePath", e.target.value)}
              placeholder="minio/models/proctornet-v1.bin"
              required
            />

            <button disabled={loading} type="submit">
              {editingModelId ? "Cập nhật model" : "Tạo model"}
            </button>
          </form>
        </div>

        <div className="card">
          <h3>Model inventory</h3>
          <p className="section-note">Quản lý metadata model phục vụ training và analytics.</p>
          <div className="inline-stats">
            <span>Tổng model: {models.length}</span>
            <span>Model đang chọn: {modelId || "Chưa chọn"}</span>
          </div>
        </div>
      </section>

      <section className="grid-2">
        <div className="card">
          <h3>Khởi tạo Training</h3>
          <form className="form-grid" onSubmit={handleStartTraining}>
            <label>Model ID</label>
            <select value={modelId} onChange={(e) => setModelId(e.target.value)} required>
              {modelOptions.length ? (
                modelOptions.map((m) => (
                  <option key={m.id} value={m.id}>
                    {m.name}
                  </option>
                ))
              ) : (
                <option value="">Không có model</option>
              )}
            </select>

            <label>Dataset Path</label>
            <input value={datasetPath} onChange={(e) => setDatasetPath(e.target.value)} required />

            <label>Model Type</label>
            <select value={modelType} onChange={(e) => setModelType(e.target.value)}>
              <option value="CNN">CNN</option>
              <option value="YOLO">YOLO</option>
              <option value="RNN">RNN</option>
            </select>

            <button disabled={loading || !modelId}>Start training</button>
          </form>
        </div>

        <div className="card">
          <h3>Training Logs</h3>
          <div className="inline-group">
            <select value={selectedJobId} onChange={(e) => setSelectedJobId(e.target.value)}>
              <option value="">Chọn training job</option>
              {(trainingJobs || []).map((j) => (
                <option key={j.id} value={j.id}>
                  {j.id} - {j.status}
                </option>
              ))}
            </select>
            <button onClick={handleShowLogs} disabled={!selectedJobId || loading}>
              Tải logs
            </button>
          </div>
          <pre className="logs-panel">{jobLogs.length ? jobLogs.join("\n") : "Chưa có logs"}</pre>
        </div>
      </section>

      <section className="card">
        <div className="table-header">
          <h3>Training Jobs</h3>
          <button onClick={loadAll} disabled={loading}>
            Làm mới
          </button>
        </div>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Model</th>
                <th>Status</th>
                <th>Progress</th>
                <th>Accuracy</th>
                <th>Loss</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              {(trainingJobs || []).map((job) => (
                <tr key={job.id}>
                  <td className="mono tiny">{job.id}</td>
                  <td className="mono tiny">{job.modelId}</td>
                  <td>{job.status}</td>
                  <td>{job.progress}%</td>
                  <td>{job.accuracy ?? "-"}</td>
                  <td>{job.loss ?? "-"}</td>
                  <td>
                    <button
                      className="btn-small"
                      onClick={() => handleStopTraining(job.id)}
                      disabled={job.status === "COMPLETED" || job.status === "FAILED"}
                    >
                      Stop
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>

      <section className="card">
        <div className="table-header">
          <h3>Danh sách Models</h3>
          <button onClick={loadAll} disabled={loading}>
            Làm mới
          </button>
        </div>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Name</th>
                <th>Version</th>
                <th>Status</th>
                <th>Accuracy</th>
                <th>File Path</th>
                <th>Created</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              {(models || []).map((model) => (
                <tr key={model.id}>
                  <td className="mono tiny">{model.id}</td>
                  <td>{model.name}</td>
                  <td>{model.version}</td>
                  <td>{model.status}</td>
                  <td>{model.accuracy}</td>
                  <td className="mono tiny">{model.filePath}</td>
                  <td>{model.createdAt ? new Date(model.createdAt).toLocaleString() : "-"}</td>
                  <td>
                    <div className="action-group">
                      <button className="btn-small" onClick={() => handleEditModel(model)}>
                        Sửa
                      </button>
                      <button className="btn-small btn-danger" onClick={() => handleDeleteModel(model.id)}>
                        Xóa
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>

      <section className="card">
        <h3>Analytics</h3>
        <div className="inline-group">
          <label>Min accuracy</label>
          <input
            value={minAccuracy}
            onChange={(e) => setMinAccuracy(e.target.value)}
            placeholder="0.8"
            style={{ width: 100 }}
          />
          <button onClick={() => loadAnalyticsPage(0, size, minAccuracy)}>Áp dụng lọc</button>
        </div>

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
              {(analyticsPage?.content || []).map((item) => (
                <tr key={item.id}>
                  <td className="mono tiny">{item.modelId}</td>
                  <td>{item.accuracy}</td>
                  <td>{item.precision}</td>
                  <td>{item.recall}</td>
                  <td>{item.loss}</td>
                  <td>{item.createdAt ? new Date(item.createdAt).toLocaleString() : "-"}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>

        <div className="inline-group">
          <button disabled={page <= 0} onClick={() => loadAnalyticsPage(page - 1, size, minAccuracy)}>
            Prev
          </button>
          <span>
            Page {page + 1}/{Math.max(analyticsPage?.totalPages || 1, 1)}
          </span>
          <button
            disabled={page + 1 >= (analyticsPage?.totalPages || 1)}
            onClick={() => loadAnalyticsPage(page + 1, size, minAccuracy)}
          >
            Next
          </button>
        </div>
      </section>

      <section className="grid-2">
        <div className="card">
          <h3>Top Models</h3>
          <ul className="rank-list">
            {topModels.map((m, idx) => (
              <li key={m.id}>
                <span>#{idx + 1}</span>
                <span className="mono tiny">{m.modelId}</span>
                <strong>{m.accuracy}</strong>
              </li>
            ))}
          </ul>
        </div>

        <div className="card">
          <h3>Chart Data (Preview)</h3>
          <pre className="logs-panel small">{JSON.stringify(chartData, null, 2)}</pre>
        </div>
      </section>
    </div>
  );
}
