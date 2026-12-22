// ============================================================================
// HỆ THỐNG QUẢN TRỊ WEB ADMIN - NHÀ TRỌ XANH (NHÓM 9 - DTDD)
// Đồng bộ 100% dữ liệu, nghiệp vụ và tài khoản với App Android & CSDL SQL
// ============================================================================

const STORAGE_KEY = "nha_tro_xanh_admin_v1";
const SYNC_URL_KEY = "nha_tro_xanh_sync_url";

function getDefaultSyncUrl() {
  if (window.location && window.location.protocol.startsWith("http")) {
    return window.location.origin + "/api/state";
  }
  return "http://localhost:8080/api/state";
}

function getSyncUrl() {
  return localStorage.getItem(SYNC_URL_KEY) || getDefaultSyncUrl();
}

let syncOnline = false;
let syncInFlight = false;

const DEFAULT_STATE = {
  updatedAt: 1,
  settings: {
    electricPrice: 3500,
    waterPrice: 20000,
    serviceFee: 150000,
    meterRecordedCount: 8,
    bankName: "Vietcombank",
    bankAccount: "0123 456 789",
    bankHolder: "TRAN VAN MINH"
  },
  users: [
    { id: "U001", name: "Quản trị viên", email: "admin@nhatroxanh.vn", phone: "0900000000", role: "ADMIN", active: true },
    { id: "U002", name: "Trần Văn Minh", email: "minh@gmail.com", phone: "0912345678", role: "CHU_TRO", active: true },
    { id: "U003", name: "Phạm Trần Thanh Vinh", email: "vinh@gmail.com", phone: "0930123456", role: "KHACH_THUE", active: true },
    { id: "U004", name: "Nguyễn Văn An", email: "an.nguyen@gmail.com", phone: "0905112233", role: "KHACH_THUE", active: true },
    { id: "U005", name: "Trần Thị Mai", email: "mai.tran@gmail.com", phone: "0914223344", role: "KHACH_THUE", active: true },
    { id: "U006", name: "Lê Quang Minh", email: "qminh.le@gmail.com", phone: "0944778899", role: "KHACH_THUE", active: true }
  ],
  properties: [
    { id: "NT001", name: "Nhà Trọ Xanh - Cơ sở Hải Châu", address: "48 Cao Thắng, Quận Hải Châu, TP. Đà Nẵng", ownerId: "U002", active: true }
  ],
  rooms: [
    { roomNumber: "101", floor: 1, status: "PAID", statusNote: "Đã đóng", tenantName: "Nguyễn Văn An", tenantPhone: "0905 112 233", tenantCccd: "048019991120", hometown: "Đà Nẵng", occupants: 2, vehiclePlate: "43C1 – 456.78", moveInDate: "01/2025", contractPeriod: "01/2025 – 01/2027", roomRent: 2000000, deposit: 2000000, electricOld: 1120, electricNew: 1190, waterOld: 50, waterNew: 53, greenScore: 74, saving: 7 },
    { roomNumber: "102", floor: 1, status: "PAID", statusNote: "Đã đóng", tenantName: "Hoàng Thị Bích", tenantPhone: "0988 334 455", tenantCccd: "038120009901", hometown: "Thanh Hóa", occupants: 1, vehiclePlate: "36B1 – 221.09", moveInDate: "06/2025", contractPeriod: "06/2025 – 06/2027", roomRent: 2000000, deposit: 2000000, electricOld: 980, electricNew: 1040, waterOld: 41, waterNew: 44, greenScore: 82, saving: 10 },
    { roomNumber: "105", floor: 1, status: "PENDING", statusNote: "Hạn ngày 05/10", tenantName: "Trần Thị Mai", tenantPhone: "0914 223 344", tenantCccd: "036120014412", hometown: "Nam Định", occupants: 2, vehiclePlate: "18B2 – 889.12", moveInDate: "04/2025", contractPeriod: "04/2025 – 04/2027", roomRent: 1900000, deposit: 1900000, electricOld: 1200, electricNew: 1280, waterOld: 60, waterNew: 64, greenScore: 91, saving: 15 },
    { roomNumber: "201", floor: 2, status: "PAID", statusNote: "Đã đóng", tenantName: "Đặng Quốc Khánh", tenantPhone: "0935 667 788", tenantCccd: "052019983319", hometown: "Bình Định", occupants: 2, vehiclePlate: "77L1 – 554.32", moveInDate: "02/2025", contractPeriod: "02/2025 – 02/2027", roomRent: 2200000, deposit: 2200000, electricOld: 1310, electricNew: 1380, waterOld: 72, waterNew: 76, greenScore: 79, saving: 9 },
    { roomNumber: "202", floor: 2, status: "EMPTY", statusNote: "Trống", tenantName: "", tenantPhone: "", tenantCccd: "", hometown: "", occupants: 0, vehiclePlate: "", moveInDate: "", contractPeriod: "", roomRent: 2200000, deposit: 2200000, electricOld: 850, electricNew: 850, waterOld: 30, waterNew: 30, greenScore: 80, saving: 0 },
    { roomNumber: "203", floor: 2, status: "OVERDUE", statusNote: "Quá hạn 4 ngày", tenantName: "Phạm Trần Thanh Vinh", tenantPhone: "0930 123 456", tenantCccd: "034020038821", hometown: "Quảng Ngãi", occupants: 2, vehiclePlate: "29B1 – 123.45", moveInDate: "03/2025", contractPeriod: "03/2025 – 03/2027", roomRent: 2200000, deposit: 2200000, electricOld: 1400, electricNew: 1486, waterOld: 80, waterNew: 84, greenScore: 96, saving: 18 },
    { roomNumber: "204", floor: 2, status: "PAID", statusNote: "Đã đóng", tenantName: "Võ Minh Tuấn", tenantPhone: "0977 889 900", tenantCccd: "049019997712", hometown: "Quảng Nam", occupants: 2, vehiclePlate: "92D1 – 334.56", moveInDate: "05/2025", contractPeriod: "05/2025 – 05/2027", roomRent: 2200000, deposit: 2200000, electricOld: 1482, electricNew: 1568, waterOld: 96, waterNew: 100, greenScore: 85, saving: 11 },
    { roomNumber: "301", floor: 3, status: "PAID", statusNote: "Đã đóng", tenantName: "Phan Thanh Tùng", tenantPhone: "0966 554 433", tenantCccd: "040020016654", hometown: "Nghệ An", occupants: 1, vehiclePlate: "37B2 – 912.34", moveInDate: "03/2025", contractPeriod: "03/2025 – 03/2027", roomRent: 2100000, deposit: 2100000, electricOld: 740, electricNew: 800, waterOld: 28, waterNew: 31, greenScore: 88, saving: 13 },
    { roomNumber: "302", floor: 3, status: "PENDING", statusNote: "Hạn ngày 05/10", tenantName: "Lê Quang Minh", tenantPhone: "0944 778 899", tenantCccd: "001020005523", hometown: "Hà Nội", occupants: 2, vehiclePlate: "29E1 – 778.90", moveInDate: "02/2025", contractPeriod: "02/2025 – 02/2027", roomRent: 2050000, deposit: 2050000, electricOld: 1100, electricNew: 1190, waterOld: 48, waterNew: 52, greenScore: 87, saving: 12 },
    { roomNumber: "303", floor: 3, status: "EMPTY", statusNote: "Trống", tenantName: "", tenantPhone: "", tenantCccd: "", hometown: "", occupants: 0, vehiclePlate: "", moveInDate: "", contractPeriod: "", roomRent: 2100000, deposit: 2100000, electricOld: 500, electricNew: 500, waterOld: 20, waterNew: 20, greenScore: 80, saving: 0 }
  ],
  maintenance: [
    { id: "M001", roomNumber: "203", title: "Máy lạnh không mát", description: "Khách báo hôm qua, đã 2 ngày chưa xử lý.", category: "Điện lạnh", status: "URGENT", dateSent: "03/10" },
    { id: "M002", roomNumber: "105", title: "Vòi nước rỉ", description: "Vòi lavabo nhỏ giọt, cần thay ron cao su.", category: "Điện nước", status: "NEW", dateSent: "04/10" },
    { id: "M003", roomNumber: "302", title: "Đèn hành lang", description: "Thợ điện hẹn sáng mai 8:00 kiểm tra bóng LED.", category: "Điện nước", status: "FIXING", dateSent: "02/10" },
    { id: "M004", roomNumber: "201", title: "Khóa cửa", description: "Đã thay ổ khóa mới, chi phí 180.000đ.", category: "Khóa cửa", status: "DONE", dateSent: "28/09" }
  ],
  parcels: [
    { id: "PKG-1025", carrier: "Shopee Express", product: "Tai nghe Bluetooth", time: "18/11 · 09:20", shelf: "Kệ A2", roomNumber: "203", recipient: "Phạm Trần Thanh Vinh", delivered: false },
    { id: "PKG-1026", carrier: "Giao Hàng Nhanh", product: "Sách và dụng cụ học tập", time: "18/11 · 11:45", shelf: "Kệ B1", roomNumber: "105", recipient: "Trần Thị Mai", delivered: false },
    { id: "PKG-1027", carrier: "J&T Express", product: "Áo khoác mùa đông", time: "19/11 · 08:15", shelf: "Kệ A1", roomNumber: "302", recipient: "Lê Quang Minh", delivered: false },
    { id: "PKG-1028", carrier: "Viettel Post", product: "Đồ gia dụng", time: "16/11 · 14:30", shelf: "Đã giao", roomNumber: "201", recipient: "Đặng Quốc Khánh", delivered: true },
    { id: "PKG-1029", carrier: "Giao Hàng Tiết Kiệm", product: "Phụ kiện điện thoại", time: "15/11 · 10:00", shelf: "Đã giao", roomNumber: "101", recipient: "Nguyễn Văn An", delivered: true }
  ],
  audits: [
    "03/10/2026 10:20 - Gắn cờ ưu tiên Khẩn cấp cho sự cố M001 - Phòng 203",
    "02/10/2026 09:00 - Phát hành 8 hóa đơn điện tử kèm mã VietQR tháng 10/2026",
    "01/10/2026 17:30 - Quét AI Camera cập nhật chỉ số điện nước kỳ 10/2026",
    "01/10/2026 08:15 - Đăng ký cơ sở NT001 - Nhà Trọ Xanh (Chủ trọ: Trần Văn Minh)",
    "01/10/2026 08:00 - Khởi tạo hệ thống Nhà Trọ Xanh & phân quyền Quản trị viên gốc"
  ]
};

