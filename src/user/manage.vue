<script setup>
import { computed, onMounted, ref, watch } from 'vue';
import axios from 'axios';
import { BASE_URL } from '../config.js';
import { useSongs } from '../service/ManageService.js';

// Trạng thái modal
const showModal = ref(false);
const isSubmitting = ref(false);
const isEditMode = ref(false); // ← QUAN TRỌNG: phân biệt thêm/sửa

// Form chung cho cả thêm và sửa
const form = ref({
  idLoiBaiHat: null,
  tenBaiHat: '',
  tacGia: '',
  soTrang: null,
  soSach: null,
  diepKhuc: '',
  trangThai: true,
  chiTiets: [{ thuTu: 1, noiDung: '' }]
});

// Lấy dữ liệu từ service
const { songs, isLoading, error, searchSongs } = useSongs();

// ------------------- THÊM / SỬA -------------------
const openAddModal = () => {
  isEditMode.value = false;
  resetForm();
  showModal.value = true;
};

const openEditModal = (song) => {
  isEditMode.value = true;
  // Đổ dữ liệu từ song (LoiBaiHatDTO) vào form
  form.value = {
    idLoiBaiHat: song.idLoiBaiHat,
    tenBaiHat: song.baiHat?.tenBaiHat || '',
    tacGia: song.baiHat?.tacGia || '',
    soTrang: song.baiHat?.soTrang || null,
    soSach: song.baiHat?.soSach || null,
    diepKhuc: song.diepKhuc || '',
    trangThai: song.trangThai,
    chiTiets: song.chiTiets?.length > 0
      ? song.chiTiets.map(ct => ({
          idLoiBaiHatChiTiet: ct.idLoiBaiHatChiTiet,
          thuTu: ct.thuTu,
          noiDung: ct.noiDung
        }))
      : [{ thuTu: 1, noiDung: '' }]
  };
  showModal.value = true;
};

const resetForm = () => {
  form.value = {
    idLoiBaiHat: null,
    tenBaiHat: '',
    tacGia: '',
    soTrang: null,
    soSach: null,
    diepKhuc: '',
    trangThai: true,
    chiTiets: [{ thuTu: 1, noiDung: '' }]
  };
};

// Thêm / xóa lời chi tiết
const addLoi = () => {
  const nextThuTu = form.value.chiTiets.length + 1;
  form.value.chiTiets.push({ thuTu: nextThuTu, noiDung: '' });
};

const removeLoi = (index) => {
  if (form.value.chiTiets.length > 1) {
    form.value.chiTiets.splice(index, 1);
    form.value.chiTiets.forEach((item, i) => item.thuTu = i + 1);
  }
};

// Gửi form (thêm hoặc sửa)
const submitForm = async () => {
  if (!form.value.tenBaiHat.trim() || !form.value.diepKhuc.trim()) {
    alert('Vui lòng nhập đầy đủ tên bài hát và điệp khúc!');
    return;
  }

  isSubmitting.value = true;
  try {
    let response;
    if (isEditMode.value) {
      // SỬA → PUT
      response = await axios.put(`${BASE_URL}/api/loi-bai-hat/${form.value.idLoiBaiHat}`, form.value);
      alert('Cập nhật bài hát thành công!');

      // Cập nhật trong danh sách
      const index = songs.value.findIndex(s => s.idLoiBaiHat === response.data.idLoiBaiHat);
      if (index !== -1) songs.value[index] = response.data;
    } else {
      // THÊM → POST
      response = await axios.post(`${BASE_URL}/api/loi-bai-hat`, form.value);
      alert('Thêm bài hát thành công!');
      songs.value.unshift(response.data); // thêm vào đầu
    }

    showModal.value = false;
  } catch (err) {
    const msg = err.response?.data?.message || err.message;
    alert('Lỗi: ' + msg);
  } finally {
    isSubmitting.value = false;
  }
};

// ------------------- TÌM KIẾM -------------------
const filters = ref({ tenBaiHat: '', soTrang: null, soSach: null });
let timer = null;

