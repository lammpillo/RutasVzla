const TABLA = 'visitante';
const ENDPOINT = '/visitantes';

let registrosCache = [];
let modalBootstrap;

document.addEventListener('DOMContentLoaded', async () => {
    modalBootstrap = new bootstrap.Modal(document.getElementById('modal-formulario'));
    document.getElementById('btn-nuevo')?.addEventListener('click', abrirModalCrear);
    document.getElementById('form-entidad').addEventListener('submit', guardarRegistro);
    await cargarTabla();
});

async function cargarTabla() {
    try {
        registrosCache = await api.get(ENDPOINT) || [];
        const tbody = document.getElementById('tabla-body');

        tbody.innerHTML = registrosCache.map(v => {
            const tipoEnc = encodeURIComponent(v.tipoDoc);
            const numEnc = encodeURIComponent(v.numeroDoc);
            const p = v.perfil || {};
            return `
            <tr>
                <td class="text-nowrap"><span class="badge bg-secondary">${v.tipoDoc}</span> ${v.numeroDoc}</td>
                <td>${p.nombres || '-'}</td>
                <td>${p.apellidos || '-'}</td>
                <td>${p.paisOrigen || '-'}</td>
                <td>${p.idiomaNativo || '-'}</td>
                <td>${p.grupoSanguineo || '-'}</td>
                <td>${p.necesidadAccesibilidad || '-'}</td>
                <td>${p.telefonoEmergencia || '-'}</td>
                <td class="text-end text-nowrap">
                    <button class="btn btn-sm btn-outline-warning me-1" data-tabla="${TABLA}"
                            data-accion="UPDATE" onclick="abrirModalEditar('${tipoEnc}', '${numEnc}')">
                        Editar
                    </button>
                    <button class="btn btn-sm btn-outline-danger" data-tabla="${TABLA}"
                            data-accion="DELETE" onclick="eliminarRegistro('${tipoEnc}', '${numEnc}')">
                        Eliminar
                    </button>
                </td>
            </tr>`;
        }).join('');

        if (!registrosCache.length) {
            tbody.innerHTML = '<tr><td colspan="9" class="text-center text-muted">No hay visitantes registrados.</td></tr>';
        }
        auth.aplicarPermisosDOM(tbody);
    } catch (error) {
        console.error('Error cargando visitantes:', error);
    }
}

function abrirModalCrear() {
    document.getElementById('form-entidad').reset();
    document.getElementById('modal-titulo').textContent = 'Nuevo Visitante';
    document.getElementById('campo-tipo-doc').disabled = false;
    document.getElementById('campo-numero-doc').readOnly = false;
    document.getElementById('grupo-contrasena').classList.remove('d-none');
    document.getElementById('campo-contrasena').required = true;
    modalBootstrap.show();
}

function abrirModalEditar(tipoEnc, numEnc) {
    const tipoDoc = decodeURIComponent(tipoEnc);
    const numeroDoc = decodeURIComponent(numEnc);
    const item = registrosCache.find(v => v.tipoDoc === tipoDoc && v.numeroDoc === numeroDoc);
    if (!item) return;

    const p = item.perfil || {};
    document.getElementById('modal-titulo').textContent = `Editar Visitante ${numeroDoc}`;
    document.getElementById('campo-tipo-doc').value = item.tipoDoc;
    document.getElementById('campo-tipo-doc').disabled = true;
    document.getElementById('campo-numero-doc').value = item.numeroDoc;
    document.getElementById('campo-numero-doc').readOnly = true;
    document.getElementById('grupo-contrasena').classList.add('d-none');
    document.getElementById('campo-contrasena').required = false;
    document.getElementById('campo-contrasena').value = '';
    document.getElementById('campo-nombres').value = p.nombres || '';
    document.getElementById('campo-apellidos').value = p.apellidos || '';
    document.getElementById('campo-pais').value = p.paisOrigen || '';
    document.getElementById('campo-idioma').value = p.idiomaNativo || '';
    document.getElementById('campo-grupo-sanguineo').value = p.grupoSanguineo || '';
    document.getElementById('campo-telefono').value = p.telefonoEmergencia || '';
    document.getElementById('campo-accesibilidad').value = p.necesidadAccesibilidad || '';
    modalBootstrap.show();
}

async function guardarRegistro(e) {
    e.preventDefault();
    const esEdicion = document.getElementById('campo-numero-doc').readOnly;
    const tipoDoc = document.getElementById('campo-tipo-doc').value;
    const numeroDoc = document.getElementById('campo-numero-doc').value.trim();

    const perfil = {
        nombres: document.getElementById('campo-nombres').value.trim(),
        apellidos: document.getElementById('campo-apellidos').value.trim(),
        paisOrigen: document.getElementById('campo-pais').value.trim() || null,
        idiomaNativo: document.getElementById('campo-idioma').value.trim() || null,
        grupoSanguineo: document.getElementById('campo-grupo-sanguineo').value.trim() || null,
        necesidadAccesibilidad: document.getElementById('campo-accesibilidad').value.trim() || null,
        telefonoEmergencia: document.getElementById('campo-telefono').value.trim() || null
    };

    try {
        if (esEdicion) {
            await api.put(`${ENDPOINT}/${encodeURIComponent(tipoDoc)}/${encodeURIComponent(numeroDoc)}`, perfil);
        } else {
            await api.post(ENDPOINT, {
                tipoDoc, numeroDoc,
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

async function eliminarRegistro(tipoEnc, numEnc) {
    if (!confirm('¿Eliminar este visitante?')) return;
    try {
        await api.delete(`${ENDPOINT}/${tipoEnc}/${numEnc}`);
        await cargarTabla();
    } catch (error) {
        alert(error.message);
    }
}