let state = loadState();
let currentPage = "dashboard";
let roomFilter = "ALL";
let searchQuery = "";

function loadState() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (raw) return JSON.parse(raw);
  } catch (_) {}
  return JSON.parse(JSON.stringify(DEFAULT_STATE));
}

function saveState(auditMsg, skipPush = false) {
  if (auditMsg) {
    const now = new Date();
    const stamp = now.toLocaleDateString("vi-VN") + " " + now.toTimeString().slice(0, 5);
    state.audits.unshift(`${stamp} - ${auditMsg}`);
  }
  state.updatedAt = Date.now();
  localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
  if (!skipPush) {
    pushStateToServer();
  }
}

function normalizeState(raw) {
  if (!raw || typeof raw !== "object") return null;
  const merged = JSON.parse(JSON.stringify(DEFAULT_STATE));
  merged.updatedAt = Number(raw.updatedAt || Date.now());
  if (raw.settings) Object.assign(merged.settings, raw.settings);
  if (Array.isArray(raw.users) && raw.users.length) merged.users = raw.users;
  if (Array.isArray(raw.properties) && raw.properties.length) merged.properties = raw.properties;
  if (Array.isArray(raw.rooms) && raw.rooms.length) {
    merged.rooms = raw.rooms.map(r => {
      const def = DEFAULT_STATE.rooms.find(d => d.roomNumber === r.roomNumber) || {};
      return {
        ...def,
        ...r,
        hometown: r.hometown || r.tenantHometown || def.hometown || "",
        tenantHometown: r.tenantHometown || r.hometown || def.hometown || "",
        greenScore: r.greenScore ?? def.greenScore ?? 80,
        saving: r.saving ?? def.saving ?? 0
      };
    });
  }
  if (Array.isArray(raw.maintenance)) merged.maintenance = raw.maintenance;
  if (Array.isArray(raw.parcels) && raw.parcels.length) merged.parcels = raw.parcels;
  if (Array.isArray(raw.audits)) merged.audits = raw.audits;
  return merged;
}

function updateSyncBadge() {
  const btn = document.getElementById("syncStatusBtn");
  if (!btn) return;
  if (syncOnline) {
    btn.textContent = "● Đã đồng bộ Server";
    btn.style.color = "var(--paid)";
    btn.style.borderColor = "var(--paid)";
    btn.style.background = "var(--paid-bg)";
  } else {
    btn.textContent = "○ Chế độ Offline";
    btn.style.color = "var(--muted)";
    btn.style.borderColor = "var(--border)";
    btn.style.background = "transparent";
  }
}

