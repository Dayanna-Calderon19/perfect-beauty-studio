/**
 * Perfect Beauty Studio - Admin Management Dashboard Interactions
 * Features:
 * - Dynamic live search on table
 * - Real-time status change (Confirmar / Cancelar) via PATCH /api/citas/{id}/status
 * - Dynamic KPI counter refresh
 * - Appointment detail modal
 */

document.addEventListener('DOMContentLoaded', () => {
    initAdminTableSearch();
    initStatusActionButtons();
});

// 1. Live Table Search Filter
function initAdminTableSearch() {
    const searchInput = document.getElementById('adminSearchInput');
    const tableBody = document.getElementById('appointmentsTableBody');
    if (!searchInput || !tableBody) return;

    searchInput.addEventListener('input', (e) => {
        const query = e.target.value.toLowerCase().trim();
        const rows = tableBody.querySelectorAll('tr');

        rows.forEach(row => {
            const client = row.querySelector('.col-client')?.textContent.toLowerCase() || '';
            const service = row.querySelector('.col-service')?.textContent.toLowerCase() || '';
            const code = row.querySelector('.col-code')?.textContent.toLowerCase() || '';
            const status = row.querySelector('.col-status')?.textContent.toLowerCase() || '';

            if (client.includes(query) || service.includes(query) || code.includes(query) || status.includes(query)) {
                row.style.display = '';
            } else {
                row.style.display = 'none';
            }
        });
    });
}

// 2. Status Action Handlers
function initStatusActionButtons() {
    document.addEventListener('click', async (e) => {
        const confirmBtn = e.target.closest('.btn-confirm-action');
        const cancelBtn = e.target.closest('.btn-cancel-action');

        if (confirmBtn) {
            const id = confirmBtn.getAttribute('data-id');
            await updateAppointmentStatus(id, 'CONFIRMADA', confirmBtn.closest('tr'));
        } else if (cancelBtn) {
            const id = cancelBtn.getAttribute('data-id');
            if (confirm('¿Estás seguro de cancelar esta cita?')) {
                await updateAppointmentStatus(id, 'CANCELADA', cancelBtn.closest('tr'));
            }
        }
    });
}

async function updateAppointmentStatus(id, newStatus, tableRow) {
    try {
        const response = await fetch(`/api/citas/${id}/status`, {
            method: 'PATCH',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ status: newStatus })
        });

        const data = await response.json();

        if (response.ok && data.success) {
            // Update table cell
            if (tableRow) {
                const statusBadgeCell = tableRow.querySelector('.col-status');
                if (statusBadgeCell) {
                    let badgeClass = 'badge-pending';
                    let label = 'Pendiente';

                    if (newStatus === 'CONFIRMADA') {
                        badgeClass = 'badge-confirmed';
                        label = 'Confirmada';
                    } else if (newStatus === 'CANCELADA') {
                        badgeClass = 'badge-cancelled';
                        label = 'Cancelada';
                    } else if (newStatus === 'REPROGRAMADA') {
                        badgeClass = 'badge-rescheduled';
                        label = 'Reprogramada';
                    }

                    statusBadgeCell.innerHTML = `<span class="badge ${badgeClass}">${label}</span>`;
                }

                // Flash row to indicate update
                tableRow.style.transition = 'background-color 0.4s ease';
                tableRow.style.backgroundColor = '#FAF0DB';
                setTimeout(() => {
                    tableRow.style.backgroundColor = '';
                }, 1000);
            }

            // Refresh KPI Stats
            refreshDashboardStats();
            showAdminToast('Estado actualizado', `La cita #${id} ahora está ${newStatus.toLowerCase()}.`);
        } else {
            alert('Error: ' + (data.error || 'No se pudo actualizar el estado.'));
        }
    } catch (err) {
        console.error('Error updating status:', err);
    }
}

// 3. Refresh KPI Stats from API
async function refreshDashboardStats() {
    try {
        const res = await fetch('/api/stats');
        if (res.ok) {
            const stats = await res.json();
            const todayCountElem = document.getElementById('kpiTodayCount');
            const todayIncomeElem = document.getElementById('kpiTodayIncome');
            const occupancyElem = document.getElementById('kpiOccupancy');

            if (todayCountElem) todayCountElem.textContent = stats.totalToday;
            if (todayIncomeElem) todayIncomeElem.textContent = stats.formattedTodayIncome;
            if (occupancyElem) occupancyElem.textContent = stats.occupancyPercentage + '%';
        }
    } catch (e) {
        console.warn('Could not refresh stats:', e);
    }
}

function showAdminToast(title, message) {
    let toast = document.getElementById('adminToast');
    if (!toast) {
        toast = document.createElement('div');
        toast.id = 'adminToast';
        toast.className = 'toast-luxury';
        document.body.appendChild(toast);
    }

    toast.innerHTML = `
        <div style="font-size: 1.3rem; color: var(--color-gold-500);">⚡</div>
        <div>
            <strong style="display: block; font-size: 0.875rem; color: var(--color-text-main);">${title}</strong>
            <span style="font-size: 0.75rem; color: var(--color-text-body);">${message}</span>
        </div>
    `;

    toast.classList.add('show');
    setTimeout(() => {
        toast.classList.remove('show');
    }, 3000);
}
