const PLANTILLA_REPORTE = 'reporte-categorias';
let modalFormulario;
let listaCategorias = [];

document.addEventListener('DOMContentLoaded', async () => {
    modalFormulario = new bootstrap.Modal(document.getElementById('modal-formulario'));

    document.getElementById('btn-nuevo').addEventListener('click', abrirModalCrear);
    document.getElementById('form-entidad').addEventListener('submit', guardarRegistro);
    document.getElementById('btn-reporte')?.addEventListener('click', () => {
        api.generarReporte(PLANTILLA_REPORTE, listaCategorias);
    });

    await cargarTabla();
});

async function cargarTabla() {
    listaCategorias = await api.get('/categorias') || [];
    const tbody = document.getElementById('tabla-body');

    tbody.innerHTML = listaCategorias.map(c => `
        <tr>
            <td class="fw-semibold">${c.nombreCategoria}</td>
            <td>${c.descripcion}</td>
            <td class="text-end">
                <button class="btn btn-sm btn-outline-primary me-1" data-tabla="categoria" data-accion="UPDATE"
                    onclick="abrirModalEditar('${encodeURIComponent(c.nombreCategoria)}')">
                    Editar
                </button>
                <button class="btn btn-sm btn-outline-danger" data-tabla="categoria" data-accion="DELETE"
                    onclick="eliminarRegistro('${encodeURIComponent(c.nombreCategoria)}')">
                    Eliminar
                </button>
            </td>
        </tr>
    `).join('');

    if (window.auth) auth.aplicarPermisosDOM(tbody);
}

function abrirModalCrear() {
    document.getElementById('modo-edicion').value = 'false';
    document.getElementById('modal-titulo').textContent = 'Nueva Categoría';
    document.getElementById('form-entidad').reset();
    document.getElementById('campo-nombre').readOnly = false;
    modalFormulario.show();
}

function abrirModalEditar(nombreEncoded) {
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

async function guardarRegistro(e) {
    e.preventDefault();
    const esEdicion = document.getElementById('modo-edicion').value === 'true';
    const nombreCategoria = document.getElementById('campo-nombre').value.trim();
    const descripcion = document.getElementById('campo-descripcion').value.trim();

    let res;
    if (esEdicion) {
        res = await api.put(`/categorias/${encodeURIComponent(nombreCategoria)}`, { nombreCategoria, descripcion });
    } else {
        res = await api.post('/categorias', { nombreCategoria, descripcion });
    }

    if (res) {
        modalFormulario.hide();
        await cargarTabla();
    }
}

async function eliminarRegistro(nombreEncoded) {
    if (!confirm('¿Eliminar esta categoría? No debe estar asignada a ningún hito.')) return;
    const res = await api.delete(`/categorias/${nombreEncoded}`);
    if (res !== null) await cargarTabla();
}