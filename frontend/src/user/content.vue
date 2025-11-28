<template>
  <div class="main-slide" :style="mainSlideStyle">
    <div class="slide-content">
      <div 
        class="slide-title" 
        :contenteditable="isEditing"
        @input="$emit('update:title', $event.target.innerHTML)"
        @focus="$emit('set-current-field', 'title')"
        v-html="title"
      ></div>
      <div 
        class="slide-info" 
        :contenteditable="isEditing"
        @input="$emit('update:infoRaw', $event.target.innerHTML)"
        @focus="$emit('set-current-field', 'infoRaw')"
        v-html="infoRaw"
      ></div>
    </div>
  </div>
</template>

<script setup>
import { defineProps, defineEmits, computed } from 'vue';

const props = defineProps({
  title: { type: String, default: '' },
  infoRaw: { type: String, default: '' },
  isEditing: { type: Boolean, default: false }, // Xác định có ở chế độ chỉnh sửa không
  backgroundImage: { type: String, default: '' }
});

const emit = defineEmits(['update:title', 'update:infoRaw', 'set-current-field']);

const mainSlideStyle = computed(() => {
  return props.backgroundImage ? { backgroundImage: `url(${props.backgroundImage})`, backgroundSize: 'cover', backgroundPosition: 'center' } : {};
});
</script>

<style scoped>
/* Kích thước ảo cố định 1920x1080 để font size dựa trên đó */
.main-slide {
  width: 1920px;
  height: 1080px;
  position: relative;
  overflow: hidden;
  background: #ffffff;
  color: #fff;
  /* Thêm 2 dòng này */
  background-size: cover;
  background-position: center;
}

.slide-content {
 position: absolute;
 top: 0; left: 0; width: 100%; height: 100%;
 display: flex;
 flex-direction: column;
 justify-content: flex-start;
 align-items: center;
 /* 3vh và 4vw chuyển sang PX tương ứng với 1920x1080 */
 padding: 30px 30px; 
 box-sizing: border-box;
 overflow: hidden;
}

/* Bật/Tắt chế độ chỉnh sửa */
[contenteditable="true"] {
    cursor: text;
    border: 2px dotted rgba(255, 255, 255, 0.4);
    min-height: 40px;
}
[contenteditable="true"]:focus {
    outline: none;
    border: 2px solid #FF6600;
}
.slide-title {
  font-size: 30px ;
  font-weight: 700 ;
  margin: 0 0 16px 0;
  text-align: center;
  width: 100%;
  line-height: 1.2;
  color: #ff5100;
}

/* DỌNG TIÊU ĐỀ - NẰM NGANG 1 DÒNG */
::v-deep .slide-title {
  display: flex !important;
  justify-content: center !important;
  align-items: center !important;
  flex-wrap: nowrap !important;
  gap: 20px !important;
  white-space: nowrap !important;
  overflow: hidden !important;
  text-overflow: ellipsis !important;
}

::v-deep .slide-title .song-name {
  font-size: 40px !important;
  font-weight: 900 !important;
  color: #ff5100 !important;
  flex-shrink: 0 !important;
}

::v-deep .slide-title .song-meta {
  font-size: 30px !important;
  font-weight: 400 !important;
  color: #7a7979 !important;
  font-style: italic !important;
  flex-shrink: 0 !important;
  white-space: nowrap !important;
}

.slide-info {
 /* 3.2vw ≈ 61px */
 font-size: 118px;
 line-height: 1.6;
 margin: 0;
 flex: 1;
 width: 100%;
 text-align: justify;
 color: #000000;
 overflow: hidden;
}
</style>