async function pushStateToServer() {
  const url = getSyncUrl();
  if (!url) return;
  try {
    const res = await fetch(url, {
      method: "PUT",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(state)
    });
    syncOnline = res.ok;
  } catch (_) {
    syncOnline = false;
  }
  updateSyncBadge();
}

async function pullStateFromServer(silent = true) {
  const url = getSyncUrl();
  if (!url || syncInFlight) return;
  syncInFlight = true;
  try {
    const res = await fetch(url, { cache: "no-store" });
    if (!res.ok) throw new Error("HTTP " + res.status);
    syncOnline = true;
    const remote = await res.json();
    if (!remote) {
      // Server mới khởi động chưa có dữ liệu -> đẩy dữ liệu hiện tại lên làm bản gốc
      await pushStateToServer();
    } else if (Number(remote.updatedAt || 0) > Number(state.updatedAt || 0)) {
      const normalized = normalizeState(remote);
      if (normalized) {
        state = normalized;
        localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
        const modalOpen = document.getElementById("modalBackdrop")?.classList.contains("open");
        const activeTag = document.activeElement?.tagName;
        if (!modalOpen && activeTag !== "INPUT" && activeTag !== "TEXTAREA" && activeTag !== "SELECT") {
          render();
        }
        if (!silent) showToast("Đã tải dữ liệu mới nhất từ Server");
        else showToast("↻ Đã đồng bộ thay đổi mới từ thiết bị khác");
      }
    } else if (!silent) {
      showToast("Dữ liệu đã ở phiên bản mới nhất");
    }
  } catch (_) {
    syncOnline = false;
    if (!silent) showToast("Không kết nối được Server đồng bộ (đang chạy Offline)");
  } finally {
    syncInFlight = false;
    updateSyncBadge();
  }
}

function openSyncModal() {
  const url = getSyncUrl();
  openModal("⚙ Cấu hình đồng bộ nhiều máy (Client–Server)", `
    <p style="font-size:13.5px;color:var(--muted);margin-bottom:14px">
      Chạy <code>server/start_server.bat</code> để đồng bộ trực tiếp giữa <strong>Web Admin</strong> và nhiều <strong>App Android</strong> trong cùng Wi-Fi, hoặc dán URL Firebase Realtime Database (<code>.../nhatroxanh.json</code>).
    </p>
    <div style="margin-bottom:14px;font-size:13.5px">
      <strong>Trạng thái hiện tại:</strong>
      ${syncOnline ? '<span class="pill pill-green">● Đã kết nối & đồng bộ 2 chiều (mỗi 3 giây)</span>' : '<span class="pill pill-gray">○ Chưa kết nối (đang lưu cục bộ)</span>'}
    </div>
    <form onsubmit="saveSyncUrl(event)">
      <div class="form-group">
        <label>Địa chỉ API đồng bộ (Server LAN hoặc Firebase REST)</label>
        <input type="url" id="syncUrlInput" class="form-control" value="${escapeHtml(url)}" placeholder="http://localhost:8080/api/state" required>
      </div>
      <div style="display:flex;gap:10px;flex-wrap:wrap">
        <button type="submit" class="btn btn-primary" style="flex:1">Lưu & Đồng bộ ngay</button>
        <button type="button" class="btn btn-outline" onclick="pushStateToServer().then(()=>showToast('Đã đẩy dữ liệu lên Server'))">Đẩy dữ liệu lên</button>
      </div>
    </form>
  `);
}

function saveSyncUrl(e) {
  e.preventDefault();
  const val = document.getElementById("syncUrlInput").value.trim();
  if (val) {
    localStorage.setItem(SYNC_URL_KEY, val);
    closeModal();
    pullStateFromServer(false);
  }
}

async function resetDemoData() {
  if (!confirm("Khôi phục toàn bộ dữ liệu mẫu ban đầu của hệ thống Nhà Trọ Xanh?")) return;
  localStorage.removeItem(STORAGE_KEY);
  state = JSON.parse(JSON.stringify(DEFAULT_STATE));
  state.updatedAt = Date.now();
  localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
  await pushStateToServer();
  showToast("Đã khôi phục dữ liệu mẫu mặc định (đã đồng bộ Server)");
  render();
}

function formatVND(n) {
  return Number(n || 0).toLocaleString("vi-VN") + "đ";
}

function escapeHtml(value) {
  return String(value ?? "")
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#39;");
}

function calcRoomBill(r) {
  if (r.status === "EMPTY") return 0;
  const eUsed = Math.max(0, r.electricNew - r.electricOld);
  const wUsed = Math.max(0, r.waterNew - r.waterOld);
  return r.roomRent + eUsed * state.settings.electricPrice + wUsed * state.settings.waterPrice + state.settings.serviceFee;
}

function statusPill(status) {
  const map = {
    PAID: ["Đã đóng", "pill-green"],
    PENDING: ["Chờ đóng", "pill-yellow"],
    OVERDUE: ["Quá hạn", "pill-red"],
    EMPTY: ["Phòng trống", "pill-gray"],
    URGENT: ["Khẩn cấp", "pill-red"],
    NEW: ["Mới gửi", "pill-yellow"],
    FIXING: ["Đang sửa", "pill-blue"],
    DONE: ["Hoàn thành", "pill-green"]
  };
  const [label, cls] = map[status] || [status, "pill-gray"];
  return `<span class="pill ${cls}">${label}</span>`;
}

function roleLabel(role) {
  if (role === "ADMIN") return `<span class="pill pill-green">Quản trị viên</span>`;
  if (role === "CHU_TRO") return `<span class="pill pill-blue">Chủ trọ</span>`;
  return `<span class="pill pill-gray">Khách thuê</span>`;
}

function showToast(msg) {
  const t = document.getElementById("toast");
  t.textContent = msg;
  t.classList.add("show");
  clearTimeout(window.__toastTimer);
  window.__toastTimer = setTimeout(() => t.classList.remove("show"), 2600);
}

// ==================== AUTHENTICATION ====================
function fillDemoAdmin() {
  document.getElementById("loginEmail").value = "admin@nhatroxanh.vn";
  document.getElementById("loginPassword").value = "Admin@123";
  showToast("Đã điền tài khoản Admin Demo");
}

function handleLogin(e) {
  e.preventDefault();
  const email = document.getElementById("loginEmail").value.trim().toLowerCase();
  const pass = document.getElementById("loginPassword").value;
  if (email === "admin@nhatroxanh.vn" && pass === "Admin@123") {
    sessionStorage.setItem("ntx_admin_logged_in", "1");
    document.getElementById("loginOverlay").style.display = "none";
    showToast("Đăng nhập Quản trị viên thành công");
    render();
  } else {
    alert("Email hoặc mật khẩu Admin không đúng!\nTài khoản demo: admin@nhatroxanh.vn / Admin@123");
  }
}

