// ── Google OAuth2 callback (được Google GIS gọi sau khi user đăng nhập) ──
window.handleGoogleCredential = async function (googleResponse) {
    const API_BASE = localStorage.getItem('apiBaseUrl') || window.API_BASE_URL || 'https://khoahoconl.onrender.com';
    const apiUrl = (path) => API_BASE + (path.startsWith('/') ? path : '/' + path);
    const msgEl = document.getElementById('google-login-msg');
    const setMsg = (t, c) => { if (msgEl) { msgEl.textContent = t; msgEl.style.color = c || '#333'; } };

    if (!googleResponse || !googleResponse.credential) {
        setMsg('Đăng nhập Google thất bại. Vui lòng thử lại.', '#dc3545');
        return;
    }

    setMsg('Đang xử lý...', '#555');
    try {
        const resp = await fetch(apiUrl('/api/auth/oauth2/google'), {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ credential: googleResponse.credential }),
        });
        const data = await resp.json();
        if (!resp.ok || !data.token) {
            setMsg(data.message || 'Đăng nhập Google thất bại.', '#dc3545');
            return;
        }
        // Lưu session (giống login thường)
        localStorage.setItem('authToken', data.token);
        localStorage.setItem('authTokenType', data.tokenType || 'Bearer');
        localStorage.setItem('authTokenExpiresAt', String(data.expiresAt || 0));
        localStorage.setItem('authHeader', `${data.tokenType || 'Bearer'} ${data.token}`);
        localStorage.setItem('loggedInUser', JSON.stringify({
            id: data.user.id,
            username: data.user.username,
            email: data.user.email,
            role: data.user.role,
        }));
        setMsg(data.message || 'Đăng nhập thành công!', '#28a745');
        setTimeout(() => {
            if (data.user.role === 'Admin') window.location.href = '/admin.html';
            else if (data.user.role === 'Teacher') window.location.href = '/teacher.html';
            else window.location.href = '/menu.html';
        }, 600);
    } catch (e) {
        setMsg('Lỗi kết nối. Vui lòng thử lại.', '#dc3545');
        console.error('Google login error:', e);
    }
};

document.addEventListener('DOMContentLoaded', () => {
    const API_BASE = localStorage.getItem('apiBaseUrl') || window.API_BASE_URL || 'https://khoahoconl.onrender.com';
    const apiUrl = (path) => API_BASE + (path.startsWith('/') ? path : '/' + path);

    const loginForm = document.getElementById('loginForm');
    const passwordInput = document.getElementById('password');
    const togglePasswordButton = document.getElementById('togglePassword');

    if (passwordInput && togglePasswordButton) {
        togglePasswordButton.addEventListener('click', () => {
            const isHidden = passwordInput.type === 'password';
            passwordInput.type = isHidden ? 'text' : 'password';

            const icon = togglePasswordButton.querySelector('i');
            if (icon) {
                icon.classList.toggle('fa-eye', !isHidden);
                icon.classList.toggle('fa-eye-slash', isHidden);
            }

            togglePasswordButton.setAttribute('aria-pressed', String(isHidden));
            togglePasswordButton.setAttribute('aria-label', isHidden ? 'Ẩn mật khẩu' : 'Hiện mật khẩu');
        });
    }

    // Hàm kiểm tra email hợp lệ
    function validateEmail(email) {
        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        return emailRegex.test(email);
    }

    loginForm.addEventListener('submit', async (event) => {
        event.preventDefault(); // Ngăn form reload trang

        const email = document.getElementById('email').value.trim();
        const password = document.getElementById('password').value.trim();

        if (!email || !password) {
            alert('Vui lòng điền đầy đủ thông tin.');
            return;
        }

        if (!validateEmail(email)) {
            alert('Email không hợp lệ.');
            return;
        }

        try {
            const response = await fetch(apiUrl('/api/auth/users/checklogin'), {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({ email: email, password: password }),
            });

            if (response.ok) {
                const data = await response.json();
                
                const token = data.token || '';
                const tokenType = data.tokenType || 'Bearer';
                const expiresAt = Number(data.expiresAt || 0);

                if (!token) {
                    alert('Đăng nhập thất bại: Server không trả về token.');
                    return;
                }

                if (expiresAt && Date.now() >= expiresAt) {
                    alert('Đăng nhập thất bại: Token đã hết hạn. Vui lòng thử lại.');
                    return;
                }

                localStorage.setItem('authToken', token);
                localStorage.setItem('authTokenType', tokenType);
                localStorage.setItem('authTokenExpiresAt', String(expiresAt));

                // Lưu sẵn header để tái sử dụng cho các request cần Authorization.
                localStorage.setItem('authHeader', `${tokenType} ${token}`);

                localStorage.setItem('loggedInUser', JSON.stringify({
                    id: data.user.id,            // ID người dùng
                    username: data.user.username, // Tên người dùng
                    email: data.user.email,       // Email người dùng
                    role: data.user.role,         // Vai trò (Admin/Student)
                }));            

                if (data.user.role === 'Admin') {
                    alert('Đăng nhập thành công với quyền Admin!');
                    window.location.href = '/admin.html';
                } else if (data.user.role === 'Teacher') {
                    alert('Đăng nhập thành công với quyền Giảng viên!');
                    window.location.href = '/teacher.html';
                } else if (data.user.role === 'Student') {
                    alert('Đăng nhập thành công với quyền Student!');
                    window.location.href = '/menu.html';
                } else {
                    alert('Quyền không hợp lệ.');
                }
            } else {
                const errorText = await response.text();
                let errorMessage = 'Đăng nhập thất bại.';
                try {
                    const errorJson = JSON.parse(errorText);
                    errorMessage = errorJson.message || errorMessage;
                    console.error('Server Error:', errorJson);
                } catch {
                    if (errorText) {
                        errorMessage = errorText;
                    }
                    console.error('Server Error (raw):', errorText);
                }
                alert(`Đăng nhập thất bại: ${errorMessage}`);
            }
        } catch (error) {
            console.error('Lỗi:', error);
            alert('Đã xảy ra lỗi. Vui lòng thử lại sau.');
        }
    });
});

