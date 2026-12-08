let modalCrear;
let modalGestion;
let listaIncidencias = [];

document.addEventListener('DOMContentLoaded', async () => {
    modalCrear = new bootstrap.Modal(document.getElementById('modal-crear'));
    modalGestion = new bootstrap.Modal(document.getElementById('modal-gestion'));

    document.getElementById('btn-nuevo').addEventListener('click', () => {
        document.getElementById('form-crear').reset();
        toggleObjetoAfectado();
        modalCrear.show();
    });

    document.getElementById('campo-tipo-objeto').addEventListener('change', toggleObjetoAfectado);
    document.getElementById('form-crear').addEventListener('submit', emitirIncidencia);
    document.getElementById('form-gestion').addEventListener('submit', ejecutarGestionInstitucional);

    document.getElementById('btn-filtrar').addEventListener('click', cargarTabla);
    document.getElementById('filtro-estado').addEventListener('change', cargarTabla);
    document.getElementById('filtro-severidad').addEventListener('change', cargarTabla);
    document.getElementById('filtro-busqueda').addEventListener('input', renderTabla);

    await cargarCatalogosSelect();
    await cargarTabla();
});

function toggleObjetoAfectado() {
    const esHito = document.getElementById('campo-tipo-objeto').value === 'HITO';
    document.getElementById('grupo-hito').classList.toggle('d-none', !esHito);
    document.getElementById('grupo-via').classList.toggle('d-none', esHito);
    document.getElementById('grupo-tramo').classList.toggle('d-none', esHito);
}

async function cargarCatalogosSelect() {
    const [hitos, instituciones] = await Promise.all([
        api.get('/hitos'),
        api.get('/modulo-d/usuarios-juridicos/instituciones')
    ]);

    document.getElementById('campo-hito').innerHTML = (hitos || []).map(h => {
        const val = JSON.stringify({
            nombreEstadoHito: h.id.nombreEstado,
            nombreMunicipioHito: h.id.nombreMunicipio,
            nombreParroquiaHito: h.id.nombreParroquia,
            idHito: h.id.idHito
        });
        return `<option value='${val}'>${h.nombreHito} (${h.id.nombreParroquia}, ${h.id.nombreEstado})</option>`;
    }).join('');

    document.getElementById('gestion-rif-institucion').innerHTML = (instituciones || [])
        .map(i => `<option value="${i.rif}">${i.denomOficial} (${i.rif})</option>`)
        .join('');
}

async function cargarTabla() {
    const estado = document.getElementById('filtro-estado').value;
    const sev = document.getElementById('filtro-severidad').value;
    const endpoint = estado === 'preliminares'
        ? '/modulo-d/incidencias/preliminares'
        : `/modulo-d/incidencias/activas${sev ? `?severidad=${sev}` : ''}`;

    listaIncidencias = await api.get(endpoint) || [];
    renderTabla();
}

function renderTabla() {
    const q = document.getElementById('filtro-busqueda').value.toLowerCase();
    const filtradas = listaIncidencias.filter(inc =>
        inc.narrativaEvento.toLowerCase().includes(q)
        || (inc.nombreParroquiaHito || '').toLowerCase().includes(q)
        || String(inc.numeroReporte).includes(q)
    );

    const tbody = document.getElementById('tabla-body');
    tbody.innerHTML = filtradas.map(inc => {
        const afectacion = inc.idHito
            ? `Hito #${inc.idHito} (${inc.nombreParroquiaHito}, ${inc.nombreEstadoHito})`
            : `Vía #${inc.idVia} — Tramo #${inc.idTramo}`;

        const badge = inc.nivelSeveridad === 'critico'
            ? 'bg-danger'
            : (inc.nivelSeveridad === 'medio' ? 'bg-warning text-dark' : 'bg-info text-dark');

        return `
        <tr>
            <td class="fw-semibold">REP-${inc.numeroReporte}</td>
            <td><span class="badge ${badge}">${inc.nivelSeveridad.toUpperCase()}</span></td>
            <td>${inc.estadoReporte}</td>
            <td>${afectacion}</td>
            <td>
                <div>${inc.narrativaEvento}</div>
                ${inc.motivoProrroga ? `<small class="text-muted"><em>Prórroga: ${inc.motivoProrroga}</em></small>` : ''}
            </td>
            <td class="text-nowrap"><small>${new Date(inc.fechaHoraDeteccion).toLocaleString()}</small></td>
            <td class="text-nowrap"><small>${new Date(inc.fechaEstimadaSolucion).toLocaleString()}</small></td>
            <td class="text-end text-nowrap">
                ${inc.estadoReporte === 'preliminar'
                    ? `<button class="btn btn-sm btn-outline-success me-1" data-tabla="reporte_incidencia" data-accion="UPDATE"
                           onclick="abrirModalGestion(${inc.numeroReporte}, 'CONFIRMAR', '${inc.nivelSeveridad}')">Confirmar</button>`
                    : `<button class="btn btn-sm btn-outline-warning me-1" data-tabla="reporte_incidencia" data-accion="UPDATE"
                           onclick="abrirModalGestion(${inc.numeroReporte}, 'PRORROGAR', '${inc.nivelSeveridad}')">Prorrogar</button>`}
                <button class="btn btn-sm btn-outline-danger" data-tabla="reporte_incidencia" data-accion="UPDATE"
                    onclick="abrirModalGestion(${inc.numeroReporte}, 'CERRAR', '${inc.nivelSeveridad}')">
                    Cerrar
                </button>
            </td>
        </tr>`;
    }).join('');

    if (window.auth) auth.aplicarPermisosDOM(tbody);
}

