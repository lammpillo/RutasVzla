const campo = (id) => document.getElementById(id);
const formulario = campo('form-resena');
const selector = campo('experiencia');
const publicar = campo('publicar');
const botones = [...formulario.querySelectorAll('button[type="submit"]')];

const formatoFecha = new Intl.DateTimeFormat('es-VE', {
    dateStyle: 'short',
    timeStyle: 'short',
    timeZone: 'America/Caracas'
});

let experiencias = [];

function mostrarMensaje(texto, tipo) {
    const mensaje = campo('mensaje');
    mensaje.textContent = texto;
    mensaje.className = `alert alert-${tipo}`;
    mensaje.hidden = false;
}

function reiniciarExperiencias() {
    experiencias = [];
    selector.replaceChildren(new Option('Carga las experiencias del visitante', ''));
    selector.disabled = true;
    publicar.disabled = true;
}

function actualizarTipo() {
    const esRecorrido = campo('tipo-experiencia').value === 'recorrido';
    campo('grupo-ruta').hidden = !esRecorrido;
    campo('id-ruta').disabled = !esRecorrido;
    reiniciarExperiencias();
}

campo('tipo-experiencia').addEventListener('change', actualizarTipo);
for (const id of ['tipo-doc', 'numero-doc', 'id-ruta']) {
    campo(id).addEventListener('input', reiniciarExperiencias);
}
actualizarTipo();

function encabezadosDeAcceso() {
    const usuario = campo('usuario').value.trim();
    const contrasena = campo('contrasena').value;
    const bytes = new TextEncoder().encode(`${usuario}:${contrasena}`);
    return { Authorization: `Basic ${btoa(String.fromCharCode(...bytes))}` };
}

async function solicitar(ruta, opciones = {}) {
    const respuesta = await fetch(`/api${ruta}`, {
        credentials: 'same-origin',
        ...opciones
    });

    if (!respuesta.ok) {
        const error = new Error(`La solicitud devolvió HTTP ${respuesta.status}.`);
        error.estado = respuesta.status;
        throw error;
    }

    return respuesta.json();
}

function explicarError(error) {
    switch (error.estado) {
        case 400: return 'Verifica las calificaciones y que la experiencia pertenezca al autor y ya se haya realizado.';
        case 401: return 'Verifica el usuario y la contraseña.';
        case 403: return 'Acceso denegado. Verifica el rol ADMIN del usuario local.';
        case 404: return 'No se encontró el registro solicitado.';
        case 409: return 'Esta experiencia ya tiene una reseña.';
        default: return error.message || 'No se pudo completar la solicitud.';
    }
}

async function cargarExperiencias(tipo, tipoDoc, numeroDoc, headers) {
    reiniciarExperiencias();

    const documento = `${encodeURIComponent(tipoDoc)}/${encodeURIComponent(numeroDoc)}`;
    const idRuta = Number(campo('id-ruta').value);

    if (tipo === 'recorrido' && (!Number.isSafeInteger(idRuta) || idRuta < 1)) {
        throw new Error('Indica el ID de la ruta que quieres consultar.');
    }

    const ruta = tipo === 'visita'
        ? `/visitas-hito/${documento}`
        : `/recorridos/${idRuta}/${documento}`;
    const registros = await solicitar(ruta, { headers });

    experiencias = tipo === 'visita'
        ? registros.filter((visita) => Date.parse(visita.fechaHora) <= Date.now())
        : registros.filter((recorrido) =>
            recorrido.completado && Date.parse(recorrido.fechaFin) <= Date.now()
        );

    selector.replaceChildren(new Option('Selecciona una experiencia', ''));

    for (const [indice, registro] of experiencias.entries()) {
        const etiqueta = tipo === 'visita'
            ? `Hito #${registro.idHito} — ${registro.nombreParroquia}, ${registro.nombreMunicipio}, `
                + `${registro.nombreEstado} — ${formatoFecha.format(new Date(registro.fechaHora))}`
            : `Ruta #${registro.idRuta} — inicio ${formatoFecha.format(new Date(registro.fechaInicio))}`;
        selector.add(new Option(etiqueta, String(indice)));
    }

    selector.disabled = experiencias.length === 0;
    if (experiencias.length === 0) {
        mostrarMensaje('No hay experiencias realizadas para estos datos.', 'warning');
    }
}

