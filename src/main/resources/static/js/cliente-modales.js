(() => {
    let todasMisCitas = [];
    let filtroCitas = 'ACTIVAS';
    let citaEnReprogramacion = null;

    const ETIQUETAS = {
        PENDIENTE: 'Pendiente',
        CONFIRMADA: 'Confirmada',
        REPROGRAMADA: 'Reprogramada',
        CANCELADA: 'Cancelada',
        COMPLETADA: 'Completada'
    };

    function setAlert(id, msg, esOk) {
        const el = document.getElementById(id);
        if (!el) return;
        if (!msg) {
            el.style.display = 'none';
            el.textContent = '';
            return;
        }
        el.textContent = msg;
        el.style.display = 'block';
        el.style.background = esOk ? '#E8F5E9' : '#FFEBEE';
        el.style.color = esOk ? '#2E7D32' : '#C62828';
        el.style.border = esOk ? '1px solid #C8E6C9' : '1px solid #FFCDD2';
    }

    function abrirModalMiPerfil() {
        closeModals();
        closeMobileNav();
        setAlert('perfilModalAlert', '');
        setAlert('passModalAlert', '');
        cambiarTabPerfil('datos');
        const m = document.getElementById('modalMiPerfil');
        if (m) m.classList.add('active');
    }

    function cambiarTabPerfil(tab) {
        document.querySelectorAll('.perfil-tab-btn').forEach(b => b.classList.remove('active'));
        document.querySelectorAll('.perfil-tab-pane').forEach(p => p.classList.remove('active'));
        document.getElementById('tabBtnPerfil_' + tab)?.classList.add('active');
        document.getElementById('tabPanePerfil_' + tab)?.classList.add('active');
    }

    async function guardarDatosPerfil(e) {
        e.preventDefault();
        setAlert('perfilModalAlert', '');
        const nombre = document.getElementById('mpNombre').value.trim();
        const telefono = document.getElementById('mpTelefono').value.trim();
        const telLimpio = telefono.replace(/\s+/g, '');

        if (nombre.length < 3 || /^\d+$/.test(nombre)) {
            setAlert('perfilModalAlert', 'Ingresa tu nombre completo (mínimo 3 letras).', false);
            return;
        }
        if (!/^9\d{8}$/.test(telLimpio)) {
            setAlert('perfilModalAlert', 'Ingresa un celular peruano de 9 dígitos iniciando en 9 (ej. 974812390).', false);
            return;
        }

        const btn = document.getElementById('btnGuardarPerfil');
        btn.disabled = true;
        btn.textContent = 'Guardando...';
        try {
            const res = await fetch('/api/perfil', {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ nombreCompleto: nombre, telefono: telLimpio })
            });
            const data = await res.json().catch(() => ({}));
            if (!res.ok) {
                setAlert('perfilModalAlert', data.error || 'No se pudo actualizar el perfil.', false);
                return;
            }
            setAlert('perfilModalAlert', data.mensaje || 'Datos actualizados correctamente.', true);
            document.querySelectorAll('.js-user-display-name').forEach(el => { el.textContent = nombre; });
            document.querySelectorAll('.js-user-avatar-initial').forEach(el => { el.textContent = nombre.charAt(0).toUpperCase(); });
        } catch (err) {
            setAlert('perfilModalAlert', 'Error de conexión con el servidor.', false);
        } finally {
            btn.disabled = false;
            btn.textContent = 'Guardar Cambios';
        }
    }

    async function guardarContrasenaPerfil(e) {
        e.preventDefault();
        setAlert('passModalAlert', '');
        const nueva = document.getElementById('mpNuevaPass').value;
        const confirmar = document.getElementById('mpConfirmarPass').value;

        if (nueva.length < 6) {
            setAlert('passModalAlert', 'La contraseña debe tener al menos 6 caracteres.', false);
            return;
        }
        if (nueva !== confirmar) {
            setAlert('passModalAlert', 'Las contraseñas no coinciden.', false);
            return;
        }

        const btn = document.getElementById('btnGuardarPass');
        btn.disabled = true;
        btn.textContent = 'Actualizando...';
        try {
            const res = await fetch('/api/perfil/contrasena', {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ nuevaContrasena: nueva, confirmarContrasena: confirmar })
            });
            const data = await res.json().catch(() => ({}));
            if (!res.ok) {
                setAlert('passModalAlert', data.error || 'No se pudo actualizar la contraseña.', false);
                return;
            }
            e.target.reset();
            setAlert('passModalAlert', data.mensaje || 'Contraseña actualizada correctamente.', true);
        } catch (err) {
            setAlert('passModalAlert', 'Error de conexión con el servidor.', false);
        } finally {
            btn.disabled = false;
            btn.textContent = 'Actualizar Contraseña';
        }
    }

    function alternarPassModal(id, btn) {
        const input = document.getElementById(id);
        if (!input) return;
        const ver = input.type === 'password';
        input.type = ver ? 'text' : 'password';
        btn.textContent = ver ? 'Ocultar' : 'Ver';
    }

    async function abrirModalMisCitas() {
        closeModals();
        closeMobileNav();
        setAlert('misCitasAlert', '');
        document.getElementById('misCitasReprogramarPanel').style.display = 'none';
        document.getElementById('modalMisCitas').classList.add('active');
        await recargarMisCitas();
    }

    async function recargarMisCitas() {
        const lista = document.getElementById('misCitasCardsContainer');
        lista.innerHTML = '<div class="text-center text-sm text-muted py-6">Cargando tus citas...</div>';
        try {
            const res = await fetch('/api/mis-citas');
            if (!res.ok) {
                lista.innerHTML = '<div class="text-center text-sm text-muted py-6">Inicia sesión para ver tus citas.</div>';
                return;
            }
            todasMisCitas = await res.json();
            actualizarContadoresCitas();
            renderizarMisCitas();
        } catch (err) {
            lista.innerHTML = '<div class="text-center text-sm text-muted py-6">No pudimos cargar tus citas.</div>';
        }
    }

    function esActiva(estado) {
        return estado === 'PENDIENTE' || estado === 'CONFIRMADA' || estado === 'REPROGRAMADA';
    }

    function actualizarContadoresCitas() {
        const activas = todasMisCitas.filter(c => esActiva(c.estado)).length;
        const historial = todasMisCitas.length - activas;
        document.getElementById('mcCntActivas').textContent = activas;
        document.getElementById('mcCntHistorial').textContent = historial;
        document.getElementById('mcCntTodas').textContent = todasMisCitas.length;
    }

    function filtrarMisCitas(tipo, btn) {
        filtroCitas = tipo;
        document.querySelectorAll('.mc-filter-pill').forEach(b => b.className = 'btn-white-pill mc-filter-pill py-1 px-3 text-xs');
        if (btn) btn.className = 'btn-gold-pill mc-filter-pill py-1 px-3 text-xs';
        renderizarMisCitas();
    }

    function renderizarMisCitas() {
        const lista = document.getElementById('misCitasCardsContainer');
        const filtradas = todasMisCitas.filter(c => {
            if (filtroCitas === 'ACTIVAS') return esActiva(c.estado);
            if (filtroCitas === 'HISTORIAL') return !esActiva(c.estado);
            return true;
        });

        if (filtradas.length === 0) {
            lista.innerHTML = `
                <div style="text-align:center; padding:28px 16px; background:var(--color-bg-soft); border-radius:14px;">
                    <p class="text-sm text-muted mb-3">No tienes citas en esta sección.</p>
                    <a href="/reservar" class="btn-gold-pill text-xs text-decoration-none">Agendar una cita →</a>
                </div>
            `;
            return;
        }

        lista.innerHTML = filtradas.map(c => {
            const activa = esActiva(c.estado);
            const srvIds = (c.servicios || []).map(s => s.id).join(',');
            const waText = encodeURIComponent(`Hola Perfect Beauty Studio, consulto por mi cita ${c.codigo} del ${c.fechaFormateada} a las ${c.horaCita}.`);
            return `
                <article class="mc-card">
                    <div class="mc-card-top">
                        <div>
                            <strong class="text-gold text-sm">${c.codigo}</strong>
                            <div class="text-xs text-muted">${c.fechaFormateada} · <strong>${c.horaCita}</strong></div>
                        </div>
                        <span class="status-pill ${c.estado}">${ETIQUETAS[c.estado] || c.estado}</span>
                    </div>
                    <div class="text-sm text-dark" style="margin:8px 0 4px;">${c.nombresServicios}</div>
                    <div style="display:flex; justify-content:space-between; align-items:center; font-size:0.82rem; color:var(--color-text-muted); margin-bottom:10px;">
                        <span>Duración: ${c.duracionTotalFormateada}</span>
                        <strong class="text-dark" style="font-size:0.95rem;">${c.precioTotalFormateado}</strong>
                    </div>
                    <div id="mcConfirmCancel_${c.id}" class="mc-inline-confirm" style="display:none;">
                        <span class="text-xs">¿Confirmas cancelar esta cita?</span>
                        <div class="d-flex gap-2">
                            <button type="button" class="btn-act btn-act-cancel" onclick="clienteModales.ejecutarCancelar(${c.id})">Sí, cancelar</button>
                            <button type="button" class="btn-act btn-act-delete" onclick="document.getElementById('mcConfirmCancel_${c.id}').style.display='none'">No</button>
                        </div>
                    </div>
                    <div class="mc-card-actions">
                        ${activa ? `
                            <button type="button" class="btn-act btn-act-reschedule" onclick="clienteModales.abrirReprogramar(${c.id}, ${c.duracionTotalMinutos}, '${srvIds}', '${c.codigo}')">Reprogramar</button>
                            <button type="button" class="btn-act btn-act-cancel" onclick="document.getElementById('mcConfirmCancel_${c.id}').style.display='flex'">Cancelar</button>
                        ` : `
                            <button type="button" class="btn-act btn-act-confirm" onclick="clienteModales.volverAgendar('${srvIds}')">Volver a agendar</button>
                        `}
                        <a href="https://wa.me/51974812390?text=${waText}" target="_blank" rel="noopener" class="btn-act btn-act-delete text-decoration-none">WhatsApp</a>
                    </div>
                </article>
            `;
        }).join('');
    }

    async function ejecutarCancelar(id) {
        setAlert('misCitasAlert', '');
        try {
            const res = await fetch(`/api/mis-citas/${id}/cancelar`, { method: 'POST' });
            const data = await res.json().catch(() => ({}));
            if (!res.ok) {
                setAlert('misCitasAlert', data.error || 'No se pudo cancelar la cita.', false);
                return;
            }
            setAlert('misCitasAlert', data.mensaje || 'Cita cancelada correctamente.', true);
            await recargarMisCitas();
        } catch (err) {
            setAlert('misCitasAlert', 'Error de conexión.', false);
        }
    }

    function abrirReprogramar(id, duracion, servicioIds, codigo) {
        citaEnReprogramacion = { id, duracion: duracion || 60, servicioIds };
        document.getElementById('mcReprogCodigo').textContent = codigo;
        const fechaEl = document.getElementById('mcReprogFecha');
        const hoyDate = new Date();
        const maxDate = new Date(hoyDate);
        maxDate.setMonth(maxDate.getMonth() + 1);
        const p = n => String(n).padStart(2, '0');
        const hoy = `${hoyDate.getFullYear()}-${p(hoyDate.getMonth() + 1)}-${p(hoyDate.getDate())}`;
        fechaEl.min = hoy;
        fechaEl.max = `${maxDate.getFullYear()}-${p(maxDate.getMonth() + 1)}-${p(maxDate.getDate())}`;
        fechaEl.value = hoy;
        document.getElementById('mcReprogHora').value = '';
        document.getElementById('misCitasReprogramarPanel').style.display = 'block';
        cargarHorariosReprogramar();
    }

    async function cargarHorariosReprogramar() {
        if (!citaEnReprogramacion) return;
        const fecha = document.getElementById('mcReprogFecha').value;
        const grid = document.getElementById('mcReprogSlots');
        const horaEl = document.getElementById('mcReprogHora');
        horaEl.value = '';
        grid.innerHTML = '<span class="text-xs text-muted">Consultando horarios...</span>';
        const qServ = citaEnReprogramacion.servicioIds ? `&servicioIds=${citaEnReprogramacion.servicioIds}` : '';
        const res = await fetch(`/api/disponibilidad?date=${fecha}&duration=${citaEnReprogramacion.duracion}${qServ}&excluirCitaId=${citaEnReprogramacion.id}`);
        const slots = await res.json();
        grid.innerHTML = '';
        const libres = slots.filter(s => s.disponible);
        if (!libres.length) {
            grid.innerHTML = '<span class="text-xs text-muted">Sin horarios disponibles este día. Elige otra fecha.</span>';
            return;
        }
        libres.forEach(s => {
            const b = document.createElement('button');
            b.type = 'button';
            b.className = 'time-chip';
            b.textContent = s.hora;
            b.title = s.horaFin ? `Finaliza a las ${s.horaFin}` : '';
            b.onclick = () => {
                horaEl.value = s.hora;
                grid.querySelectorAll('.time-chip').forEach(c => c.classList.remove('active'));
                b.classList.add('active');
            };
            grid.appendChild(b);
        });
    }

    async function confirmarReprogramarCita() {
        if (!citaEnReprogramacion) return;
        const nuevaFecha = document.getElementById('mcReprogFecha').value;
        const nuevaHora = document.getElementById('mcReprogHora').value;
        if (!nuevaHora) {
            setAlert('misCitasAlert', 'Selecciona un nuevo horario disponible.', false);
            return;
        }
        const res = await fetch(`/api/mis-citas/${citaEnReprogramacion.id}/reprogramar`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ nuevaFecha, nuevaHora })
        });
        const data = await res.json().catch(() => ({}));
        if (!res.ok) {
            setAlert('misCitasAlert', data.error || 'No se pudo reprogramar.', false);
            return;
        }
        document.getElementById('misCitasReprogramarPanel').style.display = 'none';
        setAlert('misCitasAlert', data.mensaje || 'Cita reprogramada.', true);
        await recargarMisCitas();
    }

    function volverAgendar(srvIdsCsv) {
        const ids = srvIdsCsv ? srvIdsCsv.split(',').map(Number).filter(Boolean) : [];
        localStorage.setItem('pbs_carrito_pendiente', JSON.stringify(ids));
        window.location.href = '/reservar';
    }

    window.clienteModales = {
        abrirPerfil: abrirModalMiPerfil,
        tabPerfil: cambiarTabPerfil,
        guardarPerfil: guardarDatosPerfil,
        guardarPass: guardarContrasenaPerfil,
        togglePass: alternarPassModal,
        abrirMisCitas: abrirModalMisCitas,
        filtrarCitas: filtrarMisCitas,
        ejecutarCancelar,
        abrirReprogramar,
        cargarHorariosReprogramar,
        confirmarReprogramar: confirmarReprogramarCita,
        volverAgendar
    };
})();
