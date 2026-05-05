"""trainer-runtime – Phase 3: Huấn luyện mô hình nhận dạng hành vi gian lận.

Bài toán 2: Phân loại hành vi gian lận trong phòng thi
  - NORMAL       : Hành vi bình thường
  - LOOKING_AWAY : Nhìn ra xung quanh
  - PHONE_USAGE  : Sử dụng điện thoại
  - TALKING      : Nói chuyện

Model pipeline: StandardScaler → RandomForestClassifier
"""
from __future__ import annotations

import base64
import io
from typing import Optional

import joblib
import numpy as np
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field
from sklearn.ensemble import RandomForestClassifier
from sklearn.linear_model import LogisticRegression
from sklearn.metrics import accuracy_score, f1_score, log_loss, precision_score, recall_score
from sklearn.model_selection import train_test_split
from sklearn.pipeline import Pipeline
from sklearn.preprocessing import StandardScaler

from .behaviors import BEHAVIOR_CLASSES, FEATURE_NAMES, N_FEATURES
from .dataset import generate_behavior_dataset

app = FastAPI(title="trainer-runtime", version="0.3.0")


# ── Schemas ───────────────────────────────────────────────────────────────────

class TrainRequest(BaseModel):
    trainingJobId: str
    datasetPath: str
    modelType: str
    epochs: Optional[int] = 10
    batchSize: Optional[int] = 16
    learningRate: Optional[float] = 0.001
    trainSplit: float = Field(default=0.8, ge=0.5, le=0.95)
    configJson: Optional[str] = None


class TrainResponse(BaseModel):
    accuracy: float
    precision: float
    recall: float
    f1Score: float
    loss: float
    artifactBase64: str
    classLabels: list[str]


class PredictRequest(BaseModel):
    """Yêu cầu suy luận trên artifact đã huấn luyện.

    features: danh sách các vector đặc trưng (mỗi phần tử là 1 frame/sample),
              mỗi vector có đúng N_FEATURES = 19 chiều.
    artifactBase64: model artifact được mã hoá base64 (trả về từ /train).
    """
    artifactBase64: str
    features: list[list[float]]


class PredictResponse(BaseModel):
    predictions: list[str]           # Tên nhãn hành vi cho từng sample
    probabilities: list[list[float]] # Xác suất từng lớp (4 giá trị / sample)
    classLabels: list[str]           # Thứ tự nhãn tương ứng cột probabilities


# ── Endpoints ─────────────────────────────────────────────────────────────────

@app.get("/health")
def health() -> dict[str, str]:
    return {"status": "ok", "version": "0.3.0"}


@app.post("/train", response_model=TrainResponse)
def train_model(request: TrainRequest) -> TrainResponse:
    """Huấn luyện mô hình phân loại hành vi gian lận.

    Nếu modelType == BEHAVIOR_CLASSIFICATION: sử dụng dataset hành vi tổng hợp
    với 19 đặc trưng thực tế (head pose, eye, gaze, hand, mouth, motion, phone).
    Các loại khác dùng pipeline chung.
    """
    random_state = abs(hash(request.trainingJobId)) % 100000
    n_estimators = max(50, (request.epochs or 10) * 10)

    is_behavior = request.modelType.upper() == "BEHAVIOR_CLASSIFICATION"

    if is_behavior:
        # ── Dataset hành vi tổng hợp với phân phối đặc trưng thực tế ──────
        n_per_class = max(200, (request.batchSize or 16) * 25)
        X, y = generate_behavior_dataset(
            n_samples_per_class=n_per_class,
            random_state=random_state,
        )
        class_labels = BEHAVIOR_CLASSES
    else:
        # ── Fallback cho các loại model khác (YOLO, PERSON_DETECTION…) ───
        from sklearn.datasets import make_classification  # noqa: PLC0415
        X, y = make_classification(
            n_samples=1200,
            n_features=32,
            n_informative=18,
            n_redundant=6,
            n_classes=3,
            random_state=random_state,
        )
        class_labels = [f"class_{i}" for i in range(3)]

    X_train, X_test, y_train, y_test = train_test_split(
        X,
        y,
        test_size=(1.0 - request.trainSplit),
        random_state=random_state,
        stratify=y,
    )

    # ── Pipeline: StandardScaler + RandomForestClassifier ─────────────────
    pipeline = Pipeline([
        ("scaler", StandardScaler()),
        ("clf", RandomForestClassifier(
            n_estimators=n_estimators,
            max_depth=15,
            min_samples_split=4,
            class_weight="balanced",
            random_state=random_state,
            n_jobs=-1,
        )),
    ])
    pipeline.fit(X_train, y_train)

    y_pred = pipeline.predict(X_test)
    y_prob = pipeline.predict_proba(X_test)
    classes_in_model = list(pipeline.classes_)

    accuracy = float(accuracy_score(y_test, y_pred))
    precision = float(precision_score(y_test, y_pred, average="weighted", zero_division=0))
    recall = float(recall_score(y_test, y_pred, average="weighted", zero_division=0))
    f1 = float(f1_score(y_test, y_pred, average="weighted", zero_division=0))
    loss = float(log_loss(y_test, y_prob, labels=classes_in_model))

    # ── Đóng gói artifact ─────────────────────────────────────────────────
    buffer = io.BytesIO()
    joblib.dump(
        {
            "pipeline": pipeline,
            "classLabels": class_labels,
            "featureNames": FEATURE_NAMES if is_behavior else None,
            "metadata": {
                "trainingJobId": request.trainingJobId,
                "modelType": request.modelType,
                "datasetPath": request.datasetPath,
                "epochs": request.epochs,
                "batchSize": request.batchSize,
                "learningRate": request.learningRate,
                "trainSplit": request.trainSplit,
            },
        },
        buffer,
    )
    artifact_b64 = base64.b64encode(buffer.getvalue()).decode("utf-8")

    return TrainResponse(
        accuracy=round(accuracy, 4),
        precision=round(precision, 4),
        recall=round(recall, 4),
        f1Score=round(f1, 4),
        loss=round(loss, 4),
        artifactBase64=artifact_b64,
        classLabels=class_labels,
    )


@app.post("/predict", response_model=PredictResponse)
def predict(request: PredictRequest) -> PredictResponse:
    """Suy luận hành vi từ vector đặc trưng đã trích xuất.

    Gửi artifact (base64) từ lần huấn luyện gần nhất cùng danh sách feature vectors.
    Mỗi feature vector tương ứng với 1 frame video (19 đặc trưng theo FEATURE_NAMES).
    """
    if not request.features:
        raise HTTPException(status_code=400, detail="features list is empty")

    # Giải mã artifact
    try:
        artifact_bytes = base64.b64decode(request.artifactBase64)
        artifact = joblib.load(io.BytesIO(artifact_bytes))
    except Exception as exc:
        raise HTTPException(status_code=400, detail=f"Invalid artifact: {exc}") from exc

    pipeline: Pipeline = artifact.get("pipeline")
    class_labels: list[str] = artifact.get("classLabels", BEHAVIOR_CLASSES)

    if pipeline is None:
        raise HTTPException(status_code=400, detail="Artifact does not contain a pipeline")

    X = np.array(request.features, dtype=np.float32)
    if X.ndim != 2:
        raise HTTPException(status_code=400, detail="features must be a 2-D list")

    y_pred_idx = pipeline.predict(X)
    y_prob = pipeline.predict_proba(X).tolist()

    predictions = [class_labels[int(i)] for i in y_pred_idx]

    return PredictResponse(
        predictions=predictions,
        probabilities=y_prob,
        classLabels=class_labels,
    )
