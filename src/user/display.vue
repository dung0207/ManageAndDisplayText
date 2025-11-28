<template>
  <div class="container-fluid py-3 slide-viewer-app bg-light">
    <!-- ==================== MAIN LAYOUT ==================== -->
    <div class="row main-layout-container mb-4">
      <!-- ==================== MÀN HÌNH CHÍNH (DROP ZONE TOÀN BỘ) ==================== -->
      <div
        class="col-lg-9 main-screen-container"
        @drop="onDrop"
        @dragover.prevent
        @dragenter.prevent="dragOverMain = true"
        @dragleave.prevent="dragOverMain = false"
        :class="{ 'drag-over-main': dragOverMain }"
      >
        <div v-if="currentSlide" class="slide-wrapper">
          <div class="scaled-slide-container" :style="slideContainerStyle">
            <SlideContent
              :title="currentSlide.title"
              :infoRaw="currentSlide.infoRaw"
              :backgroundImage="currentSlide.backgroundImage"
              :is-editing="!isPresenting"
              @update:title="updateContent($event, 'title')"
              @update:infoRaw="updateContent($event, 'infoRaw')"
              @set-current-field="setCurrentField"
            />
          </div>
        </div>

        <!-- Hint khi kéo thả -->
        <div v-if="dragOverMain" class="drop-hint">
          <i class="bi bi-cloud-arrow-down-fill"></i>
          <p>Thả ảnh để làm nền slide</p>
        </div>
      </div>

      <!-- ==================== SIDEBAR ==================== -->
      <div class="col-lg-3 sidebar">
        <div class="p-3 bg-white rounded-3 shadow-sm sticky-top" style="top: 20px">
          <h3 class="border-bottom pb-2 mb-3">Chỉnh sửa</h3>

          <!-- Căn chỉnh -->
          <div class="style-group border p-3 rounded mb-3">
            <h4>Căn chỉnh</h4>
            <div class="btn-group w-100" role="group">
              <button class="btn btn-outline-primary" @click="applyBlockStyle('left')">Left</button>
              <button class="btn btn-outline-primary" @click="applyBlockStyle('center')">Center</button>
              <button class="btn btn-outline-primary" @click="applyBlockStyle('right')">Right</button>
            </div>
          </div>

          <!-- Định dạng -->
          <div class="style-group border p-3 rounded mb-3">
            <h4>Định dạng</h4>
            <div class="btn-group w-100" role="group">
              <button class="btn btn-outline-secondary" @click="applyInlineStyle('bold')">Bold</button>
              <button class="btn btn-outline-secondary" @click="applyInlineStyle('italic')">Italic</button>
            </div>
          </div>

          <!-- ==================== UPLOAD ẢNH ==================== -->
          <div class="mb-3">
            <label class="btn btn-info w-100 text-white">
              <i class="bi bi-image"></i> Thêm ảnh từ máy tính
              <input type="file" accept="image/*" multiple hidden @change="onFileChange" />
            </label>
          </div>

          <!-- ==================== DANH SÁCH ẢNH - CUỘN NGANG MƯỢT ==================== -->
          <div v-if="uploadedImages.length" class="uploaded-images mb-3">
            <h5 class="text-muted small mb-2">Kéo ảnh vào slide → làm nền</h5>
            <div class="image-scroll-container">
              <div
                v-for="(img, index) in uploadedImages"
                :key="index"
                class="image-item-horizontal"
                draggable="true"
                @dragstart="onDragStart($event, img.url)"
              >
                <img :src="img.url" alt="bg" />
                <button class="btn-delete" @click.stop="removeUploadedImage(index)" title="Xóa">×</button>
              </div>
            </div>
          </div>

          <!-- Nút database -->
          <button class="btn btn-success w-100 mt-3" @click="fetchDataAndShowTable">
            {{ showSongTable ? "Ẩn bảng" : "Get data from Database" }}
          </button>

          <!-- Nút trình chiếu -->
          <div class="d-grid gap-2 mt-3">
            <button
              class="btn btn-lg"
              :class="isPresenting ? 'btn-danger' : 'btn-primary'"
              @click="togglePresentation"
            >
              {{ isPresenting ? "Thoát (ESC)" : "Trình chiếu" }}
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- ==================== THUMBNAIL BAR ==================== -->
    <div class="row w-100 mb-3">
      <div class="col-12 bg-white p-3 rounded-3 shadow-sm d-flex overflow-auto thumbnail-container">
        <div
          v-for="(slide, idx) in slides"
          :key="slide.id"
          :class="['thumbnail-slide me-2', { 'active-thumb': slide.id === activeSlideId }]"
          @click="setActiveSlide(slide.id)"
        >
          <img v-if="slide.thumbnailImage" :src="slide.thumbnailImage" class="thumbnail-image" alt="thumb" />
          <div v-else class="slide-content-preview text-center">Loading...</div>
          <span class="badge bg-secondary slide-number">{{ idx + 1 }}</span>
        </div>
      </div>
    </div>

    <!-- ==================== MODAL BẢNG ==================== -->
    <div v-if="showSongTable" class="modal d-block" tabindex="-1" style="background: rgba(0,0,0,0.5)">
      <div class="modal-dialog modal-lg">
        <div class="modal-content">
          <div class="modal-header">
            <h5 class="modal-title">Danh Sách Bài Hát</h5>
            <button type="button" class="btn-close" @click="showSongTable = false"></button>
          </div>
          <div class="modal-body">
            <div v-if="isLoading" class="alert alert-info">Đang tải dữ liệu...</div>
            <div v-else-if="error" class="alert alert-danger">{{ error }}</div>
            <div v-else-if="!baiHats.length" class="alert alert-warning">Không có bài hát nào.</div>
            <div v-else class="table-responsive">
              <table class="table table-striped table-bordered">
                <thead>
                  <tr>
                    <th>STT</th><th>Tên Bài Hát</th><th>Tác Giả</th><th>Số Trang</th><th>Số Sách</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="(song, idx) in baiHats" :key="song.id" @click="selectSong(song)" class="song-row">
                    <td>{{ idx + 1 }}</td>
                    <td><strong>{{ song.baiHat?.tenBaiHat ?? "N/A" }}</strong></td>
                    <td>{{ song.baiHat?.tacGia ?? "N/A" }}</td>
                    <td>{{ song.baiHat?.soTrang ?? "-" }}</td>
                    <td>{{ song.baiHat?.soSach ?? "-" }}</td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
          <div class="modal-footer">
            <button class="btn btn-secondary" @click="showSongTable = false">Đóng</button>
          </div>
        </div>
      </div>
    </div>

    <!-- ==================== TRÌNH CHIẾU (CŨNG CÓ DROP ZONE) ==================== -->
    <div
      v-if="isPresenting"
      class="presentation-mode"
      @click="nextSlide"
      @drop="onDrop"
      @dragover.prevent
      @dragenter.prevent="dragOverMain = true"
      @dragleave.prevent="dragOverMain = false"
    >
      <SlideContent
        :title="currentPresentationSlide.title"
        :infoRaw="currentPresentationSlide.infoRaw"
        :backgroundImage="currentPresentationSlide.backgroundImage"
        class="presentation-slide-wrapper"
      />
      <button class="btn-exit-presentation" @click.stop="togglePresentation">Thoát</button>
      <div class="slide-counter">{{ currentSlideIndex + 1 }} / {{ slides.length }}</div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick } from "vue";
