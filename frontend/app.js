// TikTok Liquid Glass Client & Mod Controller

const API_BASE = "http://localhost:8000/api/v1";

// --- State Management ---
const state = {
  activeScreen: "screenFeed",
  cleanScreen: false,
  ghostMode: {
    hideReadReceipts: true,
    anonymousProfileView: true,
    anonymousStoryView: true,
  },
  filters: {
    blockAds: true,
    blockLive: true,
  },
  player: {
    speed: 1.0,
    autoScroll: false,
    isPlaying: true,
  },
  currentRegion: {
    code: "US",
    name: "США",
    flag: "🇺🇸",
    mcc: "310",
    mnc: "260",
    carrier: "T-Mobile US",
    timezone: "America/New_York (EDT)",
  },
  streaks: [
    {
      id: "user_77491",
      name: "alisa_cyber",
      avatar: "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150&auto=format&fit=crop&q=80",
      days: 142,
      hoursLeft: 7.4,
      autoKeep: true,
    },
    {
      id: "user_10294",
      name: "max_skate",
      avatar: "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150&auto=format&fit=crop&q=80",
      days: 49,
      hoursLeft: 3.1,
      autoKeep: true,
    },
    {
      id: "user_88321",
      name: "neon_beats",
      avatar: "https://images.unsplash.com/photo-1570295999919-56ceb5ecca61?w=150&auto=format&fit=crop&q=80",
      days: 18,
      hoursLeft: 19.8,
      autoKeep: false,
    },
  ],
  regionPresets: [
    { code: "US", name: "США", flag: "🇺🇸", mcc: "310", mnc: "260", carrier: "T-Mobile US", timezone: "America/New_York (EDT)" },
    { code: "KZ", name: "Казахстан", flag: "🇰🇿", mcc: "401", mnc: "01", carrier: "Beeline KZ", timezone: "Asia/Almaty (ALMT)" },
    { code: "DE", name: "Германия", flag: "🇩🇪", mcc: "262", mnc: "01", carrier: "Telekom.de", timezone: "Europe/Berlin (CEST)" },
    { code: "JP", name: "Япония", flag: "🇯🇵", mcc: "440", mnc: "20", carrier: "SoftBank", timezone: "Asia/Tokyo (JST)" },
    { code: "GB", name: "Великобритания", flag: "🇬🇧", mcc: "234", mnc: "10", carrier: "O2 UK", timezone: "Europe/London (BST)" },
    { code: "TR", name: "Турция", flag: "🇹🇷", mcc: "286", mnc: "01", carrier: "Turkcell", timezone: "Europe/Istanbul (TRT)" },
  ],
  videos: [
    "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
    "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
    "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
  ],
  currentVideoIndex: 0,
};

// --- DOM Elements ---
const video = document.getElementById("mainVideo");
const timelineProgress = document.getElementById("timelineProgress");
const timelineBar = document.getElementById("timelineBar");
const toast = document.getElementById("toast");
const toastIcon = document.getElementById("toastIcon");
const toastMessage = document.getElementById("toastMessage");

// --- Initialization ---
document.addEventListener("DOMContentLoaded", () => {
  initClock();
  initPlayer();
  renderRegionList();
  renderStreaksList();
  initEventListeners();
  syncWithBackend();
});

// Real-time status bar clock
function initClock() {
  const clockEl = document.getElementById("clock");
  const update = () => {
    const now = new Date();
    clockEl.textContent = now.toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" });
  };
  update();
  setInterval(update, 1000);
}

// Player controls & events
function initPlayer() {
  video.playbackRate = state.player.speed;

  video.addEventListener("timeupdate", () => {
    if (video.duration) {
      const pct = (video.currentTime / video.duration) * 100;
      timelineProgress.style.width = `${pct}%`;
    }
  });

  video.addEventListener("ended", () => {
    if (state.player.autoScroll) {
      nextVideo();
    }
  });

  timelineBar.addEventListener("click", (e) => {
    const rect = timelineBar.getBoundingClientRect();
    const pos = (e.clientX - rect.left) / rect.width;
    if (video.duration) {
      video.currentTime = pos * video.duration;
    }
  });
}

function nextVideo() {
  state.currentVideoIndex = (state.currentVideoIndex + 1) % state.videos.length;
  video.src = state.videos[state.currentVideoIndex];
  video.playbackRate = state.player.speed;
  video.play();
  showToast("⏩", "Автоскролл: следующее видео");
}

