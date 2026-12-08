let modalFormulario;
let modalReporteHitos;
let listaHitos = [];
let listaEstados = [];
let listaMunicipios = [];
let listaParroquias = [];
let listaCategorias = [];

document.addEventListener('DOMContentLoaded', async () => {
    modalFormulario = new bootstrap.Modal(document.getElementById('modal-formulario'));
    modalReporteHitos = new bootstrap.Modal(document.getElementById('modal-reporte-hitos'));

    document.getElementById('btn-nuevo')?.addEventListener('click', abrirModalCrear);
    document.getElementById('form-entidad')?.addEventListener('submit', guardarRegistro);

    // Eventos del Reporte de Hitos por Estado Operativo
    document.getElementById('btn-reporte')?.addEventListener('click', () => {
        poblarFiltrosReporte();
        modalReporteHitos.show();
    });

    document.getElementById('rep-hitos-estado')?.addEventListener('change', (e) => {
        const est = e.target.value;
        const selMun = document.getElementById('rep-hitos-municipio');
        const filtrados = est ? listaMunicipios.filter(m => m.id.nombreEstado === est) : [];
        selMun.innerHTML = '<option value="">-- Todos los Municipios --</option>' +
            filtrados.map(m => `<option value="${m.id.nombreMunicipio}">${m.id.nombreMunicipio}</option>`).join('');
    });

    document.getElementById('form-reporte-hitos')?.addEventListener('submit', generarReporteHitos);

    // Cascadas territoriales
    document.getElementById('campo-estado').addEventListener('change', (e) => {
        poblarMunicipios(e.target.value);
    });
    document.getElementById('campo-municipio').addEventListener('change', (e) => {
        const est = document.getElementById('campo-estado').value;
        poblarParroquias(est, e.target.value);
    });

    // Regla ck_hito_horario_libre_acceso
    document.getElementById('campo-libre-acceso').addEventListener('change', (e) => {
        toggleHorario(e.target.checked);
    });

    await cargarCatalogos();
    await cargarTabla();
});

function toggleHorario(esLibreAcceso) {
    const inpAp = document.getElementById('campo-apertura');
    const inpCi = document.getElementById('campo-cierre');
    inpAp.disabled = esLibreAcceso;
    inpCi.disabled = esLibreAcceso;
    inpAp.required = !esLibreAcceso;
    inpCi.required = !esLibreAcceso;
    if (esLibreAcceso) {
        inpAp.value = '';
        inpCi.value = '';
    }
}

async function cargarCatalogos() {
    try {
        const [estados, municipios, parroquias, categorias] = await Promise.all([
            api.get('/estados'),
            api.get('/municipios'),
            api.get('/parroquias'),
            api.get('/categorias')
        ]);
        listaEstados = estados || [];
        listaMunicipios = municipios || [];
        listaParroquias = parroquias || [];
        listaCategorias = categorias || [];
    } catch (error) {
        console.error("Error cargando catálogos:", error);
    }
    poblarCategoriasCheckboxes();
}

function poblarCategoriasCheckboxes() {
    const contenedor = document.getElementById('contenedor-categorias');
    if (!contenedor) return;

    contenedor.innerHTML = listaCategorias.length
        ? listaCategorias.map((c, i) => `
            <div class="form-check">
                <input class="form-check-input chk-categoria" type="checkbox"
                       value="${c.nombreCategoria}" id="cat-${i}">
                <label class="form-check-label" for="cat-${i}">
                    ${c.nombreCategoria}
                </label>
            </div>
        `).join('')
        : '<span class="text-muted small">No hay categorías registradas. Crea una categoría primero.</span>';
}

function poblarEstados(estSel = null, munSel = null, parSel = null) {
    const selEst = document.getElementById('campo-estado');
    selEst.innerHTML = listaEstados.map(e => `<option value="${e.nombreEstado}">${e.nombreEstado}</option>`).join('');
    if (estSel) selEst.value = estSel;
    poblarMunicipios(selEst.value, munSel, parSel);
}

function poblarMunicipios(estado, munSel = null, parSel = null) {
    const selMun = document.getElementById('campo-municipio');
    const filtrados = listaMunicipios.filter(m => m.id.nombreEstado === estado);
    selMun.innerHTML = filtrados.map(m => `<option value="${m.id.nombreMunicipio}">${m.id.nombreMunicipio}</option>`).join('');
    if (munSel) selMun.value = munSel;
    poblarParroquias(estado, selMun.value, parSel);
}