import { getSongs, getSongDetails, formatSongTitle } from "../service/ManageService";
import SlideContent from "./content.vue";
import html2canvas from "html2canvas";

/* ==================== STATE ==================== */
const slides = ref([]);
const activeSlideId = ref(null);
let nextSlideId = 1;
const scaleFactor = ref(1);
const dragOverMain = ref(false);

const uploadedImages = ref([]); // { url: string }

const showSongTable = ref(false);
const { baiHats, isLoading, error, fetchBaiHats } = getSongs();

const isPresenting = ref(false);
const currentSlideIndex = ref(0);
const currentFieldName = ref(null);

/* ==================== COMPUTED ==================== */
const currentSlide = computed(() => slides.value.find(s => s.id === activeSlideId.value) || {});
const currentPresentationSlide = computed(() => slides.value[currentSlideIndex.value] || {});

const slideContainerStyle = computed(() => {
  const w = 1920;
  const h = 1080;
  if (isPresenting.value) {
    return { width: "100%", height: "100%", transform: "scale(1)", transformOrigin: "top left" };
  }
  return {
    transform: `scale(${scaleFactor.value})`,
    width: `${w}px`,
    height: `${h}px`,
    transformOrigin: "top left",
  };
});

/* ==================== SCALE ==================== */
const calculateScaleFactor = () => {
  nextTick(() => {
    const container = document.querySelector(".slide-wrapper");
    if (container) {
      scaleFactor.value = container.clientWidth / 1920;
    }
  });
};

