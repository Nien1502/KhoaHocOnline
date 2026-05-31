/**
 * teacher.js — logic cho Teacher Portal
 */
(function () {
  "use strict";

  const API_BASE = localStorage.getItem("apiBaseUrl") || window.API_BASE_URL || "https://khoahoconl.onrender.com";
  const apiUrl = (path) => API_BASE + (path.startsWith("/") ? path : "/" + path);

  // ── Auth ──────────────────────────────────────────────────────────
  const loggedInUser = JSON.parse(localStorage.getItem("loggedInUser") || "null");

  function getAuthHeader() {
    const cached = localStorage.getItem("authHeader") || "";
    if (cached.trim()) return cached.trim();
    const token = localStorage.getItem("authToken") || "";
    const type  = localStorage.getItem("authTokenType") || "Bearer";
    return token ? `${type} ${token}` : "";
  }

  function withAuth(extra) {
    const h = Object.assign({}, extra || {});
    const a = getAuthHeader();
    if (a) h.Authorization = a;
    return h;
  }

  // Guard: redirect nếu không phải Teacher/Admin
  (function checkAccess() {
    if (!loggedInUser || !["Teacher", "Admin"].includes(loggedInUser.role)) {
      alert("Trang này dành riêng cho Giảng viên (Teacher).");
      window.location.href = "login.html";
    }
    const usernameEl = document.getElementById("t-username");
    if (usernameEl) usernameEl.textContent = loggedInUser.username || "Giảng viên";
  })();

  // ── Navigation ────────────────────────────────────────────────────
  window.showPage = function (id) {
    document.querySelectorAll(".t-page").forEach(p => p.classList.remove("active"));
    document.querySelectorAll(".t-nav-item").forEach(n => n.classList.remove("active"));
    const page = document.getElementById("page-" + id);
    if (page) page.classList.add("active");
    const nav = Array.from(document.querySelectorAll(".t-nav-item"))
        .find(n => n.getAttribute("onclick") && n.getAttribute("onclick").includes(id));
    if (nav) nav.classList.add("active");

    if (id === "dashboard") loadStats();
    if (id === "courses")   loadCoursesGrid();
    if (id === "lessons")   initLessonsPage();
    if (id === "students")  initStudentsPage();
  };

  // ── Logout ────────────────────────────────────────────────────────
  window.doLogout = function () {
    ["authToken","authTokenType","authHeader","authTokenExpiresAt","loggedInUser"]
        .forEach(k => localStorage.removeItem(k));
    window.location.href = "login.html";
  };

  // ── Helpers ───────────────────────────────────────────────────────
  async function apiFetch(path, options) {
    const resp = await fetch(apiUrl(path), options);
    if (!resp.ok) {
      let msg = `HTTP ${resp.status}`;
      try { const j = await resp.json(); msg = j.message || msg; } catch (_) {}
      throw new Error(msg);
    }
    return resp.json();
  }

  function formatDate(arr) {
    if (!Array.isArray(arr) || arr.length < 3) return "N/A";
    return `${String(arr[2]).padStart(2,"0")}/${String(arr[1]).padStart(2,"0")}/${arr[0]}`;
  }

  // ── Dashboard ─────────────────────────────────────────────────────
  async function loadStats() {
    try {
      const stats = await apiFetch("/api/teacher/stats", { headers: withAuth() });
      document.getElementById("stat-courses").textContent  = stats.totalCourses ?? "—";
      document.getElementById("stat-lessons").textContent  = stats.totalLessons ?? "—";
      document.getElementById("stat-students").textContent = stats.totalEnrollments ?? "—";
    } catch (e) {
      console.error("loadStats:", e);
    }
  }

  // ── Courses grid ──────────────────────────────────────────────────
  let allCourses = [];

  async function loadCoursesGrid() {
    const grid = document.getElementById("courses-grid");
    if (!grid) return;
    grid.innerHTML = '<div class="t-loader">Đang tải...</div>';
    try {
      allCourses = await apiFetch("/api/teacher/courses", { headers: withAuth() });
      if (!allCourses.length) {
        grid.innerHTML = '<div class="t-empty">Chưa có khóa học nào.</div>'; return;
      }
      grid.innerHTML = allCourses.map(c => `
        <div class="course-card" onclick="selectCourseForLesson(${c.id || c.CourseID}, '${escHtml(c.courseName || c.CourseName || "Khóa học")}')">
          <h4>${escHtml(c.courseName || c.CourseName || "Khóa học #" + (c.id || c.CourseID))}</h4>
          <p>${escHtml((c.description || "").slice(0, 80))}${(c.description||"").length > 80 ? "…" : ""}</p>
          <p style="margin-top:6px;color:#1a5276;font-weight:600;">${Number(c.price||0).toLocaleString("vi-VN")} đ</p>
        </div>
      `).join("");
      // Cũng populate select boxes
      populateCourseSelects(allCourses);
    } catch (e) {
      grid.innerHTML = `<div class="t-empty">Lỗi tải danh sách: ${escHtml(e.message)}</div>`;
    }
  }

  function populateCourseSelects(courses) {
    const selects = [
      document.getElementById("lesson-course-select"),
      document.getElementById("student-course-select"),
    ];
    selects.forEach(sel => {
      if (!sel) return;
      const current = sel.value;
      sel.innerHTML = '<option value="">-- Chọn khóa học --</option>' +
        courses.map(c => `<option value="${c.id||c.CourseID}">${escHtml(c.courseName||c.CourseName||"#"+(c.id||c.CourseID))}</option>`).join("");
      if (current) sel.value = current;
    });
  }

  window.selectCourseForLesson = function (id, name) {
    showPage("lessons");
    const sel = document.getElementById("lesson-course-select");
    if (sel) { sel.value = id; onCourseSelectChange(); }
  };

  // ── Lessons page ──────────────────────────────────────────────────
  function initLessonsPage() {
    if (!allCourses.length) {
      loadCoursesGrid().then(() => populateCourseSelects(allCourses));
    } else {
      populateCourseSelects(allCourses);
    }
  }

  window.onCourseSelectChange = async function () {
    const sel   = document.getElementById("lesson-course-select");
    const addBtn = document.getElementById("btn-add-lesson");
    const tbody  = document.getElementById("lessons-tbody");
    const courseId = sel ? sel.value : "";
    if (!courseId) {
      if (addBtn) addBtn.disabled = true;
      if (tbody) tbody.innerHTML = '<tr><td colspan="5" class="t-empty">Chọn một khóa học để xem bài học.</td></tr>';
      return;
    }
    if (addBtn) addBtn.disabled = false;
    if (tbody) tbody.innerHTML = '<tr><td colspan="5" class="t-loader">Đang tải...</td></tr>';
    try {
      const lessons = await apiFetch(`/api/teacher/courses/${courseId}/lessons`, { headers: withAuth() });
      renderLessons(lessons, Number(courseId));
    } catch (e) {
      if (tbody) tbody.innerHTML = `<tr><td colspan="5" class="t-empty">Lỗi: ${escHtml(e.message)}</td></tr>`;
    }
  };

  function renderLessons(lessons, courseId) {
    const tbody = document.getElementById("lessons-tbody");
    if (!tbody) return;
    if (!lessons.length) {
      tbody.innerHTML = '<tr><td colspan="5" class="t-empty">Chưa có bài học nào. Nhấn "+ Thêm bài học" để bắt đầu.</td></tr>';
      return;
    }
    const sorted = [...lessons].sort((a, b) => (a.orderIndex||a.OrderIndex||0) - (b.orderIndex||b.OrderIndex||0));
    tbody.innerHTML = sorted.map((l, idx) => {
      const id    = l.id || l.LessonID;
      const title = escHtml(l.lessonTitle || l.LessonTitle || "Bài học #" + id);
      const url   = escHtml(l.videourl   || l.VideoUrl   || "");
      const order = l.orderIndex || l.OrderIndex || (idx + 1);
      return `
        <tr>
          <td>${idx + 1}</td>
          <td>${title}</td>
          <td style="max-width:220px;word-break:break-all;font-size:12px;">${url || "<em style='color:#aaa'>Chưa có</em>"}</td>
          <td>${order}</td>
          <td style="white-space:nowrap;">
            <button class="btn-warning btn-sm" onclick="openLessonModal(${JSON.stringify(l).replace(/"/g,'&quot;')})">
              <i class="fas fa-edit"></i> Sửa
            </button>
            &nbsp;
            <button class="btn-danger btn-sm" onclick="deleteLesson(${id}, ${courseId})">
              <i class="fas fa-trash"></i> Xóa
            </button>
          </td>
        </tr>
      `;
    }).join("");
  }

  // ── Lesson Modal ──────────────────────────────────────────────────
  window.openLessonModal = function (lessonData) {
    const sel      = document.getElementById("lesson-course-select");
    const courseId = sel ? sel.value : "";
    if (!courseId) { alert("Vui lòng chọn khóa học trước."); return; }

    document.getElementById("lesson-course-id").value = courseId;
    const isEdit = lessonData && (lessonData.id || lessonData.LessonID);
    document.getElementById("lesson-modal-title").textContent = isEdit ? "Sửa bài học" : "Thêm bài học mới";

    if (isEdit) {
      document.getElementById("lesson-id").value       = lessonData.id || lessonData.LessonID;
      document.getElementById("lesson-title").value    = lessonData.lessonTitle || lessonData.LessonTitle || "";
      document.getElementById("lesson-url").value      = lessonData.videourl    || lessonData.VideoUrl    || "";
      document.getElementById("lesson-order").value    = lessonData.orderIndex  || lessonData.OrderIndex  || 1;
      document.getElementById("lesson-duration").value = lessonData.duration    || lessonData.Duration    || 0;
    } else {
      document.getElementById("lesson-id").value = "";
      document.getElementById("lesson-title").value = "";
      document.getElementById("lesson-url").value   = "";
      document.getElementById("lesson-order").value = "1";
      document.getElementById("lesson-duration").value = "0";
    }
    openModal("lessonModal");
  };

  window.saveLesson = async function () {
    const lessonId = document.getElementById("lesson-id").value;
    const courseId = document.getElementById("lesson-course-id").value;
    const title    = document.getElementById("lesson-title").value.trim();
    const url      = document.getElementById("lesson-url").value.trim();
    const order    = parseInt(document.getElementById("lesson-order").value) || 1;
    const duration = parseInt(document.getElementById("lesson-duration").value) || 0;

    if (!title) { alert("Tiêu đề bài học không được để trống."); return; }
    if (!url)   { alert("Video URL không được để trống."); return; }

    const body = {
      lessonTitle: title,
      videourl: url,
      orderIndex: order,
      duration: duration,
      course: { id: Number(courseId) }
    };

    try {
      if (lessonId) {
        await apiFetch(`/api/teacher/lessons/${lessonId}`, {
          method: "PUT",
          headers: withAuth({ "Content-Type": "application/json" }),
          body: JSON.stringify(body),
        });
      } else {
        await apiFetch("/api/teacher/lessons", {
          method: "POST",
          headers: withAuth({ "Content-Type": "application/json" }),
          body: JSON.stringify(body),
        });
      }
      closeModal("lessonModal");
      onCourseSelectChange(); // Reload
    } catch (e) {
      alert("Lỗi lưu bài học: " + e.message);
    }
  };

  window.deleteLesson = async function (lessonId, courseId) {
    if (!confirm("Bạn có chắc muốn xóa bài học này không?")) return;
    try {
      await fetch(apiUrl(`/api/teacher/lessons/${lessonId}`), {
        method: "DELETE", headers: withAuth(),
      });
      onCourseSelectChange();
    } catch (e) {
      alert("Lỗi xóa bài học: " + e.message);
    }
  };

  // ── Students page ─────────────────────────────────────────────────
  function initStudentsPage() {
    if (!allCourses.length) {
      loadCoursesGrid().then(() => populateCourseSelects(allCourses));
    } else {
      populateCourseSelects(allCourses);
    }
  }

  window.onStudentCourseChange = async function () {
    const sel    = document.getElementById("student-course-select");
    const tbody  = document.getElementById("students-tbody");
    const courseId = sel ? sel.value : "";
    if (!courseId) {
      if (tbody) tbody.innerHTML = '<tr><td colspan="5" class="t-empty">Chọn một khóa học để xem học viên.</td></tr>';
      return;
    }
    if (tbody) tbody.innerHTML = '<tr><td colspan="5" class="t-loader">Đang tải...</td></tr>';
    try {
      const enrollments = await apiFetch(`/api/teacher/courses/${courseId}/students`, { headers: withAuth() });
      if (!enrollments.length) {
        tbody.innerHTML = '<tr><td colspan="5" class="t-empty">Chưa có học viên đăng ký khóa học này.</td></tr>';
        return;
      }
      tbody.innerHTML = enrollments.map(e => {
        const user   = e.user || {};
        const status = e.completionStatus || e.CompletionStatus || "N/A";
        const date   = e.enrollmentDate   || e.EnrollmentDate;
        const badge  = status === "Completed" ? "badge-green" : "badge-gray";
        return `
          <tr>
            <td>${user.id || "?"}</td>
            <td>${escHtml(user.username || user.UserName || "N/A")}</td>
            <td>${escHtml(user.email || "N/A")}</td>
            <td>${Array.isArray(date) ? formatDate(date) : (date || "N/A")}</td>
            <td><span class="badge ${badge}">${escHtml(status)}</span></td>
          </tr>
        `;
      }).join("");
    } catch (e) {
      if (tbody) tbody.innerHTML = `<tr><td colspan="5" class="t-empty">Lỗi: ${escHtml(e.message)}</td></tr>`;
    }
  };

  // ── Modal helpers ─────────────────────────────────────────────────
  function openModal(id)  { const m = document.getElementById(id); if (m) m.classList.add("open"); }
  window.closeModal = function (id) { const m = document.getElementById(id); if (m) m.classList.remove("open"); };

  // ── Utility ───────────────────────────────────────────────────────
  function escHtml(str) {
    if (str == null) return "";
    return String(str)
        .replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;").replace(/'/g, "&#39;");
  }

  // ── Init ──────────────────────────────────────────────────────────
  loadStats();
  loadCoursesGrid();

})();
