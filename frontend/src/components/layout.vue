<script setup>
import Sidebar from './sidebar.vue'; // Đảm bảo đường dẫn này đúng
</script>

<template>
    <div class="d-flex" id="wrapper">
        
        <Sidebar /> 

        <div id="page-content-wrapper" class="flex-grow-1 p-4">
            <router-view />
        </div>
    </div>
</template>

<style scoped>
#wrapper {
    /* Đảm bảo wrapper chiếm toàn bộ chiều cao để sidebar cũng chiếm hết chiều cao */
    min-height: 100vh;
    width: 100%;
}

/* Đảm bảo nội dung chính sẽ lấp đầy phần còn lại */
#page-content-wrapper {
    min-width: 0; /* Cho phép nội dung co giãn */
}
</style>

<style>
/* Đảm bảo CSS này áp dụng cho #sidebar để nó không bị ẩn */
#sidebar {
    min-width: 250px;
    max-width: 250px;
    min-height: 100vh; /* Rất quan trọng để cố định chiều cao */
    /* ... các style khác của sidebar ... */
}
</style>