const formateador = new Intl.DateTimeFormat('es-VE', {
    dateStyle: 'short',
    timeStyle: 'short',
    timeZone: 'America/Caracas'
});

let rutasCache = [];
let visitantesCache = [];
let guiasCache = [];
let recorridosCache = [];
let adscripcionesCache = [];
let modalFormulario;
let modalCompletar;
let modalAdscripcion;

document.addEventListener('DOMContentLoaded', async () => {
    modalFormulario = new bootstrap.Modal(document.getElementById('modal-formulario'));
    modalCompletar = new bootstrap.Modal(document.getElementById('modal-completar'));
    modalAdscripcion = new bootstrap.Modal(document.getElementById('modal-adscripcion'));

    document.getElementById('btn-nuevo')?.addEventListener('click', abrirModalCrear);
    document.getElementById('btn-adscribir')?.addEventListener('click', abrirModalAdscripcion);
    document.getElementById('form-entidad').addEventListener('submit', guardarRecorrido);
    document.getElementById('form-completar').addEventListener('submit', completarRecorrido);
    document.getElementById('form-adscripcion').addEventListener('submit', adscribirGuia);
    document.getElementById('adsc-route').addEventListener('change', cargarAdscripciones);

    await Promise.all([cargarRutas(), cargarVisitantes(), cargarGuias()]);
    poblarSelects();
    await cargarRecorridos();
    await cargarAdscripciones();
});

async function cargarRutas() {
    try {
        rutasCache = await api.get('/rutas') || [];
    } catch (error) {
        console.error('Error cargando rutas:', error);
    }
}

async function cargarVisitantes() {
    try {
        visitantesCache = await api.get('/visitantes') || [];
    } catch (error) {
        console.error('Error cargando visitantes:', error);
    }
}

async function cargarGuias() {
    try {
        guiasCache = await api.get('/guias-baquianos') || [];
    } catch (error) {
        console.error('Error cargando guías:', error);
    }
}

function opcion(texto, valor) {
    const opt = document.createElement('option');
    opt.textContent = texto;
    opt.value = valor;
    return opt;
}

function poblarSelects() {
    const rutasModal = document.getElementById('campo-ruta');
    const rutasAdsc = document.getElementById('adsc-ruta');
    rutasModal.replaceChildren();
    rutasAdsc.replaceChildren();

    for (const ruta of rutasCache) {
        const texto = `#${ruta.idRuta} - ${ruta.nombreRuta}`;
        rutasModal.append(opcion(texto, ruta.idRuta));
        rutasAdsc.append(opcion(texto, ruta.idRuta));
    }

    const visitantes = document.getElementById('campo-visitante');
    visitantes.replaceChildren();
    for (const v of visitantesCache) {
        const p = v.perfil || {};
        const texto = `${v.tipoDoc} ${v.numeroDoc} - ${p.nombres || ''} ${p.apellidos || ''}`.trim();
        visitantes.append(opcion(texto, JSON.stringify({ tipoDoc: v.tipoDoc, numeroDoc: v.numeroDoc })));
    }

    const guias = document.getElementById('campo-guia');
    const guiasAdsc = document.getElementById('adsc-guia');
    guias.replaceChildren(opcion('-- Sin guía --', ''));
    guiasAdsc.replaceChildren();
    for (const g of guiasCache) {
        const texto = `${g.numeroRtn} / ${g.codigoLicencia}`;
        const valor = JSON.stringify({ numeroRtn: g.numeroRtn, codigoLicencia: g.codigoLicencia });
        guias.append(opcion(texto, valor));
        guiasAdsc.append(opcion(texto, valor));
    }

    const selectorAdsc = document.getElementById('adsc-route');
    selectorAdsc.replaceChildren();
    for (const ruta of rutasCache) {
        selectorAdsc.append(opcion(`#${ruta.idRuta} - ${ruta.nombreRuta}`, ruta.idRuta));
    }
}

