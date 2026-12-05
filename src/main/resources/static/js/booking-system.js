/**
 * Perfect Beauty Studio - Interactive Booking System & Wizard
 * Features:
 * - Dynamic service cart & state management
 * - Animated "+ Agregar" -> "✓ Agregado" button states
 * - Floating summary bar slide-up animation
 * - Multi-step interactive booking modal
 * - Time slot picker with selection feedback
 * - Confetti particle celebration & voucher generator
 */

window.selectedServicesState = new Map(); // id -> { id, name, price, duration }

document.addEventListener('DOMContentLoaded', () => {
    initServiceSelectionButtons();
    initFloatingBar();
    initBookingWizardModal();
    initTimeSlotChips();
});

// 1. Service Selection Interaction
function initServiceSelectionButtons() {
    const addButtons = document.querySelectorAll('.btn-add-service');

    addButtons.forEach(btn => {
        btn.addEventListener('click', () => {
            const id = Number(btn.getAttribute('data-id'));
            const name = btn.getAttribute('data-name');
            const price = parseFloat(btn.getAttribute('data-price'));
            const duration = parseInt(btn.getAttribute('data-duration'), 10);

            toggleServiceSelection(id, name, price, duration, btn);
        });
    });

    // Also connect modal detail add button
    const modalDetailAddBtn = document.getElementById('modalDetailAddBtn');
    if (modalDetailAddBtn) {
        modalDetailAddBtn.addEventListener('click', () => {
            const id = Number(modalDetailAddBtn.getAttribute('data-id'));
            const cardBtn = document.querySelector(`.btn-add-service[data-id="${id}"]`);
            if (cardBtn) {
                cardBtn.click();
                if (window.selectedServicesState.has(id)) {
                    modalDetailAddBtn.textContent = '✓ Agregado';
                    modalDetailAddBtn.classList.add('added');
                } else {
                    modalDetailAddBtn.textContent = '+ Agregar a mi cita';
                    modalDetailAddBtn.classList.remove('added');
                }
            }
        });
    }
}

function toggleServiceSelection(id, name, price, duration, btn) {
    if (window.selectedServicesState.has(id)) {
        // Remove service
        window.selectedServicesState.delete(id);
        btn.textContent = '+ Agregar';
        btn.classList.remove('added');
        btn.classList.remove('btn-secondary-outline');
        btn.classList.add('btn-primary-gold');
        showToast('Servicio removido', name);
    } else {
        // Add service
        window.selectedServicesState.set(id, { id, name, price, duration });
        btn.textContent = '✓ Agregado';
        btn.classList.add('added');
        btn.classList.remove('btn-primary-gold');
        btn.classList.add('btn-secondary-outline');
        showToast('Servicio agregado', name);
    }

    updateCartUI();
}

function updateCartUI() {
    const count = window.selectedServicesState.size;
    let total = 0;
    let totalMinutes = 0;

    window.selectedServicesState.forEach(item => {
        total += item.price;
        totalMinutes += item.duration;
    });

    // Update Floating Bottom Bar
    const floatingBar = document.getElementById('floatingBookingBar');
    const floatingCount = document.getElementById('floatingCount');
    const floatingPrice = document.getElementById('floatingPrice');

    if (floatingBar) {
        if (count > 0) {
            floatingCount.textContent = `${count} ${count === 1 ? 'servicio' : 'servicios'}`;
            floatingPrice.textContent = `S/ ${total.toFixed(2)}`;
            floatingBar.classList.add('visible');
        } else {
            floatingBar.classList.remove('visible');
        }
    }

    // Update Nav Badge
    const navBadge = document.getElementById('navCartBadge');
    if (navBadge) {
        if (count > 0) {
            navBadge.textContent = count;
            navBadge.style.display = 'inline-flex';
        } else {
            navBadge.style.display = 'none';
        }
    }

    // Refresh Modal items preview
    renderModalItemsList(total, totalMinutes);
}

