"""Synthetic behavior dataset generator.

Tạo dữ liệu huấn luyện tổng hợp với phân phối đặc trưng thực tế
cho từng hành vi gian lận trong phòng thi.

Khi có dataset thật (ảnh/video), thay thế hàm generate_behavior_dataset()
bằng hàm load từ MinIO hoặc đường dẫn cục bộ.
"""
from __future__ import annotations

import numpy as np

from .behaviors import BEHAVIOR_CLASSES, N_FEATURES


def generate_behavior_dataset(
    n_samples_per_class: int = 400,
    random_state: int = 42,
) -> tuple[np.ndarray, np.ndarray]:
    """Tạo dataset tổng hợp với phân phối đặc trưng phù hợp từng nhãn hành vi.

    Returns
    -------
    X : ndarray, shape (n_samples_per_class * N_CLASSES, N_FEATURES)
    y : ndarray, shape (n_samples_per_class * N_CLASSES,)  – chỉ số nhãn
    """
    rng = np.random.default_rng(random_state)
    X_parts: list[np.ndarray] = []
    y_parts: list[np.ndarray] = []

    for class_idx, behavior in enumerate(BEHAVIOR_CLASSES):
        n = n_samples_per_class
        samples = _generate_class_samples(behavior, n, rng)
        X_parts.append(samples)
        y_parts.append(np.full(n, class_idx, dtype=np.int32))

    X = np.vstack(X_parts)
    y = np.concatenate(y_parts)

    # Xáo trộn ngẫu nhiên
    idx = rng.permutation(len(y))
    return X[idx].astype(np.float32), y[idx]


# ── Bộ tạo đặc trưng cho từng hành vi ────────────────────────────────────────


def _generate_class_samples(behavior: str, n: int, rng: np.random.Generator) -> np.ndarray:
    if behavior == "NORMAL":
        return _normal(n, rng)
    if behavior == "LOOKING_AWAY":
        return _looking_away(n, rng)
    if behavior == "PHONE_USAGE":
        return _phone_usage(n, rng)
    if behavior == "TALKING":
        return _talking(n, rng)
    raise ValueError(f"Unknown behavior: {behavior}")


def _normal(n: int, rng: np.random.Generator) -> np.ndarray:
    """Nhìn bình thường vào màn hình/bài thi.

    Đặc trưng nổi bật: yaw ~0°, pitch ~0°, tay để thấp, miệng gần đóng.
    """
    return np.column_stack([
        rng.normal(0, 5, n),            # head_pitch ~0 (nhìn thẳng)
        rng.normal(0, 7, n),            # head_yaw ~0 (hướng về phía trước)
        rng.normal(0, 3, n),            # head_roll ~0
        rng.normal(0.28, 0.02, n),      # left_eye_aspect_ratio (mắt mở)
        rng.normal(0.28, 0.02, n),      # right_eye_aspect_ratio (mắt mở)
        rng.normal(0.0, 0.05, n),       # gaze_direction_x ~0 (nhìn giữa)
        rng.normal(0.0, 0.05, n),       # gaze_direction_y ~0
        rng.normal(-0.3, 0.05, n),      # left_hand_x (tay trái để thấp)
        rng.normal(-0.8, 0.05, n),      # left_hand_y (thấp trên màn hình)
        rng.normal(0.3, 0.05, n),       # right_hand_x (tay phải để thấp)
        rng.normal(-0.8, 0.05, n),      # right_hand_y
        rng.normal(0.03, 0.01, n),      # mouth_aspect_ratio (miệng khép)
        rng.normal(0.0, 0.02, n),       # nose_tip_x
        rng.normal(-0.1, 0.02, n),      # nose_tip_y
        rng.normal(0.0, 2.0, n),        # shoulder_angle (vai ngang)
        rng.normal(88, 3, n),           # spine_angle (~90° = thẳng lưng)
        rng.normal(0.02, 0.01, n),      # motion_magnitude (thấp)
        rng.normal(0.01, 0.005, n),     # head_movement_speed (thấp)
        rng.normal(0.04, 0.02, n),      # phone_detection_score (thấp)
    ])


