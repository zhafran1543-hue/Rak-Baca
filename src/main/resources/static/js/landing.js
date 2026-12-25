(() => {
  'use strict';

  const header = document.getElementById('lpHeader');
  const nav = document.getElementById('lpNav');
  const navToggle = document.getElementById('lpNavToggle');

  bindEvents();
  initReveal();

  function bindEvents() {
    if (navToggle && nav) {
      navToggle.addEventListener('click', () => {
        const open = nav.classList.toggle('is-open');
        navToggle.classList.toggle('is-open', open);
        navToggle.setAttribute('aria-expanded', String(open));
        navToggle.setAttribute('aria-label', open ? 'Tutup menu' : 'Buka menu');
      });

      nav.querySelectorAll('a').forEach((link) => {
        link.addEventListener('click', () => {
          nav.classList.remove('is-open');
          navToggle.classList.remove('is-open');
          navToggle.setAttribute('aria-expanded', 'false');
          navToggle.setAttribute('aria-label', 'Buka menu');
        });
      });
    }

    if (header) {
      updateHeader();
      window.addEventListener('scroll', updateHeader, { passive: true });
    }
  }

  function updateHeader() {
    header.classList.toggle('is-scrolled', window.scrollY > 8);
  }

  function initReveal() {
    const items = document.querySelectorAll('.reveal');
    if (!items.length) return;

    if (!('IntersectionObserver' in window)) {
      items.forEach((item) => item.classList.add('is-visible'));
      return;
    }

    const observer = new IntersectionObserver((entries) => {
      entries.forEach((entry) => {
        if (entry.isIntersecting) {
          entry.target.classList.add('is-visible');
          observer.unobserve(entry.target);
        }
      });
    }, { threshold: 0.14, rootMargin: '0px 0px -40px' });

    items.forEach((item) => observer.observe(item));
  }
})();
