const TABLA = 'ruta_turistica';
const ENDPOINT = '/rutas';
const PLANTILLA_REPORTE = 'reporte-rutas';

let registrosCache = [];
let modalBootstrap;

document.addEventListener('DOMContentLoaded', async () => {
    modalBootstrap = new bootstrap.Modal(document.getElementById('modal-formulario'));
    await cargarParadasSelect();
    await cargarTabla();

    document.getElementById('btn-nuevo')?.addEventListener('click', abrirModalCrear);
    document.getElementById('btn-reporte')?.addEventListener('click', () => {
        api.generarReporte(PLANTILLA_REPORTE, registrosCache);
    });
    document.getElementById('form-entidad').addEventListener('submit', guardarRegistro);
});

async function cargarParadasSelect() {
    try {
        const paradas = await api.get('/paradas');
        const select = document.getElementById('det-codigo-terminal');
        select.innerHTML = '<option value="">-- Ninguna parada asociada --</option>' +
            paradas.map(p => `<option value="${p.codigoTerminal}">${p.codigoTerminal} - ${p.nombreDescriptivo}</option>`).join('');
    } catch (error) {
        console.error('Error cargando paradas:', error);
    }
}

async function cargarTabla() {
    try {
        registrosCache = await api.get(ENDPOINT);
        const tbody = document.getElementById('tabla-body');

        tbody.innerHTML = registrosCache.map(item => `
            <tr>
                <td>${item.idRuta}</td>
                <td>${item.nombreRuta}</td>
                <td>${item.tipoRuta}</td>
                <td>${item.nombreEstadoOrigen} / ${item.nombreMunicipioOrigen}</td>
                <td>${item.nivelDificultad}</td>
                <td>${item.mejorHorarioInicio}</td>
                <td>${item.duracionEstimada} min</td>
                <td class="text-end">
                    <button class="btn btn-sm btn-outline-warning"
                            data-tabla="${TABLA}" data-accion="UPDATE"
                            onclick="abrirModalEditar(${item.idRuta})">Editar</button>
                    <button class="btn btn-sm btn-outline-danger"
                            data-tabla="${TABLA}" data-accion="DELETE"
                            onclick="eliminarRegistro(${item.idRuta})">Eliminar</button>
                </td>
            </tr>
        `).join('');

        auth.aplicarPermisosDOM(tbody);
    } catch (error) {
        console.error('Error cargando rutas:', error);
    }
}

function toggleBloqueDetalleInicial(mostrar) {
    const bloque = document.getElementById('bloque-detalle-inicial');
    bloque.style.display = mostrar ? 'block' : 'none';
    bloque.querySelectorAll('input, select').forEach(el => {
        el.disabled = !mostrar;
    });
}

function abrirModalCrear() {
    document.getElementById('form-entidad').reset();
    document.getElementById('campo-id').value = '';
    document.getElementById('modal-titulo').textContent = 'Nueva Ruta Turística';
    toggleBloqueDetalleInicial(true);
    modalBootstrap.show();
}

function abrirModalEditar(idRuta) {
    const item = registrosCache.find(r => r.idRuta === idRuta);
    if (!item) return;

    document.getElementById('campo-id').value = item.idRuta;
    document.getElementById('campo-nombre').value = item.nombreRuta;
    document.getElementById('campo-tipo').value = item.tipoRuta;
    document.getElementById('campo-estado').value = item.nombreEstadoOrigen;
    document.getElementById('campo-municipio').value = item.nombreMunicipioOrigen;
    document.getElementById('campo-dificultad').value = item.nivelDificultad;
    document.getElementById('campo-horario').value = item.mejorHorarioInicio;
    document.getElementById('campo-duracion').value = item.duracionEstimada;

    document.getElementById('modal-titulo').textContent = `Editar Ruta #${item.idRuta}`;
    toggleBloqueDetalleInicial(false);
    modalBootstrap.show();
}

async function guardarRegistro(e) {
    e.preventDefault();
    const id = document.getElementById('campo-id').value;

    const rutaPayload = {
        nombreRuta: document.getElementById('campo-nombre').value,
        tipoRuta: document.getElementById('campo-tipo').value,
        nombreEstadoOrigen: document.getElementById('campo-estado').value,
        nombreMunicipioOrigen: document.getElementById('campo-municipio').value,
        nivelDificultad: document.getElementById('campo-dificultad').value,
        mejorHorarioInicio: document.getElementById('campo-horario').value,
        duracionEstimada: parseInt(document.getElementById('campo-duracion').value, 10)
    };

    try {
        if (id) {
            await api.put(`${ENDPOINT}/${id}`, rutaPayload);
        } else {
            const codTerminal = document.getElementById('det-codigo-terminal').value;
            const crearRutaRequest = {
                ruta: rutaPayload,
                detalleInicial: {
                    id: { numeroSecuencia: 1 },
                    idHito: parseInt(document.getElementById('det-id-hito').value, 10),
                    codigoTerminal: codTerminal === '' ? null : codTerminal
                }
            };
            await api.post(ENDPOINT, crearRutaRequest);
        }
        modalBootstrap.hide();
        cargarTabla();
    } catch (error) {
        alert(error.message);
    }
}

async function eliminarRegistro(idRuta) {
    if (!confirm(`¿Eliminar la ruta turística #${idRuta}?`)) return;
    try {
        await api.delete(`${ENDPOINT}/${idRuta}`);
        cargarTabla();
    } catch (error) {
        alert(error.message);
    }
}