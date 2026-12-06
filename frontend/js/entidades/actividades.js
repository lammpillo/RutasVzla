const PLANTILLA_REPORTE = 'reporte-actividades';
let modalFormulario;
let listaActividades = [];
let listaHitos = [];

document.addEventListener('DOMContentLoaded', async () => {
    modalFormulario = new bootstrap.Modal(document.getElementById('modal-formulario'));

    document.getElementById('btn-nuevo').addEventListener('click', abrirModalCrear);
    document.getElementById('form-entidad').addEventListener('submit', guardarRegistro);
    document.getElementById('btn-reporte')?.addEventListener('click', () => {
        api.generarReporte(PLANTILLA_REPORTE, listaActividades);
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
    listaActividades = await api.get('/actividades') || [];
    const tbody = document.getElementById('tabla-body');

    tbody.innerHTML = listaActividades.map(a => {
        const hitoObj = listaHitos.find(h =>
            h.id.nombreEstado === a.nombreEstado &&
            h.id.nombreMunicipio === a.nombreMunicipio &&
            h.id.nombreParroquia === a.nombreParroquia &&
            h.id.idHito === a.idHito
        );
        const nombreHito = hitoObj ? hitoObj.nombreHito : `Hito #${a.idHito} (${a.nombreParroquia})`;

        return `
        <tr>
            <td>${a.idActividad}</td>
            <td class="fw-semibold">${a.nombre}</td>
            <td>${nombreHito}</td>
            <td class="text-nowrap">${a.fechaInicio} al ${a.fechaFin}</td>
            <td><small>${a.descripcion}</small></td>
            <td class="text-end text-nowrap">
                <button class="btn btn-sm btn-outline-primary me-1" data-tabla="actividad_cultural" data-accion="UPDATE"
                    onclick="abrirModalEditar(${a.idActividad})">
                    Editar
                </button>
                <button class="btn btn-sm btn-outline-danger" data-tabla="actividad_cultural" data-accion="DELETE"
                    onclick="eliminarRegistro(${a.idActividad})">
                    Eliminar
                </button>
            </td>
        </tr>`;
    }).join('');

    if (window.auth) auth.aplicarPermisosDOM(tbody);
}

function abrirModalCrear() {
    document.getElementById('campo-id').value = '';
    document.getElementById('modal-titulo').textContent = 'Nueva Actividad Cultural';
    document.getElementById('form-entidad').reset();
    modalFormulario.show();
}

function abrirModalEditar(id) {
    const act = listaActividades.find(a => a.idActividad === id);
    if (!act) return;

    document.getElementById('campo-id').value = act.idActividad;
    document.getElementById('modal-titulo').textContent = 'Editar Actividad Cultural';

    const valHito = JSON.stringify({
        nombreEstado: act.nombreEstado,
        nombreMunicipio: act.nombreMunicipio,
        nombreParroquia: act.nombreParroquia,
        idHito: act.idHito
    });
    document.getElementById('campo-hito').value = valHito;
    document.getElementById('campo-nombre').value = act.nombre;
    document.getElementById('campo-inicio').value = act.fechaInicio;
    document.getElementById('campo-fin').value = act.fechaFin;
    document.getElementById('campo-descripcion').value = act.descripcion;

    modalFormulario.show();
}

async function guardarRegistro(e) {
    e.preventDefault();
    const id = document.getElementById('campo-id').value;
    const hitoRef = JSON.parse(document.getElementById('campo-hito').value);

    const payload = {
        nombre: document.getElementById('campo-nombre').value.trim(),
        descripcion: document.getElementById('campo-descripcion').value.trim(),
        fechaInicio: document.getElementById('campo-inicio').value,
        fechaFin: document.getElementById('campo-fin').value,
        nombreEstado: hitoRef.nombreEstado,
        nombreMunicipio: hitoRef.nombreMunicipio,
        nombreParroquia: hitoRef.nombreParroquia,
        idHito: hitoRef.idHito
    };

    const res = id
        ? await api.put(`/actividades/${id}`, payload)
        : await api.post('/actividades', payload);

    if (res) {
        modalFormulario.hide();
        await cargarTabla();
    }
}

async function eliminarRegistro(id) {
    if (!confirm('¿Eliminar esta actividad cultural?')) return;
    const res = await api.delete(`/actividades/${id}`);
    if (res !== null) await cargarTabla();
}