import { useEffect, useMemo, useState } from "react";
import { Link, useLocation, useNavigate, useParams } from "react-router-dom";
import { modelApi } from "../services/api";

const DEFAULT_FORM = {
  name: "",
  version: "v1",
  status: "READY",
  accuracy: "0.95",
  filePath: "minio/models/model.bin",
};

const STATUS_OPTIONS = ["TRAINING", "READY", "FAILED"];

function toFormState(model) {
  return {
    name: model?.name || "",
    version: model?.version || "v1",
    status: model?.status || "READY",
    accuracy: String(model?.accuracy ?? 0),
    filePath: model?.filePath || "",
  };
}

function formatDateTime(value) {
  if (!value) return "—";
  return new Date(value).toLocaleString("vi-VN");
}

function formatAccuracy(value) {
  if (value === null || value === undefined || Number.isNaN(Number(value))) return "—";
  return Number(value).toFixed(4);
}

function getAccuracyLevel(value) {
  const accuracy = Number(value);
  if (Number.isNaN(accuracy)) return "Chưa đánh giá";
  if (accuracy >= 0.95) return "Rất tốt";
  if (accuracy >= 0.9) return "Tốt";
  if (accuracy >= 0.8) return "Đạt yêu cầu";
  return "Cần cải thiện";
}

function getModelInsight(model) {
  const accuracy = Number(model?.accuracy);
  if (model?.status === "TRAINING") {
    return {
      title: "Đang trong quá trình huấn luyện",
      description: "Model này chưa sẵn sàng để đưa vào vận hành. Cần chờ tiến trình training hoàn tất rồi đánh giá lại accuracy.",
    };
  }
  if (model?.status === "FAILED") {
    return {
      title: "Huấn luyện thất bại",
      description: "Nên kiểm tra lại dữ liệu đầu vào, pipeline huấn luyện hoặc đường dẫn artifact trước khi chạy lại phiên bản mới.",
    };
  }
  if (!Number.isNaN(accuracy) && accuracy >= 0.95) {
    return {
      title: "Model sẵn sàng triển khai",
      description: "Accuracy đang ở mức cao. Có thể ưu tiên dùng model này cho môi trường kiểm thử hoặc vận hành nếu các chỉ số khác cũng ổn định.",
    };
  }
  if (!Number.isNaN(accuracy) && accuracy >= 0.8) {
    return {
      title: "Model dùng được nhưng nên theo dõi thêm",
      description: "Model đã đạt ngưỡng tối thiểu, tuy nhiên vẫn nên theo dõi thêm dữ liệu thực tế hoặc huấn luyện thêm để tăng độ tin cậy.",
    };
  }
  return {
    title: "Model cần tối ưu thêm",
    description: "Accuracy hiện còn thấp. Nên cân nhắc huấn luyện lại hoặc cập nhật dữ liệu để cải thiện chất lượng nhận diện.",
  };
}

function buildPayload(form) {
  return {
    name: form.name.trim(),
    version: form.version.trim(),
    status: form.status,
    accuracy: Number(form.accuracy),
    filePath: form.filePath.trim(),
  };
}

function ModelForm({
  form,
  title,
  submitLabel,
  loading,
  onChange,
  onSubmit,
  onCancel,
}) {
  return (
    <div className="card model-form-card">
      <div className="table-header">
        <div>
          <p className="chip">MODEL FORM</p>
          <h3>{title}</h3>
        </div>
        <button className="btn-ghost" type="button" onClick={onCancel}>
          Quay lại
        </button>
      </div>

      <form className="form-grid model-form-grid" onSubmit={onSubmit}>
        <label>Tên model</label>
        <input
          value={form.name}
          onChange={(e) => onChange("name", e.target.value)}
          placeholder="ProctorNet"
          required
        />

        <label>Version</label>
        <input
          value={form.version}
          onChange={(e) => onChange("version", e.target.value)}
          placeholder="v1"
          required
        />

        <label>Trạng thái</label>
        <select value={form.status} onChange={(e) => onChange("status", e.target.value)}>
          {STATUS_OPTIONS.map((status) => (
            <option key={status} value={status}>
              {status}
            </option>
          ))}
        </select>

        <label>Accuracy</label>
        <input
          type="number"
          step="0.0001"
          min="0"
          max="1"
          value={form.accuracy}
          onChange={(e) => onChange("accuracy", e.target.value)}
          required
        />

        <label>File path</label>
        <input
          value={form.filePath}
          onChange={(e) => onChange("filePath", e.target.value)}
          placeholder="minio/models/model.bin"
          required
        />

        <div className="model-form-actions">
          <button disabled={loading} type="submit">
            {submitLabel}
          </button>
        </div>
      </form>
    </div>
  );
}