function renderModalItemsList(total, totalMinutes) {
    const listContainer = document.getElementById('modalSelectedItemsList');
    if (!listContainer) return;

    if (window.selectedServicesState.size === 0) {
        listContainer.innerHTML = `
            <div style="text-align: center; padding: 1.5rem; color: var(--color-text-light);">
                <p>Aún no has seleccionado ningún servicio.</p>
                <button type="button" class="btn btn-pill-sm btn-secondary-outline" id="btnExploreFromModal">
                    Explorar catálogo de servicios
                </button>
            </div>
        `;
        const exploreBtn = document.getElementById('btnExploreFromModal');
        if (exploreBtn) {
            exploreBtn.addEventListener('click', () => {
                closeBookingModal();
                const servicesElem = document.getElementById('servicios');
                if (servicesElem) servicesElem.scrollIntoView({ behavior: 'smooth' });
            });
        }
        return;
    }

    let html = '';
    window.selectedServicesState.forEach(item => {
        html += `
            <div class="modal-item-row">
                <div>
                    <strong style="color: var(--color-text-main); font-size: 0.9rem;">${item.name}</strong>
                    <span style="font-size: 0.75rem; color: var(--color-text-light); margin-left: 8px;">(${item.duration} min)</span>
                </div>
                <div style="display: flex; align-items: center; gap: 12px;">
                    <span style="font-weight: 600; color: var(--color-gold-600); font-size: 0.9rem;">S/ ${item.price.toFixed(2)}</span>
                    <button type="button" class="btn-remove-item" data-id="${item.id}" style="background:none; border:none; color: #C62828; cursor:pointer; font-size: 1.1rem;" title="Eliminar">&times;</button>
                </div>
            </div>
        `;
    });

    html += `
        <div style="display: flex; justify-content: space-between; align-items: center; padding-top: 10px; margin-top: 10px; border-top: 2px solid var(--color-border-subtle);">
            <div>
                <span style="font-size: 0.8rem; text-transform: uppercase; letter-spacing: 0.05em; color: var(--color-text-light); font-weight: 600;">Duración estimada:</span>
                <strong style="color: var(--color-text-main); margin-left: 4px; font-size: 0.85rem;">${totalMinutes} min</strong>
            </div>
            <div>
                <span style="font-size: 0.8rem; text-transform: uppercase; letter-spacing: 0.05em; color: var(--color-text-light); font-weight: 600;">Total a pagar:</span>
                <strong style="font-size: 1.15rem; color: var(--color-gold-500); font-family: var(--font-heading); margin-left: 6px;">S/ ${total.toFixed(2)}</strong>
            </div>
        </div>
    `;

    listContainer.innerHTML = html;

    // Attach remove handlers
    listContainer.querySelectorAll('.btn-remove-item').forEach(btn => {
        btn.addEventListener('click', () => {
            const id = Number(btn.getAttribute('data-id'));
            const cardBtn = document.querySelector(`.btn-add-service[data-id="${id}"]`);
            if (cardBtn) {
                cardBtn.click();
            } else {
                window.selectedServicesState.delete(id);
                updateCartUI();
            }
        });
    });
}

// 2. Floating Summary Bar click
function initFloatingBar() {
    const btnOpenFromBar = document.getElementById('btnOpenBookingFromFloating');
    if (btnOpenFromBar) {
        btnOpenFromBar.addEventListener('click', () => {
            openBookingModal();
        });
    }

    const navOpenBtn = document.getElementById('btnNavOpenBooking');
    if (navOpenBtn) {
        navOpenBtn.addEventListener('click', (e) => {
            e.preventDefault();
            openBookingModal();
        });
    }

    const heroOpenBtn = document.getElementById('btnHeroOpenBooking');
    if (heroOpenBtn) {
        heroOpenBtn.addEventListener('click', (e) => {
            e.preventDefault();
            openBookingModal();
        });
    }
}

// 3. Time Slot Chips selection
function initTimeSlotChips() {
    const chips = document.querySelectorAll('.time-chip');
    const hiddenTimeInput = document.getElementById('bookingSelectedTime');

    chips.forEach(chip => {
        chip.addEventListener('click', () => {
            if (chip.classList.contains('disabled')) return;

            chips.forEach(c => c.classList.remove('active'));
            chip.classList.add('active');

            if (hiddenTimeInput) {
                hiddenTimeInput.value = chip.getAttribute('data-time');
            }
        });
    });
}

// 4. Multi-step Modal Wizard
let currentStep = 1;

