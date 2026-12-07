(() => {
    const state = {
        status: 'TODAS',
        dateMode: 'ALL',
        exactDate: '',
        query: '',
        sortBy: 'id',
        sortDir: 'desc',
        page: 1,
        pageSize: 10
    };

    const ETIQUETAS = {
        PENDIENTE: 'Pendiente',
        CONFIRMADA: 'Confirmada',
        REPROGRAMADA: 'Reprogramada',
        CANCELADA: 'Cancelada',
        COMPLETADA: 'Completada'
    };

    let allRows = [];
    let pendingConfirmFn = null;
    const adminCart = new Map();

    function localDateStr(offsetDays = 0) {
        const d = new Date();
        d.setDate(d.getDate() + offsetDays);
        const p = n => String(n).padStart(2, '0');
        return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())}`;
    }

    function initCitasTable() {
        const tbody = document.getElementById('fullAppointmentsBody');
        if (!tbody) return;
        allRows = Array.from(tbody.querySelectorAll('tr[data-id]'));
        updateStatusCounters();
        applyFiltersAndPagination();
    }

    function updateStatusCounters() {
        const counts = { TODAS: allRows.length, PENDIENTE: 0, CONFIRMADA: 0, REPROGRAMADA: 0, COMPLETADA: 0, CANCELADA: 0 };
        allRows.forEach(r => {
            const st = r.getAttribute('data-status');
            if (counts[st] !== undefined) counts[st]++;
        });
        Object.keys(counts).forEach(k => {
            const badge = document.getElementById('cnt_' + k);
            if (badge) badge.textContent = counts[k];
        });
    }

    function matchesFilters(row) {
        const st = row.getAttribute('data-status');
        if (state.status !== 'TODAS' && st !== state.status) return false;

        const rowDate = row.getAttribute('data-date') || '';
        if (state.exactDate) {
            if (rowDate !== state.exactDate) return false;
        } else if (state.dateMode === 'TODAY') {
            if (rowDate !== localDateStr(0)) return false;
        } else if (state.dateMode === 'TOMORROW') {
            if (rowDate !== localDateStr(1)) return false;
        } else if (state.dateMode === 'WEEK') {
            const min = localDateStr(0);
            const max = localDateStr(7);
            if (rowDate < min || rowDate > max) return false;
        }

        if (state.query) {
            const txt = row.textContent.toLowerCase();
            if (!txt.includes(state.query)) return false;
        }
        return true;
    }

    function sortRows(rows) {
        const dir = state.sortDir === 'asc' ? 1 : -1;
        return rows.sort((a, b) => {
            if (state.sortBy === 'date') {
                return (a.getAttribute('data-date') || '').localeCompare(b.getAttribute('data-date') || '') * dir;
            }
            if (state.sortBy === 'total') {
                return (Number(a.getAttribute('data-total') || 0) - Number(b.getAttribute('data-total') || 0)) * dir;
            }
            if (state.sortBy === 'status') {
                return (a.getAttribute('data-status') || '').localeCompare(b.getAttribute('data-status') || '') * dir;
            }
            return (Number(a.getAttribute('data-id') || 0) - Number(b.getAttribute('data-id') || 0)) * dir;
        });
    }

    function applyFiltersAndPagination() {
        const tbody = document.getElementById('fullAppointmentsBody');
        if (!tbody) return;

        const filtered = sortRows(allRows.filter(matchesFilters));
        const total = filtered.length;
        const totalPages = Math.max(1, Math.ceil(total / state.pageSize));
        if (state.page > totalPages) state.page = totalPages;

        const startIdx = (state.page - 1) * state.pageSize;
        const endIdx = Math.min(startIdx + state.pageSize, total);

        allRows.forEach(r => r.style.display = 'none');
        filtered.forEach((r, idx) => {
            tbody.appendChild(r);
            r.style.display = (idx >= startIdx && idx < endIdx) ? '' : 'none';
        });

        let emptyRow = document.getElementById('citasEmptyRow');
        if (!emptyRow) {
            emptyRow = document.createElement('tr');
            emptyRow.id = 'citasEmptyRow';
            emptyRow.innerHTML = '<td colspan="8" class="text-center text-muted py-6">No hay citas que coincidan con los filtros aplicados.</td>';
            tbody.appendChild(emptyRow);
        }
        emptyRow.style.display = total === 0 ? '' : 'none';

        renderPaginationControls(total, totalPages, startIdx, endIdx);
    }

    function renderPaginationControls(total, totalPages, startIdx, endIdx) {
        const info = document.getElementById('citasPageInfo');
        const btns = document.getElementById('citasPageBtns');
        if (info) {
            info.textContent = total === 0
                ? 'Mostrando 0 citas'
                : `Mostrando ${startIdx + 1}–${endIdx} de ${total} citas`;
        }
        if (!btns) return;
        let html = `<button type="button" class="page-btn" ${state.page <= 1 ? 'disabled' : ''} onclick="window.citasUI.goPage(${state.page - 1})">Anterior</button>`;
        for (let p = 1; p <= totalPages; p++) {
            if (p === 1 || p === totalPages || Math.abs(p - state.page) <= 1) {
                html += `<button type="button" class="page-btn ${p === state.page ? 'active' : ''}" onclick="window.citasUI.goPage(${p})">${p}</button>`;
            } else if (Math.abs(p - state.page) === 2) {
                html += `<span class="text-xs text-muted px-1">...</span>`;
            }
        }
        html += `<button type="button" class="page-btn" ${state.page >= totalPages ? 'disabled' : ''} onclick="window.citasUI.goPage(${state.page + 1})">Siguiente</button>`;
        btns.innerHTML = html;
    }

    function toggleActionMenu(btn, event) {
        event.stopPropagation();
        const menu = btn.nextElementSibling;
        const wasOpen = menu.classList.contains('open');
        document.querySelectorAll('.action-dropdown-menu.open').forEach(m => m.classList.remove('open'));
        if (!wasOpen) menu.classList.add('open');
    }

    document.addEventListener('click', () => {
        document.querySelectorAll('.action-dropdown-menu.open').forEach(m => m.classList.remove('open'));
    });

    function openDetailModal(btn) {
        const row = btn.closest('tr');
        if (!row) return;
        document.getElementById('detCodigo').textContent = row.getAttribute('data-codigo') || '';
        document.getElementById('detEstado').textContent = ETIQUETAS[row.getAttribute('data-status')] || '';
        document.getElementById('detEstado').className = 'status-pill ' + row.getAttribute('data-status');
        document.getElementById('detCliente').textContent = row.getAttribute('data-client') || '';
        document.getElementById('detTelefono').textContent = row.getAttribute('data-phone') || '';
        document.getElementById('detCorreo').textContent = row.getAttribute('data-email') || 'No registrado';
        document.getElementById('detFecha').textContent = row.getAttribute('data-fecha-fmt') || '';
        document.getElementById('detHora').textContent = row.getAttribute('data-time') || '';
        document.getElementById('detServicios').textContent = row.getAttribute('data-services-names') || '';
        document.getElementById('detDuracion').textContent = row.getAttribute('data-duration-fmt') || '';
        document.getElementById('detTotal').textContent = row.getAttribute('data-total-fmt') || '';
        document.getElementById('detNotas').textContent = row.getAttribute('data-notes') || 'Sin notas adicionales.';
        document.getElementById('appointmentDetailModal').classList.add('active');
    }

    function openConfirmModal(title, message, btnText, isDanger, onConfirm) {
        document.getElementById('confirmActionTitle').textContent = title;
        document.getElementById('confirmActionMessage').textContent = message;
        const okBtn = document.getElementById('confirmActionOkBtn');
        okBtn.textContent = btnText;
        okBtn.className = isDanger ? 'btn-act btn-act-cancel' : 'btn-gold-pill';
        okBtn.style.padding = '10px 20px';
        okBtn.style.borderRadius = '999px';
        pendingConfirmFn = onConfirm;
        document.getElementById('confirmActionModal').classList.add('active');
    }

    function executeConfirmedAction() {
        const fn = pendingConfirmFn;
        pendingConfirmFn = null;
        document.getElementById('confirmActionModal').classList.remove('active');
        if (typeof fn === 'function') fn();
    }

    function openWhatsApp(btn) {
        const row = btn.closest('tr');
        if (!row) return;
        const phone = (row.getAttribute('data-phone') || '').replace(/\D/g, '');
        const fullPhone = phone.startsWith('51') ? phone : '51' + phone;
        const nombre = row.getAttribute('data-client') || '';
        const fecha = row.getAttribute('data-fecha-fmt') || '';
        const hora = row.getAttribute('data-time') || '';
        const codigo = row.getAttribute('data-codigo') || '';
        const msg = encodeURIComponent(`Hola ${nombre}, te saluda Perfect Beauty Studio Chiclayo. Te confirmamos tu cita (${codigo}) para el ${fecha} a las ${hora}.`);
        window.open(`https://wa.me/${fullPhone}?text=${msg}`, '_blank', 'noopener');
    }

    function addServiceToAdminCart() {
        const sel = document.getElementById('adminNewServiceSelect');
        const opt = sel.options[sel.selectedIndex];
        if (!opt || !opt.value) return;
        const id = Number(opt.value);
        if (!adminCart.has(id)) {
            adminCart.set(id, {
                id,
                nombre: opt.getAttribute('data-nombre'),
                precio: Number(opt.getAttribute('data-precio')),
                duracion: Number(opt.getAttribute('data-duracion'))
            });
            renderAdminCart();
            loadAdminNewAvailability();
        }
        sel.value = '';
    }

    function removeServiceFromAdminCart(id) {
        adminCart.delete(id);
        renderAdminCart();
        loadAdminNewAvailability();
    }

    function formatDuracionAdmin(mins) {
        const m = Number(mins) || 0;
        if (m < 60) return `${m} min`;
        const h = Math.floor(m / 60);
        const rem = m % 60;
        return rem === 0 ? `${m} min (${h} h)` : `${m} min (${h} h ${rem} min)`;
    }

    function renderAdminCart() {
        const box = document.getElementById('adminCartList');
        const summary = document.getElementById('adminCartSummary');
        if (!box || !summary) return;
        if (adminCart.size === 0) {
            box.innerHTML = '<div class="text-xs text-muted">Agrega al menos un servicio para consultar horarios.</div>';
            summary.textContent = '0 servicios · 0 min · S/ 0.00';
            return;
        }
        let total = 0;
        let mins = 0;
        box.innerHTML = '';
        adminCart.forEach(s => {
            total += s.precio;
            mins += s.duracion;
            const chip = document.createElement('span');
            chip.className = 'badge-price-desde';
            chip.style.cssText = 'display:inline-flex; align-items:center; gap:6px; margin:2px 4px 2px 0;';
            chip.innerHTML = `${s.nombre} (${s.duracion}m) <button type="button" style="border:none;background:none;cursor:pointer;font-weight:700;color:inherit;" onclick="window.citasUI.removeSrv(${s.id})">x</button>`;
            box.appendChild(chip);
        });
        summary.textContent = `${adminCart.size} servicio(s) · ${formatDuracionAdmin(mins)} · S/ ${total.toFixed(2)}`;
    }

    function getAdminCartTotals() {
        let mins = 0;
        adminCart.forEach(s => { mins += s.duracion; });
        return {
            ids: Array.from(adminCart.keys()),
            duracion: mins
        };
    }

    function loadAdminNewAvailability() {
        const fecha = document.getElementById('adminNewDate')?.value;
        if (!fecha) return;
        const { ids, duracion } = getAdminCartTotals();
        if (ids.length === 0) {
            document.getElementById('adminNewSlotsGrid').innerHTML = '';
            document.getElementById('adminNewSlotsMsg').textContent = 'Selecciona al menos un servicio para ver los horarios disponibles.';
            return;
        }
        renderSlotChips('adminNewSlotsGrid', 'adminNewSlotsMsg', 'adminNewTime', fecha, duracion, ids.join(','), null);
    }

    function syncRowStatusUI(id, newStatus) {
        document.querySelectorAll(`tr[data-id="${id}"]`).forEach(tr => {
            tr.setAttribute('data-status', newStatus);
            const pill = tr.querySelector('.status-pill');
            if (pill) {
                pill.className = `status-pill ${newStatus}`;
                pill.textContent = ETIQUETAS[newStatus] || newStatus;
            }
            const quickBtn = tr.querySelector('.btn-quick-state');
            if (quickBtn) {
                if (newStatus === 'PENDIENTE') {
                    quickBtn.style.display = '';
                    quickBtn.textContent = 'Confirmar';
                    quickBtn.onclick = () => updateStatus(id, 'CONFIRMADA');
                } else if (newStatus === 'CONFIRMADA' || newStatus === 'REPROGRAMADA') {
                    quickBtn.style.display = '';
                    quickBtn.textContent = 'Completar';
                    quickBtn.onclick = () => updateStatus(id, 'COMPLETADA');
                } else {
                    quickBtn.style.display = 'none';
                }
            }
            if (newStatus === 'CANCELADA' || newStatus === 'COMPLETADA') {
                tr.querySelectorAll('.only-open-action').forEach(el => el.style.display = 'none');
            }
        });
        updateStatusCounters();
        applyFiltersAndPagination();
    }

    window.citasUI = {
        init: initCitasTable,
        setStatus(st, btn) {
            state.status = st;
            state.page = 1;
            document.querySelectorAll('.citas-status-pill').forEach(b => b.className = 'btn-white-pill citas-status-pill py-2 px-3 text-xs');
            if (btn) btn.className = 'btn-gold-pill citas-status-pill py-2 px-3 text-xs';
            applyFiltersAndPagination();
        },
        setDateMode(mode, btn) {
            state.dateMode = mode;
            state.exactDate = '';
            state.page = 1;
            const dateInput = document.getElementById('adminDateFilter');
            if (dateInput) dateInput.value = '';
            document.querySelectorAll('.citas-date-pill').forEach(b => b.className = 'btn-white-pill citas-date-pill py-1 px-3 text-xs');
            if (btn) btn.className = 'btn-gold-pill citas-date-pill py-1 px-3 text-xs';
            applyFiltersAndPagination();
        },
        setExactDate(val) {
            state.exactDate = val;
            state.dateMode = 'CUSTOM';
            state.page = 1;
            document.querySelectorAll('.citas-date-pill').forEach(b => b.className = 'btn-white-pill citas-date-pill py-1 px-3 text-xs');
            applyFiltersAndPagination();
        },
        setQuery(val) {
            state.query = val.toLowerCase().trim();
            state.page = 1;
            applyFiltersAndPagination();
        },
        setPageSize(size) {
            state.pageSize = Number(size) || 10;
            state.page = 1;
            applyFiltersAndPagination();
        },
        sort(col) {
            if (state.sortBy === col) {
                state.sortDir = state.sortDir === 'asc' ? 'desc' : 'asc';
            } else {
                state.sortBy = col;
                state.sortDir = 'asc';
            }
            applyFiltersAndPagination();
        },
        goPage(p) {
            state.page = p;
            applyFiltersAndPagination();
        },
        toggleMenu: toggleActionMenu,
        openDetail: openDetailModal,
        openWhatsApp,
        confirmCancel(id) {
            openConfirmModal(
                'Cancelar Cita',
                '¿Estás segura de cancelar esta cita? El horario quedará libre nuevamente para otros clientes.',
                'Sí, cancelar cita',
                true,
                () => updateStatus(id, 'CANCELADA')
            );
        },
        confirmDelete(id) {
            openConfirmModal(
                'Eliminar Registro',
                'Esta acción eliminará permanentemente el registro de la cita de la base de datos.',
                'Eliminar permanentemente',
                true,
                () => deleteAppointmentRow(id)
            );
        },
        execConfirm: executeConfirmedAction,
        addSrv: addServiceToAdminCart,
        removeSrv: removeServiceFromAdminCart,
        clearAdminCart() {
            adminCart.clear();
            const firstOpt = document.querySelector('#adminNewServiceSelect option[value]:not([value=""])');
            if (firstOpt) {
                adminCart.set(Number(firstOpt.value), {
                    id: Number(firstOpt.value),
                    nombre: firstOpt.getAttribute('data-nombre'),
                    precio: Number(firstOpt.getAttribute('data-precio')),
                    duracion: Number(firstOpt.getAttribute('data-duracion'))
                });
            }
            renderAdminCart();
        },
        getCartIds: () => Array.from(adminCart.keys()),
        loadAdminNewAvailability,
        syncRowStatusUI,
        onRowDeleted(id) {
            allRows = allRows.filter(r => Number(r.getAttribute('data-id')) !== id);
            updateStatusCounters();
            applyFiltersAndPagination();
        }
    };

    document.addEventListener('DOMContentLoaded', initCitasTable);
})();