/* ==================== UPLOAD & DRAG DROP ==================== */
const onFileChange = (e) => {
  const files = Array.from(e.target.files);
  files.forEach(file => {
    if (file.type.startsWith("image/")) {
      const reader = new FileReader();
      reader.onload = ev => {
        uploadedImages.value.push({ url: ev.target.result });
      };
      reader.readAsDataURL(file);
    }
  });
  e.target.value = "";
};

const removeUploadedImage = index => uploadedImages.value.splice(index, 1);

const onDragStart = (e, url) => {
  e.dataTransfer.setData("imageUrl", url);
};

const onDrop = (e) => {
  e.preventDefault();
  dragOverMain.value = false;

  // Lấy URL từ drag trong app
  let url = e.dataTransfer.getData("imageUrl");

  // Nếu kéo trực tiếp file từ máy tính (không qua upload)
  if (!url && e.dataTransfer.files.length) {
    const file = e.dataTransfer.files[0];
    if (file.type.startsWith("image/")) {
      const reader = new FileReader();
      reader.onload = ev => {
        url = ev.target.result;
        applyBackground(url);
      };
      reader.readAsDataURL(file);
      return;
    }
  }

  if (url) applyBackground(url);
};

const applyBackground = (url) => {
  if (currentSlide.value) {
    currentSlide.value.backgroundImage = url;
    nextTick(() => updateSlideThumbnail(currentSlide.value.id));
  }
};

/* ==================== SLIDE MANAGEMENT ==================== */
const addNewSlide = (payload = {}) => {
  const slide = {
    id: nextSlideId++,
    title: payload.title || "",
    infoRaw: payload.infoRaw || "",
    project: payload.project || "",
    thumbnailImage: "",
    backgroundImage: payload.backgroundImage || "",
    fieldStyles: {},
  };
  slides.value.push(slide);
  if (slides.value.length === 1) activeSlideId.value = slide.id;

  nextTick(() => {
    updateSlideThumbnail(slide.id);
    calculateScaleFactor();
  });
};

const addSlide = () => addNewSlide({ title: "Slide mới", infoRaw: "Nội dung..." });

const setActiveSlide = (id) => {
  activeSlideId.value = id;
  if (isPresenting.value) {
    currentSlideIndex.value = slides.value.findIndex(s => s.id === id);
  }
  updateSlideThumbnail(id);
};

/* ==================== CONTENT & STYLE ==================== */
const setCurrentField = (field) => currentFieldName.value = field;

const updateContent = (newContent, field) => {
  if (currentSlide.value) {
    currentSlide.value[field] = newContent.replace(/<div\b[^>]*>(.*?)<\/div>/gs, "$1<br>");
    nextTick(() => updateSlideThumbnail(currentSlide.value.id));
  }
};

