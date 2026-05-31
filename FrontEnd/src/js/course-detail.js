document.addEventListener("DOMContentLoaded", function () {
  const API_BASE = localStorage.getItem("apiBaseUrl") || window.API_BASE_URL || "https://khoahoconl.onrender.com";
  const apiUrl = (path) => API_BASE + (path.startsWith("/") ? path : "/" + path);

  const params = new URLSearchParams(window.location.search);
  const courseId = params.get("id");

  const loggedInUser = JSON.parse(localStorage.getItem("loggedInUser"));
  if (loggedInUser && loggedInUser.username) {
    document.getElementById("userInfo").textContent = loggedInUser.username;
  }

  if (!courseId) {
    alert("Thiếu ID khóa học!");
    window.location.href = "category.html";
    return;
  }

  function getAuthHeader() {
    const token = localStorage.getItem('authToken');
    const tokenType = localStorage.getItem('authTokenType') || 'Bearer';
    return token ? `${tokenType} ${token}` : '';
  }

  // Load course details
  fetch(apiUrl(`/api/courses/${courseId}/with-enrollment-count`))
    .then(res => {
      if (!res.ok) throw new Error("Không thể tải khóa học");
      return res.json();
    })
    .then(course => {
      document.getElementById("courseTitle").textContent = course.courseName;
      document.getElementById("courseDesc").textContent = course.description;
      document.getElementById("courseCategory").innerHTML = `<i class="fa-solid fa-folder"></i> ${course.categoryName}`;
      document.getElementById("courseStudents").innerHTML = `<i class="fa-solid fa-users"></i> ${course.enrollmentCount || 0} học viên`;
      document.getElementById("coursePrice").textContent = Number(course.price).toLocaleString("vi-VN") + " đ";
      
      const imageUrl = course.image ? (course.image.startsWith("http") ? course.image : apiUrl(`/assets/images/${encodeURIComponent(course.image)}`)) : '../src/assets/img/blank-image.png';
      document.getElementById("courseImg").src = imageUrl;

      checkEnrollmentAndRenderButtons(course);
    })
    .catch(err => {
      console.error(err);
      alert("Lỗi khi tải dữ liệu khóa học.");
    });

  // Load rating summary
  function loadRatingSummary() {
    fetch(apiUrl(`/api/reviews/course/${courseId}/summary`))
      .then(res => res.json())
      .then(summary => {
        const avg = summary.averageRating || 0;
        const total = summary.totalReviews || 0;
        document.getElementById("courseAvgRating").innerHTML = `<i class="fa-solid fa-star"></i> ${avg.toFixed(1)}`;
        document.getElementById("summaryRating").textContent = `${avg.toFixed(1)} ⭐`;
        document.getElementById("summaryCount").textContent = `(${total} đánh giá)`;
      })
      .catch(err => console.error("Error loading rating summary:", err));
  }

  // Load reviews list
  function loadReviews() {
    fetch(apiUrl(`/api/reviews/course/${courseId}`))
      .then(res => res.json())
      .then(reviews => {
        const list = document.getElementById("reviewList");
        if (!Array.isArray(reviews) || reviews.length === 0) {
          list.innerHTML = "<p>Chưa có đánh giá nào. Hãy là người đầu tiên đánh giá khóa học này!</p>";
          return;
        }

        list.innerHTML = reviews.map(r => {
          let stars = "";
          for(let i=1; i<=5; i++) {
            stars += `<i class="fa-solid fa-star" style="color: ${i <= r.rating ? '#ffc107' : '#ccc'}"></i>`;
          }
          const date = new Date(r.createdAt || r.CreatedAt).toLocaleDateString("vi-VN");
          const username = r.user ? r.user.userName || r.user.username : "Ẩn danh";
          
          return `
            <div class="review-item">
              <div class="review-user">${username}</div>
              <div class="review-stars">${stars}</div>
              <div class="review-comment">${r.comment}</div>
              <div class="review-date">${date}</div>
            </div>
          `;
        }).join("");
      })
      .catch(err => console.error("Error loading reviews:", err));
  }

  loadRatingSummary();
  loadReviews();

  function checkEnrollmentAndRenderButtons(course) {
    const actionButtons = document.getElementById("actionButtons");
    const reviewForm = document.getElementById("reviewForm");
    
    if (!loggedInUser) {
      renderGuestButtons(course, actionButtons);
      return;
    }

    // Check if user bought it by checking orders
    fetch(apiUrl(`/api/orders/user/${loggedInUser.id}`), { headers: { 'Authorization': getAuthHeader() } })
      .then(res => res.json())
      .then(async (orders) => {
        const successOrders = (orders || []).filter(o => (o.status || o.Status) === 'SUCCESS');
        let hasBought = false;

        for (const order of successOrders) {
          const orderId = order.id || order.OrderID;
          if (!orderId) continue;
          try {
            const detailsRes = await fetch(apiUrl(`/api/order-details/order/${orderId}`), { headers: { 'Authorization': getAuthHeader() } });
            const details = await detailsRes.json();
            if ((details || []).some(d => (d.course?.id || d.courseId || d.CourseID) == courseId)) {
              hasBought = true;
              break;
            }
          } catch(e) {}
        }

        if (hasBought) {
          actionButtons.innerHTML = `
            <button class="btn-action btn-learn" onclick="window.location.href='lesson.html?courseId=${course.id}'">
              <i class="fa-solid fa-play"></i> Học ngay
            </button>
          `;
          reviewForm.style.display = "block"; // Show review form for enrolled users
        } else {
          renderGuestButtons(course, actionButtons);
        }
      })
      .catch(err => {
        renderGuestButtons(course, actionButtons);
      });
  }

  function renderGuestButtons(course, container) {
    container.innerHTML = `
      <button class="btn-action btn-buy" onclick="addToCartAndGo(${course.id}, '${course.courseName}', ${course.price}, '${course.image}')">
        MUA NGAY
      </button>
      <button class="btn-action btn-buy" style="background:#ffc107; color:#333;" onclick="addToCart(${course.id}, '${course.courseName}', ${course.price}, '${course.image}')">
        <i class="fa-solid fa-cart-plus"></i> Thêm giỏ hàng
      </button>
      <button class="btn-action btn-wishlist" onclick="addToWishlist(${course.id})">
        <i class="fa-solid fa-heart"></i> Yêu thích
      </button>
    `;
  }

  window.addToCart = function(id, name, price, image) {
    let cart = JSON.parse(localStorage.getItem('cart')) || [];
    if (cart.findIndex(item => item.id == id) > -1) {
      alert("Khóa học đã có trong giỏ hàng!");
    } else {
      cart.push({ id, name, price, image });
      localStorage.setItem('cart', JSON.stringify(cart));
      alert("Đã thêm khóa học vào giỏ hàng!");
    }
  };

  window.addToCartAndGo = function(id, name, price, image) {
    addToCart(id, name, price, image);
    window.location.href = "cart.html";
  };

  window.addToWishlist = function(courseId) {
    if (!loggedInUser) {
      alert("Vui lòng đăng nhập để thêm vào yêu thích!");
      window.location.href = "login.html";
      return;
    }
    fetch(apiUrl("/api/wishlists"), {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        "Authorization": getAuthHeader()
      },
      body: JSON.stringify({ user: { id: loggedInUser.id }, course: { id: courseId } })
    })
    .then(res => {
      if (res.ok) alert("Đã thêm vào danh sách yêu thích!");
      else alert("Không thể thêm vào yêu thích (hoặc khóa học đã có sẵn).");
    });
  };

  // Submit review
  document.getElementById("formSubmitReview").addEventListener("submit", function(e) {
    e.preventDefault();
    const rating = document.getElementById("reviewRating").value;
    const comment = document.getElementById("reviewComment").value;

    fetch(apiUrl("/api/reviews"), {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        "Authorization": getAuthHeader()
      },
      body: JSON.stringify({
        user: { id: loggedInUser.id },
        course: { id: courseId },
        rating: parseInt(rating),
        comment: comment
      })
    })
    .then(res => {
      if (res.ok) {
        alert("Cảm ơn bạn đã đánh giá!");
        document.getElementById("reviewComment").value = "";
        loadRatingSummary();
        loadReviews();
      } else {
        alert("Lỗi khi gửi đánh giá.");
      }
    })
    .catch(err => console.error("Error submitting review:", err));
  });
});
