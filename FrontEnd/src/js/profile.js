document.addEventListener("DOMContentLoaded", function () {
  const API_BASE = localStorage.getItem("apiBaseUrl") || window.API_BASE_URL || "https://khoahoconl.onrender.com";
  const apiUrl = (path) => API_BASE + (path.startsWith("/") ? path : "/" + path);

  const loggedInUser = JSON.parse(localStorage.getItem("loggedInUser"));
  if (loggedInUser && loggedInUser.username) {
    document.getElementById("userInfo").textContent = loggedInUser.username;
    
    // Fill profile info
    document.getElementById("p-username").textContent = loggedInUser.username;
    document.getElementById("p-email").textContent = loggedInUser.email || "Chưa cập nhật";
    document.getElementById("p-status").textContent = "Đang hoạt động"; // Hoặc fetch từ DB nếu cần
  } else {
    alert("Vui lòng đăng nhập để xem thông tin.");
    window.location.href = "login.html";
    return;
  }

  function getAuthHeader() {
    const token = localStorage.getItem('authToken');
    const tokenType = localStorage.getItem('authTokenType') || 'Bearer';
    return token ? `${tokenType} ${token}` : '';
  }

  function loadOrderHistory() {
    const orderListBody = document.getElementById("orderListBody");
    
    fetch(apiUrl(`/api/orders/user/${loggedInUser.id}`), {
      headers: {
        'Authorization': getAuthHeader(),
        'Accept': 'application/json'
      }
    })
    .then(response => {
      if (!response.ok) throw new Error("Lỗi tải đơn hàng");
      return response.json();
    })
    .then(orders => {
      if (!Array.isArray(orders) || orders.length === 0) {
        orderListBody.innerHTML = "<tr><td colspan='5'>Bạn chưa có đơn hàng nào.</td></tr>";
        return;
      }

      // Sắp xếp đơn hàng mới nhất lên đầu
      orders.sort((a, b) => {
        const dateA = a.orderDate || a.OrderDate;
        const dateB = b.orderDate || b.OrderDate;
        if (!dateA || !dateB) return 0;
        return new Date(dateB[0], dateB[1]-1, dateB[2], dateB[3]||0, dateB[4]||0, dateB[5]||0).getTime() - 
               new Date(dateA[0], dateA[1]-1, dateA[2], dateA[3]||0, dateA[4]||0, dateA[5]||0).getTime();
      });

      orderListBody.innerHTML = orders.map(order => {
        const id = order.id || order.OrderID;
        const dateArr = order.orderDate || order.OrderDate;
        let dateStr = "N/A";
        if (dateArr && Array.isArray(dateArr)) {
          dateStr = `${String(dateArr[2]).padStart(2, '0')}/${String(dateArr[1]).padStart(2, '0')}/${dateArr[0]} ${String(dateArr[3]||0).padStart(2, '0')}:${String(dateArr[4]||0).padStart(2, '0')}`;
        }
        const total = order.totalAmount || order.TotalAmount || 0;
        const status = order.status || order.Status;
        const notes = order.notes || "";
        
        let statusText = status;
        if (status === 'SUCCESS') statusText = 'Thành công';
        if (status === 'PENDING') statusText = 'Chờ xử lý';
        if (status === 'FAILED') statusText = 'Thất bại';

        return `
          <tr>
            <td>#${id}</td>
            <td>${dateStr}</td>
            <td>${Number(total).toLocaleString("vi-VN")} đ</td>
            <td>${notes}</td>
            <td class="status-${status}">${statusText}</td>
          </tr>
        `;
      }).join("");
    })
    .catch(error => {
      console.error(error);
      orderListBody.innerHTML = "<tr><td colspan='5'>Lỗi khi tải lịch sử đơn hàng.</td></tr>";
    });
  }

  loadOrderHistory();
});
