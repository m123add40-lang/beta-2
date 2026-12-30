# Trạng thái build DonutBuilder v0.5.8

- Đã tách số lượng vật liệu trong toàn bộ inventory và số lượng thực sự có thể chọn từ hotbar.
- Planner chỉ đưa block vào danh sách sẵn sàng khi hotbar có đủ vật liệu; vật liệu chỉ nằm trong inventory chính sẽ được báo là chưa sẵn sàng, không còn bị tính nhầm.
- Đã thêm regression test cho trường hợp vật liệu chỉ nằm trong inventory chính.
- Dependency-free core smoke test: đã biên dịch và chạy thành công bằng Java 21.
- Chưa xác minh biên dịch Fabric/Loom toàn dự án và chưa kiểm thử trong Minecraft 1.21.11.
- Chưa phải bản Auto Build hoàn chỉnh: tự chuyển vật liệu vào hotbar, xử lý rotation/mirror/subregion Litematica, block đa trạng thái/đa khối và xác nhận quyền từ server thực tế vẫn chưa hoàn thành.


## v0.5.10 semantic placement safety
- Added heuristic semantic categories for foundation, normal, gravity, attached, redstone, multi-block, stateful, and unknown blocks.
- Added regression checks for door, repeater, oriented stairs, and sand classification.
- Generic click executor now refuses special/stateful categories rather than knowingly attempting inaccurate placements.
- This is safer but not full semantic auto-placement; dedicated placement contexts and exact Litematica transform support remain outstanding.
