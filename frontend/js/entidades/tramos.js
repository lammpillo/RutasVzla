const TABLA = 'tramo';
const ENDPOINT = '/tramos';
const PLANTILLA_REPORTE = 'reporte-tramos';

let registrosCache = [];
let viasCache = [];
let modalBootstrap;

document.addEventListener('DOMContentLoaded', async () => {
    modalBootstrap = new bootstrap.Modal(document.getElementById('modal-formulario'));
    await cargarViasSelect();
    await cargarTabla();

    document.getElementById('btn-nuevo')?.addEventListener('click', abrirModalCrear);
    document.getElementById('btn-reporte')?.addEventListener('click', () => {
        api.generarReporte(PLANTILLA_REPORTE, registrosCache);
    });
    document.getElementById('form-entidad').addEventListener('submit', guardarRegistro);
});

async function cargarViasSelect() {
    try {
        viasCache = await api.get('/vias');
        const select = document.getElementById('campo-id-via');
        select.innerHTML = viasCache.map(v =>
            `<option value="${v.idVia}">${v.idVia} - ${v.nombreVia}</option>`
        ).join('');
    } catch (error) {
        console.error('Error cargando vías:', error);
    }
}

async function cargarTabla() {
    try {
        registrosCache = await api.get(ENDPOINT);
        const tbody = document.getElementById('tabla-body');

        tbody.innerHTML = registrosCache.map(item => {
            const viaInfo = viasCache.find(v => v.idVia === item.id.idVia);
            const nombreVia = viaInfo ? `${item.id.idVia} - ${viaInfo.nombreVia}` : `Vía #${item.id.idVia}`;
            return `
            <tr>
                <td>${nombreVia}</td>
                <td>${item.id.idTramo}</td>
                <td>${item.latitudInicio}, ${item.longitudInicio} (${item.elevacionInicio}m)</td>
                <td>${item.latitudFinal}, ${item.longitudFinal} (${item.elevacionFinal}m)</td>
                <td>${item.longitudMetros} m</td>
                <td class="text-end">
                    <button class="btn btn-sm btn-outline-warning"
                            data-tabla="${TABLA}" data-accion="UPDATE"
                            onclick="abrirModalEditar(${item.id.idVia}, ${item.id.idTramo})">Editar</button>
                    <button class="btn btn-sm btn-outline-danger"
                            data-tabla="${TABLA}" data-accion="DELETE"
                            onclick="eliminarRegistro(${item.id.idVia}, ${item.id.idTramo})">Eliminar</button>
                </td>
            </tr>`;
        }).join('');

        auth.aplicarPermisosDOM(tbody);
    } catch (error) {
        console.error('Error cargando tramos:', error);
    }
}

function abrirModalCrear() {
    document.getElementById('form-entidad').reset();
    document.getElementById('modo-edicion').value = 'false';
    document.getElementById('campo-id-via').disabled = false;
    document.getElementById('campo-id-tramo').disabled = false;
    document.getElementById('modal-titulo').textContent = 'Nuevo Tramo';
    modalBootstrap.show();
}

function abrirModalEditar(idVia, idTramo) {
    const item = registrosCache.find(r => r.id.idVia === idVia && r.id.idTramo === idTramo);
    if (!item) return;

    document.getElementById('modo-edicion').value = 'true';
    const selVia = document.getElementById('campo-id-via');
    const inpTramo = document.getElementById('campo-id-tramo');
    selVia.value = item.id.idVia;
    inpTramo.value = item.id.idTramo;
    selVia.disabled = true;
    inpTramo.disabled = true;

    document.getElementById('campo-lat-ini').value = item.latitudInicio;
    document.getElementById('campo-lng-ini').value = item.longitudInicio;
    document.getElementById('campo-elev-ini').value = item.elevacionInicio;
    document.getElementById('campo-lat-fin').value = item.latitudFinal;
    document.getElementById('campo-lng-fin').value = item.longitudFinal;
    document.getElementById('campo-elev-fin').value = item.elevacionFinal;
    document.getElementById('campo-metros').value = item.longitudMetros;

    document.getElementById('modal-titulo').textContent = `Editar Tramo ${idVia}-${idTramo}`;
    modalBootstrap.show();
}

async function guardarRegistro(e) {
    e.preventDefault();
    const esEdicion = document.getElementById('modo-edicion').value === 'true';
    const idVia = parseInt(document.getElementById('campo-id-via').value, 10);
    const idTramo = parseInt(document.getElementById('campo-id-tramo').value, 10);

    const payload = {
        id: { idVia, idTramo },
        latitudInicio: parseFloat(document.getElementById('campo-lat-ini').value),
        longitudInicio: parseFloat(document.getElementById('campo-lng-ini').value),
        elevacionInicio: parseFloat(document.getElementById('campo-elev-ini').value),
        latitudFinal: parseFloat(document.getElementById('campo-lat-fin').value),
        longitudFinal: parseFloat(document.getElementById('campo-lng-fin').value),
        elevacionFinal: parseFloat(document.getElementById('campo-elev-fin').value),
        longitudMetros: parseFloat(document.getElementById('campo-metros').value)
    };

    try {
        if (esEdicion) {
            await api.put(`${ENDPOINT}/${idVia}/${idTramo}`, payload);
        } else {
            await api.post(ENDPOINT, payload);
        }
        modalBootstrap.hide();
        cargarTabla();
    } catch (error) {
        alert(error.message);
    }
}

async function eliminarRegistro(idVia, idTramo) {
    if (!confirm(`¿Eliminar el tramo ${idTramo} de la vía ${idVia}?`)) return;
    try {
        await api.delete(`${ENDPOINT}/${idVia}/${idTramo}`);
        cargarTabla();
    } catch (error) {
        alert(error.message);
    }
}