export default function ModelsPage({ mode = "list" }) {
  const navigate = useNavigate();
  const location = useLocation();
  const { modelId } = useParams();
  const [models, setModels] = useState([]);
  const [selectedModel, setSelectedModel] = useState(null);
  const [modelForm, setModelForm] = useState(DEFAULT_FORM);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [successMessage, setSuccessMessage] = useState("");
  const [searchTerm, setSearchTerm] = useState("");
  const [filterStatus, setFilterStatus] = useState("ALL");
  const [currentPage, setCurrentPage] = useState(1);
  const itemsPerPage = 8;
  const isListMode = mode === "list";
  const isCreateMode = mode === "create";
  const isEditMode = mode === "edit";
  const isDetailMode = mode === "detail";

  useEffect(() => {
    if (isListMode) {
      loadModels();
    }
  }, [isListMode]);

  useEffect(() => {
    if (!isListMode || !location.state?.successMessage) {
      return;
    }

    setSuccessMessage(location.state.successMessage);
    navigate(location.pathname, { replace: true, state: {} });
  }, [isListMode, location.pathname, location.state, navigate]);

  useEffect(() => {
    if (isCreateMode) {
      setSelectedModel(null);
      setModelForm(DEFAULT_FORM);
    }
  }, [isCreateMode]);

  useEffect(() => {
    if (!modelId || (!isDetailMode && !isEditMode)) {
      return;
    }

    const loadModel = async () => {
      setLoading(true);
      setError("");
      try {
        const data = await modelApi.getById(modelId);
        setSelectedModel(data || null);
        if (isEditMode) {
          setModelForm(toFormState(data));
        }
      } catch (err) {
        setError(err.message || "Không tải được thông tin model");
      } finally {
        setLoading(false);
      }
    };

    loadModel();
  }, [isDetailMode, isEditMode, modelId]);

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

  const handleChange = (field, value) => {
    setModelForm((prev) => ({ ...prev, [field]: value }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError("");
    try {
      const payload = buildPayload(modelForm);
      if (isEditMode && modelId) {
        await modelApi.update(modelId, payload);
        navigate("/models", {
          state: { successMessage: "Cập nhật model thành công." },
        });
      } else {
        await modelApi.create(payload);
        navigate("/models", {
          state: { successMessage: "Tạo model thành công." },
        });
      }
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
      setModels((prev) => prev.filter((model) => model.id !== id));
      if (modelId === id) {
        navigate("/models");
      }
    } catch (err) {
      setError(err.message || "Không xóa được model");
    } finally {
      setLoading(false);
    }
  };

  const countByStatus = (status) => models.filter((m) => m.status === status).length;

  const filteredModels = useMemo(
    () => models.filter((model) => {
      const name = String(model.name || "").toLowerCase();
      const version = String(model.version || "").toLowerCase();
      const keyword = searchTerm.toLowerCase();
      const matchesSearch = searchTerm === "" || name.includes(keyword) || version.includes(keyword);
      const matchesStatus = filterStatus === "ALL" || model.status === filterStatus;
      return matchesSearch && matchesStatus;
    }),
    [filterStatus, models, searchTerm]
  );

  useEffect(() => {
    setCurrentPage(1);
  }, [searchTerm, filterStatus]);

  const totalPages = Math.max(1, Math.ceil(filteredModels.length / itemsPerPage));
  const modelsToDisplay = filteredModels.slice(
    (currentPage - 1) * itemsPerPage,
    currentPage * itemsPerPage
  );

  if (isCreateMode) {
    return (
      <div className="model-form-page">
        <div className="page-header">
          <p className="chip">QUẢN LÝ</p>
          <h2>Tạo mới mô hình</h2>
          <p className="page-subtitle">Nhập thông tin để tạo model mới trong hệ thống.</p>
        </div>

        {error && <div className="error-banner" style={{ marginBottom: 14 }}>{error}</div>}

        <div className="model-form-page-center">
          <ModelForm
            form={modelForm}
            title="Tạo Model mới"
            submitLabel="Tạo model"
            loading={loading}
            onChange={handleChange}
            onSubmit={handleSubmit}
            onCancel={() => navigate("/models")}
          />
        </div>
      </div>
    );
  }

  if (isEditMode) {
    return (
      <div className="model-form-page">
        <div className="page-header">
          <p className="chip">QUẢN LÝ</p>
          <h2>Cập nhật mô hình</h2>
          <p className="page-subtitle">Chỉnh sửa thông tin model rồi lưu lại thay đổi.</p>
        </div>

        {error && <div className="error-banner" style={{ marginBottom: 14 }}>{error}</div>}
        {loading && !selectedModel ? <div className="card">Đang tải dữ liệu model...</div> : null}

        {!loading && selectedModel ? (
          <div className="model-form-page-center">
            <ModelForm
              form={modelForm}
              title={`Cập nhật ${selectedModel.name}`}
              submitLabel="Cập nhật model"
              loading={loading}
              onChange={handleChange}
              onSubmit={handleSubmit}
              onCancel={() => navigate(`/models/${selectedModel.id}`)}
            />
          </div>
        ) : null}
      </div>
    );
  }

  if (isDetailMode) {
    const insight = getModelInsight(selectedModel);

    return (
      <div>
        <div className="page-header">
          <p className="chip">CHI TIẾT MODEL</p>
          <h2>{selectedModel?.name || "Chi tiết mô hình"}</h2>
          <p className="page-subtitle"></p>
        </div>

        {error && <div className="error-banner" style={{ marginBottom: 14 }}>{error}</div>}
        {loading && !selectedModel ? <div className="card">Đang tải dữ liệu model...</div> : null}

        {!loading && selectedModel ? (
          <div className="model-detail-layout">
            <div className="card model-detail-summary">
              <div className="model-detail-header">
                <div>
                  <p className="chip">MODEL</p>
                  <h3>{selectedModel.name}</h3>
                  <p className="section-note">Version {selectedModel.version}</p>
                </div>
                <span className={`status-badge status-${selectedModel.status?.toLowerCase()}`}>
                  {selectedModel.status}
                </span>
              </div>

              <div className="model-detail-metric-grid">
                <div className="key-value-row">
                  <span>Accuracy</span>
                  <strong>{formatAccuracy(selectedModel.accuracy)}</strong>
                </div>
                <div className="key-value-row">
                  <span>Mức đánh giá</span>
                  <strong>{getAccuracyLevel(selectedModel.accuracy)}</strong>
                </div>
                <div className="key-value-row">
                  <span>Ngày huấn luyện</span>
                  <strong>{formatDateTime(selectedModel.createdAt)}</strong>
                </div>
              </div>

              <div className="model-detail-actions">
                <button type="button" onClick={() => navigate(`/models/${selectedModel.id}/edit`)}>
                  Chỉnh sửa
                </button>
                <button className="btn-ghost" type="button" onClick={() => navigate("/models")}>
                  Quay lại danh sách
                </button>
              </div>
            </div>

            <div className="model-detail-stack">
              <div className="card model-detail-insight-card">
                <p className="chip">NHẬN ĐỊNH</p>
                <h3>{insight.title}</h3>
                <p className="section-note">{insight.description}</p>
              </div>

              <div className="card">
                <h3>Thông tin vận hành</h3>
                <div className="key-value-list model-detail-fields" style={{ marginTop: 12 }}>
                  <div className="key-value-row">
                    <span>Tên model</span>
                    <strong>{selectedModel.name || "—"}</strong>
                  </div>
                  <div className="key-value-row">
                    <span>Version</span>
                    <strong>{selectedModel.version || "—"}</strong>
                  </div>
                  <div className="key-value-row">
                    <span>Trạng thái</span>
                    <strong>{selectedModel.status || "—"}</strong>
                  </div>
                  <div className="key-value-row">
                    <span>Accuracy</span>
                    <strong>{formatAccuracy(selectedModel.accuracy)}</strong>
                  </div>
                  <div className="key-value-row">
                    <span>Ngày huấn luyện</span>
                    <strong>{formatDateTime(selectedModel.createdAt)}</strong>
                  </div>
                </div>
              </div>

              <div className="card">
                <h3>Thông tin kỹ thuật</h3>
                <div className="key-value-list model-detail-fields" style={{ marginTop: 12 }}>
                  <div className="key-value-row">
                    <span>Mã model</span>
                    <strong className="mono model-detail-path">{selectedModel.id || "—"}</strong>
                  </div>
                  <div className="key-value-row model-detail-path-row">
                    <span>File path</span>
                    <strong className="mono model-detail-path">{selectedModel.filePath || "—"}</strong>
                  </div>
                </div>
              </div>
            </div>
          </div>
        ) : null}
      </div>
    );
  }

  return (
    <div>
      <div className="page-header">
        <p className="chip">QUẢN LÝ</p>
        <h2>Models</h2>
        <p className="page-subtitle"></p>
      </div>

      {error && <div className="error-banner" style={{ marginBottom: 14 }}>{error}</div>}
  {successMessage && <div className="success-banner" style={{ marginBottom: 14 }}>{successMessage}</div>}

      <div className="grid-2" style={{ marginBottom: 14 }}>
        <div className="card">
          <p className="chip">DANH SÁCH</p>
          <h3>Quản lý mô hình</h3>
          <p className="section-note" style={{ marginTop: 10 }}>
            Chọn một model để xem chi tiết, hoặc tạo model mới bằng màn hình riêng.
          </p>
          <div className="model-toolbar-actions">
            <button type="button" onClick={() => navigate("/models/new")}>
              Thêm mới mô hình
            </button>
            <button className="btn-ghost" type="button" onClick={loadModels} disabled={loading}>
              Làm mới
            </button>
          </div>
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
          <span className="tiny">{filteredModels.length} mô hình</span>
        </div>
        <div className="model-list-toolbar">
          <input
            type="text"
            placeholder="Tìm kiếm theo tên hoặc version..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            className="model-search-input"
          />
          <select
            value={filterStatus}
            onChange={(e) => setFilterStatus(e.target.value)}
            className="model-status-filter"
          >
            <option value="ALL">Tất cả trạng thái</option>
            {STATUS_OPTIONS.map((status) => (
              <option key={status} value={status}>
                {status}
              </option>
            ))}
          </select>
        </div>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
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
              {modelsToDisplay.length ? (
                modelsToDisplay.map((model) => (
                  <tr key={model.id}>
                    <td>
                      <Link className="model-name-link" to={`/models/${model.id}`}>
                        {model.name}
                      </Link>
                    </td>
                    <td>{model.version}</td>
                    <td>
                      <span className={`status-badge status-${model.status?.toLowerCase()}`}>
                        {model.status}
                      </span>
                    </td>
                    <td>{formatAccuracy(model.accuracy)}</td>
                    <td className="mono tiny">{model.filePath}</td>
                    <td>{formatDateTime(model.createdAt)}</td>
                    <td>
                      <div className="action-group">
                        <button className="btn-small" type="button" onClick={() => navigate(`/models/${model.id}`)}>
                          Chi tiết
                        </button>
                        <button className="btn-small" type="button" onClick={() => navigate(`/models/${model.id}/edit`)}>
                          Sửa
                        </button>
                        <button
                          className="btn-small btn-danger"
                          type="button"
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
                  <td colSpan={7} style={{ color: "var(--muted)", textAlign: "center" }}>
                    {models.length === 0 ? "Chưa có model" : "Không tìm thấy model phù hợp"}
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
        {totalPages > 1 && (
          <div className="pagination">
            <button
              onClick={() => setCurrentPage(currentPage - 1)}
              disabled={currentPage === 1}
              className="btn-small"
              type="button"
            >
              Trước
            </button>
            <span>
              Trang {currentPage} / {totalPages}
            </span>
            <button
              onClick={() => setCurrentPage(currentPage + 1)}
              disabled={currentPage === totalPages}
              className="btn-small"
              type="button"
            >
              Sau
            </button>
          </div>
        )}
      </div>
    </div>
  );
}