const applyInlineStyle = (cmd) => document.execCommand(cmd, false, null);
const applyBlockStyle = (align) => {
  document.execCommand("justify" + align.charAt(0).toUpperCase() + align.slice(1), false, null);
};

/* ==================== THUMBNAIL ==================== */
const updateSlideThumbnail = async (id) => {
  if (activeSlideId.value !== id) return;
  await nextTick();
  const el = document.querySelector(".scaled-slide-container");
  if (!el) return;

  try {
    const canvas = await html2canvas(el, {
      useCORS: true,
      scale: 0.2,
      backgroundColor: "#000000",
      logging: false,
    });
    const slide = slides.value.find(s => s.id === id);
    if (slide) slide.thumbnailImage = canvas.toDataURL("image/png");
  } catch (err) {
    console.error("html2canvas error:", err);
  }
};

/* ==================== DATABASE & SONG - CHIA SLIDE THEO 5 DÒNG ==================== */
const fetchDataAndShowTable = async () => {
  if (showSongTable.value) {
    showSongTable.value = false;
    return;
  }
  showSongTable.value = true;
  await fetchBaiHats();
};

const selectSong = async (song) => {
  try {
    // song.idLoiBaiHat → vì trong danh sách bạn dùng idLoiBaiHat
    const data = await getSongDetails(song.idLoiBaiHat)  // ← SỬA: dùng idLoiBaiHat

    slides.value = []
    nextSlideId = 1

    // Tạo slide đầu tiên với tiêu đề đẹp
    const formattedTitle = formatSongTitle(song.baiHat)

    addNewSlide({
      title: formattedTitle,
      infoRaw: data.slides[0]?.infoRaw || "",
    })

    data.slides.slice(1).forEach(s => addNewSlide(s))

    if (slides.value.length > 0) {
      activeSlideId.value = slides.value[0].id
      await updateSlideThumbnail(activeSlideId.value)
    }

    showSongTable.value = false
  } catch (e) {
    alert("Không tải được lời bài hát: " + e.message)
  }
}

/* ==================== PRESENTATION ==================== */
const togglePresentation = () => {
  isPresenting.value = !isPresenting.value;
  if (isPresenting.value) {
    enterFullscreen();
    currentSlideIndex.value = slides.value.findIndex(s => s.id === activeSlideId.value);
  } else {
    exitFullscreen();
    calculateScaleFactor();
  }
};

const enterFullscreen = () => {
  const el = document.documentElement;
  el.requestFullscreen?.() || el.webkitRequestFullscreen?.() || el.msRequestFullscreen?.();
};

const exitFullscreen = () => {
  document.exitFullscreen?.() || document.webkitExitFullscreen?.() || document.msExitFullscreen?.();
};

const nextSlide = () => {
  if (currentSlideIndex.value < slides.value.length - 1) {
    currentSlideIndex.value++;
    activeSlideId.value = slides.value[currentSlideIndex.value].id;
  }
};

const prevSlide = () => {
  if (currentSlideIndex.value > 0) {
    currentSlideIndex.value--;
    activeSlideId.value = slides.value[currentSlideIndex.value].id;
  }
};

const handleKeydown = (e) => {
  if (!isPresenting.value) return;
  if (e.key === "ArrowRight" || e.key === " ") nextSlide();
  if (e.key === "ArrowLeft") prevSlide();
  if (e.key === "Escape") togglePresentation();
};

/* ==================== LIFECYCLE ==================== */
onMounted(() => {
  addSlide();
  window.addEventListener("keydown", handleKeydown);
  window.addEventListener("resize", calculateScaleFactor);
  document.addEventListener("fullscreenchange", () => {
    if (!document.fullscreenElement && isPresenting.value) {
      isPresenting.value = false;
      calculateScaleFactor();
    }
  });
  calculateScaleFactor();
});

onUnmounted(() => {
  window.removeEventListener("keydown", handleKeydown);
  window.removeEventListener("resize", calculateScaleFactor);
});
</script>