async function emitirIncidencia(e) {
    e.preventDefault();
    const tipoObj = document.getElementById('campo-tipo-objeto').value;
    const tipoRep = document.getElementById('campo-tipo-reportante').value;
    const idRep = document.getElementById('campo-id-reportante').value.trim();

    const payload = {
        nivelSeveridad: document.getElementById('campo-severidad').value,
        fechaEstimadaSolucion: new Date(document.getElementById('campo-fecha-solucion').value).toISOString(),
        narrativaEvento: document.getElementById('campo-narrativa').value.trim()
    };

    if (tipoObj === 'TRAMO') {
        payload.idVia = parseInt(document.getElementById('campo-via').value, 10);
        payload.idTramo = parseInt(document.getElementById('campo-tramo').value, 10);
    } else {
        Object.assign(payload, JSON.parse(document.getElementById('campo-hito').value));
    }

    if (tipoRep === 'VISITANTE') {
        const [tipoDoc, numDoc] = idRep.split(',');
        payload.tipoDocVisitante = tipoDoc?.trim();
        payload.numeroDocVisitante = numDoc?.trim();
    } else if (tipoRep === 'GUIA') {
        const [rtn, lic] = idRep.split(',');
        payload.numeroRtnGuia = rtn?.trim();
        payload.codigoLicenciaGuia = lic?.trim();
    } else {
        payload.rifInstitucionReporta = idRep;
    }

    const res = await api.post('/modulo-d/incidencias', payload);
    if (res) {
        modalCrear.hide();
        await cargarTabla();
    }
}

function abrirModalGestion(numeroReporte, accion, severidadActual) {
    document.getElementById('gestion-numero-reporte').value = numeroReporte;
    document.getElementById('gestion-accion').value = accion;
    document.getElementById('gestion-severidad').value = severidadActual;

    const titulos = {
        CONFIRMAR: `Confirmar Reporte REP-${numeroReporte}`,
        PRORROGAR: `Prorrogar Plazo de REP-${numeroReporte}`,
        CERRAR: `Cerrar Formalmente REP-${numeroReporte}`
    };
    document.getElementById('gestion-titulo').textContent = titulos[accion];
    document.getElementById('grupo-severidad-ratificada').classList.toggle('d-none', accion !== 'CONFIRMAR');
    document.getElementById('grupo-prorroga').classList.toggle('d-none', accion !== 'PRORROGAR');

    modalGestion.show();
}

async function ejecutarGestionInstitucional(e) {
    e.preventDefault();
    const num = document.getElementById('gestion-numero-reporte').value;
    const accion = document.getElementById('gestion-accion').value;
    const rifInstitucion = document.getElementById('gestion-rif-institucion').value;

    let endpoint = '';
    let payload = { rifInstitucion };

    if (accion === 'CONFIRMAR') {
        endpoint = `/modulo-d/incidencias/${num}/confirmar`;
        payload.severidadRatificada = document.getElementById('gestion-severidad').value;
    } else if (accion === 'PRORROGAR') {
        endpoint = `/modulo-d/incidencias/${num}/prorrogar`;
        payload.nuevaFechaEstimada = new Date(document.getElementById('gestion-nueva-fecha').value).toISOString();
        payload.motivoProrroga = document.getElementById('gestion-motivo-prorroga').value.trim();
    } else {
        endpoint = `/modulo-d/incidencias/${num}/cerrar`;
    }

    const res = api.patch
        ? await api.patch(endpoint, payload)
        : await api.put(endpoint, payload);

    if (res) {
        modalGestion.hide();
        await cargarTabla();
    }
}