const TABLA = 'guia_baquiano';
const ENDPOINT = '/guias-baquianos';

let registrosCache = [];
let modalBootstrap;

document.addEventListener('DOMContentLoaded', async () => {
    modalBootstrap = new bootstrap.Modal(document.getElementById('modal-formulario'));
    document.getElementById('btn-nuevo')?.addEventListener('click', abrirModalCrear);
    document.getElementById('form-entidad').addEventListener('submit', guardarRegistro);
    await cargarTabla();
});

function separarLista(texto) {
    return texto.split(',').map(v => v.trim()).filter(Boolean);
}

async function cargarTabla() {
    try {
        registrosCache = await api.get(ENDPOINT) || [];
        const tbody = document.getElementById('tabla-body');

        tbody.innerHTML = registrosCache.map(g => {
            const rtnEnc = encodeURIComponent(g.numeroRtn);
            const licEnc = encodeURIComponent(g.codigoLicencia);
            const p = g.perfil || {};
            return `
            <tr>
                <td class="fw-semibold">${g.numeroRtn}</td>
                <td>${g.codigoLicencia}</td>
                <td>${p.acreditacionOficial || '-'}</td>
                <td>${p.aniosTrayectoria ?? '-'}</td>
                <td>${p.zonaGeografica || '-'}</td>
                <td>${p.tarifaHorarioServicio != null ? Number(p.tarifaHorarioServicio).toFixed(2) : '-'}</td>
                <td><small>${(p.idiomas || []).join(', ') || '-'}</small></td>
                <td><small>${(p.especialidades || []).join(', ') || '-'}</small></td>
                <td class="text-end text-nowrap">
                    <button class="btn btn-sm btn-outline-warning me-1" data-tabla="${TABLA}"
                            data-accion="UPDATE" onclick="abrirModalEditar('${rtnEnc}', '${licEnc}')">
                        Editar
                    </button>
                    <button class="btn btn-sm btn-outline-danger" data-tabla="${TABLA}"
                            data-accion="DELETE" onclick="eliminarRegistro('${rtnEnc}', '${licEnc}')">
                        Eliminar
                    </button>
                </td>
            </tr>`;
        }).join('');

        if (!registrosCache.length) {
            tbody.innerHTML = '<tr><td colspan="9" class="text-center text-muted">No hay guías registrados.</td></tr>';
        }
        auth.aplicarPermisosDOM(tbody);
    } catch (error) {
        console.error('Error cargando guías:', error);
    }
}

function abrirModalCrear() {
    document.getElementById('form-entidad').reset();
    document.getElementById('modal-titulo').textContent = 'Nuevo Guía Baquiano';
    document.getElementById('campo-rtn').readOnly = false;
    document.getElementById('campo-licencia').readOnly = false;
    document.getElementById('grupo-contrasena').classList.remove('d-none');
    document.getElementById('campo-contrasena').required = true;
    modalBootstrap.show();
}

function abrirModalEditar(rtnEnc, licEnc) {
    const numeroRtn = decodeURIComponent(rtnEnc);
    const codigoLicencia = decodeURIComponent(licEnc);
    const item = registrosCache.find(g =>
        g.numeroRtn === numeroRtn && g.codigoLicencia === codigoLicencia);
    if (!item) return;

    const p = item.perfil || {};
    document.getElementById('modal-titulo').textContent = `Editar Guía ${numeroRtn}`;
    document.getElementById('campo-rtn').value = item.numeroRtn;
    document.getElementById('campo-rtn').readOnly = true;
    document.getElementById('campo-licencia').value = item.codigoLicencia;
    document.getElementById('campo-licencia').readOnly = true;
    document.getElementById('grupo-contrasena').classList.add('d-none');
    document.getElementById('campo-contrasena').required = false;
    document.getElementById('campo-contrasena').value = '';
    document.getElementById('campo-acreditacion').value = p.acreditacionOficial || '';
    document.getElementById('campo-anios').value = p.aniosTrayectoria ?? '';
    document.getElementById('campo-zona').value = p.zonaGeografica || '';
    document.getElementById('campo-tarifa').value = p.tarifaHorarioServicio ?? '';
    document.getElementById('campo-idiomas').value = (p.idiomas || []).join(', ');
    document.getElementById('campo-especialidades').value = (p.especialidades || []).join(', ');
    modalBootstrap.show();
}

async function guardarRegistro(e) {
    e.preventDefault();
    const esEdicion = document.getElementById('campo-rtn').readOnly;
    const numeroRtn = document.getElementById('campo-rtn').value.trim();
    const codigoLicencia = document.getElementById('campo-licencia').value.trim();
    const tarifa = document.getElementById('campo-tarifa').value;

    const perfil = {
        acreditacionOficial: document.getElementById('campo-acreditacion').value.trim() || null,
        aniosTrayectoria: document.getElementById('campo-anios').value === ''
            ? null : Number(document.getElementById('campo-anios').value),
        zonaGeografica: document.getElementById('campo-zona').value.trim() || null,
        tarifaHorarioServicio: tarifa === '' ? null : Number(tarifa),
        idiomas: separarLista(document.getElementById('campo-idiomas').value),
        especialidades: separarLista(document.getElementById('campo-especialidades').value)
    };

    try {
        if (esEdicion) {
            await api.put(`${ENDPOINT}/${encodeURIComponent(numeroRtn)}/${encodeURIComponent(codigoLicencia)}`, perfil);
        } else {
            await api.post(ENDPOINT, {
                numeroRtn, codigoLicencia,
                contrasena: document.getElementById('campo-contrasena').value,
                perfil
            });
        }
        modalBootstrap.hide();
        await cargarTabla();
    } catch (error) {
        alert(error.message);
    }
}

async function eliminarRegistro(rtnEnc, licEnc) {
    if (!confirm('¿Eliminar este guía baquiano?')) return;
    try {
        await api.delete(`${ENDPOINT}/${rtnEnc}/${licEnc}`);
        await cargarTabla();
    } catch (error) {
        alert(error.message);
    }
}
