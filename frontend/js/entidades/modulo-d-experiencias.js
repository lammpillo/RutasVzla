let modalCrear;
let modalEditar;
let modalHitos;
let listaExperiencias = [];
let listaHitos = [];
let experienciaHitosActiva = null;

document.addEventListener('DOMContentLoaded', async () => {
    modalCrear = new bootstrap.Modal(document.getElementById('modal-crear'));
    modalEditar = new bootstrap.Modal(document.getElementById('modal-editar'));
    modalHitos = new bootstrap.Modal(document.getElementById('modal-hitos'));

    document.getElementById('btn-nuevo').addEventListener('click', () => {
        document.getElementById('form-crear').reset();
        modalCrear.show();
    });
    document.getElementById('form-crear').addEventListener('submit', crearExperiencia);
    document.getElementById('form-editar').addEventListener('submit', actualizarExperiencia);
    document.getElementById('btn-vincular-hito').addEventListener('click', vincularHito);

    document.getElementById('btn-filtrar').addEventListener('click', cargarTabla);
    document.getElementById('filtro-busqueda').addEventListener('input', renderTabla);
    document.getElementById('filtro-disponibilidad').addEventListener('change', renderTabla);

    await cargarCatalogosSelect();
    await cargarTabla();
});

async function cargarCatalogosSelect() {
    const [hitos, comercios, rutas] = await Promise.all([
        api.get('/hitos'),
        api.get('/modulo-d/usuarios-juridicos/comercios'),
        api.get('/rutas')
    ]);

    listaHitos = hitos || [];
    const opcionesHitos = listaHitos.map(h => {
        const val = JSON.stringify({
            nombreEstado: h.id.nombreEstado,
            nombreMunicipio: h.id.nombreMunicipio,
            nombreParroquia: h.id.nombreParroquia,
            idHito: h.id.idHito
        });
        return `<option value='${val}'>${h.nombreHito} (${h.id.nombreParroquia}, ${h.id.nombreEstado})</option>`;
    }).join('');

    document.getElementById('campo-hito-inicial').innerHTML = opcionesHitos;
    document.getElementById('select-nuevo-hito').innerHTML = opcionesHitos;

    document.getElementById('campo-comercio').innerHTML = (comercios || [])
        .map(c => `<option value="${c.rif}">${c.razonSocial} (${c.rif})</option>`)
        .join('');

    document.getElementById('campo-ruta').innerHTML = (rutas || [])
        .map(r => `<option value="${r.idRuta}">Ruta #${r.idRuta} — ${r.nombreRuta || r.nombre || ''}</option>`)
        .join('');
}

async function cargarTabla() {
    const fecha = document.getElementById('filtro-fecha').value;
    const query = fecha ? `?fecha=${fecha}` : '';
    listaExperiencias = await api.get(`/modulo-d/experiencias/catalogo${query}`) || [];
    renderTabla();
}

