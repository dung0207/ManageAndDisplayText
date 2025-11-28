import { computed, ref } from 'vue'
import axios from 'axios'
import { BASE_URL } from '../config.js'
// import { pa } from 'element-plus/es/locale'
// import { files } from '@vue/eslint-config-prettier/skip-formatting'

// Thêm vào cuối file, trước export
export const formatSongTitle = (baiHat) => {
  const ten = baiHat.tenBaiHat?.trim() || 'Không tên'
  const tacGia = baiHat.tacGia?.trim()
  const soTrang = baiHat.soTrang
  const soSach = baiHat.soSach

  const parts = []
  if (tacGia) parts.push(tacGia)
  if (soTrang) parts.push(soTrang)
  if (soSach) parts.push(soSach)

  const subtitle = parts.length > 0 ? ` (${parts.join('; ')})` : ''

  return `<span class="song-name">${ten}</span><span class="song-meta">${subtitle}</span>`
}
  

export function useSongs() {
  const songs = ref([]) // mỗi phần tử là 1 LoiBaiHat đầy đủ
  const isLoading = ref(false)
  const error = ref(null)

  const diepKhucs = computed(() => songs.value) // computed (Biến tính toán) từ songs, songs.value vì songs là ref[] nên .value để lấy mảng bên trong

  const loiChiTiets = computed(() => {
    // flatten mảng các lời chi tiết từ tất cả bài hát
    return songs.value.flatMap(s => (s.chiTiets || []).map(ct => ({
      // .flatMap để lấy tất cả lời chi tiết từ mỗi bài hát và gộp vào 1 mảng duy nhất  
        ...ct,
        loiBaiHat: { idLoiBaiHat: s.idLoiBaiHat } // chỉ giữ id để tránh vòng lặp vô hạn
      }))
    ).sort((a, b) => a.thuTu - b.thuTu) // sắp xếp theo thứ tự
  });
  
  const searchSongs = async (filters = {}) => {
    try {
      isLoading.value = true
      error.value = null

      const params = new URLSearchParams() // tạo chuỗi query
      // chỉ thêm vào url nếu có giá trị
      if(filters.tenBaiHat?.trim()) {
        params.append('tenBaiHat', filters.tenBaiHat.trim())
      }
      if(filters.soTrang != null && filters.soTrang !== '') {
        params.append('soTrang', filters.soTrang)
      }
      if(filters.soSach != null && filters.soSach !== '') {
        params.append('soSach', filters.soSach)
      }
      let url = '';
      if (params.toString()) {
        url = `${BASE_URL}/api/loi-bai-hat/search?${params.toString()}`
      } else {
        url = `${BASE_URL}/api/loi-bai-hat`
      }

      console.log('đang gọi',url)

      // gọi api
      const response = await axios.get(url)
      songs.value = Array.isArray(response.data) ? response.data : []
      
    } catch (err) {
      error.value = 'Lỗi rồi: ' + (err.response?.data?.message || err.message)
      songs.value = []        // nếu lỗi thì xóa danh sách
    } finally {
      isLoading.value = false // tắt loading dù thành công hay thất bại
    }
  }
  // Đổi tên fetchSongs thành searchSongs trong return
  return { songs, isLoading, error, searchSongs, diepKhucs, loiChiTiets };
}

export function getSongs() {
  const baiHats = ref([])
  const isLoading = ref(false)
  const error = ref(null)

  const fetchBaiHats = async () => {
    try {
      isLoading.value = true
      error.value = null
      const { data } = await axios.get(`${BASE_URL}/api/loi-bai-hat`)
      baiHats.value = data
    } catch (err) {
      error.value = 'Không thể tải dữ liệu'
      console.error(err)
    } finally {
      isLoading.value = false
    }
  }

  return { baiHats, isLoading, error, fetchBaiHats }
}

/**
 * TỰ ĐỘNG lấy CSS thực tế từ .slide-info trên DOM
 * Không cần hard-code, tự nhận biết khi CSS thay đổi!
 */