<style scoped>
/* ==================== LAYOUT ==================== */
.slide-viewer-app { font-family: Arial, sans-serif; min-height: 100vh; }
.main-screen-container {
  position: relative;
  background: #bac298;
  padding: 20px;
  border-radius: 12px;
  height: 70vh;
  max-height: 800px;
  transition: background 0.3s;
}
.drag-over-main { background: rgba(255, 102, 0, 0.4) !important; }
.slide-wrapper {
  height: 100%;
  aspect-ratio: 16 / 9;
  border-radius: 8px;
  overflow: hidden;
  position: relative;
  display: flex;
}
.scaled-slide-container { position: absolute; transform-origin: top left; }

/* Hint thả ảnh */
.drop-hint {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  background: rgba(0,0,0,0.5);
  color: white;
  font-size: 1.8rem;
  pointer-events: none;
  z-index: 20;
}
.drop-hint i { font-size: 5rem; margin-bottom: 1rem; opacity: 0.9; }

/* ==================== SIDEBAR - ẢNH CUỘN NGANG ==================== */
.image-scroll-container {
  display: flex;
  overflow-x: auto;
  gap: 12px;
  padding: 8px 0;
  scroll-snap-type: x mandatory;
  scrollbar-width: thin;
}
.image-scroll-container::-webkit-scrollbar { height: 8px; }
.image-scroll-container::-webkit-scrollbar-track { background: #f1f1f1; border-radius: 4px; }
.image-scroll-container::-webkit-scrollbar-thumb { background: #aaa; border-radius: 4px; }

.image-item-horizontal {
  flex: 0 0 110px;
  height: 110px;
  position: relative;
  border-radius: 10px;
  overflow: hidden;
  cursor: grab;
  box-shadow: 0 4px 12px rgba(0,0,0,0.25);
  scroll-snap-align: start;
  transition: transform 0.2s;
}
.image-item-horizontal:hover { transform: scale(1.05); }
.image-item-horizontal img { width: 100%; height: 100%; object-fit: cover; }
.image-item-horizontal:active { cursor: grabbing; }
.btn-delete {
  position: absolute;
  top: 6px; right: 6px;
  width: 26px; height: 26px;
  padding: 0; line-height: 24px;
  background: rgba(220,53,69,0.9);
  color: white;
  border: none;
  border-radius: 50%;
  font-size: 16px;
  font-weight: bold;
}

/* ==================== THUMBNAIL BAR ==================== */
.thumbnail-container { flex-wrap: nowrap; }
.thumbnail-slide {
  flex: 0 0 auto; width: 120px; height: 80px;
  background: #fff; border: 2px solid #ccc;
  position: relative; cursor: pointer;
  overflow: hidden; border-radius: 6px;
}
.thumbnail-slide.active-thumb { border-color: #FF6600; border-width: 4px; }
.thumbnail-image { width: 100%; height: 100%; object-fit: cover; }
.slide-number { position: absolute; bottom: 4px; left: 6px; }

/* ==================== PRESENTATION ==================== */
.presentation-mode {
  position: fixed; inset: 0; background: #000;
  display: flex; justify-content: center; align-items: center;
  z-index: 9999; cursor: pointer;
}
.presentation-slide-wrapper { width: 100vw; height: 100vh; }
.btn-exit-presentation {
  position: absolute; top: 20px; right: 20px;
  background: rgba(255,255,255,0.2); color: white;
  padding: 12px 24px; border: none; border-radius: 8px; font-size: 1rem;
}
.slide-counter {
  position: absolute; bottom: 20px; right: 20px;
  background: rgba(0,0,0,0.6); color: white;
  padding: 10px 20px; border-radius: 30px; font-size: 1.3rem;
}

/* Background slide (content.vue cần có .main-slide) */
.main-slide {
  background-size: cover !important;
  background-position: center !important;
  background-repeat: no-repeat !important;
}
</style>