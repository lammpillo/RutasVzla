const TABLA = 'productos';
const ENDPOINT = '/productos';
const PLANTILLA_REPORTE = 'reporte-productos'; // Nombre de plantilla en jsreport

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
                <td>${item.id}</td>
                <td>${item.nombre}</td>
                <td>$${Number(item.precio).toFixed(2)}</td>
                <td>${item.stock}</td>
                <td class="text-end">
                    <button class="btn btn-sm btn-outline-warning" 
                            data-tabla="${TABLA}" data-accion="UPDATE"
                            onclick="abrirModalEditar(${item.id})">Editar</button>
                    <button class="btn btn-sm btn-outline-danger" 
                            data-tabla="${TABLA}" data-accion="DELETE"
                            onclick="eliminarRegistro(${item.id})">Eliminar</button>
                </td>
            </tr>
        `).join('');

        // Reaplicar permisos de PostgreSQL sobre los botones recién creados en la tabla
        auth.aplicarPermisosDOM(tbody);
    } catch (error) {
        console.error('Error cargando datos:', error);
    }
}

function abrirModalCrear() {
    document.getElementById('form-entidad').reset();
    document.getElementById('campo-id').value = '';
    document.getElementById('modal-titulo').textContent = 'Nuevo Producto';
    modalBootstrap.show();
}

function abrirModalEditar(id) {
    const item = registrosCache.find(r => r.id === id);
    if (!item) return;

    document.getElementById('campo-id').value = item.id;
    document.getElementById('campo-nombre').value = item.nombre;
    document.getElementById('campo-precio').value = item.precio;
    document.getElementById('campo-stock').value = item.stock;
    document.getElementById('modal-titulo').textContent = 'Editar Producto';
    modalBootstrap.show();
}

async function guardarRegistro(e) {
    e.preventDefault();
    const id = document.getElementById('campo-id').value;
    const payload = {
        nombre: document.getElementById('campo-nombre').value,
        precio: parseFloat(document.getElementById('campo-precio').value),
        stock: parseInt(document.getElementById('campo-stock').value, 10)
    };

    try {
        if (id) {
            await api.put(`${ENDPOINT}/${id}`, payload);
        } else {
            await api.post(ENDPOINT, payload);
        }
        modalBootstrap.hide();
        cargarTabla();
    } catch (error) {
        console.error('Error al guardar:', error);
    }
}

async function eliminarRegistro(id) {
    if (!confirm('¿Estás seguro de eliminar este registro?')) return;
    try {
        await api.delete(`${ENDPOINT}/${id}`);
        cargarTabla();
    } catch (error) {
        console.error('Error al eliminar:', error);
    }
}