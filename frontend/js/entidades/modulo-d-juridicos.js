let modalComercio;
let modalInstitucion;
let modalClave;
let listaComercios = [];
let listaInstituciones = [];

document.addEventListener('DOMContentLoaded', async () => {
    modalComercio = new bootstrap.Modal(document.getElementById('modal-comercio'));
    modalInstitucion = new bootstrap.Modal(document.getElementById('modal-institucion'));
    modalClave = new bootstrap.Modal(document.getElementById('modal-clave'));

    document.getElementById('btn-nuevo-comercio').addEventListener('click', abrirModalCrearComercio);
    document.getElementById('btn-nueva-institucion').addEventListener('click', abrirModalCrearInstitucion);
    document.getElementById('btn-cambiar-clave').addEventListener('click', () => {
        document.getElementById('form-clave').reset();
        modalClave.show();
    });

    document.getElementById('form-comercio').addEventListener('submit', guardarComercio);
    document.getElementById('form-institucion').addEventListener('submit', guardarInstitucion);
    document.getElementById('form-clave').addEventListener('submit', actualizarContrasenia);
    document.getElementById('filtro-busqueda').addEventListener('input', renderTablas);

    await cargarDirectorio();
});

async function cargarDirectorio() {
    const [comercios, instituciones] = await Promise.all([
        api.get('/modulo-d/usuarios-juridicos/comercios'),
        api.get('/modulo-d/usuarios-juridicos/instituciones')
    ]);
    listaComercios = comercios || [];
    listaInstituciones = instituciones || [];
    renderTablas();
}

function renderTablas() {
    const q = document.getElementById('filtro-busqueda').value.toLowerCase();

    const tbodyCom = document.getElementById('tabla-comercios');
    tbodyCom.innerHTML = listaComercios
        .filter(c => c.rif.toLowerCase().includes(q) || c.razonSocial.toLowerCase().includes(q))
        .map(c => `
        <tr>
            <td class="fw-semibold">${c.rif}</td>
            <td>${c.razonSocial}</td>
            <td>${c.categoriaComercial}</td>
            <td>${c.aforoPersonas}</td>
            <td>${c.horaAperturaCom} - ${c.horaCierreCom}</td>
            <td>${c.numeroPermisoSanitario}</td>
            <td class="text-end">
                <button class="btn btn-sm btn-outline-primary" data-tabla="comercio_aliado" data-accion="UPDATE"
                    onclick="abrirModalEditarComercio('${c.rif}')">
                    Editar
                </button>
            </td>
        </tr>`).join('');

    const tbodyInst = document.getElementById('tabla-instituciones');
    tbodyInst.innerHTML = listaInstituciones
        .filter(i => i.rif.toLowerCase().includes(q) || i.denomOficial.toLowerCase().includes(q))
        .map(i => `
        <tr>
            <td class="fw-semibold">${i.rif}</td>
            <td>${i.denomOficial}</td>
            <td>${i.nivelTerritorialComp}</td>
            <td>${i.nombreFuncEnlace}</td>
            <td>${i.decretoAdscripPatrim}</td>
            <td class="text-end">
                <button class="btn btn-sm btn-outline-primary" data-tabla="institucion_ente_publico" data-accion="UPDATE"
                    onclick="abrirModalEditarInstitucion('${i.rif}')">
                    Editar
                </button>
            </td>
        </tr>`).join('');

    if (window.auth) {
        auth.aplicarPermisosDOM(tbodyCom);
        auth.aplicarPermisosDOM(tbodyInst);
    }
}

function abrirModalCrearComercio() {
    document.getElementById('form-comercio').reset();
    document.getElementById('com-modo').value = 'CREAR';
    document.getElementById('titulo-modal-comercio').textContent = 'Nuevo Comercio Aliado';
    document.getElementById('com-rif').disabled = false;
    document.getElementById('com-razon').disabled = false;
    document.getElementById('grupo-com-pass').classList.remove('d-none');
    modalComercio.show();
}