// Toast notification
function showToast(icon, message) {
  toastIcon.textContent = icon;
  toastMessage.textContent = message;
  toast.classList.add("show");
  setTimeout(() => {
    toast.classList.remove("show");
  }, 2600);
}

// Double tap heart / like
let lastTap = 0;
document.getElementById("videoContainer").addEventListener("click", (e) => {
  // If clicked directly on video
  if (e.target === video) {
    const currentTime = new Date().getTime();
    const tapLength = currentTime - lastTap;
    if (tapLength < 350 && tapLength > 0) {
      // Double tap detected
      triggerLike();
      createHeartParticle(e.clientX, e.clientY);
    } else {
      // Single tap: toggle play/pause
      if (video.paused) {
        video.play();
      } else {
        video.pause();
      }
    }
    lastTap = currentTime;
  }
});

function triggerLike() {
  const likeBtn = document.getElementById("likeBtn");
  const likeCount = document.getElementById("likeCount");
  likeBtn.classList.toggle("liked");
  if (likeBtn.classList.contains("liked")) {
    likeCount.textContent = "142.9K";
  } else {
    likeCount.textContent = "142.8K";
  }
}

function createHeartParticle(x, y) {
  const heart = document.createElement("div");
  heart.className = "like-particle";
  heart.innerHTML = "♥";
  const rect = document.getElementById("app").getBoundingClientRect();
  heart.style.left = `${x - rect.left}px`;
  heart.style.top = `${y - rect.top}px`;
  document.getElementById("heartParticleContainer").appendChild(heart);
  setTimeout(() => heart.remove(), 850);
}

// --- Render Region Spoofer ---
function renderRegionList() {
  const container = document.getElementById("regionListContainer");
  container.innerHTML = "";

  state.regionPresets.forEach((item) => {
    const isActive = item.code === state.currentRegion.code;
    const el = document.createElement("div");
    el.className = `region-item ${isActive ? "active" : ""}`;
    el.innerHTML = `
      <div class="region-main">
        <span class="region-flag">${item.flag}</span>
        <div>
          <div class="region-name">${item.name}</div>
          <div class="region-sub">MCC: ${item.mcc} | MNC: ${item.mnc} • ${item.carrier}</div>
        </div>
      </div>
      <div class="region-badge">${isActive ? "АКТИВЕН" : "ВЫБРАТЬ"}</div>
    `;

    el.addEventListener("click", () => applyRegion(item));
    container.appendChild(el);
  });

  // Update current card & status pill
  document.getElementById("currentRegionCountry").textContent = `${state.currentRegion.name} (${state.currentRegion.code})`;
  document.getElementById("currentRegionMcc").textContent = `${state.currentRegion.mcc} / ${state.currentRegion.mnc}`;
  document.getElementById("currentRegionCarrier").textContent = state.currentRegion.carrier;
  document.getElementById("currentRegionTz").textContent = state.currentRegion.timezone;

  document.getElementById("statusRegionPill").innerHTML = `
    <span>${state.currentRegion.flag}</span> <span>${state.currentRegion.code} (${state.currentRegion.mcc}${state.currentRegion.mnc})</span>
  `;
}

async function applyRegion(preset) {
  state.currentRegion = preset;
  renderRegionList();
  showToast(preset.flag, `Регион ${preset.name} активирован!`);

  // Send request to FastAPI Backend
  try {
    await fetch(`${API_BASE}/region/apply`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        country_code: preset.code,
        mcc: preset.mcc,
        mnc: preset.mnc,
        carrier: preset.carrier,
        timezone: preset.timezone,
        force_sim_state: true,
      }),
    });
  } catch (err) {
    // Backend offline / mock fallback
    console.log("[Region Spoofer] Backend offline, applied in client session.");
  }
}