const doSearch = () => {
  clearTimeout(timer);
  timer = setTimeout(() => {
    searchSongs({
      tenBaiHat: filters.value.tenBaiHat || undefined,
      soTrang: filters.value.soTrang,
      soSach: filters.value.soSach
    });
  }, 400);
};

watch(filters, doSearch, { deep: true });
onMounted(() => searchSongs());

// ------------------- XÓA -------------------
const deleteSong = async (id, tenBaiHat) => {
  // Confirm trước khi xóa
  const confirmed = confirm(`Bạn có chắc chắn muốn xóa bài hát "${tenBaiHat}"? Thao tác này không thể hoàn tác!`);
  if (!confirmed) return;

  try {
    await axios.delete(`${BASE_URL}/api/loi-bai-hat/${id}`);
    alert('Xóa bài hát thành công!');
    
    // Xóa khỏi danh sách
    const index = songs.value.findIndex(s => s.idLoiBaiHat === id);
    if (index !== -1) songs.value.splice(index, 1);
  } catch (err) {
    const msg = err.response?.data?.message || err.message;
    alert('Lỗi khi xóa bài hát: ' + msg);
  }
};

const deleteLoiChiTiet = async (idChiTiet, idLoiBaiHat, thuTu) => {
  // Confirm trước khi xóa
  const confirmed = confirm(`Bạn có chắc chắn muốn xóa "Lời ${thuTu}"? Thao tác này không thể hoàn tác!`);
  if (!confirmed) return;

  try {
    await axios.delete(`${BASE_URL}/api/loi-bai-hat-chi-tiet/${idChiTiet}`);
    alert('Xóa lời chi tiết thành công!');
    
    // Xóa lời khỏi form (nếu đang sửa)
    if (isEditMode.value && form.value.idLoiBaiHat === idLoiBaiHat) {
      const index = form.value.chiTiets.findIndex(ct => ct.idLoiBaiHatChiTiet === idChiTiet);
      if (index !== -1 && form.value.chiTiets.length > 1) {
        form.value.chiTiets.splice(index, 1);
        form.value.chiTiets.forEach((item, i) => item.thuTu = i + 1);
      }
    }
  } catch (err) {
    const msg = err.response?.data?.message || err.message;
    alert('Lỗi khi xóa lời chi tiết: ' + msg);
  }
};
</script>

