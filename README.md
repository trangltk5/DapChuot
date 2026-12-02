# 🐹 DapChuot - Mini Game Đập Chuột (Android)

> Trò chơi Đập chuột (Whac-A-Mole) lưới 3×3 cổ điển trên Android viết bằng **Java**.

## ✨ Tính năng chính

- **Lưới 9 ô (3×3):** Chuột xuất hiện ngẫu nhiên và tự động đổi ô mỗi `800ms`.
- **Đếm ngược & Tính điểm thời gian thực:** Thời lượng mỗi ván chơi `30` giây, cập nhật điểm số ngay khi người chơi bấm trúng ô có chuột.
- **Điều khiển trạng thái đầy đủ:** Hỗ trợ **Bắt đầu (Start)**, **Tạm dừng (Pause)**, **Chơi lại (Reset)** và **Thoát (Exit)**.

## 🛠 Công nghệ & Kỹ thuật

- **Ngôn ngữ:** Java
- **Xử lý bất đồng bộ & Timer:** `Handler` (`Looper.getMainLooper()`) cho vòng lặp xuất hiện chuột và `CountDownTimer` cho đồng hồ đếm ngược.