// --- Render Streaks List ---
function renderStreaksList() {
  const container = document.getElementById("streakItemsList");
  container.innerHTML = "";
  document.getElementById("streakCountBadge").textContent = state.streaks.length;

  state.streaks.forEach((item) => {
    const el = document.createElement("div");
    el.className = "streak-item";
    el.innerHTML = `
      <div class="streak-user">
        <img src="${item.avatar}" alt="${item.name}" class="streak-avatar">
        <div>
          <div class="streak-info-name">@${item.name}</div>
          <div class="streak-counter">
            <span>🔥</span>
            <span>${item.days} дней подряд</span>
          </div>
          <div class="streak-timer" id="timer_${item.id}">
            До сгорания: ${Math.floor(item.hoursLeft)} ч ${Math.floor((item.hoursLeft % 1) * 60)} мин
          </div>
        </div>
      </div>
      <div class="streak-actions">
        <label class="switch">
          <input type="checkbox" ${item.autoKeep ? "checked" : ""} data-friend="${item.id}" class="streak-toggle">
          <span class="slider"></span>
        </label>
        <button class="ping-btn" data-ping="${item.id}">Огонёк сейчас</button>
      </div>
    `;
    container.appendChild(el);
  });

  // Bind ping and toggles
  container.querySelectorAll(".streak-toggle").forEach((toggle) => {
    toggle.addEventListener("change", (e) => {
      const friendId = e.target.dataset.friend;
      const target = state.streaks.find((s) => s.id === friendId);
      if (target) {
        target.autoKeep = e.target.checked;
        showToast("🔥", `Облачный бот для @${target.name}: ${target.autoKeep ? "ВКЛ" : "ВЫКЛ"}`);
        try {
          fetch(`${API_BASE}/streaks/toggle`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ friend_id: friendId, auto_keep: target.autoKeep }),
          });
        } catch (_) {}
      }
    });
  });

  container.querySelectorAll(".ping-btn").forEach((btn) => {
    btn.addEventListener("click", async (e) => {
      const friendId = e.target.dataset.ping;
      const target = state.streaks.find((s) => s.id === friendId);
      if (target) {
        target.days += 1;
        target.hoursLeft = 24.0;
        renderStreaksList();
        showToast("🔥", `Огонёк для @${target.name} продлён до ${target.days} дней!`);
        try {
          await fetch(`${API_BASE}/streaks/ping-now`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ friend_id: friendId }),
          });
        } catch (_) {}
      }
    });
  });
}

// Live timer tick every 10 seconds
setInterval(() => {
  state.streaks.forEach((item) => {
    if (item.hoursLeft > 0.05) {
      item.hoursLeft -= 0.01;
    } else if (item.autoKeep) {
      // Auto-keep kicks in
      item.days += 1;
      item.hoursLeft = 24.0;
    }
  });
  renderStreaksList();
}, 10000);