<template>
  <div class="container py-4 bg-light-subtle">
    <!-- Nút thêm mới -->
    <div class="d-flex justify-content-between align-items-center mb-4 p-3 bg-white rounded shadow-sm">
      <h2 class="m-0 text-primary fw-bold">
        <i class="fa-solid fa-music me-2"></i>Quản lý Bài hát
      </h2>
      <button @click="openAddModal" class="btn btn-primary shadow-sm">
        <i class="fa-solid fa-calendar-plus"></i> Thêm bài hát mới
      </button>
    </div>

    <!-- Modal chung Thêm / Sửa -->
    <transition name="modal-fade">
      <div v-if="showModal" class="modal-backdrop" @click="showModal = false">
        <div class="modal-dialog modal-xl modal-dialog-scrollable" @click.stop>
          <div class="modal-content shadow-lg" style="height: 90vh; max-height: 90vh;">
            <div class="modal-header" :class="isEditMode ? 'bg-dark ' : 'bg-dark '" style="color: white;">
              <h5 class="modal-title fw-bold fs-6">
                <i class="fas" :class="isEditMode ? 'fa-pen-to-square' : 'fa-plus-circle'"></i>
                {{ isEditMode ? 'Chỉnh sửa bài hát' : 'Thêm bài hát mới' }}
              </h5>
              <button type="button" class="btn-close btn-close-white" @click="showModal = false"></button>
            </div>

            <form @submit.prevent="submitForm" class="d-flex flex-column flex-grow-1">
              <div class="modal-body bg-light p-0 overflow-auto flex-grow-1">
                <div class="row g-0 overflow-auto">
                  <!-- Cột trái: Thông tin chung + Điệp khúc -->
                  <div class="col-lg-4 col-xl-3 border-end bg-white p-3 shadow-sm d-flex flex-column gap-3">
                    <!-- Thông tin chung -->
                    <div class="card shadow-sm border-0 bg-light-subtle">
                      <div class="card-header bg-transparent fw-bold text-primary border-bottom small py-2">
                        Thông tin chung
                      </div>
                      <div class="card-body p-2 small">
                        <div class="row g-2">
                          <div class="col-12">
                            <label class="form-label fw-bold text-muted mb-1">Tên bài hát <span class="text-danger">*</span></label>
                            <input v-model="form.tenBaiHat" type="text" class="form-control form-control-sm fw-bold" required />
                          </div>
                          <div class="col-12">
                            <label class="form-label text-muted mb-1">Tác giả</label>
                            <input v-model="form.tacGia" type="text" class="form-control form-control-sm" />
                          </div>
                          <div class="col-6">
                            <label class="form-label text-muted mb-1">Số trang</label>
                            <input v-model.number="form.soTrang" type="number" min="1" class="form-control form-control-sm" />
                          </div>
                          <div class="col-6">
                            <label class="form-label text-muted mb-1">Số sách</label>
                            <input v-model.number="form.soSach" type="number" min="1" class="form-control form-control-sm" />
                          </div>
                        </div>
                      </div>
                    </div>

                    <!-- Điệp khúc -->
                    <div class="card shadow-sm border-0 bg-light-subtle flex-fill">
                      <div class="card-header bg-transparent fw-bold text-success border-bottom small py-2">Điệp khúc</div>
                      <div class="card-body p-2 small d-flex flex-column">
                        <textarea v-model="form.diepKhuc" class="form-control flex-fill" style="min-height: 150px;" required></textarea>
                        <div class="mt-2">
                          <label class="form-label text-muted d-block mb-1">Vị trí ĐK</label>
                          <div class="form-check form-check-inline">
                            <input class="form-check-input" type="radio" v-model="form.trangThai" :value="true" id="dkTruoc" />
                            <label class="form-check-label" for="dkTruoc">Trước</label>
                          </div>
                          <div class="form-check form-check-inline">
                            <input class="form-check-input" type="radio" v-model="form.trangThai" :value="false" id="dkSau" />
                            <label class="form-check-label" for="dkSau">Sau</label>
                          </div>
                        </div>
                      </div>
                    </div>
                  </div>

                  <!-- Cột phải: Chi tiết lời -->
                  <div class="col-lg-8 col-xl-9 p-3 bg-light">
                    <div class="d-flex justify-content-between align-items-center mb-3">
                      <h5 class="m-0 fw-bold text-danger">Chi tiết Lời bài hát</h5>
                      <button type="button" @click="addLoi" class="btn btn-sm btn-primary shadow-sm">
                        <i class="fas fa-plus-circle me-1"></i> Thêm lời
                      </button>
                    </div>
                    <transition-group name="list" class="d-flex flex-column gap-3">
                      <div v-for="(loi, index) in form.chiTiets" :key="index" class="card shadow-sm border-0 position-relative list-item">
                        <span class="position-absolute top-0 start-0 badge rounded-pill bg-danger fs-6 shadow-sm"
                              style="z-index: 1; transform: translate(-30%, -30%); border: 2px solid white;">
                          #{{ index + 1 }}
                        </span>
                        <div class="card-body pt-4 pb-3 px-4">
                          <div class="d-flex align-items-start">
                            <textarea v-model="loi.noiDung" class="form-control form-control-lg fs-6" rows="5"
                                      :placeholder="`Nhập nội dung lời ${index + 1}...`" required
                                      style="resize: vertical; min-height: 120px;"></textarea>
                            <button v-if="form.chiTiets.length > 1" type="button" 
                                    @click="loi.idLoiBaiHatChiTiet ? deleteLoiChiTiet(loi.idLoiBaiHatChiTiet, form.idLoiBaiHat, index + 1) : removeLoi(index)"
                                    class="btn btn-outline-danger ms-3 d-flex align-items-center justify-content-center"
                                    style="width: 50px; height: 50px;">
                              <i class="fas fa-trash-alt fs-5"></i>
                            </button>
                          </div>
                        </div>
                      </div>
                    </transition-group>
                  </div>
                </div>
              </div>

              <div class="modal-footer bg-white py-2 shadow-lg border-top mt-auto">
                <button type="button" class="btn btn-light btn-sm px-3" @click="showModal = false">Hủy bỏ</button>
                <button type="submit" class="btn btn-success btn-sm px-4 fw-bold" :disabled="isSubmitting">
                  <span v-if="isSubmitting" class="spinner-border spinner-border-sm me-1"></span>
                  {{ isSubmitting ? 'Đang lưu...' : (isEditMode ? 'Cập nhật' : 'Lưu bài hát') }}
                </button>
              </div>
            </form>
          </div>
        </div>
      </div>
    </transition>

    <!-- Bộ lọc tìm kiếm -->
    <div class="card mb-4 shadow-sm border-0">
      <div class="card-header bg-white py-3">
        <h5 class="card-title m-0 text-secondary">Bộ lọc tìm kiếm</h5>
      </div>
      <div class="card-body bg-light-subtle">
        <div class="row g-3">
          <div class="col-md-5">
            <input v-model="filters.tenBaiHat" class="form-control" placeholder="Nhập tên bài hát..." />
          </div>
          <div class="col-md-3">
            <input v-model.number="filters.soTrang" type="number" class="form-control" placeholder="Số trang" />
          </div>
          <div class="col-md-3">
            <input v-model.number="filters.soSach" type="number" class="form-control" placeholder="Số sách" />
          </div>
          <div class="col-md-1 d-grid">
            <button @click="filters = {tenBaiHat:'', soTrang:null, soSach:null}; doSearch()"
                    class="btn btn-outline-secondary bg-white">
              <i class="fa-solid fa-rotate-left"></i>
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- Danh sách bài hát -->
    <div v-if="isLoading" class="text-center py-5">
      <div class="spinner-border text-primary" style="width: 3rem; height: 3rem;"></div>
    </div>
    <div v-else-if="error" class="alert alert-danger">{{ error }}</div>
    <div v-else class="card shadow-sm border-0">
      <div class="card-header bg-white py-3 d-flex align-items-center border-bottom border-primary border-3">
        <h5 class="card-title m-0 text-primary fw-bold">Danh sách Bài hát</h5>
        <span class="badge bg-primary-subtle text-primary ms-3 rounded-pill">{{ songs.length }} bài</span>
      </div>
      <div class="card-body p-0">
        <table class="table table-hover mb-0">
          <thead class="table-light text-primary">
            <tr>
              <th>ID</th>
              <th>Tên bài hát</th>
              <th>Tác giả</th>
              <th class="text-center">Trang</th>
              <th class="text-center">Sách</th>
              <th class="text-center">Thao tác</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="s in songs" :key="s.idLoiBaiHat">
              <td>#{{ s.baiHat?.idBaiHat }}</td>
              <td><strong>{{ s.baiHat?.tenBaiHat }}</strong></td>
              <td>{{ s.baiHat?.tacGia || '—' }}</td>
              <td class="text-center">{{ s.baiHat?.soTrang ?? '-' }}</td>
              <td class="text-center">{{ s.baiHat?.soSach ?? '-' }}</td>
              <td class="text-center">
                <button @click="openEditModal(s)" class="btn btn-outline-primary btn-sm" title="Sửa">
                  <i class="fa-solid fa-pen-to-square"></i>
                </button>
                <button @click="deleteSong(s.idLoiBaiHat, s.baiHat?.tenBaiHat)" class="btn btn-outline-danger btn-sm ms-1" title="Xóa">
                  <i class="fa-solid fa-trash"></i>
                </button>
              </td>
            </tr>
            <tr v-if="!songs.length">
              <td colspan="6" class="text-center py-4 text-muted">Không có dữ liệu</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* Backdrop tối màu */