function abrirModalEditarComercio(rif) {
    const c = listaComercios.find(item => item.rif === rif);
    if (!c) return;

    document.getElementById('com-modo').value = 'EDITAR';
    document.getElementById('titulo-modal-comercio').textContent = `Editar Comercio (${c.rif})`;
    document.getElementById('com-rif').value = c.rif;
    document.getElementById('com-rif').disabled = true;
    document.getElementById('com-razon').value = c.razonSocial;
    document.getElementById('com-razon').disabled = true;
    document.getElementById('grupo-com-pass').classList.add('d-none');
    document.getElementById('com-categoria').value = c.categoriaComercial;
    document.getElementById('com-aforo').value = c.aforoPersonas;
    document.getElementById('com-permiso').value = c.numeroPermisoSanitario;
    document.getElementById('com-apertura').value = c.horaAperturaCom;
    document.getElementById('com-cierre').value = c.horaCierreCom;
    document.getElementById('com-cuenta').value = c.cuentaBancariaInst;

    modalComercio.show();
}

async function guardarComercio(e) {
    e.preventDefault();
    const modo = document.getElementById('com-modo').value;
    const rif = document.getElementById('com-rif').value.trim();

    const payload = {
        rif,
        razonSocial: document.getElementById('com-razon').value.trim(),
        contraseniaUj: document.getElementById('com-pass').value,
        categoriaComercial: document.getElementById('com-categoria').value,
        aforoPersonas: parseInt(document.getElementById('com-aforo').value, 10),
        numeroPermisoSanitario: document.getElementById('com-permiso').value.trim(),
        horaAperturaCom: document.getElementById('com-apertura').value,
        horaCierreCom: document.getElementById('com-cierre').value,
        cuentaBancariaInst: document.getElementById('com-cuenta').value.trim()
    };

    const res = modo === 'CREAR'
        ? await api.post('/modulo-d/usuarios-juridicos/comercios', payload)
        : await api.put(`/modulo-d/usuarios-juridicos/comercios/${encodeURIComponent(rif)}`, payload);

    if (res) {
        modalComercio.hide();
        await cargarDirectorio();
    }
}

function abrirModalCrearInstitucion() {
    document.getElementById('form-institucion').reset();
    document.getElementById('inst-modo').value = 'CREAR';
    document.getElementById('titulo-modal-institucion').textContent = 'Nueva Institución Pública';
    document.getElementById('inst-rif').disabled = false;
    document.getElementById('inst-denom').disabled = false;
    document.getElementById('grupo-inst-pass').classList.remove('d-none');
    modalInstitucion.show();
}

function abrirModalEditarInstitucion(rif) {
    const i = listaInstituciones.find(item => item.rif === rif);
    if (!i) return;

    document.getElementById('inst-modo').value = 'EDITAR';
    document.getElementById('titulo-modal-institucion').textContent = `Editar Institución (${i.rif})`;
    document.getElementById('inst-rif').value = i.rif;
    document.getElementById('inst-rif').disabled = true;
    document.getElementById('inst-denom').value = i.denomOficial;
    document.getElementById('inst-denom').disabled = true;
    document.getElementById('grupo-inst-pass').classList.add('d-none');
    document.getElementById('inst-nivel').value = i.nivelTerritorialComp;
    document.getElementById('inst-enlace').value = i.nombreFuncEnlace;
    document.getElementById('inst-decreto').value = i.decretoAdscripPatrim;

    modalInstitucion.show();
}

async function guardarInstitucion(e) {
    e.preventDefault();
    const modo = document.getElementById('inst-modo').value;
    const rif = document.getElementById('inst-rif').value.trim();

    const payload = {
        rif,
        denomOficial: document.getElementById('inst-denom').value.trim(),
        contraseniaUj: document.getElementById('inst-pass').value,
        nivelTerritorialComp: document.getElementById('inst-nivel').value,
        nombreFuncEnlace: document.getElementById('inst-enlace').value.trim(),
        decretoAdscripPatrim: document.getElementById('inst-decreto').value.trim()
    };

    const res = modo === 'CREAR'
        ? await api.post('/modulo-d/usuarios-juridicos/instituciones', payload)
        : await api.put(`/modulo-d/usuarios-juridicos/instituciones/${encodeURIComponent(rif)}`, payload);

    if (res) {
        modalInstitucion.hide();
        await cargarDirectorio();
    }
}

async function actualizarContrasenia(e) {
    e.preventDefault();
    const rif = document.getElementById('clave-rif').value.trim();
    const payload = {
        contraseniaActual: document.getElementById('clave-actual').value,
        contraseniaNueva: document.getElementById('clave-nueva').value
    };

    const res = api.patch
        ? await api.patch(`/modulo-d/usuarios-juridicos/${encodeURIComponent(rif)}/contrasenia`, payload)
        : await api.put(`/modulo-d/usuarios-juridicos/${encodeURIComponent(rif)}/contrasenia`, payload);

    if (res) modalClave.hide();
}