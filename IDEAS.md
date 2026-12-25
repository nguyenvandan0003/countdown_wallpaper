# Ý tưởng phát triển tương lai — Countdown Edge Live Wallpaper

Tài liệu này lưu lại các ý tưởng tính năng, cải tiến giao diện và tối ưu kỹ thuật để phát triển ở các phiên bản tiếp theo.

---

## 1. Kiểu viền & Hiệu ứng hình ảnh nâng cao
- **Vạch chia từng ngày (Day Ticks / Dashed Segments)**: Chia viền thành đúng $N$ đốt nhỏ ứng với $N$ ngày (ví dụ 50 đốt cho 50 ngày đến Tết), mỗi ngày trôi qua tắt dần 1 đốt giúp nhìn trực quan từng ngày hơn.
- **Viền chuyển sắc (Gradient Border)**: Cho phép mỗi sự kiện dùng dải màu gradient (VD: Đỏ → Vàng cho Tết, Xanh dương → Tím cho kỳ nghỉ) thay vì 1 màu đơn sắc.
- **Kiểu rút viền linh hoạt**:
  - Rút đối xứng từ 2 đầu về giữa.
  - Chia nhiều sự kiện nối tiếp nhau trên cùng 1 vòng viền duy nhất (Segmented Perimeter).
  - Tùy chọn điểm bắt đầu (Giữa trên, Góc trên-trái, Giữa dưới).
- **Tự động khớp bo góc & né cụm camera (Android 12+)**: Dùng `WindowInsets.getRoundedCorner()` và `DisplayCutout` để tự động đo bán kính bo góc thật của từng dòng máy và né vùng camera đục lỗ / tai thỏ.
- **Hiệu ứng ngày đích (Celebration Mode)**: Khi sự kiện chạm `0 ngày`, hiển thị hiệu ứng chúc mừng nhẹ (pháo hoa / ánh sáng lấp lánh nhẹ khi mở khóa màn hình) trong ngày hôm đó.

---

## 2. Lịch Âm & Các chế độ đếm thông minh
- **Hỗ trợ Lịch Âm Việt Nam tự động**: Tích hợp bộ chuyển đổi Dương ↔ Âm lịch để người dùng tạo sự kiện theo ngày Âm (Tết Nguyên Đán, Trung Thu, Rằm, Giỗ Tổ 10/3, Sinh nhật Âm lịch...) và tự động lặp lại chính xác hàng năm.
- **Chế độ Đếm tiến / Duy trì thói quen (Count-Up & Streak)**:
  - Thay vì rút ngắn viền, viền sẽ **đầy dần từ 0% → 100%** (VD: mục tiêu 30 ngày tập thể dục, kỷ niệm ngày yêu nhau).
- **Thanh tiến độ thời gian tự động (Time Progress)**:
  - Viền hiển thị phần trăm còn lại của **Ngày hôm nay / Tuần này / Tháng này / Năm nay** không cần tự nhập tay.
- **Đồng bộ từ Lịch hệ thống (Google Calendar / Device Calendar)**: Cho phép nhập nhanh sự kiện sắp tới từ lịch trên máy làm mốc đếm ngược.

---

## 3. Trải nghiệm người dùng (UX) & Tiện ích mở rộng
- **Thanh kéo mô phỏng thời gian (Time Travel Preview)**: Thêm thanh trượt giả lập ngày trong khung xem trước để kéo thử xem viền co ngắn ra sao sau 10, 25, 49 ngày.
- **Chạm đúp trên màn hình nền (Double-Tap Gesture)**: Chạm đúp vào vùng trống trên Live Wallpaper để ẩn/hiện nhanh bảng danh sách chữ ở giữa (hữu ích khi muốn nhìn trọn ảnh nền).
- **Bộ Preset giao diện (Themes)**:
  - Tạo sẵn các bộ giao diện 1 chạm: *Tết Đỏ Vàng*, *AMOLED Tối Giản*, *Light Pastel*, *Cyberpunk Neon*.
  - Cho phép lưu cấu hình cá nhân thành preset riêng và chia sẻ (JSON / QR Code).
- **Chế độ Sáng / Tối tự động theo hệ thống**: Cho phép người dùng chọn `Light / Dark / Theo hệ thống` trong phần cài đặt app.
- **Widget màn hình chính & màn hình khóa**: Bổ sung Jetpack Glance Widget đồng bộ dữ liệu trực tiếp với Live Wallpaper cho người dùng thích kết hợp cả hai.

---

## 4. Tối ưu pin & Phát hành Google Play
- **Tự động tối ưu khi bật Tiết kiệm pin**: Lắng nghe `PowerManager.isPowerSaveMode` để tự động giảm lớp glow và chuyển sang chế độ cập nhật theo ngày.
- **Thông báo nhắc mốc quan trọng**: Tùy chọn gửi thông báo nhẹ khi sự kiện chỉ còn `7 ngày`, `3 ngày`, `1 ngày` hoặc đúng `Hôm nay`.
- **Chuẩn hóa bản Release**:
  - Bật R8/ProGuard shrink resources để giảm dung lượng APK/AAB xuống mức tối thiểu.
  - Thiết kế bộ ảnh chụp màn hình & mô tả chuẩn ASO cho Google Play Store.