const getSlideInfoStyles = () => {
  // Tìm element .slide-info thực tế trên trang
  let slideInfoEl = document.querySelector('.slide-info');
  
  // Nếu chưa có, tạo tạm để lấy style
  const isTemporary = !slideInfoEl;
  if (isTemporary) {
    const tempSlide = document.createElement('div');
    tempSlide.className = 'main-slide';
    tempSlide.style.cssText = 'position: absolute; visibility: hidden; width: 1920px; height: 1080px;';
    
    const tempContent = document.createElement('div');
    tempContent.className = 'slide-content';
    
    slideInfoEl = document.createElement('div');
    slideInfoEl.className = 'slide-info';
    slideInfoEl.textContent = 'Test';
    
    tempContent.appendChild(slideInfoEl);
    tempSlide.appendChild(tempContent);
    document.body.appendChild(tempSlide);
  }
  
  // Lấy computed style THỰC TẾ
  const computedStyle = window.getComputedStyle(slideInfoEl);
  const parentStyle = window.getComputedStyle(slideInfoEl.parentElement);
  
  const fontSize = parseFloat(computedStyle.fontSize);
  const lineHeight = parseFloat(computedStyle.lineHeight) / fontSize; // Convert về số
  const width = parseFloat(computedStyle.width);
  const fontFamily = computedStyle.fontFamily;
  const fontWeight = computedStyle.fontWeight;
  const textAlign = computedStyle.textAlign;
  
  // Lấy padding từ parent (.slide-content)
  const paddingLeft = parseFloat(parentStyle.paddingLeft);
  const paddingRight = parseFloat(parentStyle.paddingRight);
  
  // Cleanup nếu là temporary
  if (isTemporary) {
    slideInfoEl.parentElement.parentElement.remove();
  }
  
  console.log('📐 Auto-detected CSS:', {
    fontSize: `${fontSize}px`,
    lineHeight,
    width: `${width}px`,
    fontFamily,
    fontWeight,
    textAlign,
    padding: `${paddingLeft}px + ${paddingRight}px`
  });
  
  return {
    fontSize,
    lineHeight,
    maxWidth: width,
    fontFamily,
    fontWeight,
    textAlign
  };
};

/**
 * Đếm số dòng thực tế mà text sẽ chiếm trên slide
 * SỬ DỤNG CSS TỰ ĐỘNG từ getSlideInfoStyles()
 */
const countActualLines = (text, styles) => {
  const { fontSize, lineHeight, maxWidth, fontFamily, fontWeight, textAlign } = styles;
  
  // Tạo element ẩn với CSS CHÍNH XÁC từ .slide-info
  const testDiv = document.createElement('div');
  testDiv.style.cssText = `
    position: absolute;
    visibility: hidden;
    top: -9999px;
    width: ${maxWidth}px;
    font-size: ${fontSize}px;
    line-height: ${lineHeight};
    font-weight: ${fontWeight};
    font-family: ${fontFamily};
    text-align: ${textAlign};
    word-wrap: break-word;
    white-space: normal;
  `;
  testDiv.textContent = text;
  document.body.appendChild(testDiv);
  
  // Đo chiều cao thực tế để tính số dòng
  const totalHeight = testDiv.offsetHeight;
  const lineHeightPx = fontSize * lineHeight;
  const lineCount = Math.round(totalHeight / lineHeightPx);
  
  // Tách text thành các dòng bằng cách sử dụng getClientRects()
  const lines = [];
  const words = text.split(/\s+/);
  let currentLine = '';
  let previousBottom = -1;
  
  // Wrap mỗi từ trong span để đo vị trí
  words.forEach((word) => {
    testDiv.innerHTML = '';
    const testText = currentLine ? currentLine + ' ' + word : word;
    const span = document.createElement('span');
    span.textContent = testText;
    testDiv.appendChild(span);
    
    const rect = span.getBoundingClientRect();
    const currentBottom = Math.round(rect.bottom);
    
    // Nếu xuống dòng mới (bottom thay đổi)
    if (previousBottom !== -1 && currentBottom > previousBottom + lineHeightPx * 0.3) {
      if (currentLine) {
        lines.push(currentLine.trim());
      }
      currentLine = word;
      previousBottom = currentBottom;
    } else {
      currentLine = testText;
      previousBottom = currentBottom;
    }
  });
  
  // Thêm dòng cuối
  if (currentLine.trim()) {
    lines.push(currentLine.trim());
  }
  
  document.body.removeChild(testDiv);
  
  console.log(`📏 Measured: ${lines.length} lines (${totalHeight}px / ${lineHeightPx}px per line)`);
  
  return { lines, lineCount: lines.length };
};

/**
 * Chia nội dung thành các slide dựa trên số dòng THỰC TẾ hiển thị
 * TỰ ĐỘNG nhận diện CSS - KHÔNG CẦN SỬA KHI THAY ĐỔI FONT SIZE!
 */