// --- Event Listeners Setup ---
function initEventListeners() {
  // Navigation Tabs
  const navFeedBtn = document.getElementById("navFeedBtn");
  const navStreaksBtn = document.getElementById("navStreaksBtn");
  const navRegionBtn = document.getElementById("navRegionBtn");
  const navSettingsBtn = document.getElementById("navSettingsBtn");

  const switchScreen = (screenId) => {
    document.querySelectorAll(".app-screen").forEach((s) => s.classList.remove("active"));
    document.querySelectorAll(".glass-sheet").forEach((s) => s.classList.remove("open"));
    document.querySelectorAll(".nav-item").forEach((n) => n.classList.remove("active"));
    document.getElementById(screenId).classList.add("active");
  };

  navFeedBtn.addEventListener("click", () => {
    switchScreen("screenFeed");
    navFeedBtn.classList.add("active");
  });

  navStreaksBtn.addEventListener("click", () => {
    switchScreen("screenStreaks");
    navStreaksBtn.classList.add("active");
  });

  navRegionBtn.addEventListener("click", () => {
    openSheet("regionSheet");
  });

  navSettingsBtn.addEventListener("click", () => {
    openSheet("modMenuSheet");
  });

  // Top header buttons
  document.getElementById("openRegionBtn").addEventListener("click", () => openSheet("regionSheet"));
  document.getElementById("openModMenuBtn").addEventListener("click", () => openSheet("modMenuSheet"));
  document.getElementById("statusRegionPill").addEventListener("click", () => openSheet("regionSheet"));
  document.getElementById("openDownloadBtn").addEventListener("click", () => openSheet("downloadSheet"));

  // Sheet close buttons
  document.getElementById("closeRegionSheetBtn").addEventListener("click", () => closeSheet("regionSheet"));
  document.getElementById("closeDownloadSheetBtn").addEventListener("click", () => closeSheet("downloadSheet"));
  document.getElementById("closeModMenuSheetBtn").addEventListener("click", () => closeSheet("modMenuSheet"));

  // Clean Screen
  const cleanScreenBtn = document.getElementById("cleanScreenBtn");
  cleanScreenBtn.addEventListener("click", () => {
    state.cleanScreen = !state.cleanScreen;
    document.getElementById("app").classList.toggle("clean-screen", state.cleanScreen);
    cleanScreenBtn.classList.toggle("active", state.cleanScreen);
    showToast("👁️", state.cleanScreen ? "Режим «Чистый экран» включен" : "Оверлей восстановлен");
  });

  // Speed Selector
  const speedOptions = document.querySelectorAll(".speed-option");
  speedOptions.forEach((opt) => {
    opt.addEventListener("click", () => {
      speedOptions.forEach((o) => o.classList.remove("active"));
      opt.classList.add("active");
      const speed = parseFloat(opt.dataset.speed);
      state.player.speed = speed;
      video.playbackRate = speed;
      showToast("⚡", `Скорость: ${speed}x`);
    });
  });

  // Auto-scroll toggle
  const autoScrollToggle = document.getElementById("autoScrollToggle");
  const modAutoScrollSwitch = document.getElementById("modAutoScrollSwitch");

  const setAutoScroll = (val) => {
    state.player.autoScroll = val;
    autoScrollToggle.classList.toggle("active", val);
    modAutoScrollSwitch.checked = val;
    showToast("🔄", val ? "Автоскролл активирован" : "Автоскролл выключен");
  };

  autoScrollToggle.addEventListener("click", () => setAutoScroll(!state.player.autoScroll));
  modAutoScrollSwitch.addEventListener("change", (e) => setAutoScroll(e.target.checked));

  // Ghost Mode Switches
  const ghostReadSwitch = document.getElementById("ghostReadSwitch");
  const ghostProfileSwitch = document.getElementById("ghostProfileSwitch");
  const ghostStoriesSwitch = document.getElementById("ghostStoriesSwitch");
  const statusGhostPill = document.getElementById("statusGhostPill");

  const updateGhostBadge = () => {
    const isAnyGhost = ghostReadSwitch.checked || ghostProfileSwitch.checked || ghostStoriesSwitch.checked;
    statusGhostPill.classList.toggle("hidden", !isAnyGhost);
  };

  ghostReadSwitch.addEventListener("change", () => {
    showToast("👻", `Скрытие «Прочитано»: ${ghostReadSwitch.checked ? "ВКЛ" : "ВЫКЛ"}`);
    updateGhostBadge();
  });
  ghostProfileSwitch.addEventListener("change", () => {
    showToast("👻", `Анонимный просмотр профилей: ${ghostProfileSwitch.checked ? "ВКЛ" : "ВЫКЛ"}`);
    updateGhostBadge();
  });
  ghostStoriesSwitch.addEventListener("change", () => {
    showToast("👻", `Анонимный просмотр Stories: ${ghostStoriesSwitch.checked ? "ВКЛ" : "ВЫКЛ"}`);
    updateGhostBadge();
  });

  // Downloader Actions
  document.getElementById("downloadNoWmBtn").addEventListener("click", () => {
    showToast("⬇️", "Скачивание видео без водяных знаков в 1080p...");
    setTimeout(() => {
      showToast("✅", "Видео сохранено в галерею!");
      closeSheet("downloadSheet");
    }, 1200);
  });

  document.getElementById("downloadAudioBtn").addEventListener("click", () => {
    showToast("🎵", "Извлечение чистого MP3 320 kbps...");
    setTimeout(() => {
      showToast("✅", "Аудиодорожка скачана в /Music!");
      closeSheet("downloadSheet");
    }, 1100);
  });

  document.getElementById("downloadPhotosBtn").addEventListener("click", () => {
    showToast("📸", "Скачивание фото-карусели без сжатия...");
    setTimeout(() => {
      showToast("✅", "Архив фото сохранён!");
      closeSheet("downloadSheet");
    }, 1100);
  });
}

function openSheet(id) {
  document.getElementById(id).classList.add("open");
}

function closeSheet(id) {
  document.getElementById(id).classList.remove("open");
}

// Background sync attempt with FastAPI
async function syncWithBackend() {
  try {
    const res = await fetch(`${API_BASE}/health`);
    if (res.ok) {
      console.log("[TikTok Mod] Connected to Backend successfully.");
      const data = await res.json();
      console.log("[TikTok Mod] Backend Status:", data);
    }
  } catch (_) {
    console.log("[TikTok Mod] Backend offline, running in standalone client prototype mode.");
  }
}