function poblarParroquias(estado, municipio, parSel = null) {
    const selPar = document.getElementById('campo-parroquia');
    const filtradas = listaParroquias.filter(p => p.id.nombreEstado === estado && p.id.nombreMunicipio === municipio);
    selPar.innerHTML = filtradas.map(p => `<option value="${p.id.nombreParroquia}">${p.id.nombreParroquia}</option>`).join('');
    if (parSel) selPar.value = parSel;
}

function mostrarAlerta(mensaje, tipo = 'danger') {
    const alerta = document.getElementById('alerta-estado');
    const texto = document.getElementById('alerta-mensaje');
    if (!alerta || !texto) {
        alert(mensaje);
        return;
    }
    texto.textContent = mensaje;
    alerta.className = `alert alert-${tipo} alert-dismissible fade show`;
}

function ocultarAlerta() {
    const alerta = document.getElementById('alerta-estado');
    if (alerta) alerta.classList.add('d-none');
}

function esErrorRestriccionFK(error) {
    const detalle = (error?.message || '').toLowerCase();
    return detalle.includes('foreign key') ||
        detalle.includes('constraint') ||
        detalle.includes('violates') ||
        detalle.includes('integridad') ||
        detalle.includes('referencia') ||
        detalle.includes('409');
}

async function cargarTabla() {
    try {
        listaHitos = await api.get('/hitos') || [];
    } catch (error) {
        mostrarAlerta(error.message || 'Error al cargar los hitos turísticos.', 'danger');
        listaHitos = [];
    }
    const tbody = document.getElementById('tabla-body');
    const mostrarAcciones = auth.tienePermiso('hito', 'UPDATE') || auth.tienePermiso('hito', 'DELETE');
    const thAcciones = tbody?.closest('table')?.querySelector('thead th:last-child');
    if (thAcciones && !mostrarAcciones) thAcciones.classList.add('d-none');

    tbody.innerHTML = listaHitos.map(h => {
        const cats = (h.categorias || []).map(c => `<span class="badge bg-info text-dark me-1">${c.nombreCategoria}</span>`).join('');
        const horario = h.libreAcceso
            ? '<span class="badge bg-success">Libre acceso</span>'
            : `${h.horaApertura?.slice(0,5)} - ${h.horaCierre?.slice(0,5)}`;
        const keyArgs = `'${encodeURIComponent(h.id.nombreEstado)}', '${encodeURIComponent(h.id.nombreMunicipio)}', '${encodeURIComponent(h.id.nombreParroquia)}', ${h.id.idHito}`;

        return `
        <tr>
            <td><small>${h.id.nombreEstado} / ${h.id.nombreMunicipio} / <strong>${h.id.nombreParroquia}</strong></small></td>
            <td>${h.id.idHito}</td>
            <td class="fw-semibold">${h.nombreHito}</td>
            <td><small>${h.latitudHito}, ${h.longitudHito} (${h.elevacion}m)</small></td>
            <td>${horario}</td>
            <td>${cats}</td>
            <td><span class="badge bg-secondary">${h.estadoOperativo}</span></td>
            ${mostrarAcciones ? `<td class="text-end text-nowrap">
                <button class="btn btn-sm btn-outline-primary me-1" data-tabla="hito" data-accion="UPDATE"
                    onclick="abrirModalEditar(${keyArgs})">
                    Editar
                </button>
                <button class="btn btn-sm btn-outline-danger" data-tabla="hito" data-accion="DELETE"
                    onclick="eliminarRegistro(${keyArgs})">
                    Eliminar
                </button>
            </td>` : ''}
        </tr>`;
    }).join('');

    if (window.auth) auth.aplicarPermisosDOM(tbody);
}

function abrirModalCrear() {
    if (!auth.tienePermiso('hito', 'INSERT')) return;
    if (listaEstados.length === 0 || listaMunicipios.length === 0 || listaParroquias.length === 0) {
        mostrarAlerta('Debe registrar al menos un estado, municipio y parroquia antes de crear un hito.', 'warning');
        return;
    }
    if (listaCategorias.length === 0) {
        mostrarAlerta('Debe registrar al menos una categoría antes de crear un hito.', 'warning');
        return;
    }
    document.getElementById('modo-edicion').value = 'false';
    document.getElementById('modal-titulo').textContent = 'Nuevo Hito Turístico';
    document.getElementById('form-entidad').reset();

    ['campo-estado', 'campo-municipio', 'campo-parroquia'].forEach(id => document.getElementById(id).disabled = false);
    document.getElementById('campo-id-hito').readOnly = false;
    document.getElementById('campo-libre-acceso').checked = true;
    toggleHorario(true);

    document.querySelectorAll('.chk-categoria').forEach(chk => chk.checked = false);
    poblarEstados();
    modalFormulario.show();
}

