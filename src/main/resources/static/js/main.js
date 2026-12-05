/**
 * Perfect Beauty Studio - Main Frontend Interactions
 * Gestalt principles: Continuity, Similarity, Figure-Ground
 */

document.addEventListener('DOMContentLoaded', () => {
    initNavbarScroll();
    initCategoryTabs();
    initMetricCounters();
    initServiceDetailsModal();
});

// 1. Navbar Glassmorphic Scroll Effect
function initNavbarScroll() {
    const navbar = document.querySelector('.navbar-luxury');
    if (!navbar) return;

    window.addEventListener('scroll', () => {
        if (window.scrollY > 40) {
            navbar.classList.add('scrolled');
        } else {
            navbar.classList.remove('scrolled');
        }
    });
}

// 2. Interactive Category Filter Tabs
function initCategoryTabs() {
    const tabButtons = document.querySelectorAll('.category-tab-btn');
    const serviceCards = document.querySelectorAll('.service-card-item');

    if (!tabButtons.length) return;

    tabButtons.forEach(btn => {
        btn.addEventListener('click', () => {
            tabButtons.forEach(b => b.classList.remove('active'));
            btn.classList.add('active');

            const selectedCategory = btn.getAttribute('data-category');

            serviceCards.forEach(card => {
                const cardCategory = card.getAttribute('data-category');
                if (selectedCategory === 'ALL' || cardCategory === selectedCategory) {
                    card.style.display = 'flex';
                    card.classList.remove('animate-fadeInUp');
                    void card.offsetWidth; // trigger reflow
                    card.classList.add('animate-fadeInUp');
                } else {
                    card.style.display = 'none';
                }
            });
        });
    });
}

// 3. Animated Metric Counters in "Nosotros"
function initMetricCounters() {
    const counters = document.querySelectorAll('.counter-animate');
    if (!counters.length) return;

    const observer = new IntersectionObserver((entries, obs) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                const target = entry.target;
                const endVal = parseInt(target.getAttribute('data-target'), 10);
                const prefix = target.getAttribute('data-prefix') || '';
                const suffix = target.getAttribute('data-suffix') || '';
                animateValue(target, 0, endVal, 1600, prefix, suffix);
                obs.unobserve(target);
            }
        });
    }, { threshold: 0.5 });

    counters.forEach(counter => observer.observe(counter));
}

function animateValue(elem, start, end, duration, prefix, suffix) {
    let startTime = null;
    function step(timestamp) {
        if (!startTime) startTime = timestamp;
        const progress = Math.min((timestamp - startTime) / duration, 1);
        const easeOutQuad = 1 - (1 - progress) * (1 - progress);
        const current = Math.floor(easeOutQuad * (end - start) + start);
        elem.textContent = prefix + current.toLocaleString() + suffix;
        if (progress < 1) {
            window.requestAnimationFrame(step);
        } else {
            elem.textContent = prefix + end.toLocaleString() + suffix;
        }
    }
    window.requestAnimationFrame(step);
}

// 4. Service Quick Details Modal
function initServiceDetailsModal() {
    const detailButtons = document.querySelectorAll('.btn-view-details');
    const detailModal = document.getElementById('serviceDetailsModal');
    if (!detailModal) return;

    detailButtons.forEach(btn => {
        btn.addEventListener('click', (e) => {
            e.preventDefault();
            const card = btn.closest('.service-card');
            if (!card) return;

            const name = card.querySelector('.service-card-title')?.textContent || '';
            const desc = card.querySelector('.service-card-desc')?.textContent || '';
            const price = card.querySelector('.service-price-pill')?.textContent || '';
            const duration = card.querySelector('.service-duration-hint')?.textContent || '';
            const img = card.querySelector('.service-card-image')?.getAttribute('src') || '';
            const serviceId = card.getAttribute('data-id');

            document.getElementById('modalDetailTitle').textContent = name;
            document.getElementById('modalDetailDesc').textContent = desc;
            document.getElementById('modalDetailPrice').textContent = price;
            document.getElementById('modalDetailDuration').textContent = duration;
            document.getElementById('modalDetailImg').setAttribute('src', img);

            const addModalBtn = document.getElementById('modalDetailAddBtn');
            addModalBtn.setAttribute('data-id', serviceId);

            // Sync added state
            const isAdded = window.selectedServicesState && window.selectedServicesState.has(Number(serviceId));
            if (isAdded) {
                addModalBtn.textContent = '✓ Agregado';
                addModalBtn.classList.add('added');
            } else {
                addModalBtn.textContent = '+ Agregar a mi cita';
                addModalBtn.classList.remove('added');
            }

            detailModal.classList.add('active');
        });
    });

    const closeBtn = document.getElementById('closeDetailsModalBtn');
    if (closeBtn) {
        closeBtn.addEventListener('click', () => {
            detailModal.classList.remove('active');
        });
    }

    detailModal.addEventListener('click', (e) => {
        if (e.target === detailModal) {
            detailModal.classList.remove('active');
        }
    });
}

// 5. Toast notification utility
function showToast(title, message = '') {
    let toast = document.getElementById('appToast');
    if (!toast) {
        toast = document.createElement('div');
        toast.id = 'appToast';
        toast.className = 'toast-luxury';
        document.body.appendChild(toast);
    }

    toast.innerHTML = `
        <div style="font-size: 1.3rem; color: var(--color-gold-500);">✨</div>
        <div>
            <strong style="display: block; font-size: 0.875rem; color: var(--color-text-main);">${title}</strong>
            ${message ? `<span style="font-size: 0.75rem; color: var(--color-text-body);">${message}</span>` : ''}
        </div>
    `;

    toast.classList.add('show');
    setTimeout(() => {
        toast.classList.remove('show');
    }, 3200);
}