function mostrarResena(resena) {
    const experiencia = resena.idHitoVisita != null
        ? `Hito #${resena.idHitoVisita} — ${resena.nombreParroquiaVisita}, `
            + `${resena.nombreMunicipioVisita}, ${resena.nombreEstadoVisita}`
        : `Ruta #${resena.idRutaRec}`;

    const datos = [
        ['Código', resena.codigoResena],
        ['Autor', `${resena.tipoDocAutor} ${resena.numeroDocAutor}`],
        ['Experiencia', experiencia],
        ['Fecha de la experiencia', formatoFecha.format(
            new Date(resena.fechaHoraVisita ?? resena.fechaInicioRec)
        )],
        ['Calificación', `${resena.calificacionEstrellas} de 5`],
        ['Seguridad percibida', `${resena.indiceSegPercibida} de 5`],
        ['Opinión', resena.opinionTextual]
    ];

    const detalle = campo('detalle');
    detalle.replaceChildren();
    for (const [nombre, valor] of datos) {
        const termino = document.createElement('dt');
        termino.className = 'col-sm-4';
        termino.textContent = nombre;
        const descripcion = document.createElement('dd');
        descripcion.className = 'col-sm-8';
        descripcion.textContent = valor;
        detalle.append(termino, descripcion);
    }
    campo('resultado').hidden = false;
}

async function publicarResena(tipo, tipoDocAutor, numeroDocAutor, headers) {
    const experiencia = selector.value === '' ? null : experiencias[Number(selector.value)];
    const calificacionEstrellas = Number(campo('estrellas').value);
    const indiceSegPercibida = Number(campo('seguridad').value);
    const opinionTextual = campo('opinion').value.trim();

    if (!experiencia || !opinionTextual || ![calificacionEstrellas, indiceSegPercibida]
        .every((valor) => Number.isInteger(valor) && valor >= 1 && valor <= 5)) {
        throw new Error('Selecciona una experiencia y completa la opinión y ambas calificaciones.');
    }

    const referencia = tipo === 'visita'
        ? {
            visita: {
                nombreEstado: experiencia.nombreEstado,
                nombreMunicipio: experiencia.nombreMunicipio,
                nombreParroquia: experiencia.nombreParroquia,
                idHito: experiencia.idHito,
                fechaHora: experiencia.fechaHora
            }
        }
        : { recorrido: { idRuta: experiencia.idRuta, fechaInicio: experiencia.fechaInicio } };

    const csrf = await solicitar('/visitantes/csrf', { headers });
    const resena = await solicitar('/resenas', {
        method: 'POST',
        headers: {
            ...headers,
            'Content-Type': 'application/json',
            [csrf.headerName]: csrf.token
        },
        body: JSON.stringify({
            tipoDocAutor, numeroDocAutor, calificacionEstrellas,
            indiceSegPercibida, opinionTextual, ...referencia
        })
    });

    campo('codigo').value = resena.codigoResena;
    mostrarResena(resena);
    mostrarMensaje('Reseña publicada.', 'success');
}

formulario.addEventListener('submit', async (evento) => {
    evento.preventDefault();
    campo('mensaje').hidden = true;
    campo('resultado').hidden = true;

    const accion = evento.submitter?.value ?? 'cargar';
    const headers = encabezadosDeAcceso();
    const tipo = campo('tipo-experiencia').value;
    const tipoDoc = campo('tipo-doc').value;
    const numeroDoc = campo('numero-doc').value.trim();
    const camposCatalogo = ['tipo-doc', 'numero-doc', 'tipo-experiencia', 'id-ruta'];

    botones.forEach((boton) => { boton.disabled = true; });
    camposCatalogo.forEach((id) => { campo(id).disabled = true; });
    selector.disabled = true;

    try {
        if (accion === 'consultar') {
            const codigo = campo('codigo').value.trim();
            if (!codigo) throw new Error('Indica el código de la reseña.');
            mostrarResena(await solicitar(`/resenas/${encodeURIComponent(codigo)}`, { headers }));
        } else {
            if (!numeroDoc) throw new Error('Indica el documento del visitante.');
            if (accion === 'publicar') {
                await publicarResena(tipo, tipoDoc, numeroDoc, headers);
            } else {
                await cargarExperiencias(tipo, tipoDoc, numeroDoc, headers);
            }
        }
    } catch (error) {
        mostrarMensaje(explicarError(error), 'danger');
    } finally {
        botones.forEach((boton) => { boton.disabled = false; });
        camposCatalogo.forEach((id) => { campo(id).disabled = false; });
        campo('id-ruta').disabled = tipo !== 'recorrido';
        selector.disabled = experiencias.length === 0;
        publicar.disabled = experiencias.length === 0;
    }
});