function handleLogout() {
  sessionStorage.removeItem("ntx_admin_logged_in");
  document.getElementById("loginOverlay").style.display = "flex";
}

// ==================== NAVIGATION ====================
const PAGE_META = {
  dashboard: ["Tổng quan hệ thống", "Giám sát doanh thu, tỷ lệ lấp đầy và cảnh báo vận hành toàn chuỗi"],
  properties: ["Quản lý Khu nhà trọ", "Danh sách cơ sở, chủ trọ phụ trách và đơn giá điện nước"],
  rooms: ["Giám sát Phòng & Khách thuê", "Sơ đồ 10 phòng, hợp đồng khách lưu trú và chỉ số điện nước"],
  invoices: ["Hóa đơn & Đối soát VietQR", "Quản lý công nợ, gạch nợ hóa đơn và xuất báo cáo CSV"],
  maintenance: ["Bảo trì & Sửa chữa", "Điều phối xử lý sự cố kỹ thuật tại các phòng trọ"],
  green: ["Tủ QR & Xếp hạng Phòng Xanh", "Quản lý bưu kiện thông minh và thi đua tiết kiệm năng lượng"],
  accounts: ["Tài khoản & Phân quyền", "Quản lý người dùng ADMIN, Chủ trọ (CHU_TRO) và Khách thuê (KHACH_THUE)"],
  audit: ["Nhật ký hoạt động (Audit Log)", "Lịch sử thao tác quản trị và cấu hình thông số hệ thống"]
};

function navigate(page) {
  currentPage = page;
  searchQuery = "";
  roomFilter = "ALL";
  render();
}

function render() {
  const unpaidCount = state.rooms.filter(r => r.status === "PENDING" || r.status === "OVERDUE").length;
  const openMaint = state.maintenance.filter(m => m.status !== "DONE").length;

  document.querySelectorAll(".nav-item").forEach(el => {
    el.classList.toggle("active", el.dataset.page === currentPage);
  });
  document.getElementById("badgeInvoices").textContent = unpaidCount;
  document.getElementById("badgeMaint").textContent = openMaint;

  const [title, sub] = PAGE_META[currentPage] || PAGE_META.dashboard;
  document.getElementById("pageTitle").textContent = title;
  document.getElementById("pageSubtitle").textContent = sub;

  const container = document.getElementById("mainContent");
  switch (currentPage) {
    case "dashboard": container.innerHTML = renderDashboard(); break;
    case "properties": container.innerHTML = renderProperties(); break;
    case "rooms": container.innerHTML = renderRooms(); break;
    case "invoices": container.innerHTML = renderInvoices(); break;
    case "maintenance": container.innerHTML = renderMaintenance(); break;
    case "green": container.innerHTML = renderGreenAndParcels(); break;
    case "accounts": container.innerHTML = renderAccounts(); break;
    case "audit": container.innerHTML = renderAudit(); break;
  }
}

// ==================== PAGE RENDERERS ====================
function renderDashboard() {
  const gross = state.rooms.reduce((s, r) => s + calcRoomBill(r), 0);
  const paid = state.rooms.filter(r => r.status === "PAID").reduce((s, r) => s + calcRoomBill(r), 0);
  const pct = gross > 0 ? Math.round((paid / gross) * 100) : 0;
  const occupied = state.rooms.filter(r => r.status !== "EMPTY").length;
  const unpaidRooms = state.rooms.filter(r => r.status === "PENDING" || r.status === "OVERDUE");
  const openMaint = state.maintenance.filter(m => m.status !== "DONE");

  return `
    <div class="hero-banner">
      <div class="hero-left">
        <div class="eyebrow">DOANH THU TOÀN HỆ THỐNG · KỲ THÁNG 10/2026</div>
        <div class="revenue">${formatVND(gross)}</div>
        <div class="progress-track"><div class="progress-fill" style="width:${pct}%"></div></div>
        <div class="hero-sub">Đã thu: <strong>${formatVND(paid)}</strong> (${pct}%) &nbsp;•&nbsp; Công nợ còn lại: <strong>${formatVND(gross - paid)}</strong></div>
      </div>
      <div>
        <button class="btn btn-primary" style="background:var(--gold);color:var(--green-dark)" onclick="exportInvoicesCSV()">⬇ Xuất báo cáo đối soát CSV</button>
      </div>
    </div>

    <div class="kpi-grid">
      <div class="kpi-card">
        <div class="kpi-top"><div class="kpi-icon">🏢</div><div class="kpi-label">Khu nhà trọ</div></div>
        <div class="kpi-value">${state.properties.length}</div>
        <div class="kpi-foot">${state.properties.filter(p => p.active).length} cơ sở đang vận hành</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-top"><div class="kpi-icon">🏠</div><div class="kpi-label">Tỷ lệ lấp đầy</div></div>
        <div class="kpi-value">${occupied}/${state.rooms.length} phòng</div>
        <div class="kpi-foot">Đạt ${Math.round((occupied / state.rooms.length) * 100)}% công suất khai thác</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-top"><div class="kpi-icon">👤</div><div class="kpi-label">Tài khoản hệ thống</div></div>
        <div class="kpi-value">${state.users.length}</div>
        <div class="kpi-foot">Admin, Chủ trọ & Khách thuê</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-top"><div class="kpi-icon">🔧</div><div class="kpi-label">Sự cố đang mở</div></div>
        <div class="kpi-value">${openMaint.length}</div>
        <div class="kpi-foot">${openMaint.filter(m => m.status === "URGENT").length} yêu cầu khẩn cấp</div>
      </div>
    </div>

    <div class="grid-2">
      <div class="card">
        <div class="card-header">
          <div class="card-title">⚠️ Phòng chờ đóng / quá hạn (${unpaidRooms.length})</div>
          <button class="btn btn-outline" onclick="navigate('invoices')">Xem tất cả ›</button>
        </div>
        <div class="table-wrap">
          <table>
            <thead><tr><th>Phòng</th><th>Khách thuê</th><th>Tổng tiền</th><th>Trạng thái</th></tr></thead>
            <tbody>
              ${unpaidRooms.map(r => `
                <tr>
                  <td><span class="room-badge">P.${r.roomNumber}</span></td>
                  <td><strong>${r.tenantName}</strong><br><small style="color:var(--muted)">${r.tenantPhone}</small></td>
                  <td><strong>${formatVND(calcRoomBill(r))}</strong></td>
                  <td>${statusPill(r.status)}</td>
                </tr>
              `).join("") || `<tr><td colspan="4">Tất cả các phòng đã hoàn tất thanh toán!</td></tr>`}
            </tbody>
          </table>
        </div>
      </div>

      <div class="card">
        <div class="card-header">
          <div class="card-title">🔧 Yêu cầu bảo trì cần xử lý (${openMaint.length})</div>
          <button class="btn btn-outline" onclick="navigate('maintenance')">Điều phối ›</button>
        </div>
        <div class="table-wrap">
          <table>
            <thead><tr><th>Phòng</th><th>Sự cố</th><th>Hạng mục</th><th>Tiến độ</th></tr></thead>
            <tbody>
              ${openMaint.map(m => `
                <tr>
                  <td><span class="room-badge">P.${m.roomNumber}</span></td>
                  <td><strong>${m.title}</strong><br><small style="color:var(--muted)">${m.description}</small></td>
                  <td>${m.category}</td>
                  <td>${statusPill(m.status)}</td>
                </tr>
              `).join("") || `<tr><td colspan="4">Không có sự cố tồn đọng.</td></tr>`}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  `;
}