function initBookingWizardModal() {
    const modal = document.getElementById('bookingWizardModal');
    const closeBtn = document.getElementById('closeBookingWizardBtn');
    if (!modal) return;

    if (closeBtn) {
        closeBtn.addEventListener('click', closeBookingModal);
    }

    modal.addEventListener('click', (e) => {
        if (e.target === modal) {
            closeBookingModal();
        }
    });

    // Step Navigation buttons
    const btnStep1Next = document.getElementById('btnStep1Next');
    const btnStep2Back = document.getElementById('btnStep2Back');
    const btnStep2Next = document.getElementById('btnStep2Next');
    const btnStep3Back = document.getElementById('btnStep3Back');
    const bookingForm = document.getElementById('appointmentBookingForm');

    if (btnStep1Next) {
        btnStep1Next.addEventListener('click', () => {
            if (window.selectedServicesState.size === 0) {
                showToast('Atención', 'Selecciona al menos un servicio antes de continuar.');
                return;
            }
            goToStep(2);
        });
    }

    if (btnStep2Back) {
        btnStep2Back.addEventListener('click', () => goToStep(1));
    }

    if (btnStep2Next) {
        btnStep2Next.addEventListener('click', () => {
            const dateInput = document.getElementById('bookingDate');
            if (!dateInput.value) {
                showToast('Fecha requerida', 'Por favor selecciona la fecha de tu cita.');
                return;
            }
            goToStep(3);
        });
    }

    if (btnStep3Back) {
        btnStep3Back.addEventListener('click', () => goToStep(2));
    }

    if (bookingForm) {
        bookingForm.addEventListener('submit', handleBookingSubmit);
    }
}

function openBookingModal() {
    const modal = document.getElementById('bookingWizardModal');
    if (!modal) return;
    goToStep(1);
    modal.classList.add('active');
    document.body.style.overflow = 'hidden';
}

function closeBookingModal() {
    const modal = document.getElementById('bookingWizardModal');
    if (!modal) return;
    modal.classList.remove('active');
    document.body.style.overflow = '';
}

function goToStep(stepNumber) {
    currentStep = stepNumber;

    // Toggle step panes
    document.querySelectorAll('.wizard-step-pane').forEach(pane => {
        pane.style.display = 'none';
    });
    const targetPane = document.getElementById(`wizardStepPane${stepNumber}`);
    if (targetPane) {
        targetPane.style.display = 'block';
    }

    // Toggle stepper indicators
    for (let i = 1; i <= 3; i++) {
        const stepIndicator = document.getElementById(`stepperIndicator${i}`);
        if (!stepIndicator) continue;

        stepIndicator.classList.remove('active', 'completed');
        if (i < stepNumber) {
            stepIndicator.classList.add('completed');
        } else if (i === stepNumber) {
            stepIndicator.classList.add('active');
        }
    }
}

