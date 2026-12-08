let modalEstado, modalMunicipio, modalParroquia;
let listaEstados = [];
let listaMunicipios = [];

document.addEventListener('DOMContentLoaded', async () => {
    modalEstado = new bootstrap.Modal(document.getElementById('modal-estado'));
    modalMunicipio = new bootstrap.Modal(document.getElementById('modal-municipio'));
    modalParroquia = new bootstrap.Modal(document.getElementById('modal-parroquia'));

    document.getElementById('form-estado').addEventListener('submit', guardarEstado);
    document.getElementById('form-municipio').addEventListener('submit', guardarMunicipio);
    document.getElementById('form-parroquia').addEventListener('submit', guardarParroquia);

    // Cascada Estado -> Municipio en modal de Parroquia
    document.getElementById('par-estado').addEventListener('change', (e) => {
        filtrarMunicipiosSelect(e.target.value);
    });

    await cargarTodo();
});

async function cargarTodo() {
    try {
        await cargarEstados();
        await cargarMunicipios();
        await cargarParroquias();
    } catch (error) {
        mostrarAlerta(error.message || 'Error al cargar la división territorial.', 'danger');
    }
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

function esErrorRestriccionFK(error) {
    const detalle = (error?.message || '').toLowerCase();
    return detalle.includes('foreign key') ||
        detalle.includes('constraint') ||
        detalle.includes('violates') ||
        detalle.includes('integridad') ||
        detalle.includes('referencia') ||
        detalle.includes('409');
}

function ocultarColumnaAccionesSiSoloLectura(tbody, tabla) {
    const puedeEditar = auth.tienePermiso(tabla, 'UPDATE');
    const puedeEliminar = auth.tienePermiso(tabla, 'DELETE');
    const thAcciones = tbody?.closest('table')?.querySelector('thead th:last-child');
    if (thAcciones && !puedeEditar && !puedeEliminar) {
        thAcciones.classList.add('d-none');
    }
    return puedeEditar || puedeEliminar;
}

// ================= ESTADOS =================
async function cargarEstados() {
    listaEstados = await api.get('/estados') || [];
    const tbody = document.getElementById('tabla-estados');
    const mostrarAcciones = ocultarColumnaAccionesSiSoloLectura(tbody, 'estado');
    tbody.innerHTML = listaEstados.map(e => `
        <tr>
            <td class="fw-semibold">${e.nombreEstado}</td>
            ${mostrarAcciones ? `<td class="text-end">
                <button class="btn btn-sm btn-outline-danger" data-tabla="estado" data-accion="DELETE"
                    onclick="eliminarEstado('${encodeURIComponent(e.nombreEstado)}')">
                    Eliminar
                </button>
            </td>` : ''}
        </tr>
    `).join('');
    if (window.auth) auth.aplicarPermisosDOM(tbody);
}

function abrirModalEstado() {
    if (!auth.tienePermiso('estado', 'INSERT')) return;
    document.getElementById('form-estado').reset();
    modalEstado.show();
}

async function guardarEstado(e) {
    e.preventDefault();
    ocultarAlerta();
    const nombreEstado = document.getElementById('est-nombre').value.trim();
    if (!nombreEstado) {
        mostrarAlerta('El nombre del estado es obligatorio.', 'warning');
        return;
    }
    try {
        await api.post('/estados', { nombreEstado });
        modalEstado.hide();
        mostrarAlerta(`Estado "${nombreEstado}" creado correctamente.`, 'success');
        await cargarTodo();
    } catch (error) {
        mostrarAlerta(error.message || 'No se pudo guardar el estado.', 'danger');
    }
}

async function eliminarEstado(nombreEncoded) {
    const nombre = decodeURIComponent(nombreEncoded);
    if (!confirm(`¿Eliminar el estado "${nombre}"? No debe tener municipios asociados.`)) return;
    ocultarAlerta();
    try {
        await api.delete(`/estados/${nombreEncoded}`);
        mostrarAlerta(`Estado "${nombre}" eliminado correctamente.`, 'success');
        await cargarTodo();
    } catch (error) {
        if (esErrorRestriccionFK(error)) {
            mostrarAlerta(
                `No se puede eliminar el estado "${nombre}" porque tiene municipios asociados. Elimine sus municipios primero.`,
                'warning'
            );
        } else {
            mostrarAlerta(error.message || 'Ocurrió un error al intentar eliminar el estado.', 'danger');
        }
    }
}

// ================= MUNICIPIOS =================
async function cargarMunicipios() {
    listaMunicipios = await api.get('/municipios') || [];
    const tbody = document.getElementById('tabla-municipios');
    const mostrarAcciones = ocultarColumnaAccionesSiSoloLectura(tbody, 'municipio');
    tbody.innerHTML = listaMunicipios.map(m => `
        <tr>
            <td>${m.id.nombreEstado}</td>
            <td class="fw-semibold">${m.id.nombreMunicipio}</td>
            ${mostrarAcciones ? `<td class="text-end">
                <button class="btn btn-sm btn-outline-danger" data-tabla="municipio" data-accion="DELETE"
                    onclick="eliminarMunicipio('${encodeURIComponent(m.id.nombreEstado)}', '${encodeURIComponent(m.id.nombreMunicipio)}')">
                    Eliminar
                </button>
            </td>` : ''}
        </tr>
    `).join('');
    if (window.auth) auth.aplicarPermisosDOM(tbody);
}

function abrirModalMunicipio() {
    if (!auth.tienePermiso('municipio', 'INSERT')) return;
    if (listaEstados.length === 0) {
        mostrarAlerta('Debe registrar al menos un estado antes de crear un municipio.', 'warning');
        return;
    }
    document.getElementById('form-municipio').reset();
    const sel = document.getElementById('mun-estado');
    sel.innerHTML = listaEstados.map(e => `<option value="${e.nombreEstado}">${e.nombreEstado}</option>`).join('');
    modalMunicipio.show();
}

async function guardarMunicipio(e) {
    e.preventDefault();
    ocultarAlerta();
    const nombreEstado = document.getElementById('mun-estado').value;
    const nombreMunicipio = document.getElementById('mun-nombre').value.trim();
    if (!nombreEstado || !nombreMunicipio) {
        mostrarAlerta('El estado y el nombre del municipio son obligatorios.', 'warning');
        return;
    }
    try {
        await api.post('/municipios', {
            id: { nombreEstado, nombreMunicipio }
        });
        modalMunicipio.hide();
        mostrarAlerta(`Municipio "${nombreMunicipio}" (${nombreEstado}) creado correctamente.`, 'success');
        await cargarTodo();
    } catch (error) {
        mostrarAlerta(error.message || 'No se pudo guardar el municipio.', 'danger');
    }
}

async function eliminarMunicipio(estEncoded, munEncoded) {
    const est = decodeURIComponent(estEncoded);
    const mun = decodeURIComponent(munEncoded);
    if (!confirm(`¿Eliminar el municipio "${mun}" de "${est}"?`)) return;
    ocultarAlerta();
    try {
        await api.delete(`/municipios/${estEncoded}/${munEncoded}`);
        mostrarAlerta(`Municipio "${mun}" eliminado correctamente.`, 'success');
        await cargarTodo();
    } catch (error) {
        if (esErrorRestriccionFK(error)) {
            mostrarAlerta(
                `No se puede eliminar el municipio "${mun}" (${est}) porque tiene parroquias asociadas. Elimine sus parroquias primero.`,
                'warning'
            );
        } else {
            mostrarAlerta(error.message || 'Ocurrió un error al intentar eliminar el municipio.', 'danger');
        }
    }
}

// ================= PARROQUIAS =================
async function cargarParroquias() {
    const parroquias = await api.get('/parroquias') || [];
    const tbody = document.getElementById('tabla-parroquias');
    const mostrarAcciones = ocultarColumnaAccionesSiSoloLectura(tbody, 'parroquia');
    tbody.innerHTML = parroquias.map(p => `
        <tr>
            <td>${p.id.nombreEstado}</td>
            <td>${p.id.nombreMunicipio}</td>
            <td class="fw-semibold">${p.id.nombreParroquia}</td>
            ${mostrarAcciones ? `<td class="text-end">
                <button class="btn btn-sm btn-outline-danger" data-tabla="parroquia" data-accion="DELETE"
                    onclick="eliminarParroquia('${encodeURIComponent(p.id.nombreEstado)}', '${encodeURIComponent(p.id.nombreMunicipio)}', '${encodeURIComponent(p.id.nombreParroquia)}')">
                    Eliminar
                </button>
            </td>` : ''}
        </tr>
    `).join('');
    if (window.auth) auth.aplicarPermisosDOM(tbody);
}

function filtrarMunicipiosSelect(estadoSeleccionado) {
    const filtrados = listaMunicipios.filter(m => m.id.nombreEstado === estadoSeleccionado);
    const selMun = document.getElementById('par-municipio');
    selMun.innerHTML = filtrados.length
        ? filtrados.map(m => `<option value="${m.id.nombreMunicipio}">${m.id.nombreMunicipio}</option>`).join('')
        : '<option value="">-- Sin municipios en este estado --</option>';
}

function abrirModalParroquia() {
    if (!auth.tienePermiso('parroquia', 'INSERT')) return;
    if (listaEstados.length === 0 || listaMunicipios.length === 0) {
        mostrarAlerta('Debe registrar al menos un estado y un municipio antes de crear una parroquia.', 'warning');
        return;
    }
    document.getElementById('form-parroquia').reset();
    const selEst = document.getElementById('par-estado');
    selEst.innerHTML = listaEstados.map(e => `<option value="${e.nombreEstado}">${e.nombreEstado}</option>`).join('');
    if (listaEstados.length > 0) {
        filtrarMunicipiosSelect(listaEstados[0].nombreEstado);
    }
    modalParroquia.show();
}

async function guardarParroquia(e) {
    e.preventDefault();
    ocultarAlerta();
    const nombreEstado = document.getElementById('par-estado').value;
    const nombreMunicipio = document.getElementById('par-municipio').value;
    const nombreParroquia = document.getElementById('par-nombre').value.trim();

    if (!nombreEstado || !nombreMunicipio || !nombreParroquia) {
        mostrarAlerta('Debe seleccionar un estado, un municipio válido e ingresar el nombre de la parroquia.', 'warning');
        return;
    }

    try {
        await api.post('/parroquias', {
            id: { nombreEstado, nombreMunicipio, nombreParroquia }
        });
        modalParroquia.hide();
        mostrarAlerta(`Parroquia "${nombreParroquia}" (${nombreMunicipio}) creada correctamente.`, 'success');
        await cargarParroquias();
    } catch (error) {
        mostrarAlerta(error.message || 'No se pudo guardar la parroquia.', 'danger');
    }
}

async function eliminarParroquia(estEncoded, munEncoded, parEncoded) {
    const est = decodeURIComponent(estEncoded);
    const mun = decodeURIComponent(munEncoded);
    const par = decodeURIComponent(parEncoded);
    if (!confirm(`¿Eliminar la parroquia "${par}" (${mun}, ${est})?`)) return;
    ocultarAlerta();
    try {
        await api.delete(`/parroquias/${estEncoded}/${munEncoded}/${parEncoded}`);
        mostrarAlerta(`Parroquia "${par}" eliminada correctamente.`, 'success');
        await cargarParroquias();
    } catch (error) {
        if (esErrorRestriccionFK(error)) {
            mostrarAlerta(
                `No se puede eliminar la parroquia "${par}" porque tiene hitos turísticos u otros registros asociados. Elimine sus dependencias primero.`,
                'warning'
            );
        } else {
            mostrarAlerta(error.message || 'Ocurrió un error al intentar eliminar la parroquia.', 'danger');
        }
    }
}