function renderProperties() {
  return `
    <div class="card">
      <div class="card-header">
        <div class="card-title">Danh sách cơ sở Nhà Trọ Xanh (${state.properties.length})</div>
        <button class="btn btn-primary" onclick="openPropertyModal()">+ Đăng ký khu nhà trọ mới</button>
      </div>
      <div class="table-wrap">
        <table>
          <thead><tr><th>Mã CS</th><th>Tên khu nhà trọ</th><th>Địa chỉ</th><th>Chủ trọ phụ trách</th><th>Trạng thái</th><th>Thao tác</th></tr></thead>
          <tbody>
            ${state.properties.map(p => {
              const owner = state.users.find(u => u.id === p.ownerId);
              return `
                <tr>
                  <td><strong>${escapeHtml(p.id)}</strong></td>
                  <td><strong>${escapeHtml(p.name)}</strong></td>
                  <td>${escapeHtml(p.address)}</td>
                  <td>${owner ? `${escapeHtml(owner.name)} (${escapeHtml(owner.phone)})` : escapeHtml(p.ownerId)}</td>
                  <td>${p.active ? `<span class="pill pill-green">Hoạt động</span>` : `<span class="pill pill-yellow">Tạm ngừng</span>`}</td>
                  <td>
                    <button class="btn btn-outline" style="padding:6px 12px;font-size:12.5px" onclick="toggleProperty('${escapeHtml(p.id)}')">
                      ${p.active ? "Tạm ngừng" : "Kích hoạt"}
                    </button>
                  </td>
                </tr>
              `;
            }).join("")}
          </tbody>
        </table>
      </div>
    </div>

    <div class="card">
      <div class="card-header">
        <div class="card-title">⚡ Cấu hình đơn giá Điện · Nước · Dịch vụ toàn hệ thống</div>
      </div>
      <form onsubmit="savePricing(event)" style="display:grid;grid-template-columns:repeat(auto-fit,minmax(200px,1fr));gap:16px;align-items:end">
        <div class="form-group" style="margin:0">
          <label>Đơn giá điện (VNĐ/kWh)</label>
          <input type="number" id="cfgElec" class="form-control" value="${state.settings.electricPrice}" required>
        </div>
        <div class="form-group" style="margin:0">
          <label>Đơn giá nước (VNĐ/m³)</label>
          <input type="number" id="cfgWater" class="form-control" value="${state.settings.waterPrice}" required>
        </div>
        <div class="form-group" style="margin:0">
          <label>Phí dịch vụ chung (VNĐ/tháng)</label>
          <input type="number" id="cfgService" class="form-control" value="${state.settings.serviceFee}" required>
        </div>
        <button type="submit" class="btn btn-primary">Lưu biểu giá mới</button>
      </form>
    </div>
  `;
}

function renderRoomRows() {
  const filtered = state.rooms.filter(r => {
    const matchFilter = roomFilter === "ALL" || r.status === roomFilter;
    const q = searchQuery.trim().toLowerCase();
    const matchSearch = !q || r.roomNumber.toLowerCase().includes(q) || r.tenantName.toLowerCase().includes(q) || r.tenantPhone.toLowerCase().includes(q);
    return matchFilter && matchSearch;
  });

  if (filtered.length === 0) {
    return `<tr><td colspan="8" style="text-align:center;color:var(--muted);padding:24px">Không tìm thấy phòng phù hợp với từ khóa "${escapeHtml(searchQuery)}".</td></tr>`;
  }

  return filtered.map(r => {
    const eUsed = Math.max(0, r.electricNew - r.electricOld);
    const wUsed = Math.max(0, r.waterNew - r.waterOld);
    return `
      <tr>
        <td><span class="room-badge">P.${escapeHtml(r.roomNumber)}</span></td>
        <td>Tầng ${r.floor}</td>
        <td>
          ${r.status === "EMPTY"
            ? `<span style="color:var(--muted)">Chưa có khách thuê</span>`
            : `<strong>${escapeHtml(r.tenantName)}</strong><br><small style="color:var(--muted)">${escapeHtml(r.tenantPhone)} · ${escapeHtml(r.hometown)}</small>`}
        </td>
        <td>${escapeHtml(r.contractPeriod) || "—"}</td>
        <td><strong>${formatVND(r.roomRent)}</strong></td>
        <td>${r.status === "EMPTY" ? "—" : `⚡ ${eUsed} kWh &nbsp;•&nbsp; 💧 ${wUsed} m³`}</td>
        <td>${statusPill(r.status)}</td>
        <td><button class="btn btn-outline" style="padding:6px 12px;font-size:12.5px" onclick="openRoomModal('${escapeHtml(r.roomNumber)}')">Hồ sơ ›</button></td>
      </tr>
    `;
  }).join("");
}

function renderRooms() {
  return `
    <div class="card">
      <div class="card-header">
        <div class="chip-row">
          ${[
            ["ALL", `Tất cả (${state.rooms.length})`],
            ["PAID", "Đã đóng"],
            ["PENDING", "Chờ đóng"],
            ["OVERDUE", "Quá hạn"],
            ["EMPTY", "Phòng trống"]
          ].map(([code, label]) => `<button class="chip ${roomFilter === code ? "active" : ""}" onclick="setRoomFilter('${code}')">${label}</button>`).join("")}
        </div>
        <div class="toolbar">
          <input type="text" id="roomSearchInput" class="search-input" placeholder="Tìm số phòng, tên khách, SĐT..." value="${escapeHtml(searchQuery)}" oninput="updateRoomSearch(this.value)">
        </div>
      </div>
      <div class="table-wrap">
        <table>
          <thead>
            <tr>
              <th>Phòng</th>
              <th>Tầng</th>
              <th>Khách thuê & Liên hệ</th>
              <th>Hợp đồng</th>
              <th>Giá thuê</th>
              <th>Điện / Nước (T10)</th>
              <th>Trạng thái</th>
              <th>Chi tiết</th>
            </tr>
          </thead>
          <tbody id="roomsTableBody">
            ${renderRoomRows()}
          </tbody>
        </table>
      </div>
    </div>
  `;
}