/* ===================== */
/* MODERN – CLEAN THEME  */
/* ===================== */

/* Backdrop mờ hiện đại */
.modal-backdrop {
  position: fixed;
  top: 0; left: 0; right: 0; bottom: 0;
  background-color: rgba(0, 0, 0, 0.35);
  backdrop-filter: blur(4px);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1055;
  padding: 1rem;
}

/* Modal mềm + bo góc đẹp */
.modal-content {
  border-radius: 16px !important;
  border: none !important;
}

/* Header modal – màu xám than hiện đại */
.modal-header {
  flex-shrink: 0;
  background: #1f1f1f !important;
  color: #fff;
  padding: 14px 20px;
}

/* Nút to, dễ bấm */
.modal-footer .btn {
  padding: 10px 18px !important;
  font-size: 0.95rem !important;
  border-radius: 10px !important;
}

/* Table – tinh giản, hiện đại */
table.table {
  border-collapse: separate !important;
  border-spacing: 0 6px !important;
}

table.table tbody tr {
  background: #fff;
  border-radius: 10px;
  transition: 0.2s;
}

table.table tbody tr:hover {
  background: #f5f7fa !important;
  transform: translateY(-2px);
}

/* Header bảng */
table thead {
  background: #f8f9fc !important;
  border-bottom: 1px solid #e5e7eb !important;
}

