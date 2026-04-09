import { useEffect, useMemo, useState } from "react";
import { modelApi, trainingApi } from "../services/api";

export default function TrainingPage() {
  const [trainingJobs, setTrainingJobs] = useState([]);
  const [models, setModels] = useState([]);
  const [selectedJobId, setSelectedJobId] = useState("");
  const [jobLogs, setJobLogs] = useState([]);
  const [datasetPath, setDatasetPath] = useState("datasets/train-v1");
  const [modelId, setModelId] = useState("");
  const [modelType, setModelType] = useState("CNN");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const modelOptions = useMemo(
    () => (models || []).map((m) => ({ id: m.id, name: `${m.name || "Model"} — ${m.id}` })),
    [models]
  );

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    setLoading(true);
    setError("");
    try {
      const [trainingData, modelData] = await Promise.all([
        trainingApi.getAll(),
        modelApi.getAll(),
      ]);
      setTrainingJobs(trainingData || []);
      setModels(modelData || []);
      if (!modelId && modelData?.length) {
        setModelId(modelData[0].id);
      }
    } catch (err) {
      setError(err.message || "Không tải được dữ liệu");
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
    if (!selectedJobId) return;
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

  const handleStop = async (id) => {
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

  const runningCount = trainingJobs.filter((j) => j.status === "RUNNING").length;
  const completedCount = trainingJobs.filter((j) => j.status === "COMPLETED").length;

  return (
    <div>
      <div className="page-header">
        <p className="chip">QUẢN LÝ</p>
        <h2>Training</h2>
        <p className="page-subtitle">Khởi tạo và giám sát quá trình training model</p>
      </div>

      {error && <div className="error-banner" style={{ marginBottom: 14 }}>{error}</div>}

      <div className="grid-3" style={{ marginBottom: 14 }}>
        <div className="card stat-card">
          <p>Tổng jobs</p>
          <h2>{trainingJobs.length}</h2>
        </div>
        <div className="card stat-card">
          <p>Đang chạy</p>
          <h2>{runningCount}</h2>
        </div>
        <div className="card stat-card">
          <p>Hoàn thành</p>
          <h2>{completedCount}</h2>
        </div>
      </div>

      <div className="grid-2" style={{ marginBottom: 14 }}>
        <div className="card">
          <h3>Khởi tạo Training</h3>
          <form className="form-grid" onSubmit={handleStartTraining}>
            <label>Model</label>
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
            <input
              value={datasetPath}
              onChange={(e) => setDatasetPath(e.target.value)}
              required
            />

            <label>Model Type</label>
            <select value={modelType} onChange={(e) => setModelType(e.target.value)}>
              <option value="CNN">CNN</option>
              <option value="YOLO">YOLO</option>
              <option value="RNN">RNN</option>
            </select>

            <button disabled={loading || !modelId}>Start Training</button>
          </form>
        </div>

        <div className="card">
          <h3>Training Logs</h3>
          <div className="inline-group">
            <select
              value={selectedJobId}
              onChange={(e) => setSelectedJobId(e.target.value)}
              style={{ flex: 1 }}
            >
              <option value="">Chọn training job</option>
              {trainingJobs.map((j) => (
                <option key={j.id} value={j.id}>
                  {j.id} — {j.status}
                </option>
              ))}
            </select>
            <button onClick={handleShowLogs} disabled={!selectedJobId || loading}>
              Tải logs
            </button>
          </div>
          <pre className="logs-panel">
            {jobLogs.length ? jobLogs.join("\n") : "Chưa có logs"}
          </pre>
        </div>
      </div>

      <div className="card">
        <div className="table-header">
          <h3>Danh sách Training Jobs</h3>
          <button onClick={loadData} disabled={loading}>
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
              {trainingJobs.length ? (
                trainingJobs.map((job) => (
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
                    <td>{job.loss ?? "—"}</td>
                    <td>
                      <button
                        className="btn-small"
                        onClick={() => handleStop(job.id)}
                        disabled={job.status === "COMPLETED" || job.status === "FAILED"}
                      >
                        Stop
                      </button>
                    </td>
                  </tr>
                ))
              ) : (
                <tr>
                  <td colSpan={7} style={{ color: "var(--muted)", textAlign: "center" }}>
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