const splitContentIntoSlides = (content, title, maxLinesPerSlide = 5) => {
  // Loại bỏ HTML tags nếu có
  const cleanText = content.replace(/<[^>]*>/g, ' ').replace(/\s+/g, ' ').trim();
  
  if (!cleanText) {
    return [{
      title: title,
      infoRaw: content,
      project: ''
    }];
  }
  
  // TỰ ĐỘNG lấy CSS từ DOM
  const styles = getSlideInfoStyles();
  
  // Đếm số dòng thực tế
  const { lines, lineCount } = countActualLines(cleanText, styles);
  
  console.log(`📝 [${title}] Total: ${lineCount} lines`);
  console.log('First 2 lines:', lines.slice(0, 2));
  
  // Nếu <= maxLinesPerSlide thì không cần chia
  if (lineCount <= maxLinesPerSlide) {
    return [{
      title: title,
      infoRaw: content,
      project: ''
    }];
  }
  
  // Chia thành nhiều slide
  const slides = [];
  let currentIndex = 0;
  let slideNumber = 1;
  const totalSlides = Math.ceil(lineCount / maxLinesPerSlide);
  
  while (currentIndex < lines.length) {
    const chunk = lines.slice(currentIndex, currentIndex + maxLinesPerSlide);
    const slideTitle = totalSlides > 1
      ? `${title} (${slideNumber}/${totalSlides})`
      : title;
    
    console.log(`✂️ Slide ${slideNumber}: ${chunk.length} lines`);
    
    slides.push({
      title: slideTitle,
      infoRaw: chunk.join(' '),
      project: ''
    });
    
    currentIndex += maxLinesPerSlide;
    slideNumber++;
  }
  
  return slides;
};

// src/service/ManageService.js – THAY TOÀN BỘ getSongDetails BẰNG HÀM NÀY
export const getSongDetails = async (idLoiBaiHat) => {
  try {
    // CHỈ GỌI 1 API DUY NHẤT – ĐÃ CÓ ĐỦ CHI TIẾT
    const { data } = await axios.get(`${BASE_URL}/api/loi-bai-hat/${idLoiBaiHat}`)
    
    // data chính là 1 LoiBaiHatDTO hoàn chỉnh
    const loi = data

    // Kiểm tra dữ liệu
    if (!loi || !loi.diepKhuc) {
      throw new Error("Không tìm thấy bài hát")
    }

    // Lấy danh sách chi tiết (đã có sẵn trong data)
    const chiTietList = Array.isArray(loi.chiTiets) ? loi.chiTiets : []

    // Sắp xếp theo thứ tự
    const sortedChiTiets = chiTietList
      .filter(ct => ct && ct.thuTu != null)
      .sort((a, b) => a.thuTu - b.thuTu)

    // Tạo slides
    const slides = []

    const diepKhucContent = nl2br(loi.diepKhuc || "")
    const diepKhucSlides = splitContentIntoSlides(diepKhucContent, "Điệp khúc", 5)

    if (loi.trangThai === false) {
      // Điệp khúc SAU → Lời 1 → Điệp khúc → Lời 2 → ...
      sortedChiTiets.forEach((ct, i) => {
        const noiDung = nl2br(ct.noiDung)
        const loiSlides = splitContentIntoSlides(noiDung, `Lời ${i + 1}`, 5)
        slides.push(...loiSlides)

        if (i < sortedChiTiets.length || slides.length === 0) {
          slides.push(...diepKhucSlides)
        }
      })
    } else {
      // Điệp khúc TRƯỚC → Điệp khúc → Lời 1 → Lời 2...
      slides.push(...diepKhucSlides)
      sortedChiTiets.forEach((ct, i) => {
        const noiDung = nl2br(ct.noiDung || "")
        const loiSlides = splitContentIntoSlides(noiDung, `Lời ${i + 1}`, 5)
        slides.push(...loiSlides)
      })
    }

    return {
      tenBaiHat: loi.baiHat?.tenBaiHat || "Không tên",
      tacGia: loi.baiHat?.tacGia || "Không rõ",
      slides,
    }

  } catch (err) {
    console.error("Lỗi khi lấy chi tiết bài hát:", err)
    throw new Error("Không tải được bài hát này")
  }
}

const nl2br = (t) => {
  if (!t) return ''
  return t.replace(/\r\n/g, '\n').replace(/\r/g, '\n').trim()
}