function renderInvoices() {
  const activeRooms = state.rooms.filter(r => r.status !== "EMPTY");
  return `
    <div class="card">
      <div class="card-header">
        <div class="card-title">Bảng đối soát hóa đơn tháng 10/2026 (${activeRooms.length} phòng đang thuê)</div>
        <button class="btn btn-primary" onclick="exportInvoicesCSV()">⬇ Xuất file Excel/CSV</button>
      </div>
      <div class="table-wrap">
        <table>
          <thead>
            <tr>
              <th>Mã HĐ</th>
              <th>Phòng</th>
              <th>Khách thuê</th>
              <th>Tiền phòng</th>
              <th>Tiền điện</th>
              <th>Tiền nước</th>
              <th>Dịch vụ</th>
              <th>Tổng cộng</th>
              <th>Trạng thái</th>
              <th>Gạch nợ</th>
            </tr>
          </thead>
          <tbody>
            ${activeRooms.map(r => {
              const eUsed = Math.max(0, r.electricNew - r.electricOld);
              const wUsed = Math.max(0, r.waterNew - r.waterOld);
              const eAmt = eUsed * state.settings.electricPrice;
              const wAmt = wUsed * state.settings.waterPrice;
              const total = calcRoomBill(r);
              return `
                <tr>
                  <td><code>INV-202610-${r.roomNumber}</code></td>
                  <td><span class="room-badge">P.${r.roomNumber}</span></td>
                  <td><strong>${r.tenantName}</strong></td>
                  <td>${formatVND(r.roomRent)}</td>
                  <td>${formatVND(eAmt)} <small style="color:var(--muted)">(${eUsed} số)</small></td>
                  <td>${formatVND(wAmt)} <small style="color:var(--muted)">(${wUsed} m³)</small></td>
                  <td>${formatVND(state.settings.serviceFee)}</td>
                  <td><strong style="color:var(--green)">${formatVND(total)}</strong></td>
                  <td>${statusPill(r.status)}</td>
                  <td>
                    ${r.status !== "PAID"
                      ? `<button class="btn btn-primary" style="padding:6px 12px;font-size:12px" onclick="markInvoicePaid('${r.roomNumber}')">✓ Xác nhận thu</button>`
                      : `<span style="color:var(--paid);font-weight:700;font-size:12.5px">Đã đối soát</span>`}
                  </td>
                </tr>
              `;
            }).join("")}
          </tbody>
        </table>
      </div>
    </div>
  `;
}

function renderMaintenance() {
  return `
    <div class="card">
      <div class="card-header">
        <div class="card-title">Danh sách yêu cầu bảo trì & sửa chữa (${state.maintenance.length})</div>
      </div>
      <div class="table-wrap">
        <table>
          <thead><tr><th>Mã</th><th>Phòng</th><th>Sự cố & Mô tả</th><th>Hạng mục</th><th>Ngày gửi</th><th>Trạng thái</th><th>Cập nhật tiến độ</th></tr></thead>
          <tbody>
            ${state.maintenance.map(m => `
              <tr>
                <td><strong>${m.id}</strong></td>
                <td><span class="room-badge">P.${m.roomNumber}</span></td>
                <td><strong>${m.title}</strong><br><small style="color:var(--muted)">${m.description}</small></td>
                <td>${m.category}</td>
                <td>${m.dateSent}</td>
                <td>${statusPill(m.status)}</td>
                <td>
                  <select class="form-control" style="padding:6px 10px;font-size:12.5px;width:auto" onchange="updateMaintStatus('${m.id}', this.value)">
                    <option value="URGENT" ${m.status === "URGENT" ? "selected" : ""}>Khẩn cấp</option>
                    <option value="NEW" ${m.status === "NEW" ? "selected" : ""}>Mới gửi</option>
                    <option value="FIXING" ${m.status === "FIXING" ? "selected" : ""}>Đang sửa</option>
                    <option value="DONE" ${m.status === "DONE" ? "selected" : ""}>Hoàn thành</option>
                  </select>
                </td>
              </tr>
            `).join("")}
          </tbody>
        </table>
      </div>
    </div>
  `;
}

function renderGreenAndParcels() {
  const ranked = [...state.rooms].filter(r => r.status !== "EMPTY").sort((a, b) => b.greenScore - a.greenScore);
  return `
    <div class="grid-2">
      <div class="card">
        <div class="card-header">
          <div class="card-title">🌱 Bảng xếp hạng Phòng Xanh tiết kiệm điện nước</div>
        </div>
        <div class="table-wrap">
          <table>
            <thead><tr><th>Hạng</th><th>Phòng</th><th>Khách thuê</th><th>Điểm Xanh</th><th>Tiết kiệm</th></tr></thead>
            <tbody>
              ${ranked.map((r, idx) => `
                <tr>
                  <td><strong>#${idx + 1}</strong> ${idx === 0 ? "🏆" : idx === 1 ? "🥈" : idx === 2 ? "🥉" : ""}</td>
                  <td><span class="room-badge">P.${r.roomNumber}</span></td>
                  <td>${r.tenantName}</td>
                  <td><strong style="color:var(--green)">${r.greenScore}/100</strong></td>
                  <td><span class="pill pill-green">-${r.saving}% điện nước</span></td>
                </tr>
              `).join("")}
            </tbody>
          </table>
        </div>
      </div>

      <div class="card">
        <div class="card-header">
          <div class="card-title">📦 Tủ nhận hàng thông minh QR (${state.parcels.length})</div>
        </div>
        <div class="table-wrap">
          <table>
            <thead><tr><th>Mã đơn</th><th>Phòng & Người nhận</th><th>Đơn vị giao</th><th>Vị trí kệ</th><th>Trạng thái</th></tr></thead>
            <tbody>
              ${state.parcels.map(p => `
                <tr>
                  <td><strong>${p.id}</strong><br><small style="color:var(--muted)">${p.product}</small></td>
                  <td><strong>P.${p.roomNumber}</strong> · ${p.recipient}</td>
                  <td>${p.carrier}</td>
                  <td>${p.delivered ? "Đã nhận" : `<strong>${p.shelf}</strong>`}</td>
                  <td>
                    ${p.delivered
                      ? `<span class="pill pill-green">Đã giao</span>`
                      : `<button class="btn btn-outline" style="padding:5px 10px;font-size:12px" onclick="confirmParcel('${p.id}')">Xác nhận giao</button>`}
                  </td>
                </tr>
              `).join("")}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  `;
}

