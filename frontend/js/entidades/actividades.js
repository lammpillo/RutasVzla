const PLANTILLA_REPORTE = 'reporte-actividades';
let modalFormulario;
let listaActividades = [];
let listaHitos = [];

document.addEventListener('DOMContentLoaded', async () => {
    const modalEl = document.getElementById('modal-formulario');
    if (modalEl) modalFormulario = new bootstrap.Modal(modalEl);

    document.getElementById('btn-nuevo')?.addEventListener('click', abrirModalCrear);
    document.getElementById('form-entidad')?.addEventListener('submit', guardarRegistro);
    document.getElementById('btn-reporte')?.addEventListener('click', () => {
        api.generarReporte(PLANTILLA_REPORTE, listaActividades);
    });

    // AGREGAR ESTE BLOQUE:
    const inputInicio = document.getElementById('campo-inicio');
    const inputFin = document.getElementById('campo-fin');
    if (inputInicio && inputFin) {
        inputInicio.addEventListener('change', () => {
            inputFin.min = inputInicio.value;
            if (inputFin.value && inputFin.value < inputInicio.value) {
                inputFin.value = '';
            }
        });
    }

    await cargarHitosSelect();
    await cargarTabla();
});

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

async function cargarHitosSelect() {
    try {
        listaHitos = await api.get('/hitos') || [];
    } catch (error) {
        mostrarAlerta(error.message || 'Error al cargar la lista de hitos.', 'danger');
        listaHitos = [];
    }
    const sel = document.getElementById('campo-hito');
    if (!sel) return;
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
    try {
        listaActividades = await api.get('/actividades') || [];
    } catch (error) {
        mostrarAlerta(error.message || 'Error al cargar las actividades culturales.', 'danger');
        listaActividades = [];
    }
    const tbody = document.getElementById('tabla-body');
    const mostrarAcciones = auth.tienePermiso('actividad_cultural', 'UPDATE') || auth.tienePermiso('actividad_cultural', 'DELETE');
    const thAcciones = tbody?.closest('table')?.querySelector('thead th:last-child');
    if (thAcciones && !mostrarAcciones) thAcciones.classList.add('d-none');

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
            ${mostrarAcciones ? `<td class="text-end text-nowrap">
                <button class="btn btn-sm btn-outline-primary me-1" data-tabla="actividad_cultural" data-accion="UPDATE"
                    onclick="abrirModalEditar(${a.idActividad})">
                    Editar
                </button>
                <button class="btn btn-sm btn-outline-danger" data-tabla="actividad_cultural" data-accion="DELETE"
                    onclick="eliminarRegistro(${a.idActividad})">
                    Eliminar
                </button>
            </td>` : ''}
        </tr>`;
    }).join('');

    if (window.auth) auth.aplicarPermisosDOM(tbody);
}

function abrirModalCrear() {
    if (!auth.tienePermiso('actividad_cultural', 'INSERT')) return;
    if (listaHitos.length === 0) {
        mostrarAlerta('Debe registrar al menos un hito turístico antes de crear una actividad cultural.', 'warning');
        return;
    }
    document.getElementById('campo-id').value = '';
    document.getElementById('modal-titulo').textContent = 'Nueva Actividad Cultural';
    document.getElementById('form-entidad').reset();
    document.getElementById('campo-fin').removeAttribute('min');
    modalFormulario.show();
}

function abrirModalEditar(id) {
    if (!auth.tienePermiso('actividad_cultural', 'UPDATE')) return;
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
    document.getElementById('campo-fin').min = act.fechaInicio;
    document.getElementById('campo-descripcion').value = act.descripcion;

    modalFormulario.show();
}

async function guardarRegistro(e) {
    e.preventDefault();
    ocultarAlerta();
    const fechaInicio = document.getElementById('campo-inicio').value;
    const fechaFin = document.getElementById('campo-fin').value;

    if (fechaInicio && fechaFin && fechaFin < fechaInicio) {
        mostrarAlerta('La fecha de fin debe ser igual o posterior a la fecha de inicio.', 'warning');
        document.getElementById('campo-fin').focus();
        return;
    }

    const id = document.getElementById('campo-id').value;
    const hitoVal = document.getElementById('campo-hito').value;
    if (!hitoVal) {
        mostrarAlerta('Debe seleccionar un hito turístico sede.', 'warning');
        return;
    }
    const hitoRef = JSON.parse(hitoVal);

    const payload = {
        nombre: document.getElementById('campo-nombre').value.trim(),
        descripcion: document.getElementById('campo-descripcion').value.trim(),
        fechaInicio: fechaInicio,
        fechaFin: fechaFin,
        nombreEstado: hitoRef.nombreEstado,
        nombreMunicipio: hitoRef.nombreMunicipio,
        nombreParroquia: hitoRef.nombreParroquia,
        idHito: hitoRef.idHito
    };

    try {
        if (id) {
            await api.put(`/actividades/${id}`, payload);
        } else {
            await api.post('/actividades', payload);
        }
        modalFormulario.hide();
        mostrarAlerta(`Actividad "${payload.nombre}" guardada correctamente.`, 'success');
        await cargarTabla();
    } catch (error) {
        mostrarAlerta(error.message || 'No se pudo guardar la actividad cultural.', 'danger');
    }
}

async function eliminarRegistro(id) {
    if (!confirm(`¿Eliminar la actividad cultural #${id}?`)) return;
    ocultarAlerta();
    try {
        await api.delete(`/actividades/${id}`);
        mostrarAlerta(`Actividad cultural #${id} eliminada correctamente.`, 'success');
        await cargarTabla();
    } catch (error) {
        mostrarAlerta(error.message || 'Ocurrió un error al intentar eliminar la actividad cultural.', 'danger');
    }
}