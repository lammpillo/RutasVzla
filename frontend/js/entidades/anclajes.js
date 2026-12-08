const PLANTILLA_REPORTE = 'reporte-anclajes';
let modalFormulario;
let listaAnclajes = [];
let listaHitos = [];

document.addEventListener('DOMContentLoaded', async () => {
    const modalEl = document.getElementById('modal-formulario');
    if (modalEl) modalFormulario = new bootstrap.Modal(modalEl);

    document.getElementById('btn-nuevo')?.addEventListener('click', abrirModalCrear);
    document.getElementById('form-entidad')?.addEventListener('submit', guardarRegistro);
    document.getElementById('btn-reporte')?.addEventListener('click', () => {
        api.generarReporte(PLANTILLA_REPORTE, listaAnclajes);
    });

    await cargarHitosSelect();
    await cargarTabla();
});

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

async function cargarHitosSelect() {
    try {
        listaHitos = await api.get('/hitos') || [];
    } catch (error) {
        mostrarAlerta(error.message || 'Error al cargar la lista de hitos.', 'danger');
        listaHitos = [];
    }
    const sel = document.getElementById('campo-hito');
    sel.innerHTML = listaHitos.map(h => {
        const val = JSON.stringify({
            nombreEstado: h.id.nombreEstado,
            nombreMunicipio: h.id.nombreMunicipio,
            nombreParroquia: h.id.nombreParroquia,
            idHito: h.id.idHito
        });
        return `<option value='${val}'>${h.nombreHito} (${h.id.nombreParroquia}, ${h.id.nombreEstado})</option>`;
    }).join('');
}

async function cargarTabla() {
    try {
        listaAnclajes = await api.get('/anclajes') || [];
    } catch (error) {
        mostrarAlerta(error.message || 'Error al cargar los puntos de anclaje AR.', 'danger');
        listaAnclajes = [];
    }
    const tbody = document.getElementById('tabla-body');
    const mostrarAcciones = auth.tienePermiso('punto_anclaje', 'UPDATE') || auth.tienePermiso('punto_anclaje', 'DELETE');
    const thAcciones = tbody?.closest('table')?.querySelector('thead th:last-child');
    if (thAcciones && !mostrarAcciones) thAcciones.classList.add('d-none');

    tbody.innerHTML = listaAnclajes.map(a => {
        const hitoObj = listaHitos.find(h =>
            h.id.nombreEstado === a.id.nombreEstado &&
            h.id.nombreMunicipio === a.id.nombreMunicipio &&
            h.id.nombreParroquia === a.id.nombreParroquia &&
            h.id.idHito === a.id.idHito
        );
        const nombreHito = hitoObj ? hitoObj.nombreHito : `Hito #${a.id.idHito} (${a.id.nombreParroquia})`;
        const keyArgs = `'${encodeURIComponent(a.id.nombreEstado)}', '${encodeURIComponent(a.id.nombreMunicipio)}', '${encodeURIComponent(a.id.nombreParroquia)}', ${a.id.idHito}, ${a.id.idAnclaje}`;

        return `
        <tr>
            <td class="fw-semibold">${nombreHito}</td>
            <td>#${a.id.idAnclaje}</td>
            <td><small>${a.latitudAnclaje}, ${a.longitudAnclaje} (${a.altitudSuelo}m)</small></td>
            <td><small>Az: ${a.azimut}° | Inc: ${a.inclinacion}° | Rot: ${a.rotacion}°</small></td>
            <td><small>${a.radioEfectividad}m / x${a.escalaVisualizacion}</small></td>
            ${mostrarAcciones ? `<td class="text-end text-nowrap">
                <button class="btn btn-sm btn-outline-primary me-1" data-tabla="punto_anclaje" data-accion="UPDATE"
                    onclick="abrirModalEditar(${keyArgs})">
                    Editar
                </button>
                <button class="btn btn-sm btn-outline-danger" data-tabla="punto_anclaje" data-accion="DELETE"
                    onclick="eliminarRegistro(${keyArgs})">
                    Eliminar
                </button>
            </td>` : ''}
        </tr>`;
    }).join('');

    if (window.auth) auth.aplicarPermisosDOM(tbody);
}

function abrirModalCrear() {
    if (!auth.tienePermiso('punto_anclaje', 'INSERT')) return;
    if (listaHitos.length === 0) {
        mostrarAlerta('Debe registrar al menos un hito turístico antes de crear un punto de anclaje AR.', 'warning');
        return;
    }
    document.getElementById('modo-edicion').value = 'false';
    document.getElementById('modal-titulo').textContent = 'Nuevo Punto de Anclaje AR';
    document.getElementById('form-entidad').reset();
    document.getElementById('campo-hito').disabled = false;
    document.getElementById('campo-id-anclaje').readOnly = false;
    document.getElementById('campo-escala').value = '1.000';
    modalFormulario.show();
}

