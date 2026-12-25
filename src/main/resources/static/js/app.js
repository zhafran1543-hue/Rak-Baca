(() => {
  'use strict';

  const API_BASE = '/api/v1';
  const TOKEN_KEY = 'rakbaca.token';
  const SHELF_ORDER = ['SEDANG_DIBACA', 'BERIKUTNYA', 'SELESAI'];
  const SHELF_LABELS = {
    SEDANG_DIBACA: 'Sedang Dibaca',
    BERIKUTNYA: 'Berikutnya',
    SELESAI: 'Selesai'
  };
  const KATEGORI_LABELS = {
    FIKSI: 'Fiksi',
    NON_FIKSI: 'Non-Fiksi',
    ILMIAH: 'Ilmiah'
  };
  const SHELF_KEYS = {
    SEDANG_DIBACA: ['sedangDibaca', 'sedang_dibaca', 'SEDANG_DIBACA', 'sedangdibaca', 'currentlyReading', 'Sedang Dibaca'],
    BERIKUTNYA: ['berikutnya', 'BERIKUTNYA', 'nextUp', 'akanDibaca', 'berikutnyaList', 'Berikutnya'],
    SELESAI: ['selesai', 'SELESAI', 'finished', 'selesaiList', 'sudahDibaca', 'Selesai']
  };
  const BOOK_ICON = '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M4 5.5A1.5 1.5 0 0 1 5.5 4H10a2 2 0 0 1 2 2v13a2 2 0 0 0-2-2H4z"/><path d="M20 5.5A1.5 1.5 0 0 0 18.5 4H14a2 2 0 0 0-2 2v13a2 2 0 0 1 2-2h6z"/></svg>';
  const ALERT_ICON = '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" aria-hidden="true"><circle cx="12" cy="12" r="9"/><path d="M12 8v5M12 16h.01"/></svg>';
  const STAR_ICON = '<svg viewBox="0 0 24 24" fill="currentColor" aria-hidden="true"><path d="M12 3.2l2.7 5.5 6 .9-4.35 4.24 1.03 6-5.38-2.83-5.38 2.83 1.03-6L3.3 9.6l6-.9z"/></svg>';
  const RECOMMENDATION_MIN_WIDTH = 148;
  const RECOMMENDATION_GAP = 16;
  const RECOMMENDATION_ROWS = 2;

  const numberFormatter = new Intl.NumberFormat('id-ID');

  const state = {
    shelves: { SEDANG_DIBACA: [], BERIKUTNYA: [], SELESAI: [] },
    collectionIds: new Set(),
    continueItem: null,
    manageItem: null,
    manageMode: 'manage',
    manageRating: null,
    manageBasePages: 0,
    managePrevPages: 0,
    manageRiwayatRequest: 0,
    manageHarianAwal: 0,
    manageTanggalHarian: '',
    catalogCache: new Map(),
    confirmAction: null,
    auth: { token: null, user: null },
    tab: 'shelves',
    view: 'shelves',
    fullShelf: null,
    searchQuery: '',
    searchTimer: null,
    currentCategory: null,
    categoryOpen: false,
    rekomendasi: [],
    riwayat: [],
    homeQuery: '',
    homeTimer: null,
    homeRequest: 0,
    recommendationFrame: null,
    categoryItems: [],
    categoryQuery: ''
  };

  let els = {};

  class ApiError extends Error {
    constructor(message, status, payload) {
      super(message);
      this.name = 'ApiError';
      this.status = status;
      this.payload = payload;
    }
  }

  document.addEventListener('DOMContentLoaded', init);

  async function init() {
    cacheElements();
    bindEvents();
    const masuk = await bootstrapAuth();
    if (!masuk) return;
    if (els.appLoading) els.appLoading.hidden = true;
    if (els.appShell) els.appShell.hidden = false;
    els.shelvesView.innerHTML = loadingState('Memuat rak buku…');
    els.homeView.innerHTML = loadingState('Memuat beranda…');
    terapkanProfil();
    await Promise.all([loadInitialData(), loadContinue()]);
    renderContinue();
    await loadHome();
  }

  function cacheElements() {
    els = {
      appLoading: document.getElementById('appLoading'),
      appShell: document.getElementById('appShell'),
      shelvesView: document.getElementById('shelvesView'),
      allBooksView: document.getElementById('allBooksView'),
      fullShelfView: document.getElementById('fullShelfView'),
      searchView: document.getElementById('searchView'),
      continueCard: document.getElementById('continueCard'),
      profileAvatar: document.getElementById('profileAvatar'),
      profileName: document.getElementById('profileName'),
      profileEmail: document.getElementById('profileEmail'),
      logoutBtn: document.getElementById('logoutBtn'),
      brandHome: document.getElementById('brandHome'),
      searchInput: document.getElementById('searchInput'),
      clearSearch: document.getElementById('clearSearch'),
      librarySearch: document.getElementById('librarySearch'),
      openAdd: document.getElementById('openAdd'),
      refreshBtn: document.getElementById('refreshBtn'),
      errorBanner: document.getElementById('errorBanner'),
      errorBannerText: document.getElementById('errorBannerText'),
      dismissError: document.getElementById('dismissError'),
      toastRegion: document.getElementById('toastRegion'),
      addModal: document.getElementById('addModal'),
      manageModal: document.getElementById('manageModal'),
      detailModal: document.getElementById('detailModal'),
      detailSummary: document.getElementById('detailSummary'),
      detailAddBtn: document.getElementById('detailAddBtn'),
      newBookForm: document.getElementById('newBookForm'),
      newBookMessage: document.getElementById('newBookMessage'),
      bookJudul: document.getElementById('bookJudul'),
      bookPenulis: document.getElementById('bookPenulis'),
      bookIsbn: document.getElementById('bookIsbn'),
      bookHalaman: document.getElementById('bookHalaman'),
      bookSampul: document.getElementById('bookSampul'),
      newBookShelf: document.getElementById('newBookShelf'),
      manageSummary: document.getElementById('manageSummary'),
      ratingBlock: document.getElementById('ratingBlock'),
      ratingPicker: document.getElementById('ratingPicker'),
      manageRatingValue: document.getElementById('manageRatingValue'),
      clearRatingBtn: document.getElementById('clearRatingBtn'),
      progressForm: document.getElementById('progressForm'),
      managePages: document.getElementById('managePages'),
      managePagesLabel: document.getElementById('managePagesLabel'),
      managePagesMinus: document.getElementById('managePagesMinus'),
      managePagesPlus: document.getElementById('managePagesPlus'),
      managePagesHint: document.getElementById('managePagesHint'),
      managePageTotal: document.getElementById('managePageTotal'),
      manageTanggalBaca: document.getElementById('manageTanggalBaca'),
      manageTanggalBacaLabelText: document.getElementById('manageTanggalBacaLabelText'),
      manageTanggalBacaHint: document.getElementById('manageTanggalBacaHint'),
      manageTanggalMulai: document.getElementById('manageTanggalMulai'),
      manageTanggalSelesai: document.getElementById('manageTanggalSelesai'),
      manageTanggalMulaiMark: document.getElementById('manageTanggalMulaiMark'),
      manageTanggalSelesaiMark: document.getElementById('manageTanggalSelesaiMark'),
      manageDateHint: document.getElementById('manageDateHint'),
      manageMessage: document.getElementById('manageMessage'),
      deleteBookBtn: document.getElementById('deleteBookBtn'),
      progressSubmitBtn: document.getElementById('progressSubmitBtn'),
      confirmModal: document.getElementById('confirmModal'),
      confirmMessage: document.getElementById('confirmMessage'),
      confirmOkBtn: document.getElementById('confirmOkBtn'),
      confirmCancelBtn: document.getElementById('confirmCancelBtn'),
      homeView: document.getElementById('homeView'),
      statistikView: document.getElementById('statistikView'),
      categoryView: document.getElementById('categoryView'),
      toolbar: document.getElementById('toolbar'),
      pageTitle: document.getElementById('pageTitle'),
      categoryGroup: document.getElementById('categoryGroup'),
      categoryToggle: document.getElementById('categoryToggle'),
      categorySubmenu: document.getElementById('categorySubmenu'),
      bookKategori: document.getElementById('bookKategori')
    };
  }

  function bindEvents() {
    els.brandHome.addEventListener('click', () => navigate('home'));

    document.querySelectorAll('[data-nav]').forEach((button) => {
      button.addEventListener('click', () => navigate(button.dataset.nav));
    });

    document.querySelectorAll('[data-tab]').forEach((button) => {
      button.addEventListener('click', () => selectTab(button.dataset.tab));
    });

    els.categoryToggle.addEventListener('click', () => toggleCategory());
    els.categorySubmenu.addEventListener('click', (event) => {
      const button = event.target.closest('[data-kategori]');
      if (button) openCategory(button.dataset.kategori);
    });

    document.querySelectorAll('[data-close-modal]').forEach((button) => {
      button.addEventListener('click', () => closeModal(document.getElementById(button.dataset.closeModal)));
    });

    [els.addModal, els.manageModal, els.detailModal, els.confirmModal].forEach((modal) => {
      modal.addEventListener('click', (event) => {
        if (event.target === modal) closeModal(modal);
      });
    });

    document.addEventListener('keydown', (event) => {
      if (event.key === 'Escape') closeTopModal();
    });

    els.openAdd.addEventListener('click', () => openAddModal());
    els.refreshBtn.addEventListener('click', handleRefresh);
    els.searchInput.addEventListener('input', handleSearchInput);
    els.clearSearch.addEventListener('click', clearSearchAndRender);
    els.dismissError.addEventListener('click', () => {
      els.errorBanner.hidden = true;
    });

    els.newBookForm.addEventListener('submit', handleNewBookSubmit);

    els.continueCard.addEventListener('click', (event) => {
      const button = event.target.closest('[data-continue-id]');
      if (button) openManage(button.dataset.continueId);
    });

    [els.shelvesView, els.allBooksView, els.fullShelfView, els.searchView, els.homeView, els.statistikView, els.categoryView].forEach((view) => {
      view.addEventListener('click', handleViewClick);
    });
    els.statistikView.addEventListener('submit', handleTargetSubmit);

    els.progressForm.addEventListener('submit', handleProgressSubmit);
    els.managePages.addEventListener('input', handleManagePagesInput);
    els.manageTanggalBaca.addEventListener('change', muatRiwayatTanggal);
    els.managePagesMinus.addEventListener('click', () => ubahHalaman(-1));
    els.managePagesPlus.addEventListener('click', () => ubahHalaman(1));
    els.deleteBookBtn.addEventListener('click', handleDeleteBook);
    els.ratingPicker.addEventListener('click', handleRatingClick);
    els.ratingPicker.addEventListener('mouseover', handleRatingHover);
    els.ratingPicker.addEventListener('focusin', handleRatingHover);
    els.ratingPicker.addEventListener('mouseleave', handleRatingHoverEnd);
    els.ratingPicker.addEventListener('focusout', handleRatingHoverEnd);
    els.clearRatingBtn.addEventListener('click', () => pilihRating(null));

    els.confirmOkBtn.addEventListener('click', () => {
      const action = state.confirmAction;
      closeModal(els.confirmModal);
      if (typeof action === 'function') action();
    });
    els.confirmCancelBtn.addEventListener('click', () => closeModal(els.confirmModal));

    els.logoutBtn.addEventListener('click', handleLogout);
    window.addEventListener('resize', scheduleRecommendationLayout);
  }

  function userId() {
    return state.auth.user ? state.auth.user.id : null;
  }

  async function apiFetch(path, options = {}) {
    const method = options.method || 'GET';
    const headers = { Accept: 'application/json', ...(options.headers || {}) };
    if (state.auth.token) {
      headers['X-Auth-Token'] = state.auth.token;
    }
    if (options.body !== undefined && method !== 'GET') {
      headers['Content-Type'] = 'application/json';
    }
    let response;
    try {
      response = await fetch(API_BASE + path, {
        method,
        headers,
        body: options.body
      });
    } catch (error) {
      throw new ApiError('Tidak dapat terhubung ke server. Pastikan aplikasi berjalan.', 0, null);
    }

    if (response.status === 401 && !path.startsWith('/auth/')) {
      arahkanKeLogin();
      throw new ApiError('Sesi berakhir. Silakan masuk kembali.', 401, null);
    }

    const text = await response.text();
    let payload = null;
    if (text) {
      try {
        payload = JSON.parse(text);
      } catch (error) {
        payload = text;
      }
    }

    if (!response.ok) {
      let message = `Permintaan gagal (${response.status}).`;
      if (payload && typeof payload === 'object') {
        message = payload.pesan || payload.message || payload.error || message;
      } else if (typeof payload === 'string' && payload.trim()) {
        message = payload.trim();
      }
      throw new ApiError(String(message), response.status, payload);
    }

    return payload;
  }

  async function bootstrapAuth() {
    const token = localStorage.getItem(TOKEN_KEY);
    if (!token) {
      arahkanKeLogin();
      return false;
    }
    state.auth.token = token;
    try {
      state.auth.user = await apiFetch('/auth/saya');
      return true;
    } catch (error) {
      state.auth.token = null;
      state.auth.user = null;
      arahkanKeLogin();
      return false;
    }
  }

  function arahkanKeLogin() {
    localStorage.removeItem(TOKEN_KEY);
    window.location.replace('/login.html');
  }

  function terapkanProfil() {
    const user = state.auth.user;
    const nama = user && user.nama ? user.nama : 'Pembaca';
    els.profileName.textContent = nama;
    els.profileEmail.textContent = user && user.email ? user.email : '';
    els.profileAvatar.textContent = String(nama).trim().charAt(0).toUpperCase() || 'R';
  }

  async function handleLogout() {
    setBusy(els.logoutBtn, true, 'Keluar…');
    try {
      await apiFetch('/auth/keluar', { method: 'POST' });
    } catch (error) {
      // Sesi mungkin sudah tidak berlaku; tetap arahkan ke landing page.
    }
    state.auth.token = null;
    state.auth.user = null;
    localStorage.removeItem(TOKEN_KEY);
    window.location.replace('/');
  }

  function navigate(destination) {
    resetSearch();
    closeCategory();
    highlightCategory(null);
    if (destination === 'home') {
      setActiveNav('home');
      loadHome();
    } else if (destination === 'statistik') {
      setActiveNav('statistik');
      loadStatistik();
    } else {
      setActiveNav('library');
      state.tab = 'shelves';
      renderTabView();
    }
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  function selectTab(tab) {
    if (tab !== 'shelves' && tab !== 'all') return;
    state.tab = tab;
    resetSearch();
    setActiveNav('library');
    highlightCategory(null);
    renderTabView();
  }

  function setActiveNav(name) {
    document.querySelectorAll('[data-nav]').forEach((button) => {
      button.classList.toggle('is-active', button.dataset.nav === name);
    });
  }

  function updateTabUi() {
    document.querySelectorAll('[data-tab]').forEach((button) => {
      const active = button.dataset.tab === state.tab;
      button.classList.toggle('is-active', active);
      button.setAttribute('aria-selected', String(active));
    });
  }

  function resetSearch() {
    clearTimeout(state.searchTimer);
    clearTimeout(state.homeTimer);
    state.homeRequest += 1;
    state.searchQuery = '';
    state.homeQuery = '';
    state.categoryQuery = '';
    if (els.searchInput) els.searchInput.value = '';
    if (els.clearSearch) els.clearSearch.hidden = true;
  }

  function clearSearchAndRender() {
    resetSearch();
    if (state.view === 'home') {
      showHomeDefault();
    } else if (state.view === 'category') {
      applyCategoryFilter('');
    } else {
      renderTabView();
    }
    els.searchInput.focus();
  }

  function handleSearchInput() {
    const value = els.searchInput.value;
    const query = value.trim();
    els.clearSearch.hidden = !query;
    state.searchQuery = query;
    clearTimeout(state.searchTimer);
    clearTimeout(state.homeTimer);
    if (state.view === 'home') {
      state.homeQuery = value;
      if (!query) {
        showHomeDefault();
        return;
      }
      state.homeTimer = setTimeout(() => performHomeSearch(query), 250);
      return;
    }
    if (state.view === 'category') {
      applyCategoryFilter(value);
      return;
    }
    if (!query) {
      renderTabView();
      return;
    }
    state.searchTimer = setTimeout(() => performSearch(query), 320);
  }

  function syncCollectionIds() {
    state.collectionIds = new Set();
    allCollectionItems().forEach((item) => {
      if (item.bukuId !== null && item.bukuId !== undefined) {
        state.collectionIds.add(String(item.bukuId));
      }
    });
  }

  function allCollectionItems() {
    const items = [];
    const seen = new Set();
    SHELF_ORDER.forEach((rak) => {
      (state.shelves[rak] || []).forEach((item) => {
        const key = item.koleksiId !== null && item.koleksiId !== undefined
          ? `koleksi-${item.koleksiId}`
          : `buku-${item.bukuId}-${rak}`;
        if (seen.has(key)) return;
        seen.add(key);
        items.push(item);
      });
    });
    return items;
  }

  function findCollectionItem(koleksiId) {
    if (koleksiId === null || koleksiId === undefined || koleksiId === '') return null;
    const wanted = String(koleksiId);
    const candidates = allCollectionItems().concat(state.continueItem ? [state.continueItem] : []);
    return candidates.find((item) => String(item.koleksiId) === wanted) || null;
  }

  async function loadProfile() {
    try {
      const data = await apiFetch(`/pengguna/${userId()}`);
      const user = data && data.data ? data.data : data;
      if (!user) return;
      const nama = user.nama || user.name || 'Pembaca';
      els.profileName.textContent = nama;
      els.profileEmail.textContent = user.email || 'Pengguna #1';
      els.profileAvatar.textContent = String(nama).trim().charAt(0).toUpperCase() || 'R';
    } catch (error) {
      els.profileName.textContent = 'Pembaca';
      els.profileEmail.textContent = 'Pengguna #1';
    }
  }

  async function loadInitialData() {
    els.shelvesView.innerHTML = loadingState('Memuat rak buku…');
    try {
      await loadShelves();
      renderTabView();
      els.errorBanner.hidden = true;
    } catch (error) {
      els.shelvesView.innerHTML = errorStateMarkup(errorMessage(error));
      showError(error, { banner: true });
    }
  }

  async function loadShelves() {
    const data = await apiFetch(`/pengguna/${userId()}/rak`);
    const grouped = { SEDANG_DIBACA: [], BERIKUTNYA: [], SELESAI: [] };
    const flat = Array.isArray(data) ? data : null;

    if (flat && flat.some((item) => normalizeRak(item && (item.rak || item.shelf)))) {
      flat.forEach((raw) => {
        const item = normalizeCollection(raw);
        if (item && grouped[item.rak]) grouped[item.rak].push(item);
      });
    } else {
      SHELF_ORDER.forEach((rak) => {
        grouped[rak] = extractShelf(data, rak)
          .map(normalizeCollection)
          .filter((item) => item && (item.koleksiId !== null || item.bukuId !== null))
          .map((item) => ({ ...item, rak: item.rak || rak }));
      });

      if (SHELF_ORDER.every((rak) => grouped[rak].length === 0)) {
        extractAnyList(data).forEach((raw) => {
          const item = normalizeCollection(raw);
          if (item && grouped[item.rak]) grouped[item.rak].push(item);
        });
      }
    }

    state.shelves = grouped;
    syncCollectionIds();
  }

  async function loadContinue() {
    try {
      const data = await apiFetch(`/pengguna/${userId()}/lanjut-membaca`);
      let candidate = data;
      if (Array.isArray(data)) {
        candidate = data[0] || null;
      } else if (data && typeof data === 'object') {
        if (data.koleksi && typeof data.koleksi === 'object' && !Array.isArray(data.koleksi)) {
          candidate = data.koleksi;
        } else if (data.data && typeof data.data === 'object' && !Array.isArray(data.data) && data.judul === undefined) {
          candidate = data.data;
        }
      }
      const item = normalizeCollection(candidate);
      state.continueItem = item && (item.koleksiId !== null || item.bukuId !== null) ? item : null;
    } catch (error) {
      state.continueItem = null;
      if (!(error instanceof ApiError) || error.status !== 404) showError(error);
    }
  }

  function toggleCategory(forceOpen) {
    const open = forceOpen === undefined ? !state.categoryOpen : forceOpen;
    state.categoryOpen = open;
    els.categorySubmenu.hidden = !open;
    els.categoryGroup.classList.toggle('is-open', open);
    els.categoryToggle.setAttribute('aria-expanded', String(open));
  }

  function closeCategory() {
    toggleCategory(false);
  }

  function highlightCategory(kategori) {
    els.categorySubmenu.querySelectorAll('[data-kategori]').forEach((button) => {
      button.classList.toggle('is-active', button.dataset.kategori === kategori);
    });
  }

  async function loadHome() {
    els.homeView.innerHTML = loadingState('Memuat beranda…');
    showView('home');
    try {
      const [rekomendasiData, riwayatData] = await Promise.all([
        apiFetch(`/pengguna/${userId()}/rekomendasi`),
        apiFetch(`/pengguna/${userId()}/riwayat`)
      ]);
      state.rekomendasi = extractAnyList(rekomendasiData).map(normalizeCatalog).filter(Boolean);
      state.riwayat = extractAnyList(riwayatData)
        .map(normalizeCollection)
        .filter((item) => item && (item.koleksiId !== null || item.bukuId !== null));
      renderHome();
    } catch (error) {
      els.homeView.innerHTML = errorStateMarkup(errorMessage(error));
      showView('home');
      showError(error, { banner: true });
    }
  }

  function renderHome() {
    const rekomendasi = state.rekomendasi;
    const riwayat = state.riwayat;
    resetSearch();
    els.homeView.innerHTML = `
      <div id="homeSearchResults" hidden></div>
      <div id="homeDefaultSections">
        <section class="shelf home-section">
          <div class="shelf-head">
            <div class="shelf-title">
              <h2>Rekomendasi untukmu</h2>
              <span class="count" id="recommendationCount">${rekomendasi.length} buku</span>
            </div>
          </div>
          ${rekomendasi.length
            ? `<div class="book-grid recommendation-grid">${rekomendasi.map(recommendationCardMarkup).join('')}</div>`
            : emptyState('Belum ada rekomendasi', 'Semua buku katalog sudah ada di koleksimu. Tambahkan buku baru untuk melihat rekomendasi.')}
        </section>
        <section class="shelf home-section">
          <div class="shelf-head">
            <div class="shelf-title">
              <h2>Riwayat bacaan</h2>
              <span class="count">${riwayat.length} buku</span>
            </div>
          </div>
          ${riwayat.length
            ? `<div class="book-grid">${riwayat.map((item) => bookCardMarkup(item, { showShelf: true })).join('')}</div>`
            : emptyState('Belum ada riwayat', 'Perbarui halaman terbaca sebuah buku agar muncul di riwayat bacaan.')}
        </section>
      </div>`;
    showView('home');
    layoutRecommendations();
  }

  function scheduleRecommendationLayout() {
    if (state.recommendationFrame !== null) return;
    state.recommendationFrame = window.requestAnimationFrame(() => {
      state.recommendationFrame = null;
      if (state.view === 'home') layoutRecommendations();
    });
  }

  function layoutRecommendations() {
    const grid = els.homeView.querySelector('.recommendation-grid');
    if (!grid || !grid.clientWidth) return;
    const sections = els.homeView.querySelector('#homeDefaultSections');
    if (sections && sections.hidden) return;
    const columns = Math.max(
      2,
      Math.floor((grid.clientWidth + RECOMMENDATION_GAP) / (RECOMMENDATION_MIN_WIDTH + RECOMMENDATION_GAP))
    );
    const total = state.rekomendasi.length;
    const visible = Math.min(total, columns * RECOMMENDATION_ROWS);
    if (grid.dataset.columns !== String(columns)) {
      grid.style.setProperty('--rec-columns', String(columns));
      grid.dataset.columns = String(columns);
    }
    if (grid.dataset.visible !== String(visible)) {
      grid.innerHTML = state.rekomendasi.slice(0, visible).map(recommendationCardMarkup).join('');
      grid.dataset.visible = String(visible);
    }
    const count = els.homeView.querySelector('#recommendationCount');
    if (count) {
      count.textContent = visible < total ? `${visible} dari ${total} buku` : `${total} buku`;
    }
  }

  function recommendationCardMarkup(item) {
    const label = KATEGORI_LABELS[item.kategori] || '';
    rememberCatalogItem(item);
    return `
      <article class="rec-card" data-buku-id="${escapeAttr(item.bukuId)}">
        <span class="cover-wrap">${coverMarkup(item, 'cover')}</span>
        <span class="book-title">${escapeHtml(item.judul)}</span>
        <span class="book-author">${escapeHtml(item.penulis || 'Tanpa penulis')}</span>
        ${label ? `<span class="category-badge">${escapeHtml(label)}</span>` : ''}
      </article>`;
  }

  async function loadStatistik() {
    resetSearch();
    setActiveNav('statistik');
    showView('statistik');
    els.statistikView.innerHTML = loadingState('Memuat statistik membaca…');
    try {
      const data = await apiFetch(`/pengguna/${userId()}/statistik`);
      renderStatistik(data || {});
    } catch (error) {
      els.statistikView.innerHTML = errorStateMarkup(errorMessage(error));
      showView('statistik');
      showError(error, { banner: true });
    }
  }

  function renderStatistik(data) {
    const target = toNumber(data.targetHarian);
    const halamanHariIni = toNumber(data.halamanHariIni);
    const persentase = toNumber(data.persentaseTarget);
    const streak = toNumber(data.streakHari);
    const totalHalaman = toNumber(data.totalHalamanTerbaca);
    const totalBuku = toNumber(data.totalBuku);
    const selesai = toNumber(data.bukuSelesai);
    const sedang = toNumber(data.sedangDibaca);
    const berikutnya = toNumber(data.berikutnya);
    const tigaPuluhHari = Array.isArray(data.tigaPuluhHari) ? data.tigaPuluhHari : [];
    const maks = Math.max(...tigaPuluhHari.map((item) => toNumber(item.halaman)), 1);
    const bars = tigaPuluhHari.map((item, index) => {
      const halaman = toNumber(item.halaman);
      const tinggi = halaman > 0 ? Math.max(6, Math.round((halaman / maks) * 100)) : 0;
      const tampilLabel = index === 0 || index === tigaPuluhHari.length - 1 || index % 5 === 0;
      const label = tampilLabel ? shortDateLabel(item.tanggal) : '';
      return `
        <div class="stat-bar" title="${escapeAttr(`${formatDate(item.tanggal)}: ${formatNumber(halaman)} halaman`)}">
          <span class="stat-bar-value">${formatNumber(halaman)}</span>
          <span class="stat-bar-track"><span class="stat-bar-fill" style="height:${tinggi}%"></span></span>
          <span class="stat-bar-label">${escapeHtml(label)}</span>
        </div>`;
    }).join('');
    const totalTigaPuluhHari = tigaPuluhHari.reduce((total, item) => total + toNumber(item.halaman), 0);
    const kecepatan = toNumber(data.kecepatanBaca);
    const distribusi = Array.isArray(data.distribusiKategori) ? data.distribusiKategori : [];
    const estimasi = Array.isArray(data.estimasiSelesai) ? data.estimasiSelesai : [];
    const kategoriRows = distribusi.map((item) => {
      const jumlah = toNumber(item.jumlahBuku);
      const halaman = toNumber(item.halamanTerbaca);
      const persen = totalBuku > 0 ? Math.round((jumlah * 100) / totalBuku) : 0;
      const label = KATEGORI_LABELS[item.kategori] || item.kategori || 'Lainnya';
      return `
        <div class="category-dist-row">
          <div class="category-dist-head">
            <span class="category-dist-name">${escapeHtml(label)}</span>
            <span class="category-dist-value">${formatNumber(jumlah)} buku (${formatNumber(persen)}%) &middot; ${formatNumber(halaman)} halaman</span>
          </div>
          <span class="progress-track"><span class="progress-fill" style="width:${clamp(persen, 0, 100)}%"></span></span>
        </div>`;
    }).join('');
    const estimasiItems = estimasi.map((item) => {
      const terbaca = toNumber(item.halamanTerbaca);
      const totalHalamanBuku = toNumber(item.totalHalaman);
      const persen = totalHalamanBuku > 0 ? Math.round((terbaca * 100) / totalHalamanBuku) : 0;
      const estimasiTanggal = item.estimasiTanggal ? formatDate(item.estimasiTanggal) : '';
      const keterangan = estimasiTanggal
        ? `Estimasi selesai <strong>${escapeHtml(estimasiTanggal)}</strong> &middot; sekitar ${formatNumber(item.estimasiHari)} hari lagi.`
        : 'Belum bisa diestimasi. Catat progres membaca untuk mendapatkan perkiraan.';
      return `
        <article class="estimate-item">
          <div class="estimate-head">
            <strong class="estimate-title">${escapeHtml(item.judul)}</strong>
            <span class="estimate-pages">${formatNumber(terbaca)} / ${formatNumber(totalHalamanBuku)} halaman</span>
          </div>
          <span class="progress-track"><span class="progress-fill" style="width:${clamp(persen, 0, 100)}%"></span></span>
          <p class="estimate-note">Sisa ${formatNumber(item.sisaHalaman)} halaman. ${keterangan}</p>
        </article>`;
    }).join('');

    els.statistikView.innerHTML = `
      <section class="stat-target">
        <div class="stat-target-head">
          <div>
            <p class="eyebrow">Target harian</p>
            <h2>${formatNumber(halamanHariIni)} dari ${formatNumber(target)} halaman</h2>
            <p class="stat-sub">${persentase >= 100 ? 'Target hari ini sudah tercapai. Pertahankan kebiasaan membacamu.' : 'Terus membaca untuk mencapai target hari ini.'}</p>
          </div>
          <span class="stat-streak">${formatNumber(streak)} hari beruntun</span>
        </div>
        <div class="book-progress stat-progress">
          <span class="progress-track"><span class="progress-fill" style="width:${clamp(persentase, 0, 100)}%"></span></span>
          <span class="progress-value">${formatNumber(persentase)}%</span>
        </div>
        <form id="targetForm" class="target-form">
          <div class="field field-inline">
            <label for="targetInput">Ubah target (halaman per hari)</label>
            <div class="inline-row">
              <input id="targetInput" type="number" min="1" max="1000" step="1" value="${escapeAttr(target)}" />
              <button class="btn btn-secondary btn-small" type="submit">Simpan target</button>
            </div>
          </div>
          <p class="form-message" id="targetMessage" hidden></p>
        </form>
      </section>

      <div class="stat-grid">
        <article class="stat-card"><span class="stat-label">Halaman hari ini</span><strong>${formatNumber(halamanHariIni)}</strong><span class="stat-detail">dari target ${formatNumber(target)} halaman</span></article>
        <article class="stat-card"><span class="stat-label">Streak membaca</span><strong>${formatNumber(streak)} hari</strong><span class="stat-detail">berturut-turut</span></article>
        <article class="stat-card"><span class="stat-label">Kecepatan baca</span><strong>${formatDecimal(kecepatan)}</strong><span class="stat-detail">halaman per hari (30 hari terakhir)</span></article>
        <article class="stat-card"><span class="stat-label">Total halaman terbaca</span><strong>${formatNumber(totalHalaman)}</strong><span class="stat-detail">di seluruh koleksi</span></article>
        <article class="stat-card"><span class="stat-label">Buku selesai</span><strong>${formatNumber(selesai)}</strong><span class="stat-detail">dari ${formatNumber(totalBuku)} buku</span></article>
        <article class="stat-card"><span class="stat-label">Sedang dibaca</span><strong>${formatNumber(sedang)}</strong><span class="stat-detail">buku</span></article>
        <article class="stat-card"><span class="stat-label">Berikutnya</span><strong>${formatNumber(berikutnya)}</strong><span class="stat-detail">buku</span></article>
      </div>

      <section class="stat-chart-section">
        <div class="view-head">
          <div class="view-head-text">
            <h2>Aktivitas 30 hari terakhir</h2>
            <span class="count">${formatNumber(totalTigaPuluhHari)} halaman</span>
          </div>
        </div>
        <div class="stat-chart stat-chart-30">${bars}</div>
      </section>

      <div class="stat-advanced-grid">
        <section class="stat-panel">
          <div class="view-head">
            <div class="view-head-text">
              <h2>Distribusi kategori</h2>
              <span class="count">${formatNumber(totalBuku)} buku</span>
            </div>
          </div>
          ${distribusi.length
            ? `<div class="category-dist-list">${kategoriRows}</div>`
            : '<p class="stat-empty">Belum ada buku di koleksi.</p>'}
        </section>
        <section class="stat-panel">
          <div class="view-head">
            <div class="view-head-text">
              <h2>Estimasi selesai</h2>
              <span class="count">${formatNumber(estimasi.length)} buku sedang dibaca</span>
            </div>
          </div>
          ${estimasi.length
            ? `<div class="estimate-list">${estimasiItems}</div>`
            : '<p class="stat-empty">Belum ada buku yang sedang dibaca.</p>'}
        </section>
      </div>`;
    showView('statistik');
  }

  async function handleTargetSubmit(event) {
    if (!event.target || event.target.id !== 'targetForm') return;
    event.preventDefault();
    const input = els.statistikView.querySelector('#targetInput');
    const message = els.statistikView.querySelector('#targetMessage');
    const button = event.target.querySelector('button[type="submit"]');
    const target = Number(input ? input.value : 0);
    if (!Number.isFinite(target) || target < 1 || target > 1000) {
      setMessage(message, 'Target harian harus antara 1 dan 1000 halaman.', 'error');
      if (input) input.focus();
      return;
    }
    clearMessage(message);
    setBusy(button, true, 'Menyimpan…');
    try {
      const data = await apiFetch(`/pengguna/${userId()}/target`, {
        method: 'PUT',
        body: JSON.stringify({ targetHarian: target })
      });
      renderStatistik(data || {});
      showToast('Target harian diperbarui.', 'success');
    } catch (error) {
      setMessage(message, errorMessage(error), 'error');
      showError(error);
      setBusy(button, false);
    }
  }

  function dayLabel(value) {
    if (!value) return '';
    const date = new Date(`${String(value).slice(0, 10)}T00:00:00`);
    if (Number.isNaN(date.getTime())) return String(value);
    return date.toLocaleDateString('id-ID', { weekday: 'short' });
  }

  function shortDateLabel(value) {
    if (!value) return '';
    const date = new Date(`${String(value).slice(0, 10)}T00:00:00`);
    if (Number.isNaN(date.getTime())) return String(value);
    return date.toLocaleDateString('id-ID', { day: 'numeric', month: 'short' });
  }

  function todayInputValue() {
    const now = new Date();
    const local = new Date(now.getTime() - now.getTimezoneOffset() * 60000);
    return local.toISOString().slice(0, 10);
  }

  async function openCategory(kategori) {
    if (!KATEGORI_LABELS[kategori]) return;
    state.currentCategory = kategori;
    resetSearch();
    setActiveNav(null);
    highlightCategory(kategori);
    els.categoryView.innerHTML = loadingState(`Memuat kategori ${KATEGORI_LABELS[kategori]}…`);
    showView('category');
    try {
      const data = await apiFetch(`/buku/kategori/${encodeURIComponent(kategori)}`);
      const items = extractAnyList(data).map(normalizeCatalog).filter(Boolean);
      renderCategory(kategori, items);
    } catch (error) {
      els.categoryView.innerHTML = errorStateMarkup(errorMessage(error));
      showView('category');
      showError(error);
    }
  }

  function renderCategory(kategori, items) {
    const label = KATEGORI_LABELS[kategori];
    state.categoryItems = items;
    state.categoryQuery = '';
    els.categoryView.innerHTML = `
      <div class="view-head">
        <div class="view-head-text">
          <h2>Kategori: ${escapeHtml(label)}</h2>
          <span class="count" id="categoryCount">${items.length} buku di katalog</span>
        </div>
      </div>
      <div id="categoryGridWrap">
        ${items.length
          ? `<div class="book-grid">${items.map(catalogCardMarkup).join('')}</div>`
          : emptyState('Belum ada buku', `Tidak ada buku kategori ${label} di katalog.`)}
      </div>`;
    showView('category');
  }

  function showHomeDefault() {
    state.homeRequest += 1;
    const results = els.homeView.querySelector('#homeSearchResults');
    const sections = els.homeView.querySelector('#homeDefaultSections');
    if (results) {
      results.hidden = true;
      results.innerHTML = '';
    }
    if (sections) sections.hidden = false;
    layoutRecommendations();
  }

  async function performHomeSearch(query) {
    const token = ++state.homeRequest;
    const results = els.homeView.querySelector('#homeSearchResults');
    const sections = els.homeView.querySelector('#homeDefaultSections');
    if (!results) return;
    if (sections) sections.hidden = true;
    results.hidden = false;
    results.innerHTML = loadingState('Mencari buku…');
    try {
      const data = await apiFetch(`/buku/search?judul=${encodeURIComponent(query)}`);
      if (token !== state.homeRequest) return;
      const items = extractAnyList(data).map(normalizeCatalog).filter(Boolean);
      results.innerHTML = `
        <section class="shelf home-section">
          <div class="shelf-head">
            <div class="shelf-title">
              <h2>Hasil pencarian</h2>
              <span class="count">${items.length} buku</span>
            </div>
          </div>
          ${items.length
            ? `<div class="book-grid">${items.map(catalogCardMarkup).join('')}</div>`
            : emptyState('Buku tidak ditemukan', `Tidak ada buku yang cocok dengan "${escapeHtml(query)}".`)}
        </section>`;
    } catch (error) {
      if (token !== state.homeRequest) return;
      results.innerHTML = errorStateMarkup(errorMessage(error));
    }
  }

  function applyCategoryFilter(value) {
    state.categoryQuery = value;
    const query = value.trim().toLowerCase();
    const kategori = state.currentCategory;
    const items = state.categoryItems || [];
    const filtered = query
      ? items.filter((item) => `${item.judul || ''} ${item.penulis || ''}`.toLowerCase().includes(query))
      : items;
    const wrap = els.categoryView.querySelector('#categoryGridWrap');
    const count = els.categoryView.querySelector('#categoryCount');
    if (count) count.textContent = `${filtered.length} buku di katalog`;
    if (wrap) {
      wrap.innerHTML = filtered.length
        ? `<div class="book-grid">${filtered.map(catalogCardMarkup).join('')}</div>`
        : emptyState('Buku tidak ditemukan', `Tidak ada buku ${KATEGORI_LABELS[kategori] || ''} yang cocok dengan pencarianmu.`);
    }
  }

  function findCollectionByBukuId(bukuId) {
    if (bukuId === null || bukuId === undefined) return null;
    const wanted = String(bukuId);
    return allCollectionItems().find((item) => String(item.bukuId) === wanted) || null;
  }

  function catalogCardMarkup(item) {
    const label = KATEGORI_LABELS[item.kategori] || '';
    rememberCatalogItem(item);
    const owned = findCollectionByBukuId(item.bukuId);
    const action = owned && owned.koleksiId !== null && owned.koleksiId !== undefined
      ? `<button type="button" class="btn btn-secondary btn-small rec-add" data-manage-koleksi="${escapeAttr(owned.koleksiId)}">Kelola</button>`
      : '';
    return `
      <article class="rec-card" data-buku-id="${escapeAttr(item.bukuId)}">
        <span class="cover-wrap">${coverMarkup(item, 'cover')}</span>
        <span class="book-title">${escapeHtml(item.judul)}</span>
        <span class="book-author">${escapeHtml(item.penulis || 'Tanpa penulis')}</span>
        ${label ? `<span class="category-badge">${escapeHtml(label)}</span>` : ''}
        ${action}
      </article>`;
  }

  function rememberCatalogItem(item) {
    if (item && item.bukuId !== null && item.bukuId !== undefined) {
      state.catalogCache.set(String(item.bukuId), item);
    }
  }

  function findCatalogItem(bukuId) {
    if (bukuId === null || bukuId === undefined) return null;
    const wanted = String(bukuId);
    if (state.catalogCache.has(wanted)) return state.catalogCache.get(wanted);
    return (state.rekomendasi || []).concat(state.categoryItems || [])
      .find((item) => item && String(item.bukuId) === wanted) || null;
  }

  async function openCatalogBook(bukuId) {
    const id = Number(bukuId);
    if (!Number.isFinite(id) || id <= 0) {
      showToast('Buku rekomendasi tidak valid.', 'error');
      return;
    }
    const owned = findCollectionByBukuId(id);
    if (owned && owned.koleksiId !== null && owned.koleksiId !== undefined) {
      openManage(owned.koleksiId);
      return;
    }
    const item = findCatalogItem(id);
    if (!item) {
      showToast('Detail buku tidak ditemukan. Coba muat ulang halaman.', 'error');
      return;
    }
    openCatalogManage(item);
  }

  function normalizeCollection(value) {
    const raw = unwrapItem(value);
    if (!raw || typeof raw !== 'object' || Array.isArray(raw)) return null;
    const buku = raw.buku && typeof raw.buku === 'object' ? raw.buku : raw;
    const totalHalaman = toNumber(buku.totalHalaman !== undefined ? buku.totalHalaman : raw.totalHalaman);
    const halamanTerbaca = toNumber(
      raw.halamanTerbaca !== undefined ? raw.halamanTerbaca : raw.halaman !== undefined ? raw.halaman : raw.pagesRead
    );
    let progres = firstNumber(raw.progres, raw.persentase, raw.persentaseProgres, raw.progress, raw.progressPercent);
    if (progres === null) progres = totalHalaman > 0 ? (halamanTerbaca / totalHalaman) * 100 : 0;

    return {
      koleksiId: firstValue(raw.koleksiId, raw.idKoleksi, raw.id),
      bukuId: firstValue(raw.bukuId, buku.id, raw.idBuku),
      judul: String(firstValue(buku.judul, raw.judul, 'Tanpa judul')),
      penulis: String(firstValue(buku.penulis, raw.penulis, '')),
      isbn: String(firstValue(buku.isbn, raw.isbn, '')),
      totalHalaman,
      halamanTerbaca,
      urlSampul: String(firstValue(buku.urlSampul, raw.urlSampul, '') || ''),
      rak: normalizeRak(firstValue(raw.rak, raw.shelf, raw.rakBuku)),
      progres: clamp(progres, 0, 100),
      rating: normalizeRating(firstValue(raw.rating, raw.nilaiRating, raw.ratingBuku)),
      terakhirDibaca: firstValue(raw.terakhirDibaca, raw.lastRead, null),
      tanggalDitambahkan: firstValue(raw.tanggalDitambahkan, null),
      tanggalMulaiBaca: firstValue(raw.tanggalMulaiBaca, raw.startDate, null),
      tanggalSelesaiBaca: firstValue(raw.tanggalSelesaiBaca, raw.finishDate, null),
      kategori: normalizeKategori(firstValue(buku.kategori, raw.kategori, ''))
    };
  }

  function normalizeCatalog(value) {
    const raw = unwrapItem(value);
    if (!raw || typeof raw !== 'object' || Array.isArray(raw)) return null;
    const item = normalizeCollection(raw);
    if (!item) return null;
    return {
      ...item,
      koleksiId: firstValue(raw.koleksiId, null),
      bukuId: firstValue(raw.id, raw.bukuId, item.bukuId)
    };
  }

  function unwrapItem(value) {
    let current = value;
    for (let depth = 0; depth < 4; depth += 1) {
      if (!current || typeof current !== 'object' || Array.isArray(current)) break;
      if (current.koleksi && typeof current.koleksi === 'object' && !Array.isArray(current.koleksi) && current.judul === undefined) {
        current = current.koleksi;
        continue;
      }
      if (current.data && typeof current.data === 'object' && !Array.isArray(current.data) && current.judul === undefined && !current.buku) {
        current = current.data;
        continue;
      }
      break;
    }
    return current;
  }

  function normalizeRak(value) {
    if (value === null || value === undefined) return '';
    const raw = typeof value === 'object'
      ? firstValue(value.name, value.rak, value.value, '')
      : value;
    const text = String(raw).toUpperCase().replace(/[\s-]+/g, '_');
    if (text.includes('SEDANG')) return 'SEDANG_DIBACA';
    if (text.includes('BERIKUT') || text.includes('NEXT')) return 'BERIKUTNYA';
    if (text.includes('SELESAI') || text.includes('FINISH')) return 'SELESAI';
    return '';
  }

  function normalizeKategori(value) {
    if (value === null || value === undefined) return '';
    const text = String(value).toUpperCase().replace(/[\s-]+/g, '_');
    if (text.includes('NON')) return 'NON_FIKSI';
    if (text.includes('ILMIAH') || text.includes('SAINS') || text.includes('SAINT')) return 'ILMIAH';
    if (text.includes('FIKSI')) return 'FIKSI';
    return '';
  }

  function normalizeRating(value) {
    if (value === null || value === undefined || value === '') return null;
    const number = Number(value);
    if (!Number.isFinite(number)) return null;
    const nilai = Math.round(number);
    return nilai >= 1 && nilai <= 5 ? nilai : null;
  }

  function ratingStarsMarkup(rating, className = '') {
    const value = normalizeRating(rating);
    const stars = [1, 2, 3, 4, 5].map((number) => {
      const filled = value !== null && number <= value;
      return `<span class="rating-star-static${filled ? ' is-filled' : ''}" aria-hidden="true">${STAR_ICON}</span>`;
    }).join('');
    const label = value !== null ? `Rating ${value} dari 5 bintang` : 'Belum dinilai';
    return `<span class="rating-stars-static ${className}" role="img" aria-label="${label}">${stars}</span>`;
  }

  function bookRatingMarkup(rating) {
    const value = normalizeRating(rating);
    if (value === null) return '';
    return `<span class="book-rating" aria-label="Rating ${value} dari 5 bintang"><span class="book-rating-star" aria-hidden="true">${STAR_ICON}</span>${value}/5</span>`;
  }

  function extractShelf(data, rak) {
    const keys = Array.from(new Set([...(SHELF_KEYS[rak] || []), ...(SHELF_KEYS[rak] || []).map((key) => key.toLowerCase())]));
    const list = extractList(data, keys);
    if (list.length) return list;
    if (data && typeof data === 'object') {
      if (data.data && typeof data.data === 'object') {
        const nested = extractShelf(data.data, rak);
        if (nested.length) return nested;
      }
      if (data.rak && typeof data.rak === 'object' && !Array.isArray(data.rak)) {
        const nested = extractShelf(data.rak, rak);
        if (nested.length) return nested;
      }
      for (const key of [rak, rak.toLowerCase(), ...keys]) {
        const value = data[key];
        if (Array.isArray(value)) return value;
        if (value && typeof value === 'object') {
          const nested = extractAnyList(value);
          if (nested.length) return nested;
        }
      }
    }
    return [];
  }

  function extractList(data, keys) {
    if (Array.isArray(data)) return data;
    if (!data || typeof data !== 'object') return [];
    for (const key of keys) {
      if (Array.isArray(data[key])) return data[key];
      if (data[key] && typeof data[key] === 'object') {
        const nested = extractList(data[key], keys);
        if (nested.length) return nested;
      }
    }
    return [];
  }

  function extractAnyList(data) {
    if (Array.isArray(data)) return data;
    if (!data || typeof data !== 'object') return [];
    const keys = ['data', 'content', 'items', 'buku', 'koleksi', 'daftar', 'results', 'rak'];
    for (const key of keys) {
      const value = data[key];
      if (Array.isArray(value)) return value;
      if (value && typeof value === 'object') {
        const nested = extractAnyList(value);
        if (nested.length) return nested;
      }
    }
    const arrays = Object.values(data).filter((value) => Array.isArray(value));
    return arrays.length ? arrays[0] : [];
  }

  function showView(view) {
    state.view = view;
    els.shelvesView.hidden = view !== 'shelves';
    els.allBooksView.hidden = view !== 'all';
    els.fullShelfView.hidden = view !== 'full';
    els.searchView.hidden = view !== 'search';
    els.homeView.hidden = view !== 'home';
    els.statistikView.hidden = view !== 'statistik';
    els.categoryView.hidden = view !== 'category';
    if (els.toolbar) {
      els.toolbar.hidden = view === 'home' || view === 'category' || view === 'statistik';
    }
    updatePageHeader(view);
  }

  function updatePageHeader(view) {
    if (!els.pageTitle || !els.searchInput) return;
    let title = 'Perpustakaan Saya';
    let placeholder = 'Cari di Perpustakaan Saya';
    if (view === 'home') {
      title = 'Beranda';
      placeholder = 'Cari buku';
    } else if (view === 'statistik') {
      title = 'Statistik Membaca';
      placeholder = 'Cari buku';
    } else if (view === 'category') {
      title = 'Kategori';
      const label = KATEGORI_LABELS[state.currentCategory];
      placeholder = label ? `Cari buku ${label.toLowerCase()}` : 'Cari buku';
    }
    if (els.librarySearch) els.librarySearch.hidden = view === 'statistik';
    if (els.openAdd) els.openAdd.hidden = view === 'statistik';
    els.pageTitle.textContent = title;
    els.searchInput.placeholder = placeholder;
    els.searchInput.setAttribute('aria-label', placeholder);
  }

  function renderTabView() {
    state.fullShelf = null;
    updateTabUi();
    if (state.tab === 'all') {
      renderAllBooks();
      showView('all');
    } else {
      renderShelves();
      showView('shelves');
    }
  }

  function renderShelves() {
    els.shelvesView.innerHTML = SHELF_ORDER.map((rak) => {
      const items = state.shelves[rak] || [];
      const cards = items.length
        ? items.map((item) => bookCardMarkup(item)).join('')
        : '<div class="shelf-empty">Rak ini masih menunggu buku berikutnya.</div>';
      return `
        <section class="shelf" data-rak="${rak}">
          <div class="shelf-head">
            <div class="shelf-title">
              <h2>${SHELF_LABELS[rak]}</h2>
              <span class="count">${items.length} buku</span>
            </div>
            <button type="button" class="link-btn" data-full-shelf="${rak}">
              Lihat semua <span aria-hidden="true">&rarr;</span>
            </button>
          </div>
          <div class="shelf-books">${cards}</div>
        </section>`;
    }).join('');
  }

  function renderAllBooks() {
    const items = allCollectionItems();
    els.allBooksView.innerHTML = `
      <div class="view-head">
        <div class="view-head-text">
          <h2>Semua Buku</h2>
          <span class="count">${items.length} buku di koleksi</span>
        </div>
      </div>
      ${items.length
        ? `<div class="book-grid">${items.map((item) => bookCardMarkup(item, { showShelf: true })).join('')}</div>`
        : emptyState('Koleksi masih kosong', 'Tambahkan buku pertama lewat tombol Tambah Buku di kanan atas.')}`;
  }

  function renderFullShelf(rak, items) {
    els.fullShelfView.innerHTML = `
      <div class="view-head">
        <button type="button" class="link-btn back-btn" data-back>
          <span aria-hidden="true">&larr;</span> Kembali
        </button>
        <div class="view-head-text">
          <h2>${SHELF_LABELS[rak]}</h2>
          <span class="count">${items.length} buku</span>
        </div>
      </div>
      ${items.length
        ? `<div class="book-grid">${items.map((item) => bookCardMarkup(item, { showShelf: true })).join('')}</div>`
        : emptyState('Rak masih kosong', `Belum ada buku di rak ${SHELF_LABELS[rak]}.`)}`;
  }

  function renderSearchResults(query, items) {
    els.searchView.innerHTML = `
      <div class="view-head">
        <div class="view-head-text">
          <h2>Hasil pencarian</h2>
          <span class="count">${items.length} buku untuk &ldquo;${escapeHtml(query)}&rdquo;</span>
        </div>
        <button type="button" class="link-btn" data-clear-search>Hapus pencarian</button>
      </div>
      ${items.length
        ? `<div class="book-grid">${items.map((item) => bookCardMarkup(item, { showShelf: true })).join('')}</div>`
        : emptyState('Tidak ada buku yang cocok', 'Coba kata kunci lain atau tambahkan buku baru ke koleksi.')}`;
    showView('search');
  }

  function renderContinue() {
    const item = state.continueItem;
    if (!item) {
      els.continueCard.hidden = true;
      els.continueCard.innerHTML = '';
      return;
    }
    const percent = percentOf(item);
    const manageKey = item.koleksiId !== null && item.koleksiId !== undefined
      ? String(item.koleksiId)
      : item.bukuId !== null && item.bukuId !== undefined ? `buku:${item.bukuId}` : '';
    els.continueCard.hidden = false;
    els.continueCard.innerHTML = `
      <p class="continue-label">Lanjut membaca</p>
      <div class="continue-body">
        ${coverMarkup(item, 'continue-cover')}
        <span class="continue-text">
          <strong class="continue-title">${escapeHtml(item.judul)}</strong>
          <span class="continue-author">${escapeHtml(item.penulis || 'Tanpa penulis')}</span>
          <span class="continue-page">${escapeHtml(pageSummary(item))}</span>
        </span>
      </div>
      <div class="book-progress">
        <span class="progress-track"><span class="progress-fill" style="width:${percent}%"></span></span>
        <span class="progress-value">${percent}%</span>
      </div>
      ${manageKey ? `<button type="button" class="btn btn-primary btn-block" data-continue-id="${escapeAttr(manageKey)}">Lanjutkan</button>` : ''}`;
  }

  function bookCardMarkup(item, options = {}) {
    const percent = percentOf(item);
    return `
      <button type="button" class="book-card" data-koleksi-id="${escapeAttr(item.koleksiId)}" data-rak="${escapeAttr(item.rak)}" aria-label="Kelola ${escapeAttr(item.judul)}">
        <span class="cover-wrap">
          ${coverMarkup(item, 'cover')}
          ${options.showShelf && item.rak ? `<span class="shelf-badge">${escapeHtml(SHELF_LABELS[item.rak] || '')}</span>` : ''}
        </span>
        <span class="book-title">${escapeHtml(item.judul)}</span>
        <span class="book-author">${escapeHtml(item.penulis || 'Tanpa penulis')}</span>
        ${bookRatingMarkup(item.rating)}
        <span class="book-progress">
          <span class="progress-track"><span class="progress-fill" style="width:${percent}%"></span></span>
          <span class="progress-value">${percent}%</span>
        </span>
        <span class="sr-only">${escapeHtml(pageSummary(item))}</span>
      </button>`;
  }

  function coverMarkup(item, className) {
    const hueA = hueFrom(item.judul);
    const hueB = (hueA + 26) % 360;
    const fallback = `
      <span class="cover-fallback" style="--hue-a:${hueA};--hue-b:${hueB}" ${item.urlSampul ? 'hidden' : ''}>
        <span class="cover-title">${escapeHtml(item.judul)}</span>
        ${item.penulis ? `<span class="cover-author">${escapeHtml(item.penulis)}</span>` : ''}
      </span>`;
    const image = item.urlSampul
      ? `<img class="cover-img" src="${escapeAttr(item.urlSampul)}" alt="Sampul ${escapeAttr(item.judul)}" loading="lazy" onload="if(this.naturalWidth<=1){this.hidden=true;this.nextElementSibling.hidden=false}" onerror="this.hidden=true;this.nextElementSibling.hidden=false" />`
      : '';
    return `<span class="${className}">${image}${fallback}</span>`;
  }

  async function performSearch(query) {
    if (!query) return;
    showView('search');
    els.searchView.innerHTML = loadingState('Mencari buku di koleksi…');
    try {
      const data = await apiFetch(`/pengguna/${userId()}/koleksi/search?judul=${encodeURIComponent(query)}`);
      if (state.searchQuery !== query) return;
      const items = extractAnyList(data)
        .map(normalizeCollection)
        .filter((item) => item && (item.koleksiId !== null || item.bukuId !== null));
      renderSearchResults(query, items);
    } catch (error) {
      if (state.searchQuery !== query) return;
      els.searchView.innerHTML = emptyState('Pencarian gagal', errorMessage(error));
      showView('search');
      showError(error);
    }
  }

  async function openFullShelf(rak, silent = false) {
    if (!SHELF_LABELS[rak]) return;
    state.fullShelf = rak;
    if (!silent) {
      showView('full');
      els.fullShelfView.innerHTML = loadingState(`Memuat rak ${SHELF_LABELS[rak]}…`);
    }
    try {
      const data = await apiFetch(`/pengguna/${userId()}/rak/${encodeURIComponent(rak)}`);
      const shelfItems = extractShelf(data, rak);
      const rawItems = shelfItems.length ? shelfItems : extractAnyList(data);
      const items = rawItems
        .map(normalizeCollection)
        .filter((item) => item && (item.koleksiId !== null || item.bukuId !== null))
        .map((item) => ({ ...item, rak: item.rak || rak }));
      if (state.fullShelf !== rak) return;
      renderFullShelf(rak, items);
      showView('full');
    } catch (error) {
      if (state.fullShelf !== rak) return;
      els.fullShelfView.innerHTML = errorStateMarkup(errorMessage(error));
      showView('full');
      showError(error);
    }
  }

  async function reloadAfterChange() {
    await loadShelves();
    await loadContinue();
    renderContinue();
    if (state.view === 'home') {
      await loadHome();
    } else if (state.view === 'category' && state.currentCategory) {
      await openCategory(state.currentCategory);
    } else if (state.view === 'search' && state.searchQuery) {
      await performSearch(state.searchQuery);
    } else if (state.view === 'full' && state.fullShelf) {
      await openFullShelf(state.fullShelf, true);
    } else {
      renderTabView();
    }
  }

  async function handleRefresh() {
    const button = els.refreshBtn;
    button.disabled = true;
    button.classList.add('is-spinning');
    try {
      await reloadAfterChange();
      els.errorBanner.hidden = true;
      showToast('Tampilan berhasil diperbarui.', 'success');
    } catch (error) {
      showError(error, { banner: true });
    } finally {
      button.disabled = false;
      button.classList.remove('is-spinning');
    }
  }

  function openAddModal() {
    clearMessage(els.newBookMessage);
    showModal(els.addModal);
    setTimeout(() => els.bookJudul.focus(), 80);
  }

  async function handleNewBookSubmit(event) {
    event.preventDefault();
    const judul = els.bookJudul.value.trim();
    const penulis = els.bookPenulis.value.trim();
    const isbn = els.bookIsbn.value.trim();
    const totalHalaman = Number(els.bookHalaman.value);
    const urlSampul = els.bookSampul.value.trim();
    const kategori = els.bookKategori.value;
    const tambahKePerpustakaan = els.newBookShelf.value === 'tambah';

    if (!judul) {
      setMessage(els.newBookMessage, 'Judul buku tidak boleh kosong.', 'error');
      els.bookJudul.focus();
      return;
    }
    if (!penulis) {
      setMessage(els.newBookMessage, 'Nama penulis tidak boleh kosong.', 'error');
      els.bookPenulis.focus();
      return;
    }
    if (!Number.isFinite(totalHalaman) || totalHalaman <= 0) {
      setMessage(els.newBookMessage, 'Total halaman harus lebih dari 0.', 'error');
      els.bookHalaman.focus();
      return;
    }
    if (!kategori) {
      setMessage(els.newBookMessage, 'Kategori wajib dipilih.', 'error');
      els.bookKategori.focus();
      return;
    }

    clearMessage(els.newBookMessage);
    const submitButton = els.newBookForm.querySelector('button[type="submit"]');
    setBusy(submitButton, true, 'Menyimpan…');
    let bookCreated = false;

    try {
      const created = await apiFetch('/buku', {
        method: 'POST',
        body: JSON.stringify({ judul, penulis, isbn, totalHalaman, urlSampul, kategori })
      });
      bookCreated = true;

      let message = 'Buku ditambahkan ke katalog.';
      if (tambahKePerpustakaan) {
        const createdId = extractBukuId(created);
        const targetId = createdId || await findCatalogBookId(judul);
        if (!targetId) {
          throw new Error('Buku tersimpan, tetapi ID buku tidak ditemukan untuk dimasukkan ke perpustakaan.');
        }
        await apiFetch(`/pengguna/${userId()}/koleksi`, {
          method: 'POST',
          body: JSON.stringify({ bukuId: Number(targetId) })
        });
        message = 'Buku ditambahkan ke perpustakaan saya (rak Berikutnya).';
      }

      els.newBookForm.reset();
      els.newBookShelf.value = 'tambah';
      clearMessage(els.newBookMessage);
      closeModal(els.addModal);
      showToast(message, 'success');
      await reloadAfterChange();
    } catch (error) {
      const prefix = bookCreated ? 'Buku sudah tersimpan di katalog, tetapi gagal ditambahkan ke rak: ' : '';
      setMessage(els.newBookMessage, prefix + errorMessage(error), 'error');
      showError(error);
    } finally {
      if (document.body.contains(submitButton)) setBusy(submitButton, false);
    }
  }

  function extractBukuId(payload) {
    const unwrapped = unwrapItem(payload);
    if (!unwrapped || typeof unwrapped !== 'object') return null;
    const book = unwrapped.buku && typeof unwrapped.buku === 'object' ? unwrapped.buku : unwrapped;
    return firstValue(book.id, unwrapped.bukuId, null);
  }

  async function findCatalogBookId(judul) {
    try {
      const data = await apiFetch(`/buku/search?judul=${encodeURIComponent(judul)}`);
      const items = extractAnyList(data).map(normalizeCatalog).filter(Boolean);
      const match = items.find((item) => String(item.judul).trim().toLowerCase() === judul.toLowerCase()) || items[0];
      return match ? match.bukuId : null;
    } catch (error) {
      return null;
    }
  }

  function manageSummaryMarkup(item, showShelf) {
    const shelf = showShelf
      ? `<span class="shelf-badge">${escapeHtml(SHELF_LABELS[item.rak] || 'Tanpa rak')}</span>`
      : '';
    const progress = showShelf
      ? `<span class="manage-page">${escapeHtml(pageSummary(item))} &middot; ${percentOf(item)}%</span>`
      : '';
    const mulai = item.tanggalMulaiBaca
      ? `<span class="manage-page">Mulai: ${escapeHtml(formatDate(item.tanggalMulaiBaca))}</span>`
      : '';
    const selesai = item.tanggalSelesaiBaca
      ? `<span class="manage-page">Selesai: ${escapeHtml(formatDate(item.tanggalSelesaiBaca))}</span>`
      : '';
    const rating = normalizeRating(item.rating);
    const ratingSummary = showShelf
      ? `<span class="rating-summary">${ratingStarsMarkup(item.rating)}<small>${rating !== null ? `${rating}/5` : 'Belum dinilai'}</small></span>`
      : '';
    return `
      ${coverMarkup(item, 'manage-cover')}
      <div class="manage-info">
        <h3>${escapeHtml(item.judul)}</h3>
        <span class="manage-author">${escapeHtml(item.penulis || 'Tanpa penulis')}</span>
        ${shelf}
        ${item.kategori ? `<span class="category-badge">${escapeHtml(KATEGORI_LABELS[item.kategori] || '')}</span>` : ''}
        ${ratingSummary}
        ${progress}
        ${mulai}
        ${selesai}
      </div>`;
  }

  function setSubmitLabel(button, label) {
    if (!button) return;
    delete button.dataset.originalLabel;
    button.textContent = label;
  }

  function openManage(key) {
    let item = null;
    const rawKey = key === null || key === undefined ? '' : String(key);
    if (rawKey.startsWith('buku:')) {
      const bukuId = rawKey.slice(5);
      item = allCollectionItems().find((candidate) => String(candidate.bukuId) === bukuId) || null;
      if (!item && state.continueItem && String(state.continueItem.bukuId) === bukuId) {
        item = state.continueItem;
      }
    } else {
      item = findCollectionItem(rawKey);
    }
    if (!item || item.koleksiId === null || item.koleksiId === undefined) {
      showToast('Buku ini tidak ditemukan di koleksi. Coba muat ulang halaman.', 'error');
      return;
    }
    state.manageItem = item;
    state.manageMode = 'manage';
    clearMessage(els.manageMessage);
    els.manageSummary.innerHTML = manageSummaryMarkup(item, true);
    const halamanAwal = Math.max(0, toNumber(item.halamanTerbaca));
    state.manageBasePages = halamanAwal;
    state.manageHarianAwal = 0;
    state.manageTanggalHarian = '';
    els.manageTanggalBaca.max = todayInputValue();
    els.manageTanggalBaca.value = todayInputValue();
    els.manageTanggalMulai.value = item.tanggalMulaiBaca || (halamanAwal > 0 ? todayInputValue() : '');
    const totalHalaman = toNumber(item.totalHalaman);
    els.manageTanggalSelesai.value = item.tanggalSelesaiBaca
      || (totalHalaman > 0 && halamanAwal >= totalHalaman ? todayInputValue() : '');
    els.managePageTotal.textContent = `/ ${formatNumber(item.totalHalaman)} halaman`;
    els.deleteBookBtn.hidden = false;
    els.deleteBookBtn.disabled = false;
    setSubmitLabel(els.progressSubmitBtn, 'Perbarui');
    els.ratingBlock.hidden = false;
    state.manageRating = normalizeRating(item.rating);
    renderRatingUi();
    resetProgresInput(0);
    showModal(els.manageModal);
  }

  function openCatalogManage(item) {
    state.manageItem = item;
    state.manageMode = 'add';
    state.manageBasePages = 0;
    state.manageHarianAwal = 0;
    state.manageTanggalHarian = '';
    clearMessage(els.manageMessage);
    els.manageSummary.innerHTML = manageSummaryMarkup(item, false);
    els.manageTanggalBaca.max = todayInputValue();
    els.manageTanggalBaca.value = todayInputValue();
    els.manageTanggalMulai.value = '';
    els.manageTanggalSelesai.value = '';
    els.managePageTotal.textContent = `/ ${formatNumber(item.totalHalaman)} halaman`;
    els.deleteBookBtn.hidden = true;
    setSubmitLabel(els.progressSubmitBtn, 'Tambahkan');
    els.ratingBlock.hidden = true;
    state.manageRating = null;
    resetProgresInput(0);
    showModal(els.manageModal);
  }

  function renderRatingUi() {
    const value = normalizeRating(state.manageRating);
    if (els.manageRatingValue) {
      els.manageRatingValue.textContent = value !== null ? `${value} dari 5 bintang` : 'Belum dinilai';
    }
    if (els.clearRatingBtn) {
      els.clearRatingBtn.hidden = value === null;
      els.clearRatingBtn.disabled = false;
    }
    if (!els.ratingPicker) return;
    els.ratingPicker.innerHTML = [1, 2, 3, 4, 5].map((number) => {
      const filled = value !== null && number <= value;
      return `<button type="button" class="rating-star${filled ? ' is-filled' : ''}" data-rating="${number}" aria-label="Beri rating ${number} dari 5 bintang" aria-pressed="${value === number ? 'true' : 'false'}" title="${number} bintang">${STAR_ICON}</button>`;
    }).join('');
  }

  function pilihRating(value) {
    state.manageRating = value === null ? null : normalizeRating(value);
    renderRatingUi();
  }

  function paintRatingStars(value) {
    if (!els.ratingPicker) return;
    els.ratingPicker.querySelectorAll('[data-rating]').forEach((star) => {
      star.classList.toggle('is-filled', Number(star.dataset.rating) <= value);
    });
  }

  function handleRatingHover(event) {
    const button = event.target.closest ? event.target.closest('[data-rating]') : null;
    if (!button) return;
    paintRatingStars(Number(button.dataset.rating));
  }

  function handleRatingHoverEnd() {
    const current = normalizeRating(state.manageRating);
    paintRatingStars(current === null ? 0 : current);
  }

  function handleRatingClick(event) {
    const button = event.target.closest('[data-rating]');
    if (!button || button.disabled) return;
    const value = normalizeRating(button.dataset.rating);
    if (value === null) return;
    pilihRating(value);
  }

  function totalSetelahKoreksi(rawInput) {
    const input = Number(rawInput);
    const nilai = Number.isFinite(input) ? Math.max(0, input) : 0;
    return state.manageBasePages - state.manageHarianAwal + nilai;
  }

  function currentProgressTotal() {
    return totalSetelahKoreksi(Number(els.managePages.value));
  }

  function maxHalamanTanggal() {
    const total = state.manageItem ? toNumber(state.manageItem.totalHalaman) : 0;
    if (total <= 0) return Infinity;
    return Math.max(0, total - state.manageBasePages + state.manageHarianAwal);
  }

  function halamanTanggalSiap() {
    const item = state.manageItem;
    if (!item) return false;
    if (state.manageMode === 'add' || item.koleksiId === null || item.koleksiId === undefined) {
      return true;
    }
    const tanggal = els.manageTanggalBaca.value;
    return Boolean(tanggal && state.manageTanggalHarian === tanggal);
  }

  function resetProgresInput(nilai = 0) {
    state.manageHarianAwal = 0;
    state.manageTanggalHarian = '';
    els.managePages.value = String(Math.max(0, toNumber(nilai)));
    state.managePrevPages = currentProgressTotal();
    updateProgressModeUi();
    syncTanggalRequired();
    renderProgressPreview();
    muatRiwayatTanggal();
  }

  function tanggalBacaHintBase() {
    return 'Jumlah halaman pada tanggal terpilih dimuat otomatis dan dapat diubah dengan tombol - atau +.';
  }

  function setTanggalBacaInfo(text) {
    if (!els.manageTanggalBacaHint) return;
    const base = tanggalBacaHintBase();
    els.manageTanggalBacaHint.textContent = text ? `${base} ${text}` : base;
  }

  async function muatRiwayatTanggal() {
    const requestId = ++state.manageRiwayatRequest;
    const item = state.manageItem;
    if (!item) return;
    const tanggal = els.manageTanggalBaca.value;
    state.manageHarianAwal = 0;
    state.manageTanggalHarian = '';
    if (state.manageMode === 'add' || item.koleksiId === null || item.koleksiId === undefined) {
      state.manageTanggalHarian = tanggal || '';
      setTanggalBacaInfo('');
      renderProgressPreview();
      return;
    }
    if (!tanggal) {
      setTanggalBacaInfo('Tanggal baca wajib dipilih.');
      renderProgressPreview();
      return;
    }
    setTanggalBacaInfo(`Memuat halaman yang dibaca pada ${formatDate(tanggal)}…`);
    renderProgressPreview();
    try {
      const data = await apiFetch(`/koleksi/${item.koleksiId}/riwayat?tanggal=${encodeURIComponent(tanggal)}`);
      if (requestId !== state.manageRiwayatRequest) return;
      if (state.manageItem !== item || els.manageTanggalBaca.value !== tanggal) return;
      const halaman = Math.max(0, toNumber(data && data.halamanDibaca));
      state.manageHarianAwal = halaman;
      state.manageTanggalHarian = tanggal;
      els.managePages.value = String(halaman);
      updateProgressModeUi();
      handleManagePagesInput();
      setTanggalBacaInfo('Jumlah halaman di atas sudah dimuat dari tanggal tersebut.');
    } catch (error) {
      if (requestId !== state.manageRiwayatRequest) return;
      state.manageHarianAwal = 0;
      state.manageTanggalHarian = '';
      setTanggalBacaInfo(`Riwayat tanggal ${formatDate(tanggal)} tidak dapat dimuat.`);
      renderProgressPreview();
    }
  }

  function syncStepButtons() {
    if (!els.managePagesMinus || !els.managePagesPlus) return;
    const siap = halamanTanggalSiap();
    const raw = Number(els.managePages.value);
    const current = Number.isFinite(raw) ? raw : 0;
    els.managePagesMinus.disabled = !siap || current <= 0;
    els.managePagesPlus.disabled = !siap || current >= maxHalamanTanggal();
  }

  function ubahHalaman(delta) {
    if (!els.managePages || !halamanTanggalSiap()) return;
    const raw = Number(els.managePages.value);
    const current = Number.isFinite(raw) ? Math.max(0, Math.round(raw)) : 0;
    const next = Math.min(maxHalamanTanggal(), Math.max(0, current + delta));
    if (next === current) return;
    els.managePages.value = String(next);
    handleManagePagesInput();
  }

  function updateProgressModeUi() {
    if (els.managePages) {
      const max = maxHalamanTanggal();
      els.managePages.max = Number.isFinite(max) ? String(max) : '';
      els.managePages.setAttribute('aria-label', 'Jumlah halaman yang dibaca pada tanggal terpilih');
    }
    syncStepButtons();
  }

  function renderProgressPreview() {
    if (!els.managePagesHint) return;
    syncStepButtons();
    const item = state.manageItem;
    if (!item) {
      els.managePagesHint.textContent = '';
      return;
    }
    const total = toNumber(item.totalHalaman);
    const input = Number(els.managePages.value);
    const tanggal = els.manageTanggalBaca.value;
    if (!halamanTanggalSiap()) {
      els.managePagesHint.textContent = tanggal
        ? `Memuat jumlah halaman yang dibaca pada ${formatDate(tanggal)}…`
        : 'Pilih tanggal baca untuk memuat jumlah halaman.';
      return;
    }
    if (!Number.isFinite(input) || input < 0) {
      els.managePagesHint.textContent = 'Masukkan jumlah halaman yang dibaca pada tanggal tersebut.';
      return;
    }
    const base = state.manageBasePages;
    const baru = currentProgressTotal();
    const persen = total > 0 ? Math.round((baru / total) * 100) : 0;
    if (total > 0 && baru > total) {
      const kelebihan = baru - total;
      els.managePagesHint.textContent = `Total halaman setelah perubahan melebihi ${formatNumber(total)} halaman sebanyak ${formatNumber(kelebihan)} halaman.`;
      return;
    }
    if (state.manageMode === 'add') {
      els.managePagesHint.textContent = `Buku akan ditambahkan dengan ${formatNumber(baru)} dari ${formatNumber(total)} halaman terbaca (${persen}%).`;
      return;
    }
    const tanggalLabel = tanggal ? formatDate(tanggal) : 'tanggal terpilih';
    const selisih = baru - base;
    let perubahan = 'sama dengan progres saat ini';
    if (selisih > 0) {
      perubahan = `bertambah ${formatNumber(selisih)} halaman dari progres saat ini`;
    } else if (selisih < 0) {
      perubahan = `berkurang ${formatNumber(Math.abs(selisih))} halaman dari progres saat ini`;
    }
    els.managePagesHint.textContent = `Halaman dibaca pada ${tanggalLabel}: ${formatNumber(input)} halaman. Total menjadi ${formatNumber(baru)} dari ${formatNumber(total)} halaman (${persen}%), ${perubahan}.`;
  }

  function handleManagePagesInput() {
    const value = currentProgressTotal();
    const sebelumnya = state.managePrevPages;
    const total = state.manageItem ? toNumber(state.manageItem.totalHalaman) : 0;
    if (value > 0 && sebelumnya <= 0 && !els.manageTanggalMulai.value) {
      els.manageTanggalMulai.value = todayInputValue();
    }
    if (total > 0 && value >= total && sebelumnya < total && !els.manageTanggalSelesai.value) {
      els.manageTanggalSelesai.value = todayInputValue();
    }
    state.managePrevPages = value;
    syncTanggalRequired();
    renderProgressPreview();
  }

  function syncTanggalRequired() {
    const total = state.manageItem ? toNumber(state.manageItem.totalHalaman) : 0;
    const value = currentProgressTotal();
    const butuhMulai = value > 0;
    const butuhSelesai = total > 0 && value >= total;
    if (els.manageTanggalMulai) {
      els.manageTanggalMulai.disabled = !butuhMulai;
      els.manageTanggalMulai.required = butuhMulai;
      if (!butuhMulai) els.manageTanggalMulai.value = '';
    }
    if (els.manageTanggalSelesai) {
      els.manageTanggalSelesai.disabled = !butuhSelesai;
      els.manageTanggalSelesai.required = butuhSelesai;
      if (!butuhSelesai) els.manageTanggalSelesai.value = '';
    }
    if (els.manageTanggalMulaiMark) els.manageTanggalMulaiMark.hidden = !butuhMulai;
    if (els.manageTanggalSelesaiMark) els.manageTanggalSelesaiMark.hidden = !butuhSelesai;
    if (els.manageDateHint) {
      if (!butuhMulai) {
        els.manageDateHint.textContent = 'Isi halaman terbaca lebih dari 0 untuk mengaktifkan tanggal mulai baca.';
      } else if (!butuhSelesai) {
        els.manageDateHint.textContent = 'Tanggal mulai terisi otomatis hari ini saat progres naik dari 0, dan tetap bisa diubah.';
      } else {
        els.manageDateHint.textContent = 'Buku sudah selesai dibaca. Tanggal selesai terisi otomatis hari ini dan tetap bisa diubah.';
      }
    }
  }

  function progressRequestBody(rawInput, tanggalBaca, tanggalMulai, tanggalSelesai) {
    return {
      tanggalBaca: tanggalBaca || null,
      tanggalMulaiBaca: tanggalMulai || null,
      tanggalSelesaiBaca: tanggalSelesai || null,
      halamanTerbaca: totalSetelahKoreksi(rawInput)
    };
  }

  async function handleAddFromManage(item, rawInput, value, total, tanggalBaca, tanggalMulai, tanggalSelesai) {
    clearMessage(els.manageMessage);
    const button = els.progressSubmitBtn;
    setBusy(button, true, 'Menambahkan…');
    try {
      const created = await apiFetch(`/pengguna/${userId()}/koleksi`, {
        method: 'POST',
        body: JSON.stringify({ bukuId: item.bukuId })
      });
      const added = normalizeCollection(created);
      let koleksiId = added ? added.koleksiId : null;
      if (value > 0) {
        if (koleksiId === null || koleksiId === undefined) {
          await loadShelves();
          const found = findCollectionByBukuId(item.bukuId);
          koleksiId = found ? found.koleksiId : null;
        }
        if (koleksiId !== null && koleksiId !== undefined) {
          await apiFetch(`/koleksi/${koleksiId}/progres`, {
            method: 'PUT',
            body: JSON.stringify(progressRequestBody(rawInput, tanggalBaca, tanggalMulai, tanggalSelesai))
          });
        }
      }
      closeModal(els.manageModal);
      const rakOtomatis = value <= 0 ? 'Berikutnya' : total > 0 && value >= total ? 'Selesai' : 'Sedang Dibaca';
      showToast(`Buku ditambahkan ke perpustakaan saya (rak ${rakOtomatis}).`, 'success');
      await reloadAfterChange();
    } catch (error) {
      setMessage(els.manageMessage, errorMessage(error), 'error');
      showError(error);
    } finally {
      if (document.body.contains(button)) {
        setBusy(button, false);
        setSubmitLabel(button, 'Perbarui');
      }
    }
  }

  async function handleProgressSubmit(event) {
    event.preventDefault();
    const item = state.manageItem;
    if (!item) return;

    const isAdd = state.manageMode === 'add' || item.koleksiId === null || item.koleksiId === undefined;
    const rawInput = Number(els.managePages.value);
    const total = toNumber(item.totalHalaman);
    const tanggalBaca = els.manageTanggalBaca.value || null;
    const tanggalMulai = els.manageTanggalMulai.disabled ? null : els.manageTanggalMulai.value || null;
    const tanggalSelesai = els.manageTanggalSelesai.disabled ? null : els.manageTanggalSelesai.value || null;
    if (!isAdd && state.manageTanggalHarian !== tanggalBaca) {
      setMessage(els.manageMessage, 'Jumlah halaman pada tanggal tersebut belum termuat. Pilih ulang tanggal.', 'error');
      els.manageTanggalBaca.focus();
      return;
    }
    if (!Number.isFinite(rawInput) || rawInput < 0) {
      setMessage(els.manageMessage, 'Halaman pada tanggal tersebut tidak boleh negatif.', 'error');
      return;
    }
    if (!Number.isInteger(rawInput)) {
      setMessage(els.manageMessage, 'Halaman harus berupa angka bulat.', 'error');
      return;
    }
    const value = totalSetelahKoreksi(rawInput);
    if (total > 0 && value > total) {
      setMessage(els.manageMessage, `Total halaman setelah perubahan tidak boleh melebihi ${formatNumber(total)} halaman.`, 'error');
      return;
    }
    if (!tanggalBaca) {
      setMessage(els.manageMessage, 'Tanggal baca wajib diisi.', 'error');
      els.manageTanggalBaca.focus();
      return;
    }
    if (tanggalBaca > todayInputValue()) {
      setMessage(els.manageMessage, 'Tanggal baca tidak boleh melewati hari ini.', 'error');
      els.manageTanggalBaca.focus();
      return;
    }
    if (value > 0 && !tanggalMulai) {
      setMessage(els.manageMessage, 'Tanggal mulai baca wajib diisi jika halaman terbaca lebih dari 0.', 'error');
      els.manageTanggalMulai.focus();
      return;
    }
    if (total > 0 && value >= total && !tanggalSelesai) {
      setMessage(els.manageMessage, 'Tanggal selesai baca wajib diisi saat buku selesai dibaca.', 'error');
      els.manageTanggalSelesai.focus();
      return;
    }
    if (tanggalMulai && tanggalSelesai && tanggalSelesai < tanggalMulai) {
      setMessage(els.manageMessage, 'Tanggal selesai baca tidak boleh sebelum tanggal mulai baca.', 'error');
      els.manageTanggalSelesai.focus();
      return;
    }

    if (isAdd) {
      await handleAddFromManage(item, rawInput, value, total, tanggalBaca, tanggalMulai, tanggalSelesai);
      return;
    }

    clearMessage(els.manageMessage);
    const button = els.progressSubmitBtn;
    const ratingAwal = normalizeRating(item.rating);
    const ratingBaru = normalizeRating(state.manageRating);
    const ratingBerubah = ratingBaru !== ratingAwal;
    setBusy(button, true, 'Menyimpan…');
    try {
      await apiFetch(`/koleksi/${item.koleksiId}/progres`, {
        method: 'PUT',
        body: JSON.stringify(progressRequestBody(rawInput, tanggalBaca, tanggalMulai, tanggalSelesai))
      });
      if (ratingBerubah) {
        const data = await apiFetch(`/koleksi/${item.koleksiId}/rating`, {
          method: 'PUT',
          body: JSON.stringify({ rating: ratingBaru })
        });
        const saved = normalizeCollection(data);
        item.rating = saved ? normalizeRating(saved.rating) : ratingBaru;
      }
      closeModal(els.manageModal);
      const rakOtomatis = value <= 0 ? 'Berikutnya' : value >= total ? 'Selesai' : 'Sedang Dibaca';
      const pesan = ratingBerubah
        ? `Progres dan rating diperbarui. Buku ada di rak ${rakOtomatis}.`
        : `Progres diperbarui. Buku ada di rak ${rakOtomatis}.`;
      showToast(pesan, 'success');
      await reloadAfterChange();
    } catch (error) {
      setMessage(els.manageMessage, errorMessage(error), 'error');
      showError(error);
    } finally {
      if (document.body.contains(button)) {
        setBusy(button, false);
        setSubmitLabel(button, 'Perbarui');
      }
    }
  }

  function askConfirm(message, onConfirm, confirmLabel = 'Hapus') {
    els.confirmMessage.textContent = message;
    els.confirmOkBtn.textContent = confirmLabel;
    state.confirmAction = onConfirm;
    showModal(els.confirmModal);
  }

  function handleDeleteBook() {
    const item = state.manageItem;
    if (!item || item.koleksiId === null || item.koleksiId === undefined) return;
    askConfirm(
      `Hapus "${item.judul}" dari koleksi? Tindakan ini tidak dapat dibatalkan.`,
      () => performDeleteBook(item)
    );
  }

  async function performDeleteBook(item) {
    clearMessage(els.manageMessage);
    setBusy(els.deleteBookBtn, true, 'Menghapus…');
    try {
      await apiFetch(`/koleksi/${item.koleksiId}`, { method: 'DELETE' });
      closeModal(els.manageModal);
      showToast('Buku dihapus dari koleksi.', 'success');
      await reloadAfterChange();
    } catch (error) {
      setMessage(els.manageMessage, errorMessage(error), 'error');
      showError(error);
    } finally {
      if (document.body.contains(els.deleteBookBtn)) setBusy(els.deleteBookBtn, false);
    }
  }

  function handleViewClick(event) {
    const target = event.target;
    if (!(target instanceof Element)) return;

    const recButton = target.closest('[data-add-rekomendasi]');
    if (recButton) {
      openCatalogBook(recButton.dataset.addRekomendasi, recButton);
      return;
    }

    const manageButton = target.closest('[data-manage-koleksi]');
    if (manageButton) {
      openManage(manageButton.dataset.manageKoleksi);
      return;
    }

    const catalogCard = target.closest('.rec-card[data-buku-id]');
    if (catalogCard) {
      openCatalogBook(catalogCard.dataset.bukuId, catalogCard.querySelector('[data-add-rekomendasi]'));
      return;
    }

    const fullButton = target.closest('[data-full-shelf]');
    if (fullButton) {
      openFullShelf(fullButton.dataset.fullShelf);
      return;
    }

    const backButton = target.closest('[data-back]');
    if (backButton) {
      renderTabView();
      return;
    }

    const clearButton = target.closest('[data-clear-search]');
    if (clearButton) {
      resetSearch();
      renderTabView();
      return;
    }

    const retryButton = target.closest('[data-retry]');
    if (retryButton) {
      loadInitialData();
      return;
    }

    const card = target.closest('.book-card[data-koleksi-id]');
    if (card) openManage(card.dataset.koleksiId);
  }

  function showModal(modal) {
    if (!modal) return;
    modal.hidden = false;
    document.body.classList.add('modal-open');
  }

  function closeModal(modal) {
    if (!modal) return;
    modal.hidden = true;
    if (modal === els.confirmModal) state.confirmAction = null;
    const anyOpen = Array.from(document.querySelectorAll('.modal-backdrop')).some((item) => !item.hidden);
    if (!anyOpen) document.body.classList.remove('modal-open');
  }

  function closeTopModal() {
    const openModals = Array.from(document.querySelectorAll('.modal-backdrop')).filter((item) => !item.hidden);
    if (openModals.length) closeModal(openModals[openModals.length - 1]);
  }

  function setBusy(button, busy, label) {
    if (!button) return;
    if (busy) {
      if (!button.dataset.originalLabel) button.dataset.originalLabel = button.textContent;
      button.disabled = true;
      if (label) button.textContent = label;
    } else {
      button.disabled = false;
      if (button.dataset.originalLabel) {
        button.textContent = button.dataset.originalLabel;
        delete button.dataset.originalLabel;
      }
    }
  }

  function setMessage(element, message, type = 'error') {
    if (!element) return;
    element.hidden = false;
    element.textContent = message;
    element.classList.toggle('is-error', type === 'error');
    element.classList.toggle('is-success', type === 'success');
  }

  function clearMessage(element) {
    if (!element) return;
    element.hidden = true;
    element.textContent = '';
    element.classList.remove('is-error', 'is-success');
  }

  function showToast(message, type = 'success') {
    if (!els.toastRegion) return;
    while (els.toastRegion.children.length > 3) {
      els.toastRegion.firstElementChild.remove();
    }
    const toast = document.createElement('div');
    toast.className = `toast toast-${type === 'error' ? 'error' : 'success'}`;
    toast.innerHTML = `
      <span class="toast-dot" aria-hidden="true"></span>
      <p>${escapeHtml(message)}</p>
      <button type="button" aria-label="Tutup pesan">&times;</button>`;
    toast.querySelector('button').addEventListener('click', () => toast.remove());
    els.toastRegion.appendChild(toast);
    requestAnimationFrame(() => toast.classList.add('is-visible'));
    setTimeout(() => {
      toast.classList.remove('is-visible');
      setTimeout(() => toast.remove(), 260);
    }, type === 'error' ? 7000 : 4200);
  }

  function showError(error, options = {}) {
    const message = errorMessage(error);
    showToast(message, 'error');
    if (options.banner) {
      els.errorBannerText.textContent = message;
      els.errorBanner.hidden = false;
    }
  }

  function errorMessage(error) {
    if (error instanceof ApiError) return error.message;
    if (error && typeof error.message === 'string' && error.message.trim()) return error.message;
    return 'Terjadi kesalahan yang tidak diketahui.';
  }

  function loadingState(text) {
    return `<div class="loading-state"><span class="spinner" aria-hidden="true"></span><p>${escapeHtml(text)}</p></div>`;
  }

  function emptyState(title, description) {
    return `
      <div class="empty-state">
        <span class="empty-icon">${BOOK_ICON}</span>
        <h3>${escapeHtml(title)}</h3>
        <p>${escapeHtml(description)}</p>
      </div>`;
  }

  function errorStateMarkup(message) {
    return `
      <div class="empty-state">
        <span class="empty-icon">${ALERT_ICON}</span>
        <h3>Rak belum bisa dimuat</h3>
        <p>${escapeHtml(message)}</p>
        <button type="button" class="btn btn-secondary btn-small" data-retry>Coba lagi</button>
      </div>`;
  }

  function pageSummary(item) {
    const read = Math.max(0, toNumber(item.halamanTerbaca));
    const total = Math.max(0, toNumber(item.totalHalaman));
    return total > 0
      ? `Halaman ${formatNumber(read)} dari ${formatNumber(total)}`
      : `${formatNumber(read)} halaman terbaca`;
  }

  function percentOf(item) {
    return Math.round(clamp(toNumber(item.progres), 0, 100));
  }

  function hueFrom(text) {
    let hash = 0;
    const value = String(text || '');
    for (let index = 0; index < value.length; index += 1) {
      hash = (hash * 31 + value.charCodeAt(index)) % 100000;
    }
    return 14 + (hash % 44);
  }

  function formatNumber(value) {
    return numberFormatter.format(toNumber(value));
  }

  function formatDecimal(value, maximumFractionDigits = 1) {
    return toNumber(value).toLocaleString('id-ID', { maximumFractionDigits });
  }

  function formatDate(value) {
    if (!value) return '';
    const date = new Date(`${String(value).slice(0, 10)}T00:00:00`);
    if (Number.isNaN(date.getTime())) return String(value);
    return date.toLocaleDateString('id-ID', { day: 'numeric', month: 'long', year: 'numeric' });
  }

  function toNumber(value, fallback = 0) {
    const number = Number(value);
    return Number.isFinite(number) ? number : fallback;
  }

  function firstNumber(...values) {
    for (const value of values) {
      if (value === null || value === undefined || value === '') continue;
      const number = Number(value);
      if (Number.isFinite(number)) return number;
    }
    return null;
  }

  function firstValue(...values) {
    for (const value of values) {
      if (value !== null && value !== undefined) return value;
    }
    return null;
  }

  function clamp(value, min, max) {
    return Math.min(max, Math.max(min, value));
  }

  function escapeHtml(value) {
    return String(value === null || value === undefined ? '' : value)
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;')
      .replace(/'/g, '&#39;');
  }

  function escapeAttr(value) {
    return escapeHtml(value);
  }
})();