function nombreRuta(idRuta) {
    const ruta = rutasCache.find(r => r.idRuta === idRuta);
    return ruta ? `#${ruta.idRuta} - ${ruta.nombreRuta}` : `Ruta #${idRuta}`;
}

async function cargarRecorridos() {
    try {
        recorridosCache = await api.get('/recorridos') || [];
        const tbody = document.getElementById('tabla-recorridos');

        tbody.innerHTML = recorridosCache.map((r, i) => {
            const guia = r.numeroRtnGuia
                ? `${r.numeroRtnGuia} / ${r.codigoLicenciaGuia}`
                : '-';
            const fin = r.fechaFin ? formateador.format(new Date(r.fechaFin)) : '-';
            const estado = r.completado
                ? '<span class="badge bg-success">Completado</span>'
                : '<span class="badge bg-warning text-dark">En curso</span>';
            const botonCompletar = r.completado ? '' : `
                    <button class="btn btn-sm btn-outline-success me-1" data-tabla="recorrido"
                            data-accion="UPDATE" onclick="abrirModalCompletar(${i})">
                        Completar
                    </button>`;
            return `
            <tr>
                <td>${nombreRuta(r.idRuta)}</td>
                <td>${r.tipoDoc} ${r.numeroDoc}</td>
                <td>${formateador.format(new Date(r.fechaInicio))}</td>
                <td>${fin}</td>
                <td>${estado}</td>
                <td><small>${guia}</small></td>
                <td class="text-end text-nowrap">
                    ${botonCompletar}
                    <button class="btn btn-sm btn-outline-danger" data-tabla="recorrido"
                            data-accion="DELETE" onclick="eliminarRecorrido(${i})">
                        Eliminar
                    </button>
                </td>
            </tr>`;
        }).join('');

        if (!recorridosCache.length) {
            tbody.innerHTML = '<tr><td colspan="7" class="text-center text-muted">No hay recorridos registrados.</td></tr>';
        }
        auth.aplicarPermisosDOM(tbody);
    } catch (error) {
        console.error('Error cargando recorridos:', error);
    }
}

function abrirModalCrear() {
    document.getElementById('form-entidad').reset();
    if (!rutasCache.length || !visitantesCache.length) {
        alert('Necesitas al menos una ruta y un visitante registrados.');
        return;
    }
    modalFormulario.show();
}

async function guardarRecorrido(evento) {
    evento.preventDefault();
    const idRuta = Number(document.getElementById('campo-ruta').value);
    const visitante = JSON.parse(document.getElementById('campo-visitante').value);
    const fechaInicio = new Date(document.getElementById('campo-inicio').value);
    const guiaValor = document.getElementById('campo-guia').value;
    const guia = guiaValor ? JSON.parse(guiaValor) : null;

    if (!Number.isFinite(fechaInicio.getTime())) {
        alert('Indica una fecha de inicio válida.');
        return;
    }

    const payload = {
        idRuta,
        tipoDoc: visitante.tipoDoc,
        numeroDoc: visitante.numeroDoc,
        fechaInicio: fechaInicio.toISOString(),
        numeroRtnGuia: guia?.numeroRtn ?? null,
        codigoLicenciaGuia: guia?.codigoLicencia ?? null
    };

    try {
        await api.post('/recorridos', payload);
        modalFormulario.hide();
        await cargarRecorridos();
    } catch (error) {
        alert(error.message);
    }
}

function abrirModalCompletar(indice) {
    const r = recorridosCache[indice];
    if (!r) return;
    document.getElementById('comp-id-ruta').value = r.idRuta;
    document.getElementById('comp-tipo-doc').value = r.tipoDoc;
    document.getElementById('comp-numero-doc').value = r.numeroDoc;
    document.getElementById('comp-inicio').value = r.fechaInicio;
    document.getElementById('comp-fin').value = '';
    document.getElementById('comp-resumen').textContent =
        `${nombreRuta(r.idRuta)} — ${r.tipoDoc} ${r.numeroDoc} — inicio ${formateador.format(new Date(r.fechaInicio))}`;
    modalCompletar.show();
}

