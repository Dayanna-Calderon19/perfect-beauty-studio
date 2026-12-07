const notifUI = (() => {
    let lista = [];
    let actual = null;

    function badgeLabel(tipo) {
        switch (tipo) {
            case 'NUEVA_RESERVA': return 'Nueva reserva';
            case 'CITA_CONFIRMADA': return 'Confirmada';
            case 'CITA_REPROGRAMADA': return 'Reprogramada';
            case 'CITA_CANCELADA': return 'Cancelada';
            default: return 'Aviso';
        }
    }

    async function cargar() {
        if (!document.getElementById('notifBellBtn')) return;
        try {
            const res = await fetch('/api/notificaciones');
            if (!res.ok) return;
            const data = await res.json();
            lista = Array.isArray(data.notificaciones) ? data.notificaciones : [];
            renderBadge(Number(data.noLeidas || 0));
            renderLista();
        } catch (e) {
            // Silencioso en polling
        }
    }

    function renderBadge(count) {
        const badge = document.getElementById('notifBadgeCount');
        const summary = document.getElementById('notifUnreadSummary');
        if (badge) {
            badge.textContent = count > 99 ? '99+' : String(count);
            badge.classList.toggle('d-none', count <= 0);
        }
        if (summary) {
            summary.textContent = count === 1 ? '1 notificación sin leer' : `${count} notificaciones sin leer`;
        }
    }

    function renderLista() {
        const body = document.getElementById('notifDrawerBody');
        if (!body) return;
        if (!lista.length) {
            body.innerHTML = `
                <div class="text-center py-8" style="padding:36px 16px;">
                    <div class="modal-icon-circle mb-3" style="width:48px;height:48px;">
                        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                            <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"></path>
                            <path d="M13.73 21a2 2 0 0 1-3.46 0"></path>
                        </svg>
                    </div>
                    <div class="text-sm font-semibold text-dark mb-1">Sin notificaciones por ahora</div>
                    <div class="text-xs text-muted">Aquí aparecerán los avisos importantes sobre tus citas y reservas.</div>
                </div>`;
            return;
        }

        body.innerHTML = lista.map(n => `
            <button type="button" class="notif-item-card ${n.leida ? '' : 'unread'}" onclick="notifUI.openDetail(${n.id})">
                <div style="display:flex; justify-content:space-between; align-items:center; gap:8px; margin-bottom:4px;">
                    <span class="badge-price-desde" style="font-size:0.68rem;">${badgeLabel(n.tipo)}</span>
                    <div style="display:flex; align-items:center; gap:6px;">
                        <span class="text-xs text-muted">${n.fecha || ''}</span>
                        ${n.leida ? '' : '<span class="notif-unread-dot" title="No leída"></span>'}
                    </div>
                </div>
                <div class="text-sm font-bold text-dark mb-1">${n.titulo || ''}</div>
                <div class="text-xs text-body" style="line-height:1.45;">${n.mensaje || ''}</div>
            </button>
        `).join('');
    }

    function toggleDrawer(event) {
        if (event) event.stopPropagation();
        const panel = document.getElementById('notifDrawerPanel');
        const backdrop = document.getElementById('notifDrawerBackdrop');
        if (!panel || !backdrop) return;
        const willOpen = !panel.classList.contains('open');
        panel.classList.toggle('open', willOpen);
        backdrop.classList.toggle('open', willOpen);
        if (willOpen) cargar();
    }

    function closeDrawer() {
        document.getElementById('notifDrawerPanel')?.classList.remove('open');
        document.getElementById('notifDrawerBackdrop')?.classList.remove('open');
    }

    async function openDetail(id) {
        const n = lista.find(item => Number(item.id) === Number(id));
        if (!n) return;
        actual = n;

        if (!n.leida) {
            n.leida = true;
            const noLeidas = lista.filter(x => !x.leida).length;
            renderBadge(noLeidas);
            renderLista();
            fetch(`/api/notificaciones/${n.id}/leer`, { method: 'POST' }).catch(() => {});
        }

        document.getElementById('notifDetEyebrow').textContent = badgeLabel(n.tipo).toUpperCase();
        document.getElementById('notifDetTitulo').textContent = n.titulo || 'Notificación';
        document.getElementById('notifDetFecha').textContent = n.fecha ? `Recibida el ${n.fecha}` : '';
        document.getElementById('notifDetMensaje').textContent = (n.mensaje || '').replace(/\.{2,}$/, '.');

        const box = document.getElementById('notifDetBox');
        const extra = document.getElementById('notifDetExtra');
        if (n.detalle) {
            const partes = String(n.detalle).split(' · ').map(p => p.trim()).filter(Boolean);
            const estructurado = partes.some(p => p.includes(': '));
            if (estructurado) {
                extra.innerHTML = `<div class="notif-det-grid">${partes.map(p => {
                    const idx = p.indexOf(': ');
                    if (idx === -1) return `<div class="notif-det-row"><span></span><strong>${escapeHtml(p)}</strong></div>`;
                    const k = p.slice(0, idx).trim();
                    const v = p.slice(idx + 2).trim();
                    const isTotal = k.toLowerCase() === 'total';
                    return `<div class="notif-det-row"><span class="notif-det-key">${escapeHtml(k)}</span><strong class="${isTotal ? 'text-gold' : 'text-dark'}">${escapeHtml(v)}</strong></div>`;
                }).join('')}</div>`;
            } else {
                extra.textContent = n.detalle;
            }
            box.classList.remove('d-none');
        } else {
            box.classList.add('d-none');
        }

        const actionBtn = document.getElementById('notifDetActionBtn');
        if (n.citaCodigo || n.citaId) {
            actionBtn.textContent = window.PBS_NOTIF_IS_ADMIN ? 'Ir a la reserva' : 'Ver mis citas';
            actionBtn.classList.remove('d-none');
        } else {
            actionBtn.classList.add('d-none');
        }

        document.getElementById('notifDetailModal')?.classList.add('active');
    }

    function closeDetail() {
        document.getElementById('notifDetailModal')?.classList.remove('active');
    }

    async function markAllRead() {
        try {
            await fetch('/api/notificaciones/leer-todas', { method: 'POST' });
            lista.forEach(n => { n.leida = true; });
            renderBadge(0);
            renderLista();
        } catch (e) {}
    }

    function goToBooking() {
        const codigo = actual?.citaCodigo || '';
        const citaId = actual?.citaId;
        closeDetail();
        closeDrawer();

        if (window.PBS_NOTIF_IS_ADMIN) {
            const citasNavBtn = document.querySelectorAll('.admin-nav-link-btn')[2];
            if (typeof switchAdminTab === 'function') {
                switchAdminTab('citasTab', citasNavBtn);
            }
            const searchInput = document.getElementById('adminSearchInput');
            if (searchInput && codigo) {
                searchInput.value = codigo;
            }
            if (typeof citasUI !== 'undefined' && citasUI.setStatus) {
                const firstPill = document.querySelector('.citas-status-pill');
                citasUI.setStatus('TODAS', firstPill);
                if (codigo) citasUI.setQuery(codigo);
            }
            if (citaId) {
                setTimeout(() => {
                    const row = document.querySelector(`#fullAppointmentsBody tr[data-id="${citaId}"]`);
                    if (row) {
                        row.scrollIntoView({ behavior: 'smooth', block: 'center' });
                        const btnDet = row.querySelector('.dropdown-act-item');
                        if (btnDet && typeof citasUI !== 'undefined' && citasUI.openDetail) {
                            citasUI.openDetail(btnDet);
                        }
                    }
                }, 150);
            }
            return;
        }

        if (window.location.pathname === '/mis-citas') {
            return;
        }
        window.location.href = '/mis-citas';
    }

    document.addEventListener('DOMContentLoaded', () => {
        cargar();
        setInterval(cargar, 30000);
    });

    return { toggleDrawer, closeDrawer, openDetail, closeDetail, markAllRead, goToBooking };
})();
