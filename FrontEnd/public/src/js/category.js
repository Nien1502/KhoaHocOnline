document.addEventListener("DOMContentLoaded", function () {
  const API_BASE = localStorage.getItem("apiBaseUrl") || window.API_BASE_URL || "https://khoahoconl.onrender.com";
  const apiUrl = function (path) {
    return API_BASE + (path.startsWith("/") ? path : "/" + path);
  };

  function getCategoryId(item) {
    return item?.id ?? item?.CategoryID ?? item?.categoryId ?? item?.categoryID ?? "";
  }

  function getCategoryName(item) {
    return item?.categoryName ?? item?.CategoryName ?? item?.name ?? "Danh mục";
  }

  function getCourseId(course) {
    return course?.id ?? course?.CourseID ?? "";
  }

  function getCourseName(course) {
    return course?.courseName ?? course?.CourseName ?? "Khóa học";
  }

  function getCoursePrice(course) {
    return Number(course?.price ?? course?.Price ?? 0);
  }

  function getCourseImageValue(course) {
    return String(course?.image ?? course?.Imag ?? "").trim();
  }

  
  function resolveCourseImageUrl(course) {
    const imageValue = getCourseImageValue(course);
    if (!imageValue) return "../src/assets/img/blank-image.png";

    if (/^(https?:)?\/\//i.test(imageValue) || imageValue.startsWith("data:")) {
      return imageValue;
    }

    if (imageValue.includes("/")) {
      if (imageValue.startsWith("/")) {
        return API_BASE + imageValue;
      }
      return imageValue;
    }

    // DB chi luu ten file: uu tien lay anh tu static backend.
    return apiUrl("/assets/images/" + encodeURIComponent(imageValue));
  }

  const params = new URLSearchParams(window.location.search);
  const categoryId = params.get("categoryId");
  const categoryName = params.get("name") || "Danh mục";

  const title = document.getElementById("categoryTitle");
  const desc = document.getElementById("categoryDescription");
  const container = document.getElementById("coursesContainer");
  const dropdown = document.getElementById("categoryDropdownList");

  const filterCategory = document.getElementById("filterCategory");
  const filterMinPrice = document.getElementById("filterMinPrice");
  const filterMaxPrice = document.getElementById("filterMaxPrice");
  const filterSort = document.getElementById("filterSort");
  const btnFilter = document.getElementById("btnFilter");

  const searchBox = document.getElementById("search-box");
  const searchIcon = document.getElementById("search-icon");
  const searchForm = document.getElementById("search-form");
  const closeSearch = document.getElementById("close");

  const keyword = params.get("keyword") || "";
  const minPrice = params.get("minPrice") || "";
  const maxPrice = params.get("maxPrice") || "";
  const sortBy = params.get("sortBy") || "";

  if (filterCategory) filterCategory.value = categoryId || "";
  if (filterMinPrice) filterMinPrice.value = minPrice;
  if (filterMaxPrice) filterMaxPrice.value = maxPrice;
  if (filterSort) filterSort.value = sortBy;
  if (searchBox) searchBox.value = keyword;

  if (title) {
    title.textContent = keyword ? `Kết quả tìm kiếm cho "${keyword}"` : (categoryName || "Danh sách khóa học");
  }

  fetch(apiUrl("/api/categories"))
    .then(function (response) {
      if (!response.ok) {
        throw new Error("Không thể tải danh mục");
      }
      return response.json();
    })
    .then(function (categories) {
      if (!Array.isArray(categories)) return;
      
      const categoryOptions = categories.map(function (item) {
        const id = getCategoryId(item);
        const name = getCategoryName(item);
        return '<option value="' + id + '" ' + (id == categoryId ? 'selected' : '') + '>' + name + '</option>';
      }).join("");

      if (filterCategory) {
        filterCategory.innerHTML = '<option value="">Tất cả danh mục</option>' + categoryOptions;
      }
      
      if (dropdown) {
        dropdown.innerHTML = categories.map(function (item) {
          const id = getCategoryId(item);
          const name = getCategoryName(item);
          return '<a href="category.html?categoryId=' + encodeURIComponent(id) + '&name=' + encodeURIComponent(name) + '">' + name + "</a>";
        }).join("");
      }
    })
    .catch(function () {
      // Keep default dropdown links if API is unavailable.
    });

  let searchApiUrl = "/api/courses/search?";
  const queryParams = new URLSearchParams();
  if (categoryId) queryParams.append("categoryId", categoryId);
  if (keyword) queryParams.append("keyword", keyword);
  if (minPrice) queryParams.append("minPrice", minPrice);
  if (maxPrice) queryParams.append("maxPrice", maxPrice);
  if (sortBy) queryParams.append("sortBy", sortBy);
  searchApiUrl += queryParams.toString();

  fetch(apiUrl(searchApiUrl))
    .then(function (response) {
      if (!response.ok) {
        throw new Error("HTTP error! status: " + response.status);
      }
      return response.json();
    })
    .then(function (courses) {
      if (!container) return;

      if (!Array.isArray(courses) || courses.length === 0) {
        container.innerHTML = `
          <div style="text-align:center;padding:60px 20px;grid-column:1/-1;">
            <i class="fas fa-search" style="font-size:4.5rem;color:#e2e8f0;display:block;margin-bottom:16px;"></i>
            <h3 style="font-size:1.9rem;font-weight:800;color:#64748b;margin-bottom:8px;">Không tìm thấy khóa học</h3>
            <p style="font-size:1.5rem;color:#94a3b8;">Thử thay đổi bộ lọc hoặc từ khóa tìm kiếm khác.</p>
          </div>`;
        return;
      }

      container.innerHTML = courses.map(function (course) {
        const imageUrl = resolveCourseImageUrl(course);
        const courseName = getCourseName(course);
        const coursePrice = getCoursePrice(course);
        const courseId = getCourseId(course);
        const enrollmentCount = course?.enrollmentCount ?? 0;
        const desc = (course?.description || "").slice(0, 72) + ((course?.description || "").length > 72 ? "…" : "");

        return [
          '<div class="product-item">',
          '  <a href="course-detail.html?id=' + courseId + '">',
          '    <img src="' + imageUrl + '" alt="' + courseName + '" loading="lazy" onerror="this.onerror=null;this.src=\'../src/assets/img/blank-image.png\';" />',
          '    <div class="product-item-body">',
          '      <h1>' + courseName + '</h1>',
          '      <p class="product-item-price">' + coursePrice.toLocaleString("vi-VN") + '&nbsp;đ</p>',
          '      <p>' + (desc || "Khóa học chất lượng cao.") + '</p>',
          '      <p class="students-count"><i class="fas fa-users"></i> ' + enrollmentCount + ' học viên</p>',
          '    </div>',
          '  </a>',
          '  <div class="product-item-actions">',
          '    <button class="add-to-cart-btn"',
          '            data-id="' + courseId + '"',
          '            data-name="' + courseName + '"',
          '            data-price="' + coursePrice + '"',
          '            data-image="' + imageUrl + '">',
          '      <i class="fas fa-cart-plus"></i> Thêm vào giỏ',
          '    </button>',
          '    <button class="wishlist-btn" onclick="addToWishlist(' + courseId + ')">',
          '      <i class="fas fa-heart"></i>',
          '    </button>',
          '  </div>',
          '</div>'
        ].join("");
      }).join("");
    })
    .catch(function (err) {
      console.error(err);
      if (container) {
        container.innerHTML = "<p>Lỗi: " + err.message + "</p>";
      }
    });

  if (btnFilter) {
    btnFilter.addEventListener("click", function() {
      const selectedCat = filterCategory.value;
      const minP = filterMinPrice.value;
      const maxP = filterMaxPrice.value;
      const sort = filterSort.value;
      const kw = searchBox ? searchBox.value : "";
      
      let url = "category.html?";
      if (selectedCat) url += "categoryId=" + encodeURIComponent(selectedCat) + "&";
      if (kw) url += "keyword=" + encodeURIComponent(kw) + "&";
      if (minP) url += "minPrice=" + encodeURIComponent(minP) + "&";
      if (maxP) url += "maxPrice=" + encodeURIComponent(maxP) + "&";
      if (sort) url += "sortBy=" + encodeURIComponent(sort) + "&";
      
      window.location.href = url.replace(/&$/, '');
    });
  }

  if (searchBox) {
    searchBox.addEventListener("keypress", function(e) {
      if (e.key === "Enter") {
        if (btnFilter) btnFilter.click();
      }
    });
  }

  const loggedInUser = JSON.parse(localStorage.getItem("loggedInUser"));
  const userInfo = document.getElementById("userInfo");
  if (loggedInUser && loggedInUser.username && userInfo) {
    userInfo.textContent = loggedInUser.username;
  }

  window.addToWishlist = function(courseId) {
    const user = JSON.parse(localStorage.getItem("loggedInUser"));
    if (!user || !user.id) {
      alert("Vui lòng đăng nhập để thêm vào danh sách yêu thích!");
      window.location.href = "login.html";
      return;
    }

    const token = localStorage.getItem("authToken");
    const tokenType = localStorage.getItem("authTokenType") || "Bearer";
    
    fetch(apiUrl("/api/wishlists"), {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        "Authorization": token ? `${tokenType} ${token}` : ""
      },
      body: JSON.stringify({
        user: { id: user.id },
        course: { id: courseId }
      })
    })
    .then(response => {
      if (response.ok) {
        alert("Đã thêm vào danh sách yêu thích!");
      } else {
        alert("Không thể thêm vào danh sách yêu thích (có thể khóa học đã tồn tại trong danh sách).");
      }
    })
    .catch(err => console.error("Error adding to wishlist:", err));
  };
});