function renderAccounts() {
  return `
    <div class="card">
      <div class="card-header">
        <div class="card-title">Danh sách tài khoản người dùng (${state.users.length})</div>
        <button class="btn btn-primary" onclick="openUserModal()">+ Thêm tài khoản mới</button>
      </div>
      <div class="table-wrap">
        <table>
          <thead><tr><th>Mã</th><th>Họ và tên</th><th>Email đăng nhập</th><th>Số điện thoại</th><th>Vai trò</th><th>Trạng thái</th><th>Thao tác</th></tr></thead>
          <tbody>
            ${state.users.map(u => `
              <tr>
                <td><strong>${escapeHtml(u.id)}</strong></td>
                <td><strong>${escapeHtml(u.name)}</strong></td>
                <td>${escapeHtml(u.email)}</td>
                <td>${escapeHtml(u.phone)}</td>
                <td>${roleLabel(u.role)}</td>
                <td>${u.active ? `<span class="pill pill-green">Hoạt động</span>` : `<span class="pill pill-red">Đã khóa</span>`}</td>
                <td>
                  ${u.role === "ADMIN"
                    ? `<small style="color:var(--muted)">Tài khoản gốc bảo vệ</small>`
                    : `<button class="btn ${u.active ? "btn-danger" : "btn-outline"}" style="padding:6px 12px;font-size:12px" onclick="toggleUserLock('${escapeHtml(u.id)}')">
                        ${u.active ? "🔒 Khóa" : "🔓 Mở khóa"}
                       </button>`}
                </td>
              </tr>
            `).join("")}
          </tbody>
        </table>
      </div>
    </div>
  `;
}

function renderAudit() {
  return `
    <div class="card">
      <div class="card-header">
        <div class="card-title">📋 Nhật ký hoạt động quản trị (${state.audits.length} bản ghi)</div>
        <button class="btn btn-outline" onclick="resetDemoData()">↻ Khôi phục dữ liệu mẫu mặc định</button>
      </div>
      <div class="table-wrap">
        <table>
          <thead><tr><th>#</th><th>Thời gian & Nội dung thao tác trên hệ thống</th></tr></thead>
          <tbody>
            ${state.audits.map((log, i) => `
              <tr>
                <td style="width:50px;color:var(--muted)">#${state.audits.length - i}</td>
                <td>${escapeHtml(log)}</td>
              </tr>
            `).join("")}
          </tbody>
        </table>
      </div>
    </div>
  `;
}

// ==================== ACTIONS & MODALS ====================
function setRoomFilter(f) {
  roomFilter = f;
  render();
}

function updateRoomSearch(val) {
  searchQuery = val;
  const tbody = document.getElementById("roomsTableBody");
  if (tbody) {
    tbody.innerHTML = renderRoomRows();
  } else {
    render();
  }
}

function markInvoicePaid(roomNumber) {
  const room = state.rooms.find(r => r.roomNumber === roomNumber);
  if (!room) return;
  room.status = "PAID";
  room.statusNote = "Đã đóng";
  saveState(`Xác nhận đã thu hóa đơn tháng 10/2026 của Phòng ${roomNumber} (${room.tenantName})`);
  showToast(`Đã gạch nợ hóa đơn Phòng ${roomNumber}`);
  render();
}

function updateMaintStatus(id, newStatus) {
  const item = state.maintenance.find(m => m.id === id);
  if (!item) return;
  item.status = newStatus;
  saveState(`Cập nhật tiến độ bảo trì ${id} (Phòng ${item.roomNumber}) sang trạng thái ${newStatus}`);
  showToast(`Đã cập nhật trạng thái sự cố ${id}`);
  render();
}

function confirmParcel(id) {
  const p = state.parcels.find(x => x.id === id);
  if (!p) return;
  p.delivered = true;
  p.shelf = "Đã giao";
  saveState(`Xác nhận bàn giao bưu kiện ${id} cho Phòng ${p.roomNumber}`);
  showToast(`Đã xác nhận giao bưu kiện ${id}`);
  render();
}

function toggleUserLock(id) {
  const u = state.users.find(x => x.id === id);
  if (!u || u.role === "ADMIN") return;
  u.active = !u.active;
  saveState(`${u.active ? "Mở khóa" : "Khóa"} tài khoản ${u.name} (${u.email})`);
  showToast(`Đã ${u.active ? "mở khóa" : "khóa"} tài khoản ${u.name}`);
  render();
}

function toggleProperty(id) {
  const p = state.properties.find(x => x.id === id);
  if (!p) return;
  p.active = !p.active;
  saveState(`Đổi trạng thái cơ sở ${p.name} thành ${p.active ? "Hoạt động" : "Tạm ngừng"}`);
  showToast(`Đã cập nhật trạng thái ${p.name}`);
  render();
}

function savePricing(e) {
  e.preventDefault();
  state.settings.electricPrice = Number(document.getElementById("cfgElec").value) || 3500;
  state.settings.waterPrice = Number(document.getElementById("cfgWater").value) || 20000;
  state.settings.serviceFee = Number(document.getElementById("cfgService").value) || 150000;
  saveState(`Cập nhật biểu giá: Điện ${formatVND(state.settings.electricPrice)}/kWh, Nước ${formatVND(state.settings.waterPrice)}/m³`);
  showToast("Đã lưu biểu giá điện nước mới");
  render();
}

function openModal(title, bodyHtml) {
  document.getElementById("modalTitle").textContent = title;
  document.getElementById("modalBody").innerHTML = bodyHtml;
  document.getElementById("modalBackdrop").classList.add("open");
}

function closeModal() {
  document.getElementById("modalBackdrop").classList.remove("open");
}

