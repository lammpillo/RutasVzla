const PLANTILLA_REPORTE = 'reporte-categorias';
let modalFormulario;
let listaCategorias = [];

document.addEventListener('DOMContentLoaded', async () => {
    const modalEl = document.getElementById('modal-formulario');
    if (modalEl) modalFormulario = new bootstrap.Modal(modalEl);

    document.getElementById('btn-nuevo')?.addEventListener('click', abrirModalCrear);
    document.getElementById('form-entidad')?.addEventListener('submit', guardarRegistro);
    document.getElementById('btn-reporte')?.addEventListener('click', () => {
        api.generarReporte(PLANTILLA_REPORTE, listaCategorias);
    });

    await cargarTabla();
});

async function cargarTabla() {
    try {
        listaCategorias = await api.get('/categorias') || [];
    } catch (error) {
        mostrarAlerta(error.message || 'Error al cargar las categorías.', 'danger');
        listaCategorias = [];
    }
    const tbody = document.getElementById('tabla-body');
    const puedeEditar = auth.tienePermiso('categoria', 'UPDATE');
    const puedeEliminar = auth.tienePermiso('categoria', 'DELETE');
    const mostrarAcciones = puedeEditar || puedeEliminar;
    const thAcciones = tbody?.closest('table')?.querySelector('thead th:last-child');
    if (thAcciones && !mostrarAcciones) thAcciones.classList.add('d-none');

    tbody.innerHTML = listaCategorias.map(c => `
        <tr>
            <td class="fw-semibold">${c.nombreCategoria}</td>
            <td>${c.descripcion}</td>
            ${mostrarAcciones ? `<td class="text-end">
                <button class="btn btn-sm btn-outline-primary me-1" data-tabla="categoria" data-accion="UPDATE"
                    onclick="abrirModalEditar('${encodeURIComponent(c.nombreCategoria)}')">
                    Editar
                </button>
                <button class="btn btn-sm btn-outline-danger" data-tabla="categoria" data-accion="DELETE"
                    onclick="eliminarRegistro('${encodeURIComponent(c.nombreCategoria)}')">
                    Eliminar
                </button>
            </td>` : ''}
        </tr>
    `).join('');

    if (window.auth) auth.aplicarPermisosDOM(tbody);
}

function abrirModalCrear() {
    if (!auth.tienePermiso('categoria', 'INSERT')) return;
    document.getElementById('modo-edicion').value = 'false';
    document.getElementById('modal-titulo').textContent = 'Nueva Categoría';
    document.getElementById('form-entidad').reset();
    document.getElementById('campo-nombre').readOnly = false;
    modalFormulario.show();
}

function abrirModalEditar(nombreEncoded) {
    if (!auth.tienePermiso('categoria', 'UPDATE')) return;
    const nombre = decodeURIComponent(nombreEncoded);
    const cat = listaCategorias.find(c => c.nombreCategoria === nombre);
    if (!cat) return;

    document.getElementById('modo-edicion').value = 'true';
    document.getElementById('modal-titulo').textContent = 'Editar Categoría';
    document.getElementById('campo-nombre').value = cat.nombreCategoria;
    document.getElementById('campo-nombre').readOnly = true;
    document.getElementById('campo-descripcion').value = cat.descripcion;
    modalFormulario.show();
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

async function guardarRegistro(e) {
    e.preventDefault();
    ocultarAlerta();
    const esEdicion = document.getElementById('modo-edicion').value === 'true';
    const nombreCategoria = document.getElementById('campo-nombre').value.trim();
    const descripcion = document.getElementById('campo-descripcion').value.trim();

    try {
        if (esEdicion) {
            await api.put(`/categorias/${encodeURIComponent(nombreCategoria)}`, { nombreCategoria, descripcion });
        } else {
            await api.post('/categorias', { nombreCategoria, descripcion });
        }
        modalFormulario.hide();
        mostrarAlerta(`Categoría "${nombreCategoria}" guardada correctamente.`, 'success');
        await cargarTabla();
    } catch (error) {
        mostrarAlerta(error.message || 'No se pudo guardar la categoría.', 'danger');
    }
}

async function eliminarRegistro(nombreEncoded) {
    const nombre = decodeURIComponent(nombreEncoded);
    if (!confirm(`¿Eliminar la categoría "${nombre}"? No debe estar asignada a ningún hito.`)) return;

    ocultarAlerta();
    try {
        await api.delete(`/categorias/${nombreEncoded}`);
        mostrarAlerta(`Categoría "${nombre}" eliminada correctamente.`, 'success');
        await cargarTabla();
    } catch (error) {
        const detalle = (error.message || '').toLowerCase();
        const esRestriccionFK =
            detalle.includes('foreign key') ||
            detalle.includes('constraint') ||
            detalle.includes('violates') ||
            detalle.includes('integridad') ||
            detalle.includes('hito') ||
            detalle.includes('500') ||
            detalle.includes('409');

        if (esRestriccionFK) {
            mostrarAlerta(
                `No se puede eliminar la categoría "${nombre}" porque está asociada a uno o más hitos turísticos. Desasóciala de los hitos primero.`,
                'warning'
            );
        } else {
            mostrarAlerta(error.message || 'Ocurrió un error al intentar eliminar la categoría.', 'danger');
        }
    }
}