table thead th {
  font-weight: 600;
  color: #334155;
}

/* Cards */
.card {
  border-radius: 14px !important;
  border: none !important;
}

.card-header {
  border-radius: 14px 14px 0 0 !important;
  background: #ffffff !important;
  font-weight: 600;
}

/* Shadow kiểu mới */
.shadow-sm {
  box-shadow: 0px 2px 6px rgba(0,0,0,0.06) !important;
}

/* Input hiện đại */
.form-control {
  border-radius: 10px !important;
  border: 1px solid #d1d5db !important;
  transition: 0.2s;
}

.form-control:focus {
  border-color: #6366f1 !important;
  box-shadow: 0 0 0 3px rgba(99,102,241,0.15) !important;
}

/* Nút mềm */
.btn {
  border-radius: 10px !important;
  font-weight: 500 !important;
}

.btn-primary {
  background: #6366f1 !important;
  border-color: #6366f1 !important;
}

.btn-outline-primary {
  border-color: #6366f1 !important;
  color: #6366f1 !important;
}

.btn-outline-primary:hover {
  background: #6366f1 !important;
  color: #fff !important;
}

.btn-light {
  background: #f1f5f9 !important;
  border: 1px solid #cbd5e1 !important;
}
.btn-light:hover {
  background: #e2e8f0 !important;
}
/* Badge hiện đại */
.badge {
  font-size: 0.75rem;
  padding: 6px 10px;
  border-radius: 8px;
}

/* Tag số thứ tự bên trái card lời */
.list-item .badge {
  font-size: 0.8rem !important;
  background: #ef4444 !important;
}

.modal-body {
  overflow-y: auto !important;
  max-height: calc(90vh - 120px); /* header + footer */
  padding: 0 !important;
}

/* Scrollbar đẹp */
.modal-body .overflow-auto::-webkit-scrollbar {
  width: 8px;
}
.modal-body .overflow-auto::-webkit-scrollbar-thumb {
  background: #cbd5e1;
  border-radius: 10px;
}
.modal-body .overflow-auto::-webkit-scrollbar-thumb:hover {
  background: #94a3b8;
}

/* Animation modal */
.modal-fade-enter-active,
.modal-fade-leave-active {
  transition: all 0.25s ease;
}
.modal-fade-enter-from,
.modal-fade-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

/* Animation danh sách lời */
.list-enter-active,
.list-leave-active {
  transition: all 0.35s ease;
}
.list-enter-from,
.list-leave-to {
  opacity: 0;
  transform: translateY(15px);
}
.modal-body::-webkit-scrollbar {
  width: 8px;
}
.modal-body::-webkit-scrollbar-thumb {
  background: #cbd5e1;
  border-radius: 8px;
}
.modal-body::-webkit-scrollbar-thumb:hover {
  background: #94a3b8;
}
</style>