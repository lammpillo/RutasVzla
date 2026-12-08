const formulario = document.getElementById('form-visitas');
const selectorHito = document.getElementById('hito');
const campoFecha = document.getElementById('fecha');
const botonConsultar = document.getElementById('consultar');
const botonRegistrar = document.getElementById('registrar');
const tablaVisitas = document.getElementById('tabla-visitas');
const mensaje = document.getElementById('mensaje');

const formatoFecha = new Intl.DateTimeFormat('es-VE', {
    dateStyle: 'short',
    timeStyle: 'short',
    timeZone: 'America/Caracas'
});

let hitos = [];

document.getElementById('zona-horaria').textContent =
    `Zona horaria de entrada: ${Intl.DateTimeFormat().resolvedOptions().timeZone}.`;

function mostrarMensaje(texto, tipo) {
    mensaje.textContent = texto;
    mensaje.className = `alert alert-${tipo}`;
    mensaje.hidden = false;
}

function mensajeDeError(error) {
    return error?.message || 'No se pudo completar la solicitud.';
}

async function cargarHitos() {
    try {
        hitos = await api.get('/hitos');
        selectorHito.replaceChildren(new Option('Selecciona un hito', ''));

        hitos.forEach((hito, indice) => {
            const { nombreEstado, nombreMunicipio, nombreParroquia, idHito } = hito.id;
            const ubicacion = `${nombreEstado} / ${nombreMunicipio} / ${nombreParroquia}`;
            selectorHito.add(new Option(`${hito.nombreHito} (#${idHito}) — ${ubicacion}`, indice));
        });

        selectorHito.disabled = hitos.length === 0;
        if (botonRegistrar) botonRegistrar.disabled = hitos.length === 0;
        if (hitos.length === 0) {
            mostrarMensaje('Todavía no hay hitos disponibles para registrar visitas.', 'warning');
        }
    } catch (error) {
        selectorHito.replaceChildren(new Option('No se pudieron cargar los hitos', ''));
        mostrarMensaje(`Catálogo de hitos: ${mensajeDeError(error)}`, 'danger');
    }
}

function mostrarVisitas(visitas) {
    tablaVisitas.replaceChildren();

    if (visitas.length === 0) {
        const celda = tablaVisitas.insertRow().insertCell();
        celda.colSpan = 3;
        celda.textContent = 'Este visitante no tiene visitas registradas.';
        return;
    }

    for (const visita of visitas) {
        const hito = hitos.find(({ id }) =>
            id.nombreEstado === visita.nombreEstado &&
            id.nombreMunicipio === visita.nombreMunicipio &&
            id.nombreParroquia === visita.nombreParroquia &&
            id.idHito === visita.idHito
        );
        const fila = tablaVisitas.insertRow();
        fila.insertCell().textContent = hito?.nombreHito ?? `Hito #${visita.idHito}`;
        fila.insertCell().textContent =
            `${visita.nombreEstado} / ${visita.nombreMunicipio} / ${visita.nombreParroquia}`;
        fila.insertCell().textContent = formatoFecha.format(new Date(visita.fechaHora));
    }
}

formulario.addEventListener('submit', async (evento) => {
    evento.preventDefault();
    mensaje.hidden = true;
    tablaVisitas.replaceChildren();

    const registrar = evento.submitter === botonRegistrar;
    const tipoDoc = document.getElementById('tipo-doc').value;
    const numeroDoc = document.getElementById('numero-doc').value.trim();
    const hito = selectorHito.value === '' ? null : hitos[Number(selectorHito.value)];
    const fecha = new Date(campoFecha.value);

    if (!numeroDoc) {
        mostrarMensaje('Indica el número de documento del visitante.', 'warning');
        return;
    }

    if (registrar && (!hito || !Number.isFinite(fecha.getTime()))) {
        mostrarMensaje('Selecciona un hito e indica la fecha y hora de la visita.', 'warning');
        return;
    }

    const rutaConsulta = `/visitas-hito/${encodeURIComponent(tipoDoc)}/${encodeURIComponent(numeroDoc)}`;
    botonConsultar.disabled = true;
    if (botonRegistrar) botonRegistrar.disabled = true;
    let visitaGuardada = false;

    try {
        if (registrar) {
            const { nombreEstado, nombreMunicipio, nombreParroquia, idHito } = hito.id;

            await api.post('/visitas-hito', {
                nombreEstado, nombreMunicipio, nombreParroquia, idHito,
                tipoDoc, numeroDoc, fechaHora: fecha.toISOString()
            });
            visitaGuardada = true;
        }

        mostrarVisitas(await api.get(rutaConsulta));
        if (visitaGuardada) {
            mostrarMensaje('Visita registrada.', 'success');
        }
    } catch (error) {
        const detalle = mensajeDeError(error);
        mostrarMensaje(
            visitaGuardada ? `La visita se guardó, pero falló la consulta. ${detalle}` : detalle,
            'danger'
        );
    } finally {
        botonConsultar.disabled = false;
        if (botonRegistrar) botonRegistrar.disabled = hitos.length === 0;
    }
});

cargarHitos();