async function completarRecorrido(evento) {
    evento.preventDefault();
    const idRuta = Number(document.getElementById('comp-id-ruta').value);
    const tipoDoc = document.getElementById('comp-tipo-doc').value;
    const numeroDoc = document.getElementById('comp-numero-doc').value;
    const fechaInicio = document.getElementById('comp-inicio').value;
    const fechaFin = new Date(document.getElementById('comp-fin').value);

    if (!Number.isFinite(fechaFin.getTime())) {
        alert('Indica una fecha de fin válida.');
        return;
    }

    const ruta = `/recorridos/${idRuta}/${encodeURIComponent(tipoDoc)}/${encodeURIComponent(numeroDoc)}/completar`;
    try {
        await api.put(ruta, { fechaInicio, fechaFin: fechaFin.toISOString() });
        modalCompletar.hide();
        await cargarRecorridos();
    } catch (error) {
        alert(error.message);
    }
}

async function eliminarRecorrido(indice) {
    const r = recorridosCache[indice];
    if (!r || !confirm('¿Eliminar este recorrido?')) return;

    const params = new URLSearchParams({
        idRuta: r.idRuta,
        tipoDoc: r.tipoDoc,
        numeroDoc: r.numeroDoc,
        fechaInicio: r.fechaInicio
    });

    try {
        await api.delete(`/recorridos?${params.toString()}`);
        await cargarRecorridos();
    } catch (error) {
        alert(error.message);
    }
}

function abrirModalAdscripcion() {
    if (!rutasCache.length || !guiasCache.length) {
        alert('Necesitas al menos una ruta y un guía registrados.');
        return;
    }
    const selector = document.getElementById('adsc-route');
    document.getElementById('adsc-ruta').value = selector.value;
    modalAdscripcion.show();
}

async function adscribirGuia(evento) {
    evento.preventDefault();
    const idRuta = Number(document.getElementById('adsc-ruta').value);
    const guia = JSON.parse(document.getElementById('adsc-guia').value);

    try {
        await api.post('/adscripciones', {
            idRuta,
            numeroRtn: guia.numeroRtn,
            codigoLicencia: guia.codigoLicencia
        });
        modalAdscripcion.hide();
        document.getElementById('adsc-route').value = idRuta;
        await cargarAdscripciones();
    } catch (error) {
        alert(error.message);
    }
}

async function cargarAdscripciones() {
    const selector = document.getElementById('adsc-route');
    const tbody = document.getElementById('tabla-adscripciones');
    const idRuta = Number(selector.value);

    if (!idRuta) {
        tbody.innerHTML = '<tr><td colspan="3" class="text-center text-muted">Selecciona una ruta.</td></tr>';
        return;
    }

    try {
        adscripcionesCache = await api.get(`/adscripciones/${idRuta}`) || [];
        tbody.innerHTML = adscripcionesCache.map(a => `
            <tr>
                <td>${a.numeroRtn}</td>
                <td>${a.codigoLicencia}</td>
                <td class="text-end">
                    <button class="btn btn-sm btn-outline-danger" data-tabla="adscrito"
                            data-accion="DELETE"
                            onclick="eliminarAdscripcion(${a.idRuta}, '${encodeURIComponent(a.numeroRtn)}', '${encodeURIComponent(a.codigoLicencia)}')">
                        Quitar
                    </button>
                </td>
            </tr>`).join('');

        if (!adscripcionesCache.length) {
            tbody.innerHTML = '<tr><td colspan="3" class="text-center text-muted">Esta ruta no tiene guías adscritos.</td></tr>';
        }
        auth.aplicarPermisosDOM(tbody);
    } catch (error) {
        console.error('Error cargando adscripciones:', error);
    }
}

async function eliminarAdscripcion(idRuta, rtnEnc, licEnc) {
    if (!confirm('¿Quitar este guía de la ruta?')) return;
    try {
        await api.delete(`/adscripciones/${idRuta}/${rtnEnc}/${licEnc}`);
        await cargarAdscripciones();
    } catch (error) {
        alert(error.message);
    }
}
