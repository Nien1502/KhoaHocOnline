document.addEventListener("DOMContentLoaded", function () {
  const API_BASE = localStorage.getItem("apiBaseUrl") || window.API_BASE_URL || "https://khoahoconl.onrender.com";
  const apiUrl = (path) => API_BASE + (path.startsWith("/") ? path : "/" + path);

  const loggedInUser = JSON.parse(localStorage.getItem("loggedInUser"));
  if (loggedInUser && loggedInUser.username) {
    document.getElementById("userInfo").textContent = loggedInUser.username;
  } else {
    alert("Vui lòng đăng nhập để xem danh sách yêu thích.");
    window.location.href = "login.html";
    return;
  }

  function getAuthHeader() {
    const token = localStorage.getItem("authToken");
    const tokenType = localStorage.getItem("authTokenType") || "Bearer";
    if (token) {
      return `${tokenType} ${token}`;
    }
    return "";
  }

  function getCourseId(course) {
    return course?.id ?? course?.courseID ?? course?.CourseID ?? null;
  }

  function getCourseName(course) {
    return course?.courseName ?? course?.CourseName ?? "Khóa học";
  }

  function getCourseImage(course) {
    return String(course?.image ?? course?.imag ?? course?.Imag ?? "").trim();
  }

  const container = document.getElementById("wishlistContainer");

  function loadWishlist() {
    fetch(apiUrl(`/api/wishlists/user/${loggedInUser.id}`), {
      headers: {
        Authorization: getAuthHeader(),
        Accept: "application/json",
      },
    })
      .then((response) => {
        if (!response.ok) throw new Error("Lỗi khi tải danh sách yêu thích");
        return response.json();
      })
      .then((wishlists) => {
        if (!Array.isArray(wishlists) || wishlists.length === 0) {
          container.innerHTML = `
            <div class="wishlist-empty">
              <i class="fas fa-heart"></i>
              <h3>Danh sách yêu thích trống</h3>
              <p>Bạn chưa lưu khóa học nào. Hãy khám phá và thêm vào yêu thích!</p>
              <a href="category.html" class="btn-go-browse-wish">
                <i class="fas fa-compass" style="margin-right:6px;"></i>Khám phá khóa học
              </a>
            </div>`;
          return;
        }

        container.innerHTML = wishlists.map((item) => {
          const course = item.course || {};
          const courseId = getCourseId(course);
          const courseName = getCourseName(course);
          const imageValue = getCourseImage(course);
          const imageUrl = imageValue
            ? (imageValue.startsWith("http") ? imageValue : apiUrl(`/assets/images/${encodeURIComponent(imageValue)}`))
            : "";
          const safeName = courseName.replace(/'/g, "\\'").replace(/"/g, "&quot;");
          const price = Number(course.price || 0);

          return `
            <div class="wishlist-card">
              ${imageUrl
                ? `<img class="wishlist-card-img" src="${imageUrl}" alt="${safeName}" loading="lazy" onerror="this.style.display='none';this.nextElementSibling.style.display='flex';" />
                   <div class="wishlist-card-img-placeholder" style="display:none;"><i class="fas fa-book-open"></i></div>`
                : `<div class="wishlist-card-img-placeholder"><i class="fas fa-book-open"></i></div>`}
              <div class="wishlist-card-body">
                <h2 class="wishlist-card-title">${safeName}</h2>
                <p class="wishlist-card-price">${price.toLocaleString("vi-VN")}&nbsp;đ</p>
                <p class="wishlist-card-meta">${course.description ? course.description.slice(0, 70) + (course.description.length > 70 ? "…" : "") : ""}</p>
                <div class="wishlist-card-actions">
                  <button class="btn-wishlist-cart" onclick="addToCart(${courseId}, '${safeName}', ${price}, '${imageUrl}')">
                    <i class="fa-solid fa-cart-shopping"></i> Thêm vào giỏ
                  </button>
                  <button class="btn-wishlist-remove" onclick="removeWishlist(${item.id})">
                    <i class="fa-solid fa-trash"></i>
                  </button>
                </div>
              </div>
            </div>
          `;
        }).join("");
      })
      .catch((error) => {
        console.error(error);
        container.innerHTML = "<p>Đã xảy ra lỗi khi tải danh sách yêu thích.</p>";
      });
  }

  window.removeWishlist = function (wishlistId) {
    if (!confirm("Bạn có chắc muốn xóa khóa học này khỏi danh sách yêu thích?")) return;

    fetch(apiUrl(`/api/wishlists/${wishlistId}`), {
      method: "DELETE",
      headers: {
        Authorization: getAuthHeader(),
      },
    })
      .then((response) => {
        if (response.ok) {
          alert("Đã xóa khỏi danh sách yêu thích!");
          loadWishlist();
        } else {
          alert("Không thể xóa khỏi danh sách yêu thích.");
        }
      })
      .catch((error) => console.error("Error:", error));
  };

  window.addToCart = function (id, name, price, image) {
    if (!Number.isInteger(Number(id))) {
      alert("Khóa học không hợp lệ.");
      return;
    }

    let cart = JSON.parse(localStorage.getItem("cart")) || [];
    const normalizedId = Number(id);
    const itemIndex = cart.findIndex((item) => Number(item.id) === normalizedId);

    if (itemIndex > -1) {
      alert("Khóa học đã có trong giỏ hàng!");
    } else {
      cart.push({ id: normalizedId, name, price, image });
      localStorage.setItem("cart", JSON.stringify(cart));
      alert("Đã thêm khóa học vào giỏ hàng!");
    }
  };

  loadWishlist();
});
