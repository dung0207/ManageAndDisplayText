<template>
    <nav id="sidebar" class="bg-dark text-white">
        
        <div class="sidebar-header p-3 mb-4">
            <h3 class="text-center mb-0">
                <i class="bi bi-music-note-list me-2"></i>
                <span class="fw-bold">Quản lý Thánh ca</span>
            </h3>
        </div>

        <ul class="nav flex-column ps-0 sidebar-nav"> 
            
            <li class="nav-item">
                <router-link to="/display" class="nav-link text-white sidebar-link">
                    <i class="bi bi-eye-fill me-3"></i>
                    Display
                </router-link>
            </li>

            <li class="nav-item">
                <router-link to="/manage" class="nav-link text-white sidebar-link">
                    <i class="bi bi-gear-fill me-3"></i>
                    Manage
                </router-link>
            </li>
        </ul>
    </nav>
</template>

<style scoped>
/* 1. Thiết lập màu nền và giao diện cơ bản */
#sidebar {
    background-color: #212529 !important; /* Đổi màu nền từ 'bg-dark' mặc định sang màu than chì đậm hơn */
}

/* 2. Định kiểu cho các liên kết */
.sidebar-link {
    padding: 1rem 1.5rem; 
    color: #b0b8c4 !important; /* Màu chữ xám nhạt tinh tế */
    font-weight: 500;
    /* Transition cho độ mượt mà */
    transition: all 0.25s ease;
    border-radius: 0; /* Bỏ bo góc */
    border-left: 3px solid transparent; /* Chuẩn bị cho hiệu ứng active */
}

/* 3. Hiệu ứng Hover: Chỉ thay đổi màu nền và màu chữ */
.sidebar-link:hover {
    background-color: #343a40; /* Nền xám đậm hơn khi hover */
    color: #ffffff !important; /* Màu chữ trắng rõ ràng */
    /* Không dùng transform để giữ sự tối giản */
}

/* 4. Hiệu ứng Active (Khi liên kết được chọn) */
.router-link-active.sidebar-link {
    background-color: #343a40; /* Nền tối hơn, tương tự hover */
    color: #00bcd4 !important; /* Màu xanh ngọc (Teal) làm màu nhấn */
    font-weight: bold;
    border-left: 3px solid #00bcd4; /* Thanh màu xanh ngọc nổi bật bên trái */
}

/* Định kiểu icon */
.sidebar-link i {
    transition: color 0.25s ease;
}

/* Icon và Tiêu đề Sidebar */
.sidebar-header {
    border-bottom: 1px solid rgba(255, 255, 255, 0.08); /* Đường ngăn cách mỏng */
    color: #00bcd4; /* Cho tiêu đề một màu nhấn nhẹ */
}
.sidebar-header h3 {
    font-size: 1.5rem;
}

</style>