function renderTabla() {
    const q = document.getElementById('filtro-busqueda').value.toLowerCase();
    const disp = document.getElementById('filtro-disponibilidad').value;

    const filtradas = listaExperiencias.filter(e => {
        const matchTexto = e.titulo.toLowerCase().includes(q)
            || e.descripcion.toLowerCase().includes(q)
            || (e.codigoPromocional || '').toLowerCase().includes(q);
        const matchDisp = !disp || e.etiquetaDisponibilidad === disp;
        return matchTexto && matchDisp;
    });

    const tbody = document.getElementById('tabla-body');
    tbody.innerHTML = filtradas.map(exp => {
        const tituloEsc = exp.titulo.replace(/'/g, "\\'");
        const badge = exp.etiquetaDisponibilidad === 'Agotado' ? 'bg-danger' : 'bg-success';

        return `
        <tr>
            <td>
                <div class="fw-semibold">${exp.titulo}</div>
                <small class="text-muted">${exp.descripcion}</small>
            </td>
            <td class="text-nowrap"><small>${exp.fechaActivacion} al ${exp.fechaVencimiento}</small></td>
            <td>${exp.precioOriginal}</td>
            <td class="fw-semibold">${exp.precioFinal} <small class="text-success">(-${exp.porcentajeDescuento}%)</small></td>
            <td>${exp.cuposDisponibles} / ${exp.cupoMaximo}</td>
            <td>${exp.codigoPromocional || '—'}</td>
            <td><span class="badge ${badge}">${exp.etiquetaDisponibilidad}</span></td>
            <td class="text-end text-nowrap">
                <button class="btn btn-sm btn-outline-info me-1"
                    onclick="abrirModalHitos('${tituloEsc}', '${exp.fechaActivacion}')">
                    Hitos
                </button>
                <button class="btn btn-sm btn-outline-primary me-1" data-tabla="experiencia_promocional" data-accion="UPDATE"
                    onclick="abrirModalEditar('${tituloEsc}', '${exp.fechaActivacion}')">
                    Editar
                </button>
                <button class="btn btn-sm btn-outline-danger" data-tabla="experiencia_promocional" data-accion="DELETE"
                    onclick="desactivarExperiencia('${tituloEsc}', '${exp.fechaActivacion}')">
                    Desactivar
                </button>
            </td>
        </tr>`;
    }).join('');

    if (window.auth) auth.aplicarPermisosDOM(tbody);
}

async function crearExperiencia(e) {
    e.preventDefault();
    const hitoRef = JSON.parse(document.getElementById('campo-hito-inicial').value);

    const payload = {
        titulo: document.getElementById('campo-titulo').value.trim(),
        fechaActivacion: document.getElementById('campo-activacion').value,
        fechaVencimiento: document.getElementById('campo-vencimiento').value,
        descripcion: document.getElementById('campo-descripcion').value.trim(),
        precioTotal: parseFloat(document.getElementById('campo-precio').value),
        cupoMaximo: parseInt(document.getElementById('campo-cupo').value, 10),
        porcentajeDescuento: parseFloat(document.getElementById('campo-descuento').value),
        codigoPromocional: document.getElementById('campo-codigo').value.trim() || null,
        rifComercio: document.getElementById('campo-comercio').value,
        idRuta: parseInt(document.getElementById('campo-ruta').value, 10),
        numeroRtnGuia: document.getElementById('campo-rtn').value.trim(),
        codigoLicenciaGuia: document.getElementById('campo-licencia').value.trim(),
        hitos: [hitoRef]
    };

    const res = await api.post('/modulo-d/experiencias', payload);
    if (res) {
        modalCrear.hide();
        await cargarTabla();
    }
}

function abrirModalEditar(titulo, fechaActivacion) {
    const exp = listaExperiencias.find(e => e.titulo === titulo && e.fechaActivacion === fechaActivacion);
    if (!exp) return;

    document.getElementById('edit-titulo').value = exp.titulo;
    document.getElementById('edit-activacion').value = exp.fechaActivacion;
    document.getElementById('edit-vencimiento').value = exp.fechaVencimiento;
    document.getElementById('edit-cupo').value = exp.cupoMaximo;
    document.getElementById('edit-precio').value = exp.precioOriginal;
    document.getElementById('edit-descuento').value = exp.porcentajeDescuento;
    document.getElementById('edit-descripcion').value = exp.descripcion;

    modalEditar.show();
}

async function actualizarExperiencia(e) {
    e.preventDefault();
    const titulo = document.getElementById('edit-titulo').value;
    const fechaAct = document.getElementById('edit-activacion').value;

    const payload = {
        descripcion: document.getElementById('edit-descripcion').value.trim(),
        porcentajeDescuento: parseFloat(document.getElementById('edit-descuento').value),
        precioTotal: parseFloat(document.getElementById('edit-precio').value),
        cupoMaximo: parseInt(document.getElementById('edit-cupo').value, 10),
        fechaVencimiento: document.getElementById('edit-vencimiento').value,
        rifSolicitante: document.getElementById('edit-rif-solicitante').value.trim(),
        esAdmin: document.getElementById('edit-es-admin').checked
    };

    const res = await api.put(`/modulo-d/experiencias/${encodeURIComponent(titulo)}/${fechaAct}`, payload);
    if (res) {
        modalEditar.hide();
        await cargarTabla();
    }
}

async function desactivarExperiencia(titulo, fechaAct) {
    if (!confirm(`¿Desactivar lógicamente la promoción "${titulo}"?`)) return;
    const res = await api.delete(`/modulo-d/experiencias/${encodeURIComponent(titulo)}/${fechaAct}?esAdmin=true`);
    if (res !== null) await cargarTabla();
}

async function abrirModalHitos(titulo, fechaAct) {
    experienciaHitosActiva = { titulo, fechaAct };
    document.getElementById('hitos-modal-subtitulo').textContent = `${titulo} (${fechaAct})`;
    await refrescarListaHitos();
    modalHitos.show();
}

async function refrescarListaHitos() {
    if (!experienciaHitosActiva) return;
    const { titulo, fechaAct } = experienciaHitosActiva;
    const hitos = await api.get(`/modulo-d/experiencias/${encodeURIComponent(titulo)}/${fechaAct}/hitos`) || [];

    document.getElementById('lista-hitos-vinculados').innerHTML = hitos.map(h => `
        <li class="list-group-item d-flex justify-content-between align-items-center">
            <span>Hito #${h.idHito} — ${h.nombreParroquia}, ${h.nombreMunicipio} (${h.nombreEstado})</span>
            <button class="btn btn-sm btn-outline-danger"
                onclick="desvincularHito('${h.nombreEstado}', '${h.nombreMunicipio}', '${h.nombreParroquia}', ${h.idHito})">
                Quitar
            </button>
        </li>
    `).join('');
}

async function vincularHito() {
    if (!experienciaHitosActiva) return;
    const { titulo, fechaAct } = experienciaHitosActiva;
    const hitoRef = JSON.parse(document.getElementById('select-nuevo-hito').value);

    const payload = {
        ...hitoRef,
        rifSolicitante: document.getElementById('hitos-rif-solicitante').value.trim(),
        esAdmin: document.getElementById('hitos-es-admin').checked
    };

    const res = await api.post(`/modulo-d/experiencias/${encodeURIComponent(titulo)}/${fechaAct}/hitos`, payload);
    if (res) await refrescarListaHitos();
}

async function desvincularHito(nombreEstado, nombreMunicipio, nombreParroquia, idHito) {
    if (!experienciaHitosActiva) return;
    const { titulo, fechaAct } = experienciaHitosActiva;

    const payload = {
        nombreEstado,
        nombreMunicipio,
        nombreParroquia,
        idHito,
        rifSolicitante: document.getElementById('hitos-rif-solicitante').value.trim(),
        esAdmin: document.getElementById('hitos-es-admin').checked
    };

    const res = await api.delete(`/modulo-d/experiencias/${encodeURIComponent(titulo)}/${fechaAct}/hitos`, payload);
    if (res !== null) await refrescarListaHitos();
}