// 5. Handle Booking Submission via AJAX
async function handleBookingSubmit(e) {
    e.preventDefault();

    const clientName = document.getElementById('bookingClientName').value.trim();
    const clientPhone = document.getElementById('bookingClientPhone').value.trim();
    const clientEmail = document.getElementById('bookingClientEmail').value.trim();
    const appointmentDate = document.getElementById('bookingDate').value;
    const appointmentTime = document.getElementById('bookingSelectedTime').value;
    const notes = document.getElementById('bookingNotes').value.trim();
    const serviceIds = Array.from(window.selectedServicesState.keys());

    if (!clientName || !clientPhone) {
        showToast('Campos obligatorios', 'Por favor ingresa tu nombre y número telefónico.');
        return;
    }

    const payload = {
        clientName,
        clientPhone,
        clientEmail,
        appointmentDate,
        appointmentTime,
        notes,
        serviceIds
    };

    const submitBtn = document.getElementById('btnSubmitAppointment');
    if (submitBtn) {
        submitBtn.disabled = true;
        submitBtn.classList.add('loading');
        submitBtn.innerHTML = '<span class="btn-spinner"></span> <span>Procesando tu cita...</span>';
    }

    try {
        const response = await fetch('/api/citas', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(payload)
        });

        const result = await response.json();

        if (response.ok && result.success) {
            // Trigger Confetti Celebration Animation!
            triggerConfetti();

            // Populate Voucher data
            const app = result.appointment;
            document.getElementById('voucherCode').textContent = app.code;
            document.getElementById('voucherClient').textContent = app.clientName;
            document.getElementById('voucherServices').textContent = app.serviceNames;
            document.getElementById('voucherDateTime').textContent = `${app.formattedDate} a las ${app.appointmentTime}`;
            document.getElementById('voucherTotal').textContent = app.formattedPrice;

            // Prepare WhatsApp link
            const waText = encodeURIComponent(
                `¡Hola Perfect Beauty Studio! Acabo de reservar mi cita en su sistema web.\n` +
                `*Código:* ${app.code}\n` +
                `*Cliente:* ${app.clientName}\n` +
                `*Servicios:* ${app.serviceNames}\n` +
                `*Fecha y Hora:* ${app.formattedDate} a las ${app.appointmentTime}\n` +
                `*Total:* ${app.formattedPrice}\n` +
                `¡Muchas gracias!`
            );
            const waBtn = document.getElementById('btnVoucherWhatsapp');
            if (waBtn) {
                waBtn.setAttribute('href', `https://wa.me/51979456123?text=${waText}`);
            }

            // Show Confirmation Step 4
            goToStep(4);

            // Clear selected services
            window.selectedServicesState.clear();
            document.querySelectorAll('.btn-add-service').forEach(btn => {
                btn.textContent = '+ Agregar';
                btn.classList.remove('added', 'btn-secondary-outline');
                btn.classList.add('btn-primary-gold');
            });
            updateCartUI();

            showToast('¡Cita Confirmada!', `Código: ${app.code}`);
        } else {
            showToast('Error', result.error || 'No se pudo registrar la reserva.');
        }
    } catch (err) {
        console.error(err);
        showToast('Error de conexión', 'Ocurrió un error al enviar los datos.');
    } finally {
        if (submitBtn) {
            submitBtn.disabled = false;
            submitBtn.classList.remove('loading');
            submitBtn.innerHTML = '<span>Confirmar mi cita</span> <span class="arrow-icon">→</span>';
        }
    }
}

// 6. Confetti Particle Animation (Native Canvas, Luxury Gold & Rose Palette)
function triggerConfetti() {
    let canvas = document.getElementById('confetti-canvas');
    if (!canvas) {
        canvas = document.createElement('canvas');
        canvas.id = 'confetti-canvas';
        document.body.appendChild(canvas);
    }

    const ctx = canvas.getContext('2d');
    canvas.width = window.innerWidth;
    canvas.height = window.innerHeight;

    const colors = ['#C59B4E', '#B38738', '#E6CE9C', '#221C18', '#FAF6EE', '#D4AF37', '#FFD700'];
    const particles = [];

    for (let i = 0; i < 90; i++) {
        particles.push({
            x: canvas.width / 2,
            y: canvas.height / 2,
            r: Math.random() * 6 + 4,
            color: colors[Math.floor(Math.random() * colors.length)],
            vx: (Math.random() - 0.5) * 16,
            vy: (Math.random() - 0.5) * 16 - 5,
            gravity: 0.35,
            rotation: Math.random() * 360,
            rotationSpeed: (Math.random() - 0.5) * 8,
            opacity: 1
        });
    }

    let animationFrame;
    function render() {
        ctx.clearRect(0, 0, canvas.width, canvas.height);
        let active = false;

        particles.forEach(p => {
            p.x += p.vx;
            p.y += p.vy;
            p.vy += p.gravity;
            p.rotation += p.rotationSpeed;
            p.opacity -= 0.012;

            if (p.opacity > 0) {
                active = true;
                ctx.save();
                ctx.translate(p.x, p.y);
                ctx.rotate((p.rotation * Math.PI) / 180);
                ctx.fillStyle = p.color;
                ctx.globalAlpha = Math.max(0, p.opacity);
                ctx.fillRect(-p.r / 2, -p.r / 2, p.r, p.r * 1.5);
                ctx.restore();
            }
        });

        if (active) {
            animationFrame = requestAnimationFrame(render);
        } else {
            cancelAnimationFrame(animationFrame);
            ctx.clearRect(0, 0, canvas.width, canvas.height);
        }
    }

    render();
}