function abrirModalEditar(estEnc, munEnc, parEnc, idHito) {
    if (!auth.tienePermiso('hito', 'UPDATE')) return;
    const est = decodeURIComponent(estEnc);
    const mun = decodeURIComponent(munEnc);
    const par = decodeURIComponent(parEnc);
    const hito = listaHitos.find(h =>
        h.id.nombreEstado === est && h.id.nombreMunicipio === mun && h.id.nombreParroquia === par && h.id.idHito === idHito
    );
    if (!hito) return;

    document.getElementById('modo-edicion').value = 'true';
    document.getElementById('modal-titulo').textContent = 'Editar Hito Turístico';

    poblarEstados(est, mun, par);
    ['campo-estado', 'campo-municipio', 'campo-parroquia'].forEach(id => document.getElementById(id).disabled = true);

    document.getElementById('campo-id-hito').value = hito.id.idHito;
    document.getElementById('campo-id-hito').readOnly = true;
    document.getElementById('campo-nombre').value = hito.nombreHito;
    document.getElementById('campo-operativo').value = hito.estadoOperativo;
    document.getElementById('campo-latitud').value = hito.latitudHito;
    document.getElementById('campo-longitud').value = hito.longitudHito;
    document.getElementById('campo-elevacion').value = hito.elevacion;

    document.getElementById('campo-libre-acceso').checked = hito.libreAcceso;
    toggleHorario(hito.libreAcceso);
    if (!hito.libreAcceso) {
        document.getElementById('campo-apertura').value = hito.horaApertura?.slice(0, 5) || '';
        document.getElementById('campo-cierre').value = hito.horaCierre?.slice(0, 5) || '';
    }

    const catAsignadas = new Set((hito.categorias || []).map(c => c.nombreCategoria));
    document.querySelectorAll('.chk-categoria').forEach(chk => {
        chk.checked = catAsignadas.has(chk.value);
    });

    modalFormulario.show();
}

async function guardarRegistro(e) {
    e.preventDefault();
    ocultarAlerta();

    const categoriasSeleccionadas = Array.from(document.querySelectorAll('.chk-categoria:checked'))
        .map(chk => ({ nombreCategoria: chk.value }));

    if (categoriasSeleccionadas.length === 0) {
        mostrarAlerta('Debe seleccionar al menos una categoría para el hito (Regla de participación total).', 'warning');
        return;
    }

    const esEdicion = document.getElementById('modo-edicion').value === 'true';
    const est = document.getElementById('campo-estado').value;
    const mun = document.getElementById('campo-municipio').value;
    const par = document.getElementById('campo-parroquia').value;
    const idHito = parseInt(document.getElementById('campo-id-hito').value, 10);
    const nombreHito = document.getElementById('campo-nombre').value.trim();
    const latitud = parseFloat(document.getElementById('campo-latitud').value);
    const longitud = parseFloat(document.getElementById('campo-longitud').value);
    const elevacion = parseFloat(document.getElementById('campo-elevacion').value);
    const libreAcceso = document.getElementById('campo-libre-acceso').checked;
    const apertura = document.getElementById('campo-apertura').value;
    const cierre = document.getElementById('campo-cierre').value;

    if (!est || !mun || !par) {
        mostrarAlerta('Debe seleccionar una parroquia válida.', 'warning');
        return;
    }
    if (isNaN(idHito) || idHito <= 0) {
        mostrarAlerta('El ID del hito debe ser un número entero positivo (> 0).', 'warning');
        return;
    }
    if (!nombreHito) {
        mostrarAlerta('El nombre del hito es obligatorio.', 'warning');
        return;
    }
    if (isNaN(latitud) || latitud < -90 || latitud > 90) {
        mostrarAlerta('La latitud debe estar entre -90 y 90.', 'warning');
        return;
    }
    if (isNaN(longitud) || longitud < -180 || longitud > 180) {
        mostrarAlerta('La longitud debe estar entre -180 y 180.', 'warning');
        return;
    }
    if (isNaN(elevacion)) {
        mostrarAlerta('La elevación debe ser un número válido.', 'warning');
        return;
    }
    if (!libreAcceso) {
        if (!apertura || !cierre) {
            mostrarAlerta('Debe indicar hora de apertura y hora de cierre cuando no es de libre acceso.', 'warning');
            return;
        }
        if (cierre <= apertura) {
            mostrarAlerta('La hora de cierre debe ser posterior a la hora de apertura.', 'warning');
            return;
        }
    }

    const payload = {
        id: {
            nombreEstado: est,
            nombreMunicipio: mun,
            nombreParroquia: par,
            idHito: idHito
        },
        nombreHito: nombreHito,
        latitudHito: latitud,
        longitudHito: longitud,
        elevacion: elevacion,
        libreAcceso: libreAcceso,
        horaApertura: libreAcceso ? null : apertura + ':00',
        horaCierre: libreAcceso ? null : cierre + ':00',
        estadoOperativo: document.getElementById('campo-operativo').value,
        categorias: categoriasSeleccionadas
    };

    try {
        if (esEdicion) {
            const url = `/hitos/${encodeURIComponent(est)}/${encodeURIComponent(mun)}/${encodeURIComponent(par)}/${idHito}`;
            await api.put(url, payload);
        } else {
            await api.post('/hitos', payload);
        }
        modalFormulario.hide();
        mostrarAlerta(`Hito "${nombreHito}" guardado correctamente.`, 'success');
        await cargarTabla();
    } catch (error) {
        mostrarAlerta(error.message || 'No se pudo guardar el hito turístico.', 'danger');
    }
}

