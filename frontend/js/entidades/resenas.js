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
let modalReporteCalificacion;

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

function explicarError(error) {
    return error?.message || 'No se pudo completar la solicitud.';
}

async function cargarExperiencias(tipo, tipoDoc, numeroDoc) {
    reiniciarExperiencias();

    const documento = `${encodeURIComponent(tipoDoc)}/${encodeURIComponent(numeroDoc)}`;
    const idRuta = Number(campo('id-ruta').value);

    if (tipo === 'recorrido' && (!Number.isSafeInteger(idRuta) || idRuta < 1)) {
        throw new Error('Indica el ID de la ruta que quieres consultar.');
    }

    const ruta = tipo === 'visita'
        ? `/visitas-hito/${documento}`
        : `/recorridos/${idRuta}/${documento}`;
    const registros = await api.get(ruta);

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

async function publicarResena(tipo, tipoDocAutor, numeroDocAutor) {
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

    const resena = await api.post('/resenas', {
        tipoDocAutor, numeroDocAutor, calificacionEstrellas,
        indiceSegPercibida, opinionTextual, ...referencia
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
            mostrarResena(await api.get(`/resenas/${encodeURIComponent(codigo)}`));
        } else {
            if (!numeroDoc) throw new Error('Indica el documento del visitante.');
            if (accion === 'publicar') {
                await publicarResena(tipo, tipoDoc, numeroDoc);
            } else {
                await cargarExperiencias(tipo, tipoDoc, numeroDoc);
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

function obtenerFechaHoraActual() {
    const ahora = new Date();
    return ahora.toLocaleDateString('es-VE') + ' - ' +
        ahora.toLocaleTimeString('es-VE', { hour: '2-digit', minute: '2-digit', hour12: true }).toUpperCase();
}

async function generarReporteCalificacion(evento) {
    evento.preventDefault();
    const tipoRuta = campo('rep2-tipo-ruta').value;
    const fechaInicio = campo('rep2-fecha-inicio').value;
    const fechaFin = campo('rep2-fecha-fin').value;

    const params = new URLSearchParams();
    if (tipoRuta) params.append('tipoRuta', tipoRuta);
    if (fechaInicio) params.append('fechaInicio', fechaInicio);
    if (fechaFin) params.append('fechaFin', fechaFin);

    try {
        const respuesta = await api.get(`/reportes/calificacion-rutas?${params.toString()}`);
        const sesion = auth.getSesion();
        const filtroTexto = `Tipo de Ruta: ${tipoRuta.toUpperCase()} | Periodo: ${fechaInicio || 'Histórico'} a ${fechaFin || 'Actualidad'} | Orden: Calificación Descendente`;

        modalReporteCalificacion.hide();
        await api.generarReporte('reporte-calificacion-rutas', {
            meta: {
                codigo: 'INF-RUT-CAL-2026',
                enteSolicitante: 'Administrador del Sistema / Institución Pública',
                alcance: 'RESEÑAS VERIFICADAS',
                fechaEmision: obtenerFechaHoraActual(),
                filtroAplicado: filtroTexto,
                usuarioGenerador: sesion?.usuario || 'SISTEMA'
            },
            kpis: respuesta.kpis,
            items: respuesta.items
        });
    } catch (error) {
        alert('Error al obtener datos del reporte: ' + error.message);
    }
}

modalReporteCalificacion = new bootstrap.Modal(document.getElementById('modal-reporte-calificacion'));
document.getElementById('btn-rep-calificacion')?.addEventListener('click', () => modalReporteCalificacion.show());
document.getElementById('form-reporte-calificacion')?.addEventListener('submit', generarReporteCalificacion);