def _looking_away(n: int, rng: np.random.Generator) -> np.ndarray:
    """Nhìn ra xung quanh – có thể nhìn bài người khác.

    Đặc trưng nổi bật: |yaw| lớn (>30°), gaze_direction_x lệch mạnh.
    """
    direction = rng.choice([-1, 1], n)  # quay trái hoặc phải
    head_yaw = direction * rng.uniform(30, 65, n)
    gaze_x = direction * rng.uniform(0.3, 0.9, n)
    return np.column_stack([
        rng.normal(0, 8, n),            # head_pitch (biến thiên)
        head_yaw,                        # head_yaw lớn
        rng.normal(0, 5, n),            # head_roll
        rng.normal(0.23, 0.03, n),      # left_eye_aspect_ratio (hơi nheo)
        rng.normal(0.23, 0.03, n),      # right_eye_aspect_ratio
        gaze_x,                          # gaze_direction_x lệch xa
        rng.normal(0.0, 0.1, n),        # gaze_direction_y
        rng.normal(-0.3, 0.08, n),      # left_hand_x
        rng.normal(-0.8, 0.08, n),      # left_hand_y
        rng.normal(0.3, 0.08, n),       # right_hand_x
        rng.normal(-0.8, 0.08, n),      # right_hand_y
        rng.normal(0.03, 0.01, n),      # mouth_aspect_ratio
        rng.normal(0.0, 0.04, n),       # nose_tip_x (lệch theo xoay đầu)
        rng.normal(-0.1, 0.03, n),      # nose_tip_y
        rng.normal(3.0, 3.0, n),        # shoulder_angle (hơi nghiêng)
        rng.normal(83, 5, n),           # spine_angle
        rng.normal(0.07, 0.03, n),      # motion_magnitude (vừa)
        rng.normal(0.05, 0.02, n),      # head_movement_speed (vừa)
        rng.normal(0.05, 0.03, n),      # phone_detection_score (thấp)
    ])


def _phone_usage(n: int, rng: np.random.Generator) -> np.ndarray:
    """Sử dụng điện thoại.

    Đặc trưng nổi bật: pitch âm (cúi đầu), tay nâng lên gần trung tâm,
    phone_detection_score cao, spine_angle thấp (khom người).
    """
    return np.column_stack([
        rng.normal(-22, 6, n),          # head_pitch âm – đang cúi xuống
        rng.normal(0, 10, n),           # head_yaw biến thiên
        rng.normal(0, 5, n),            # head_roll
        rng.normal(0.20, 0.03, n),      # left_eye_aspect_ratio (nhìn xuống – hơi nheo)
        rng.normal(0.20, 0.03, n),      # right_eye_aspect_ratio
        rng.normal(0.0, 0.1, n),        # gaze_direction_x
        rng.normal(-0.35, 0.10, n),     # gaze_direction_y âm (nhìn xuống)
        rng.normal(-0.15, 0.08, n),     # left_hand_x (tay nâng vào giữa)
        rng.normal(0.15, 0.08, n),      # left_hand_y (tay cao)
        rng.normal(0.15, 0.08, n),      # right_hand_x (tay nâng vào giữa)
        rng.normal(0.15, 0.08, n),      # right_hand_y (tay cao)
        rng.normal(0.04, 0.01, n),      # mouth_aspect_ratio
        rng.normal(0.0, 0.03, n),       # nose_tip_x
        rng.normal(-0.18, 0.03, n),     # nose_tip_y (thấp hơn bình thường)
        rng.normal(0.0, 3.0, n),        # shoulder_angle
        rng.normal(68, 7, n),           # spine_angle thấp – khom người về phía trước
        rng.normal(0.05, 0.02, n),      # motion_magnitude
        rng.normal(0.03, 0.01, n),      # head_movement_speed (thấp – đang nhìn chằm chằm)
        rng.normal(0.78, 0.09, n),      # phone_detection_score CAO
    ])


def _talking(n: int, rng: np.random.Generator) -> np.ndarray:
    """Nói chuyện – trao đổi với người khác.

    Đặc trưng nổi bật: mouth_aspect_ratio cao, head_movement_speed cao
    (gật đầu), motion_magnitude cao.
    """
    return np.column_stack([
        rng.normal(2, 5, n),            # head_pitch (biến thiên nhẹ – gật đầu)
        rng.normal(8, 12, n),           # head_yaw hơi lệch (nhìn người khác)
        rng.normal(0, 4, n),            # head_roll
        rng.normal(0.27, 0.02, n),      # left_eye_aspect_ratio
        rng.normal(0.27, 0.02, n),      # right_eye_aspect_ratio
        rng.normal(0.15, 0.10, n),      # gaze_direction_x (hơi lệch)
        rng.normal(0.0, 0.08, n),       # gaze_direction_y
        rng.normal(-0.3, 0.06, n),      # left_hand_x
        rng.normal(-0.55, 0.09, n),     # left_hand_y (tay hơi nâng – cử chỉ)
        rng.normal(0.3, 0.06, n),       # right_hand_x
        rng.normal(-0.55, 0.09, n),     # right_hand_y (tay hơi nâng)
        rng.normal(0.16, 0.04, n),      # mouth_aspect_ratio CAO – miệng mở
        rng.normal(0.0, 0.03, n),       # nose_tip_x
        rng.normal(-0.1, 0.02, n),      # nose_tip_y
        rng.normal(3.0, 3.0, n),        # shoulder_angle
        rng.normal(83, 4, n),           # spine_angle
        rng.normal(0.14, 0.05, n),      # motion_magnitude CAO
        rng.normal(0.09, 0.03, n),      # head_movement_speed CAO (gật/nghiêng đầu)
        rng.normal(0.06, 0.04, n),      # phone_detection_score (thấp)
    ])
