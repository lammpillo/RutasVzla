const PLANTILLA_REPORTE = 'reporte-anclajes';
let modalFormulario;
let listaAnclajes = [];
let listaHitos = [];

document.addEventListener('DOMContentLoaded', async () => {
    modalFormulario = new bootstrap.Modal(document.getElementById('modal-formulario'));

    document.getElementById('btn-nuevo').addEventListener('click', abrirModalCrear);
    document.getElementById('form-entidad').addEventListener('submit', guardarRegistro);
    document.getElementById('btn-reporte')?.addEventListener('click', () => {
        api.generarReporte(PLANTILLA_REPORTE, listaAnclajes);
    });

    await cargarHitosSelect();
    await cargarTabla();
});

async function cargarHitosSelect() {
    listaHitos = await api.get('/hitos') || [];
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
    listaAnclajes = await api.get('/anclajes') || [];
    const tbody = document.getElementById('tabla-body');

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
            <td class="text-end text-nowrap">
                <button class="btn btn-sm btn-outline-primary me-1" data-tabla="punto_anclaje" data-accion="UPDATE"
                    onclick="abrirModalEditar(${keyArgs})">
                    Editar
                </button>
                <button class="btn btn-sm btn-outline-danger" data-tabla="punto_anclaje" data-accion="DELETE"
                    onclick="eliminarRegistro(${keyArgs})">
                    Eliminar
                </button>
            </td>
        </tr>`;
    }).join('');

    if (window.auth) auth.aplicarPermisosDOM(tbody);
}

function abrirModalCrear() {
    document.getElementById('modo-edicion').value = 'false';
    document.getElementById('modal-titulo').textContent = 'Nuevo Punto de Anclaje AR';
    document.getElementById('form-entidad').reset();
    document.getElementById('campo-hito').disabled = false;
    document.getElementById('campo-id-anclaje').readOnly = false;
    document.getElementById('campo-escala').value = '1.000';
    modalFormulario.show();
}

function abrirModalEditar(estEnc, munEnc, parEnc, idHito, idAnclaje) {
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
    const esEdicion = document.getElementById('modo-edicion').value === 'true';
    const hitoRef = JSON.parse(document.getElementById('campo-hito').value);
    const idAnclaje = parseInt(document.getElementById('campo-id-anclaje').value, 10);

    const payload = {
        id: {
            nombreEstado: hitoRef.nombreEstado,
            nombreMunicipio: hitoRef.nombreMunicipio,
            nombreParroquia: hitoRef.nombreParroquia,
            idHito: hitoRef.idHito,
            idAnclaje: idAnclaje
        },
        latitudAnclaje: parseFloat(document.getElementById('campo-latitud').value),
        longitudAnclaje: parseFloat(document.getElementById('campo-longitud').value),
        altitudSuelo: parseFloat(document.getElementById('campo-altitud').value),
        azimut: parseFloat(document.getElementById('campo-azimut').value),
        inclinacion: parseFloat(document.getElementById('campo-inclinacion').value),
        rotacion: parseFloat(document.getElementById('campo-rotacion').value),
        radioEfectividad: parseFloat(document.getElementById('campo-radio').value),
        escalaVisualizacion: parseFloat(document.getElementById('campo-escala').value)
    };

    let res;
    if (esEdicion) {
        const url = `/anclajes/${encodeURIComponent(hitoRef.nombreEstado)}/${encodeURIComponent(hitoRef.nombreMunicipio)}/${encodeURIComponent(hitoRef.nombreParroquia)}/${hitoRef.idHito}/${idAnclaje}`;
        res = await api.put(url, payload);
    } else {
        res = await api.post('/anclajes', payload);
    }

    if (res) {
        modalFormulario.hide();
        await cargarTabla();
    }
}

async function eliminarRegistro(estEnc, munEnc, parEnc, idHito, idAnclaje) {
    if (!confirm('¿Eliminar este punto de anclaje AR?')) return;
    const res = await api.delete(`/anclajes/${estEnc}/${munEnc}/${parEnc}/${idHito}/${idAnclaje}`);
    if (res !== null) await cargarTabla();
}