function openRoomModal(roomNumber) {
  const r = state.rooms.find(x => x.roomNumber === roomNumber);
  if (!r) return;
  const total = calcRoomBill(r);
  openModal(`Hồ sơ Phòng ${r.roomNumber} · Tầng ${r.floor}`, `
    <div style="display:grid;gap:10px;font-size:14px">
      <div><strong>Trạng thái:</strong> ${statusPill(r.status)} (${r.statusNote})</div>
      <div><strong>Khách thuê:</strong> ${r.tenantName || "Phòng đang trống"}</div>
      <div><strong>Số điện thoại:</strong> ${r.tenantPhone || "—"}</div>
      <div><strong>Số CCCD:</strong> ${r.tenantCccd || "—"}</div>
      <div><strong>Quê quán:</strong> ${r.hometown || "—"}</div>
      <div><strong>Số người ở & Biển số xe:</strong> ${r.occupants} người · ${r.vehiclePlate || "—"}</div>
      <div><strong>Thời hạn hợp đồng:</strong> ${r.contractPeriod || "—"}</div>
      <hr style="border:none;border-top:1px solid var(--border);margin:6px 0">
      <div><strong>Giá phòng:</strong> ${formatVND(r.roomRent)}/tháng (Cọc: ${formatVND(r.deposit)})</div>
      <div><strong>Chỉ số điện:</strong> ${r.electricOld} → ${r.electricNew} (${Math.max(0, r.electricNew - r.electricOld)} kWh)</div>
      <div><strong>Chỉ số nước:</strong> ${r.waterOld} → ${r.waterNew} (${Math.max(0, r.waterNew - r.waterOld)} m³)</div>
      <div><strong>Tổng hóa đơn T10/2026:</strong> <span style="color:var(--green);font-weight:800;font-size:16px">${formatVND(total)}</span></div>
      <div><strong>Nội dung VietQR:</strong> <code>${state.settings.bankName} · ${state.settings.bankAccount} · P${r.roomNumber} T10</code></div>
    </div>
  `);
}

function openUserModal() {
  openModal("Thêm tài khoản người dùng mới", `
    <form onsubmit="createUser(event)">
      <div class="form-group">
        <label>Họ và tên</label>
        <input type="text" id="newUserName" class="form-control" placeholder="VD: Nguyễn Minh Hoàng" required>
      </div>
      <div class="form-group">
        <label>Email đăng nhập</label>
        <input type="email" id="newUserEmail" class="form-control" placeholder="hoang@gmail.com" required>
      </div>
      <div class="form-group">
        <label>Số điện thoại</label>
        <input type="text" id="newUserPhone" class="form-control" placeholder="0905xxxxxx" required>
      </div>
      <div class="form-group">
        <label>Vai trò hệ thống</label>
        <select id="newUserRole" class="form-control">
          <option value="CHU_TRO">Chủ trọ (CHU_TRO)</option>
          <option value="KHACH_THUE">Khách thuê (KHACH_THUE)</option>
        </select>
      </div>
      <button type="submit" class="btn btn-primary btn-block">Tạo tài khoản</button>
    </form>
  `);
}

function createUser(e) {
  e.preventDefault();
  const name = document.getElementById("newUserName").value.trim();
  const email = document.getElementById("newUserEmail").value.trim();
  const phone = document.getElementById("newUserPhone").value.trim();
  const role = document.getElementById("newUserRole").value;
  if (state.users.some(u => u.email.toLowerCase() === email.toLowerCase())) {
    alert("Email này đã tồn tại trên hệ thống!");
    return;
  }
  const id = "U" + String(Date.now()).slice(-4);
  state.users.push({ id, name, email, phone, role, active: true });
  saveState(`Tạo tài khoản mới ${name} (${role} - ${email})`);
  closeModal();
  showToast(`Đã thêm tài khoản ${name}`);
  render();
}

function openPropertyModal() {
  const landlords = state.users.filter(u => u.role === "CHU_TRO" && u.active);
  if (landlords.length === 0) {
    alert("Bạn cần có ít nhất 1 tài khoản Chủ trọ đang hoạt động trước khi đăng ký cơ sở mới.");
    return;
  }
  openModal("Đăng ký khu nhà trọ mới", `
    <form onsubmit="createProperty(event)">
      <div class="form-group">
        <label>Tên khu nhà trọ</label>
        <input type="text" id="newPropName" class="form-control" placeholder="VD: Nhà Trọ Xanh - Cơ sở Sơn Trà" required>
      </div>
      <div class="form-group">
        <label>Địa chỉ</label>
        <input type="text" id="newPropAddr" class="form-control" placeholder="Số nhà, đường, quận/huyện..." required>
      </div>
      <div class="form-group">
        <label>Chủ trọ phụ trách</label>
        <select id="newPropOwner" class="form-control">
          ${landlords.map(l => `<option value="${escapeHtml(l.id)}">${escapeHtml(l.name)} (${escapeHtml(l.phone)})</option>`).join("")}
        </select>
      </div>
      <button type="submit" class="btn btn-primary btn-block">Lưu cơ sở nhà trọ</button>
    </form>
  `);
}

function createProperty(e) {
  e.preventDefault();
  const name = document.getElementById("newPropName").value.trim();
  const address = document.getElementById("newPropAddr").value.trim();
  const ownerId = document.getElementById("newPropOwner").value;
  if (!ownerId) {
    alert("Vui lòng chọn chủ trọ phụ trách!");
    return;
  }
  const id = "NT" + String(state.properties.length + 1).padStart(3, "0");
  state.properties.push({ id, name, address, ownerId, active: true });
  saveState(`Đăng ký khu nhà trọ mới ${id} - ${name}`);
  closeModal();
  showToast(`Đã đăng ký cơ sở ${name}`);
  render();
}

function exportInvoicesCSV() {
  const headers = ["MaHoaDon", "Phong", "Tang", "KhachThue", "SDT", "TienPhong", "DienTieuThu", "NuocTieuThu", "PhiDichVu", "TongCong", "TrangThai"];
  const rows = state.rooms.filter(r => r.status !== "EMPTY").map(r => [
    `INV-202610-${r.roomNumber}`,
    `P.${r.roomNumber}`,
    r.floor,
    `"${r.tenantName}"`,
    `"${r.tenantPhone}"`,
    r.roomRent,
    Math.max(0, r.electricNew - r.electricOld),
    Math.max(0, r.waterNew - r.waterOld),
    state.settings.serviceFee,
    calcRoomBill(r),
    r.status
  ]);
  const csv = "\uFEFF" + [headers.join(","), ...rows.map(r => r.join(","))].join("\n");
  const blob = new Blob([csv], { type: "text/csv;charset=utf-8;" });
  const url = URL.createObjectURL(blob);
  const a = document.createElement("a");
  a.href = url;
  a.download = "BaoCao_DoiSoat_NhaTroXanh_T10_2026.csv";
  a.click();
  URL.revokeObjectURL(url);
  showToast("Đã xuất file CSV báo cáo đối soát doanh thu");
}

// ==================== INITIALIZATION ====================
window.addEventListener("DOMContentLoaded", () => {
  if (sessionStorage.getItem("ntx_admin_logged_in") === "1") {
    document.getElementById("loginOverlay").style.display = "none";
  }
  updateSyncBadge();
  render();
  pullStateFromServer(true);
  setInterval(() => pullStateFromServer(true), 3000);
});
