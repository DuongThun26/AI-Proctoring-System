import { useEffect, useState } from "react";
import { modelApi } from "../services/api";

export default function ModelsPage() {
  const [models, setModels] = useState([]);
  const [editingModelId, setEditingModelId] = useState("");
  const [modelForm, setModelForm] = useState({
    name: "",
    version: "v1",
    status: "READY",
    accuracy: "0.95",
    filePath: "minio/models/model.bin",
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    loadModels();
  }, []);

  const loadModels = async () => {
    setLoading(true);
    setError("");
    try {
      const data = await modelApi.getAll();
      setModels(data || []);
    } catch (err) {
      setError(err.message || "Không tải được danh sách model");
    } finally {
      setLoading(false);
    }
  };

  const resetForm = () => {
    setEditingModelId("");
    setModelForm({
      name: "",
      version: "v1",
      status: "READY",
      accuracy: "0.95",
      filePath: "minio/models/model.bin",
    });
  };

  const handleChange = (field, value) => {
    setModelForm((prev) => ({ ...prev, [field]: value }));
  };

  const handleEdit = (model) => {
    setEditingModelId(model.id);
    setModelForm({
      name: model.name || "",
      version: model.version || "v1",
      status: model.status || "READY",
      accuracy: String(model.accuracy ?? 0),
      filePath: model.filePath || "",
    });
    window.scrollTo({ top: 0, behavior: "smooth" });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError("");
    try {
      const payload = {
        name: modelForm.name.trim(),
        version: modelForm.version.trim(),
        status: modelForm.status,
        accuracy: Number(modelForm.accuracy),
        filePath: modelForm.filePath.trim(),
      };
      if (editingModelId) {
        await modelApi.update(editingModelId, payload);
      } else {
        await modelApi.create(payload);
      }
      await loadModels();
      resetForm();
    } catch (err) {
      setError(err.message || "Không lưu được model");
    } finally {
      setLoading(false);
    }
  };

  const handleDelete = async (id) => {
    if (!window.confirm("Xóa model này?")) return;
    setLoading(true);
    setError("");
    try {
      await modelApi.remove(id);
      await loadModels();
      if (editingModelId === id) resetForm();
    } catch (err) {
      setError(err.message || "Không xóa được model");
    } finally {
      setLoading(false);
    }
  };

  const countByStatus = (status) => models.filter((m) => m.status === status).length;

  return (
    <div>
      <div className="page-header">
        <p className="chip">QUẢN LÝ</p>
        <h2>Models</h2>
        <p className="page-subtitle">Tạo, cập nhật và xóa model AI</p>
      </div>

      {error && <div className="error-banner" style={{ marginBottom: 14 }}>{error}</div>}

      <div className="grid-2" style={{ marginBottom: 14 }}>
        <div className="card">
          <div className="table-header">
            <h3>{editingModelId ? "Cập nhật Model" : "Tạo Model mới"}</h3>
            {editingModelId && (
              <button className="btn-ghost" onClick={resetForm}>
                Hủy
              </button>
            )}
          </div>
          <form className="form-grid" onSubmit={handleSubmit}>
            <label>Tên model</label>
            <input
              value={modelForm.name}
              onChange={(e) => handleChange("name", e.target.value)}
              placeholder="ProctorNet"
              required
            />

            <label>Version</label>
            <input
              value={modelForm.version}
              onChange={(e) => handleChange("version", e.target.value)}
              placeholder="v1"
              required
            />

            <label>Trạng thái</label>
            <select
              value={modelForm.status}
              onChange={(e) => handleChange("status", e.target.value)}
            >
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
              onChange={(e) => handleChange("accuracy", e.target.value)}
              required
            />

            <label>File path</label>
            <input
              value={modelForm.filePath}
              onChange={(e) => handleChange("filePath", e.target.value)}
              placeholder="minio/models/model.bin"
              required
            />

            <button disabled={loading} type="submit">
              {editingModelId ? "Cập nhật model" : "Tạo model"}
            </button>
          </form>
        </div>

        <div className="card">
          <h3>Thống kê</h3>
          <div className="key-value-list" style={{ marginTop: 12 }}>
            <div className="key-value-row">
              <span>Tổng model</span>
              <strong>{models.length}</strong>
            </div>
            <div className="key-value-row">
              <span>
                <span className="status-badge status-ready">READY</span>
              </span>
              <strong>{countByStatus("READY")}</strong>
            </div>
            <div className="key-value-row">
              <span>
                <span className="status-badge status-training">TRAINING</span>
              </span>
              <strong>{countByStatus("TRAINING")}</strong>
            </div>
            <div className="key-value-row">
              <span>
                <span className="status-badge status-failed">FAILED</span>
              </span>
              <strong>{countByStatus("FAILED")}</strong>
            </div>
          </div>
        </div>
      </div>

      <div className="card">
        <div className="table-header">
          <h3>Danh sách Models</h3>
          <button onClick={loadModels} disabled={loading}>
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
              {models.length ? (
                models.map((model) => (
                  <tr key={model.id}>
                    <td className="mono tiny">{model.id}</td>
                    <td>{model.name}</td>
                    <td>{model.version}</td>
                    <td>
                      <span className={`status-badge status-${model.status?.toLowerCase()}`}>
                        {model.status}
                      </span>
                    </td>
                    <td>{model.accuracy}</td>
                    <td className="mono tiny">{model.filePath}</td>
                    <td>
                      {model.createdAt
                        ? new Date(model.createdAt).toLocaleString()
                        : "—"}
                    </td>
                    <td>
                      <div className="action-group">
                        <button className="btn-small" onClick={() => handleEdit(model)}>
                          Sửa
                        </button>
                        <button
                          className="btn-small btn-danger"
                          onClick={() => handleDelete(model.id)}
                        >
                          Xóa
                        </button>
                      </div>
                    </td>
                  </tr>
                ))
              ) : (
                <tr>
                  <td colSpan={8} style={{ color: "var(--muted)", textAlign: "center" }}>
                    Chưa có model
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
