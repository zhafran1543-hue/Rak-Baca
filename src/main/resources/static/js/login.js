(() => {
  'use strict';

  const API_BASE = '/api/v1';
  const TOKEN_KEY = 'rakbaca.token';

  const els = {};
  let tab = 'masuk';

  document.addEventListener('DOMContentLoaded', init);

  async function init() {
    cacheElements();
    bindEvents();
    if (new URLSearchParams(window.location.search).get('mode') === 'daftar') {
      setTab('daftar');
    }
    await cekSesi();
  }

  function cacheElements() {
    els.authForm = document.getElementById('authForm');
    els.authTitle = document.getElementById('authTitle');
    els.authSubtitle = document.getElementById('authSubtitle');
    els.authNamaField = document.getElementById('authNamaField');
    els.authNama = document.getElementById('authNama');
    els.authEmail = document.getElementById('authEmail');
    els.authSandi = document.getElementById('authSandi');
    els.authMessage = document.getElementById('authMessage');
    els.authSubmit = document.getElementById('authSubmit');
    els.toastRegion = document.getElementById('toastRegion');
  }

  function bindEvents() {
    document.querySelectorAll('[data-auth-tab]').forEach((button) => {
      button.addEventListener('click', () => setTab(button.dataset.authTab));
    });
    els.authForm.addEventListener('submit', handleSubmit);
  }

  async function cekSesi() {
    const token = localStorage.getItem(TOKEN_KEY);
    if (!token) return;
    try {
      const response = await fetch(`${API_BASE}/auth/saya`, {
        headers: { Accept: 'application/json', 'X-Auth-Token': token }
      });
      if (response.ok) {
        window.location.replace('/app.html');
        return;
      }
    } catch (error) {
      return;
    }
    localStorage.removeItem(TOKEN_KEY);
  }

  function setTab(next) {
    tab = next === 'daftar' ? 'daftar' : 'masuk';
    document.querySelectorAll('[data-auth-tab]').forEach((button) => {
      const aktif = button.dataset.authTab === tab;
      button.classList.toggle('is-active', aktif);
      button.setAttribute('aria-selected', String(aktif));
    });
    els.authNamaField.hidden = tab !== 'daftar';
    els.authTitle.textContent = tab === 'daftar' ? 'Daftar Akun' : 'Masuk';
    els.authSubtitle.textContent = tab === 'daftar'
      ? 'Buat akun baru untuk mulai menyusun rak bacaanmu.'
      : 'Gunakan email dan kata sandi akunmu untuk melanjutkan.';
    els.authSubmit.textContent = tab === 'daftar' ? 'Daftar' : 'Masuk';
    els.authSandi.setAttribute('autocomplete', tab === 'daftar' ? 'new-password' : 'current-password');
    clearMessage();
  }

  async function handleSubmit(event) {
    event.preventDefault();
    const email = els.authEmail.value.trim();
    const sandi = els.authSandi.value;
    const nama = els.authNama.value.trim();

    if (!email) {
      setMessage('Email wajib diisi.');
      els.authEmail.focus();
      return;
    }
    if (!sandi) {
      setMessage('Kata sandi wajib diisi.');
      els.authSandi.focus();
      return;
    }
    if (tab === 'daftar' && !nama) {
      setMessage('Nama wajib diisi.');
      els.authNama.focus();
      return;
    }

    clearMessage();
    setBusy(true, tab === 'daftar' ? 'Mendaftar…' : 'Masuk…');
    try {
      const body = tab === 'daftar'
        ? { nama, email, kataSandi: sandi }
        : { email, kataSandi: sandi };
      const data = await request(tab === 'daftar' ? '/auth/daftar' : '/auth/masuk', body);
      if (!data || !data.token) {
        throw new Error('Respons server tidak valid. Coba lagi.');
      }
      localStorage.setItem(TOKEN_KEY, data.token);
      window.location.replace('/app.html');
    } catch (error) {
      setMessage(error.message || 'Terjadi kesalahan. Coba lagi.');
      setBusy(false);
    }
  }

  async function request(path, body) {
    let response;
    try {
      response = await fetch(API_BASE + path, {
        method: 'POST',
        headers: { Accept: 'application/json', 'Content-Type': 'application/json' },
        body: JSON.stringify(body)
      });
    } catch (error) {
      throw new Error('Tidak dapat terhubung ke server. Pastikan aplikasi berjalan.');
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
      throw new Error(message);
    }

    return payload;
  }

  function setMessage(message) {
    els.authMessage.hidden = false;
    els.authMessage.textContent = message;
    els.authMessage.classList.add('is-error');
    els.authMessage.classList.remove('is-success');
  }

  function clearMessage() {
    els.authMessage.hidden = true;
    els.authMessage.textContent = '';
    els.authMessage.classList.remove('is-error', 'is-success');
  }

  function setBusy(busy, label) {
    els.authSubmit.disabled = busy;
    els.authSubmit.textContent = busy ? label : (tab === 'daftar' ? 'Daftar' : 'Masuk');
  }
})();
