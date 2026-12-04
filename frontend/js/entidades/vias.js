const TABLA = 'via';
const ENDPOINT = '/vias';
const PLANTILLA_REPORTE = 'reporte-vias';

let registrosCache = [];
let modalBootstrap;

document.addEventListener('DOMContentLoaded', () => {
    modalBootstrap = new bootstrap.Modal(document.getElementById('modal-formulario'));
    cargarTabla();

    document.getElementById('btn-nuevo')?.addEventListener('click', abrirModalCrear);
    document.getElementById('btn-reporte')?.addEventListener('click', () => {
        api.generarReporte(PLANTILLA_REPORTE, registrosCache);
    });
    document.getElementById('form-entidad').addEventListener('submit', guardarRegistro);
});

async function cargarTabla() {
    try {
        registrosCache = await api.get(ENDPOINT);
        const tbody = document.getElementById('tabla-body');

        tbody.innerHTML = registrosCache.map(item => `
            <tr>
                <td>${item.idVia}</td>
                <td>${item.nombreVia}</td>
                <td>${item.tipoInfraestructura}</td>
                <td>${item.tipoDesnivel}</td>
                <td>${item.condicionTerreno}</td>
                <td>${(item.modosRecorrido || []).join(', ') || '-'}</td>
                <td><span class="badge bg-secondary">${item.estadoVia}</span></td>
                <td class="text-end">
                    <button class="btn btn-sm btn-outline-warning"
                            data-tabla="${TABLA}" data-accion="UPDATE"
                            onclick="abrirModalEditar(${item.idVia})">Editar</button>
                    <button class="btn btn-sm btn-outline-danger"
                            data-tabla="${TABLA}" data-accion="DELETE"
                            onclick="eliminarRegistro(${item.idVia})">Eliminar</button>
                </td>
            </tr>
        `).join('');

        auth.aplicarPermisosDOM(tbody);
    } catch (error) {
        console.error('Error cargando vías:', error);
    }
}

function toggleBloqueTramoInicial(mostrar) {
    const bloque = document.getElementById('bloque-tramo-inicial');
    bloque.style.display = mostrar ? 'block' : 'none';
    bloque.querySelectorAll('input').forEach(inp => {
        inp.disabled = !mostrar;
    });
}

function abrirModalCrear() {
    document.getElementById('form-entidad').reset();
    document.getElementById('campo-id').value = '';
    document.getElementById('modal-titulo').textContent = 'Nueva Vía (con Tramo Inicial)';
    toggleBloqueTramoInicial(true);
    modalBootstrap.show();
}

function abrirModalEditar(idVia) {
    const item = registrosCache.find(r => r.idVia === idVia);
    if (!item) return;

    document.getElementById('campo-id').value = item.idVia;
    document.getElementById('campo-nombre').value = item.nombreVia;
    document.getElementById('campo-estado').value = item.estadoVia;
    document.getElementById('campo-infraestructura').value = item.tipoInfraestructura;
    document.getElementById('campo-desnivel').value = item.tipoDesnivel;
    document.getElementById('campo-terreno').value = item.condicionTerreno;

    const modos = item.modosRecorrido || [];
    document.querySelectorAll('.chk-modo').forEach(chk => {
        chk.checked = modos.includes(chk.value);
    });

    document.getElementById('modal-titulo').textContent = `Editar Vía #${item.idVia}`;
    toggleBloqueTramoInicial(false);
    modalBootstrap.show();
}

async function guardarRegistro(e) {
    e.preventDefault();
    const id = document.getElementById('campo-id').value;
    const modosSeleccionados = Array.from(document.querySelectorAll('.chk-modo:checked')).map(c => c.value);

    const viaPayload = {
        nombreVia: document.getElementById('campo-nombre').value,
        tipoInfraestructura: document.getElementById('campo-infraestructura').value,
        tipoDesnivel: document.getElementById('campo-desnivel').value,
        condicionTerreno: document.getElementById('campo-terreno').value,
        estadoVia: document.getElementById('campo-estado').value,
        modosRecorrido: modosSeleccionados
    };

    try {
        if (id) {
            await api.put(`${ENDPOINT}/${id}`, viaPayload);
        } else {
            const crearViaRequest = {
                via: viaPayload,
                tramoInicial: {
                    id: { idTramo: 1 },
                    latitudInicio: parseFloat(document.getElementById('tramo-lat-ini').value),
                    longitudInicio: parseFloat(document.getElementById('tramo-lng-ini').value),
                    elevacionInicio: parseFloat(document.getElementById('tramo-elev-ini').value),
                    latitudFinal: parseFloat(document.getElementById('tramo-lat-fin').value),
                    longitudFinal: parseFloat(document.getElementById('tramo-lng-fin').value),
                    elevacionFinal: parseFloat(document.getElementById('tramo-elev-fin').value),
                    longitudMetros: parseFloat(document.getElementById('tramo-metros').value)
                }
            };
            await api.post(ENDPOINT, crearViaRequest);
        }
        modalBootstrap.hide();
        cargarTabla();
    } catch (error) {
        alert(error.message);
    }
}

async function eliminarRegistro(idVia) {
    if (!confirm('¿Eliminar esta vía y todos sus tramos asociados?')) return;
    try {
        await api.delete(`${ENDPOINT}/${idVia}`);
        cargarTabla();
    } catch (error) {
        alert(error.message);
    }
}