async function eliminarRegistro(estEnc, munEnc, parEnc, idHito) {
    const par = decodeURIComponent(parEnc);
    if (!confirm(`¿Eliminar el hito #${idHito} (${par})?`)) return;
    ocultarAlerta();
    try {
        await api.delete(`/hitos/${estEnc}/${munEnc}/${parEnc}/${idHito}`);
        mostrarAlerta(`Hito #${idHito} (${par}) eliminado correctamente.`, 'success');
        await cargarTabla();
    } catch (error) {
        if (esErrorRestriccionFK(error)) {
            mostrarAlerta(
                `No se puede eliminar el hito #${idHito} porque tiene actividades culturales, puntos de anclaje AR u otros registros asociados.`,
                'warning'
            );
        } else {
            mostrarAlerta(error.message || 'Ocurrió un error al intentar eliminar el hito.', 'danger');
        }
    }
}

function poblarFiltrosReporte() {
    const selEst = document.getElementById('rep-hitos-estado');
    selEst.innerHTML = '<option value="">-- Todos los Estados --</option>' +
        listaEstados.map(e => `<option value="${e.nombreEstado}">${e.nombreEstado}</option>`).join('');
    document.getElementById('rep-hitos-municipio').innerHTML = '<option value="">-- Todos los Municipios --</option>';
}

async function generarReporteHitos(e) {
    e.preventDefault();
    const estado = document.getElementById('rep-hitos-estado').value;
    const municipio = document.getElementById('rep-hitos-municipio').value;

    const params = new URLSearchParams();
    if (estado) params.append('estado', estado);
    if (municipio) params.append('municipio', municipio);

    try {
        const respuesta = await api.get(`/reportes/hitos-estado-operativo?${params.toString()}`);
        const sesion = auth.getSesion();
        const ahora = new Date();
        const fechaEmision = ahora.toLocaleDateString('es-VE') + ' - ' +
            ahora.toLocaleTimeString('es-VE', { hour: '2-digit', minute: '2-digit', hour12: true }).toUpperCase();

        const filtroTexto = `Estado: ${estado || 'Todos'} | Municipio: ${municipio || 'Todos'}`;

        modalReporteHitos.hide();
        await api.generarReporte('reporte-hitos-estado', {
            meta: {
                codigo: 'INF-HIT-EST-2026',
                enteSolicitante: 'Dirección de Gestión Territorial y Patrimonio',
                alcance: 'Módulo A — Inventario Patrimonial',
                fechaEmision: fechaEmision,
                usuarioGenerador: sesion?.usuario || 'SISTEMA',
                filtroAplicado: filtroTexto
            },
            kpis: respuesta.kpis,
            municipios: respuesta.municipios
        });
    } catch (error) {
        alert('Error al generar el reporte: ' + error.message);
    }
}