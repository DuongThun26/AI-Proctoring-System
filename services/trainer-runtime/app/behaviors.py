"""Behavior classification constants for cheating detection.

Bài toán: Nhận dạng hành vi gian lận trong phòng thi
"""
from __future__ import annotations

# ── Nhãn hành vi ──────────────────────────────────────────────────────────────
BEHAVIOR_CLASSES: list[str] = [
    "NORMAL",        # Nhìn bình thường vào màn hình/bài thi
    "LOOKING_AWAY",  # Nhìn ra xung quanh (có thể đang nhìn bài người khác)
    "PHONE_USAGE",   # Sử dụng điện thoại
    "TALKING",       # Nói chuyện (trao đổi với người khác)
]

N_CLASSES = len(BEHAVIOR_CLASSES)

# ── Tên các đặc trưng trích xuất từ frame video ───────────────────────────────
FEATURE_NAMES: list[str] = [
    # Góc đầu (head pose) – đơn vị: độ
    "head_pitch",             # Nghiêng đầu lên/xuống (âm = cúi đầu)
    "head_yaw",               # Xoay trái/phải (âm = quay trái, dương = quay phải)
    "head_roll",              # Nghiêng sang trái/phải
    # Mắt (eye landmarks)
    "left_eye_aspect_ratio",  # Tỷ lệ mở mắt trái (EAR)
    "right_eye_aspect_ratio", # Tỷ lệ mở mắt phải (EAR)
    # Hướng nhìn (gaze estimation)
    "gaze_direction_x",       # Hướng nhìn ngang (−1 trái → +1 phải)
    "gaze_direction_y",       # Hướng nhìn dọc (âm = nhìn xuống)
    # Tay (hand keypoints, chuẩn hoá trong khoảng [−1, 1])
    "left_hand_x",            # Vị trí X bàn tay trái
    "left_hand_y",            # Vị trí Y bàn tay trái
    "right_hand_x",           # Vị trí X bàn tay phải
    "right_hand_y",           # Vị trí Y bàn tay phải
    # Miệng
    "mouth_aspect_ratio",     # Tỷ lệ mở miệng (MAR, cao = đang nói)
    # Điểm mốc khuôn mặt khác
    "nose_tip_x",             # Vị trí X mũi (chuẩn hoá)
    "nose_tip_y",             # Vị trí Y mũi (chuẩn hoá)
    # Tư thế cơ thể (body posture)
    "shoulder_angle",         # Góc đường vai so với nằm ngang (độ)
    "spine_angle",            # Góc cột sống ước tính (~90° = thẳng lưng)
    # Chuyển động (temporal/motion features)
    "motion_magnitude",       # Cường độ chuyển động tổng thể trong frame
    "head_movement_speed",    # Tốc độ di chuyển đầu
    # Phát hiện vật thể
    "phone_detection_score",  # Độ tin cậy phát hiện điện thoại
]

N_FEATURES = len(FEATURE_NAMES)
