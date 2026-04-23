1. Entity:
   - Wallet (Ví tiền)
   - Vendor (Nhà cung cấp)
   - Product (Sản phẩm)
   - Order (Đơn hàng)
   - OrderDetail (Chi tiết đơn hàng)
2. Mối quan hệ:
   - Một Vendor có nhiều Product.
   - Một Order có nhiều OrderDetail.
   - Nhiều chi tiết đơn hàng có thể cùng trỏ về một loại Product.
3. Data Flow
   1. Mở Transaction. 
   2. Tạo Order tổng (để lấy ID). 
   3. Duyệt danh sách sản phẩm:
      + Kiểm tra kho & Khóa sản phẩm (PESSIMISTIC_WRITE). 
      + Trừ kho. 
      + Tạo OrderDetail lưu giá và số lượng. 
      + Cộng tiền cho Vendor. 
   4. Trừ tiền Wallet. 
   5. Commit (Nếu tất cả OrderDetail được tạo thành công).
4. Kịch bản lỗi 
   - Kịch bản 1: Lỗi kho ở Vendor cuối cùng (Partial Failure)
     + Tình huống: Khách hàng mua đơn hàng gồm 3 sản phẩm từ Vendor A, Vendor B và Vendor C. Hệ thống đã trừ kho và cộng tiền cho Vendor A và B thành công. Tuy nhiên, đến sản phẩm của Vendor C thì phát hiện dữ liệu tồn kho bị sai (thực tế hết hàng) hoặc Vendor C vừa bị khóa tài khoản.
   - Kịch bản 2: Tranh chấp số dư ví (Race Condition/Double Spending)
     + Tình huống: Khách hàng mở cùng lúc 2 tab trình duyệt hoặc nhấn nút "Thanh toán" liên tiếp 2 lần cho 2 đơn hàng khác nhau tại cùng một thời điểm. Giả sử ví khách có 1.5 triệu, đơn hàng 1 trị giá 1 triệu và đơn hàng 2 trị giá 1 triệu.
   - Kịch bản 3: Sản phẩm bị xóa/Thay đổi giá trong khi đang thanh toán
     Tình huống: Trong lúc hệ thống đang duyệt danh sách sản phẩm để tính tiền, Admin của hệ thống thực hiện lệnh xóa một sản phẩm trong giỏ hàng đó hoặc thay đổi giá từ 100k lên 500k.