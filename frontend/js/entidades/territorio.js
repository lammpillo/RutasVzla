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
    await cargarEstados();
    await cargarMunicipios();
    await cargarParroquias();
}

// ================= ESTADOS =================
async function cargarEstados() {
    listaEstados = await api.get('/territorio/estados') || [];
    const tbody = document.getElementById('tabla-estados');
    tbody.innerHTML = listaEstados.map(e => `
        <tr>
            <td class="fw-semibold">${e.nombreEstado}</td>
            <td class="text-end">
                <button class="btn btn-sm btn-outline-danger" data-tabla="estado" data-accion="DELETE"
                    onclick="eliminarEstado('${encodeURIComponent(e.nombreEstado)}')">
                    Eliminar
                </button>
            </td>
        </tr>
    `).join('');
    if (window.auth) auth.aplicarPermisosDOM(tbody);
}

function abrirModalEstado() {
    document.getElementById('form-estado').reset();
    modalEstado.show();
}

async function guardarEstado(e) {
    e.preventDefault();
    const nombreEstado = document.getElementById('est-nombre').value.trim();
    const res = await api.post('/territorio/estados', { nombreEstado });
    if (res) {
        modalEstado.hide();
        await cargarTodo();
    }
}

async function eliminarEstado(nombreEncoded) {
    if (!confirm('¿Eliminar este estado? No debe tener municipios asociados.')) return;
    const res = await api.delete(`/territorio/estados/${nombreEncoded}`);
    if (res !== null) await cargarTodo();
}

// ================= MUNICIPIOS =================
async function cargarMunicipios() {
    listaMunicipios = await api.get('/territorio/municipios') || [];
    const tbody = document.getElementById('tabla-municipios');
    tbody.innerHTML = listaMunicipios.map(m => `
        <tr>
            <td>${m.id.nombreEstado}</td>
            <td class="fw-semibold">${m.id.nombreMunicipio}</td>
            <td class="text-end">
                <button class="btn btn-sm btn-outline-danger" data-tabla="municipio" data-accion="DELETE"
                    onclick="eliminarMunicipio('${encodeURIComponent(m.id.nombreEstado)}', '${encodeURIComponent(m.id.nombreMunicipio)}')">
                    Eliminar
                </button>
            </td>
        </tr>
    `).join('');
    if (window.auth) auth.aplicarPermisosDOM(tbody);
}

function abrirModalMunicipio() {
    document.getElementById('form-municipio').reset();
    const sel = document.getElementById('mun-estado');
    sel.innerHTML = listaEstados.map(e => `<option value="${e.nombreEstado}">${e.nombreEstado}</option>`).join('');
    modalMunicipio.show();
}

async function guardarMunicipio(e) {
    e.preventDefault();
    const body = {
        id: {
            nombreEstado: document.getElementById('mun-estado').value,
            nombreMunicipio: document.getElementById('mun-nombre').value.trim()
        }
    };
    const res = await api.post('/territorio/municipios', body);
    if (res) {
        modalMunicipio.hide();
        await cargarTodo();
    }
}

async function eliminarMunicipio(estEncoded, munEncoded) {
    if (!confirm('¿Eliminar este municipio?')) return;
    const res = await api.delete(`/territorio/municipios/${estEncoded}/${munEncoded}`);
    if (res !== null) await cargarTodo();
}

// ================= PARROQUIAS =================
async function cargarParroquias() {
    const parroquias = await api.get('/territorio/parroquias') || [];
    const tbody = document.getElementById('tabla-parroquias');
    tbody.innerHTML = parroquias.map(p => `
        <tr>
            <td>${p.id.nombreEstado}</td>
            <td>${p.id.nombreMunicipio}</td>
            <td class="fw-semibold">${p.id.nombreParroquia}</td>
            <td class="text-end">
                <button class="btn btn-sm btn-outline-danger" data-tabla="parroquia" data-accion="DELETE"
                    onclick="eliminarParroquia('${encodeURIComponent(p.id.nombreEstado)}', '${encodeURIComponent(p.id.nombreMunicipio)}', '${encodeURIComponent(p.id.nombreParroquia)}')">
                    Eliminar
                </button>
            </td>
        </tr>
    `).join('');
    if (window.auth) auth.aplicarPermisosDOM(tbody);
}

function filtrarMunicipiosSelect(estadoSeleccionado) {
    const filtrados = listaMunicipios.filter(m => m.id.nombreEstado === estadoSeleccionado);
    const selMun = document.getElementById('par-municipio');
    selMun.innerHTML = filtrados.map(m => `<option value="${m.id.nombreMunicipio}">${m.id.nombreMunicipio}</option>`).join('');
}

function abrirModalParroquia() {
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
    const body = {
        id: {
            nombreEstado: document.getElementById('par-estado').value,
            nombreMunicipio: document.getElementById('par-municipio').value,
            nombreParroquia: document.getElementById('par-nombre').value.trim()
        }
    };
    const res = await api.post('/territorio/parroquias', body);
    if (res) {
        modalParroquia.hide();
        await cargarParroquias();
    }
}

async function eliminarParroquia(estEncoded, munEncoded, parEncoded) {
    if (!confirm('¿Eliminar esta parroquia?')) return;
    const res = await api.delete(`/territorio/parroquias/${estEncoded}/${munEncoded}/${parEncoded}`);
    if (res !== null) await cargarParroquias();
}