function abrirModalEditar(estEnc, munEnc, parEnc, idHito, idAnclaje) {
    if (!auth.tienePermiso('punto_anclaje', 'UPDATE')) return;
    const est = decodeURIComponent(estEnc);
    const mun = decodeURIComponent(munEnc);
    const par = decodeURIComponent(parEnc);
    const anc = listaAnclajes.find(a =>
        a.id.nombreEstado === est && a.id.nombreMunicipio === mun && a.id.nombreParroquia === par &&
        a.id.idHito === idHito && a.id.idAnclaje === idAnclaje
    );
    if (!anc) return;

    document.getElementById('modo-edicion').value = 'true';
    document.getElementById('modal-titulo').textContent = 'Editar Punto de Anclaje AR';

    document.getElementById('campo-hito').value = JSON.stringify({
        nombreEstado: est, nombreMunicipio: mun, nombreParroquia: par, idHito: idHito
    });
    document.getElementById('campo-hito').disabled = true;
    document.getElementById('campo-id-anclaje').value = idAnclaje;
    document.getElementById('campo-id-anclaje').readOnly = true;

    document.getElementById('campo-latitud').value = anc.latitudAnclaje;
    document.getElementById('campo-longitud').value = anc.longitudAnclaje;
    document.getElementById('campo-altitud').value = anc.altitudSuelo;
    document.getElementById('campo-azimut').value = anc.azimut;
    document.getElementById('campo-inclinacion').value = anc.inclinacion;
    document.getElementById('campo-rotacion').value = anc.rotacion;
    document.getElementById('campo-radio').value = anc.radioEfectividad;
    document.getElementById('campo-escala').value = anc.escalaVisualizacion;

    modalFormulario.show();
}

async function guardarRegistro(e) {
    e.preventDefault();
    ocultarAlerta();
    const esEdicion = document.getElementById('modo-edicion').value === 'true';
    const hitoVal = document.getElementById('campo-hito').value;
    if (!hitoVal) {
        mostrarAlerta('Debe seleccionar un hito asociado.', 'warning');
        return;
    }
    const hitoRef = JSON.parse(hitoVal);
    const idAnclaje = parseInt(document.getElementById('campo-id-anclaje').value, 10);
    const latitud = parseFloat(document.getElementById('campo-latitud').value);
    const longitud = parseFloat(document.getElementById('campo-longitud').value);
    const altitud = parseFloat(document.getElementById('campo-altitud').value);
    const azimut = parseFloat(document.getElementById('campo-azimut').value);
    const inclinacion = parseFloat(document.getElementById('campo-inclinacion').value);
    const rotacion = parseFloat(document.getElementById('campo-rotacion').value);
    const radio = parseFloat(document.getElementById('campo-radio').value);
    const escala = parseFloat(document.getElementById('campo-escala').value);

    if (isNaN(idAnclaje) || idAnclaje <= 0) {
        mostrarAlerta('El ID del anclaje debe ser mayor a 0.', 'warning');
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
    if (isNaN(altitud)) {
        mostrarAlerta('La altitud del suelo es obligatoria.', 'warning');
        return;
    }
    if (isNaN(azimut) || azimut < 0 || azimut >= 360) {
        mostrarAlerta('El azimut debe estar entre 0 y 359.99 grados.', 'warning');
        return;
    }
    if (isNaN(inclinacion) || inclinacion < -90 || inclinacion > 90) {
        mostrarAlerta('La inclinación debe estar entre -90 y 90 grados.', 'warning');
        return;
    }
    if (isNaN(rotacion) || rotacion < 0 || rotacion >= 360) {
        mostrarAlerta('La rotación debe estar entre 0 y 359.99 grados.', 'warning');
        return;
    }
    if (isNaN(radio) || radio <= 0) {
        mostrarAlerta('El radio de efectividad debe ser mayor a 0.', 'warning');
        return;
    }
    if (isNaN(escala) || escala <= 0) {
        mostrarAlerta('La escala de visualización debe ser mayor a 0.', 'warning');
        return;
    }

    const payload = {
        id: {
            nombreEstado: hitoRef.nombreEstado,
            nombreMunicipio: hitoRef.nombreMunicipio,
            nombreParroquia: hitoRef.nombreParroquia,
            idHito: hitoRef.idHito,
            idAnclaje: idAnclaje
        },
        latitudAnclaje: latitud,
        longitudAnclaje: longitud,
        altitudSuelo: altitud,
        azimut: azimut,
        inclinacion: inclinacion,
        rotacion: rotacion,
        radioEfectividad: radio,
        escalaVisualizacion: escala
    };

    try {
        if (esEdicion) {
            const url = `/anclajes/${encodeURIComponent(hitoRef.nombreEstado)}/${encodeURIComponent(hitoRef.nombreMunicipio)}/${encodeURIComponent(hitoRef.nombreParroquia)}/${hitoRef.idHito}/${idAnclaje}`;
            await api.put(url, payload);
        } else {
            await api.post('/anclajes', payload);
        }
        modalFormulario.hide();
        mostrarAlerta(`Punto de anclaje #${idAnclaje} guardado correctamente.`, 'success');
        await cargarTabla();
    } catch (error) {
        mostrarAlerta(error.message || 'No se pudo guardar el punto de anclaje AR.', 'danger');
    }
}

async function eliminarRegistro(estEnc, munEnc, parEnc, idHito, idAnclaje) {
    if (!confirm(`¿Eliminar el punto de anclaje AR #${idAnclaje}?`)) return;
    ocultarAlerta();
    try {
        await api.delete(`/anclajes/${estEnc}/${munEnc}/${parEnc}/${idHito}/${idAnclaje}`);
        mostrarAlerta(`Punto de anclaje #${idAnclaje} eliminado correctamente.`, 'success');
        await cargarTabla();
    } catch (error) {
        mostrarAlerta(error.message || 'Ocurrió un error al intentar eliminar el punto de anclaje AR.', 'danger');
    }
}