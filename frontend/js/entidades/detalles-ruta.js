const TABLA = 'detalle_ruta_parada';
const ENDPOINT = '/detalles-ruta';
const PLANTILLA_REPORTE = 'reporte-detalles-ruta';

let registrosCache = [];
let rutasCache = [];
let hitosCache = [];
let modalBootstrap;

document.addEventListener('DOMContentLoaded', async () => {
    modalBootstrap = new bootstrap.Modal(document.getElementById('modal-formulario'));
    await Promise.all([cargarRutasSelect(), cargarHitosSelect(), cargarParadasSelect()]);
    await cargarTabla();

    document.getElementById('btn-nuevo')?.addEventListener('click', abrirModalCrear);
    document.getElementById('btn-reporte')?.addEventListener('click', () => {
        api.generarReporte(PLANTILLA_REPORTE, registrosCache);
    });
    document.getElementById('form-entidad').addEventListener('submit', guardarRegistro);
});

async function cargarRutasSelect() {
    try {
        rutasCache = await api.get('/rutas');
        const select = document.getElementById('campo-id-ruta');
        select.innerHTML = rutasCache.map(r =>
            `<option value="${r.idRuta}">${r.idRuta} - ${r.nombreRuta}</option>`
        ).join('');
    } catch (error) {
        console.error('Error cargando rutas:', error);
    }
}

async function cargarHitosSelect() {
    try {
        hitosCache = await api.get('/catalogos/hitos');
        const select = document.getElementById('campo-hito');
        select.innerHTML = hitosCache.map(h => {
            const clave = `${h.nombreEstado}|${h.nombreMunicipio}|${h.nombreParroquia}|${h.idHito}`;
            return `<option value="${clave}">${h.nombreHito} (${h.nombreEstado} - ${h.nombreMunicipio} - ${h.nombreParroquia})</option>`;
        }).join('');
    } catch (error) {
        console.error('Error cargando hitos:', error);
    }
}

async function cargarParadasSelect() {
    try {
        const paradas = await api.get('/paradas');
        const select = document.getElementById('campo-codigo-terminal');
        select.innerHTML = '<option value="">-- Sin parada de transporte --</option>' +
            paradas.map(p => `<option value="${p.codigoTerminal}">${p.codigoTerminal} - ${p.nombreDescriptivo}</option>`).join('');
    } catch (error) {
        console.error('Error cargando paradas:', error);
    }
}

async function cargarTabla() {
    try {
        registrosCache = await api.get(ENDPOINT);
        const tbody = document.getElementById('tabla-body');

        tbody.innerHTML = registrosCache.map(item => {
            const rutaInfo = rutasCache.find(r => r.idRuta === item.id.idRuta);
            const nombreRuta = rutaInfo ? `${item.id.idRuta} - ${rutaInfo.nombreRuta}` : `Ruta #${item.id.idRuta}`;

            const hitoInfo = hitosCache.find(h =>
                h.nombreEstado === item.nombreEstado &&
                h.nombreMunicipio === item.nombreMunicipio &&
                h.nombreParroquia === item.nombreParroquia &&
                h.idHito === item.idHito
            );
            const hitoTexto = hitoInfo
                ? `<strong>${hitoInfo.nombreHito}</strong> <small class="text-muted">(${item.nombreMunicipio} - ${item.nombreParroquia})</small>`
                : `Hito #${item.idHito} (${item.nombreEstado} / ${item.nombreMunicipio} / ${item.nombreParroquia})`;

            const paradaTexto = item.paradaTransporte
                ? `${item.codigoTerminal} (${item.paradaTransporte.nombreDescriptivo})`
                : (item.codigoTerminal || '<span class="text-muted">N/A</span>');

            return `
            <tr>
                <td>${nombreRuta}</td>
                <td><span class="badge bg-primary">${item.id.numeroSecuencia}</span></td>
                <td>${hitoTexto}</td>
                <td>${paradaTexto}</td>
                <td class="text-end">
                    <button class="btn btn-sm btn-outline-warning"
                            data-tabla="${TABLA}" data-accion="UPDATE"
                            onclick="abrirModalEditar(${item.id.idRuta}, ${item.id.numeroSecuencia})">Editar</button>
                    <button class="btn btn-sm btn-outline-danger"
                            data-tabla="${TABLA}" data-accion="DELETE"
                            onclick="eliminarRegistro(${item.id.idRuta}, ${item.id.numeroSecuencia})">Eliminar</button>
                </td>
            </tr>`;
        }).join('');

        auth.aplicarPermisosDOM(tbody);
    } catch (error) {
        console.error('Error cargando detalles de ruta:', error);
    }
}

function abrirModalCrear() {
    document.getElementById('form-entidad').reset();
    document.getElementById('modo-edicion').value = 'false';
    document.getElementById('campo-id-ruta').disabled = false;
    document.getElementById('campo-secuencia').disabled = false;
    document.getElementById('modal-titulo').textContent = 'Agregar Punto a Ruta';
    modalBootstrap.show();
}

function abrirModalEditar(idRuta, secuencia) {
    const item = registrosCache.find(r => r.id.idRuta === idRuta && r.id.numeroSecuencia === secuencia);
    if (!item) return;

    document.getElementById('modo-edicion').value = 'true';
    const selRuta = document.getElementById('campo-id-ruta');
    const inpSec = document.getElementById('campo-secuencia');
    selRuta.value = item.id.idRuta;
    inpSec.value = item.id.numeroSecuencia;
    selRuta.disabled = true;
    inpSec.disabled = true;

    const claveHito = `${item.nombreEstado}|${item.nombreMunicipio}|${item.nombreParroquia}|${item.idHito}`;
    document.getElementById('campo-hito').value = claveHito;
    document.getElementById('campo-codigo-terminal').value = item.codigoTerminal || '';

    document.getElementById('modal-titulo').textContent = `Editar Secuencia ${secuencia} (Ruta #${idRuta})`;
    modalBootstrap.show();
}

async function guardarRegistro(e) {
    e.preventDefault();
    const esEdicion = document.getElementById('modo-edicion').value === 'true';
    const idRuta = parseInt(document.getElementById('campo-id-ruta').value, 10);
    const numeroSecuencia = parseInt(document.getElementById('campo-secuencia').value, 10);
    const [nombreEstado, nombreMunicipio, nombreParroquia, idHitoStr] =
        document.getElementById('campo-hito').value.split('|');
    const codTerminal = document.getElementById('campo-codigo-terminal').value;

    const payload = {
        id: { idRuta, numeroSecuencia },
        nombreEstado,
        nombreMunicipio,
        nombreParroquia,
        idHito: parseInt(idHitoStr, 10),
        codigoTerminal: codTerminal === '' ? null : codTerminal
    };

    try {
        if (esEdicion) {
            await api.put(`${ENDPOINT}/${idRuta}/${numeroSecuencia}`, payload);
        } else {
            await api.post(ENDPOINT, payload);
        }
        modalBootstrap.hide();
        cargarTabla();
    } catch (error) {
        alert(error.message);
    }
}

async function eliminarRegistro(idRuta, secuencia) {
    if (!confirm(`¿Eliminar el punto #${secuencia} de la ruta ${idRuta}?`)) return;
    try {
        await api.delete(`${ENDPOINT}/${idRuta}/${secuencia}`);
        cargarTabla();
    } catch (error) {
        alert(error.message);
    }
}