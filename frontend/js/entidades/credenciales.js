const campo = (id) => document.getElementById(id);
const selectorHito = campo('hito');
const emitir = campo('emitir');
const botones = [...document.querySelectorAll('form:not(#form-reporte) button')];

const formatoFecha = new Intl.DateTimeFormat('es-VE', {
    dateStyle: 'medium',
    timeStyle: 'short',
    timeZone: 'America/Caracas'
});

let hitos = [];
let operacionEnCurso = false;

campo('zona-horaria').textContent =
    `Zona horaria de entrada: ${Intl.DateTimeFormat().resolvedOptions().timeZone}. El canje se valida con la fecha de Venezuela.`;

function texto(id) {
    return campo(id).value.trim();
}

function mostrarMensaje(mensaje, tipo) {
    const aviso = campo('mensaje');
    aviso.textContent = mensaje;
    aviso.className = `alert alert-${tipo}`;
    aviso.hidden = false;
}

function explicarError(error) {
    return error?.message || 'No se pudo completar la solicitud.';
}

function actualizarBotones() {
    for (const boton of botones) {
        boton.disabled = operacionEnCurso;
    }
    emitir.disabled = operacionEnCurso || hitos.length === 0;
}

async function cargarHitos() {
    try {
        hitos = await api.get('/hitos');
        selectorHito.replaceChildren(new Option('Selecciona un hito', ''));

        for (const [indice, hito] of hitos.entries()) {
            const { nombreEstado, nombreMunicipio, nombreParroquia, idHito } = hito.id;
            const ubicacion = `${nombreEstado} / ${nombreMunicipio} / ${nombreParroquia}`;
            selectorHito.add(new Option(`${hito.nombreHito} (#${idHito}) — ${ubicacion}`, indice));
        }

        selectorHito.disabled = hitos.length === 0;
        if (hitos.length === 0) {
            mostrarMensaje('El catálogo no tiene hitos disponibles para emitir credenciales.', 'warning');
        }
    } catch (error) {
        selectorHito.replaceChildren(new Option('No se pudieron cargar los hitos', ''));
        mostrarMensaje(`Catálogo de hitos: ${explicarError(error)}`, 'danger');
    } finally {
        actualizarBotones();
    }
}

function rutaCredencial() {
    const codigo = texto('codigo');
    if (!codigo) throw new Error('Indica el código de verificación.');
    return `/credenciales/${encodeURIComponent(codigo)}`;
}

function mostrarCredencial(credencial) {
    const datos = [
        ['Código de verificación', credencial.codigoVerificacion],
        ['Estado', credencial.estadoPase],
        ['Visitante', `${credencial.tipoDoc} ${credencial.numeroDoc}`],
        ['Hito', `#${credencial.idHito} — ${credencial.nombreEstado} / ${credencial.nombreMunicipio} / ${credencial.nombreParroquia}`],
        ['Fecha programada en Venezuela', formatoFecha.format(new Date(credencial.fechaHoraProgram))],
        ['Monto abonado', credencial.montoAbonado],
        ['Beneficiarios', credencial.cantidadBenef]
    ];

    if (credencial.fechaHoraCanje) {
        datos.push(['Fecha de canje en Venezuela', formatoFecha.format(new Date(credencial.fechaHoraCanje))]);
    }

    if (credencial.numeroRtnGuiaValida) {
        datos.push(['Guía validador', `${credencial.numeroRtnGuiaValida} / ${credencial.codigoLicenciaGuiaValida}`]);
    }

    if (credencial.rifComercioValida) {
        datos.push([
            'Comercio validador',
            `${credencial.razonSocialComercioValida} (${credencial.rifComercioValida})`
        ]);
    }

    const detalle = campo('detalle');
    detalle.replaceChildren();

    for (const [etiqueta, valor] of datos) {
        const termino = document.createElement('dt');
        termino.className = 'col-sm-4';
        termino.textContent = etiqueta;
        const descripcion = document.createElement('dd');
        descripcion.className = 'col-sm-8';
        descripcion.textContent = valor;
        detalle.append(termino, descripcion);
    }

    campo('codigo').value = credencial.codigoVerificacion;
    campo('resultado').hidden = false;
}

function alEnviar(idFormulario, operacion, confirmacion) {
    campo(idFormulario).addEventListener('submit', async (evento) => {
        evento.preventDefault();
        if (operacionEnCurso) return;

        campo('mensaje').hidden = true;
        campo('resultado').hidden = true;
        operacionEnCurso = true;
        actualizarBotones();

        try {
            mostrarCredencial(await operacion());
            if (confirmacion) mostrarMensaje(confirmacion, 'success');
        } catch (error) {
            mostrarMensaje(explicarError(error), 'danger');
        } finally {
            operacionEnCurso = false;
            actualizarBotones();
        }
    });
}

alEnviar('form-canje-comercio', () => {
    const rif = texto('rif-comercio');
    const razonSocial = texto('razon-comercio');

    if (!rif || !razonSocial) {
        throw new Error('Indica el RIF y la razón social del comercio.');
    }

    return api.post(`${rutaCredencial()}/canje-comercio`, { rif, razonSocial });
}, 'Credencial canjeada por comercio.');

alEnviar('form-emision', () => {
    const hito = selectorHito.value === '' ? null : hitos[Number(selectorHito.value)];
    const fecha = new Date(campo('fecha-programada').value);
    const numeroDoc = texto('numero-doc');

    if (!numeroDoc || !hito || !Number.isFinite(fecha.getTime())) {
        throw new Error('Indica el documento, el hito y la fecha programada.');
    }

    const { nombreEstado, nombreMunicipio, nombreParroquia, idHito } = hito.id;
    return api.post('/credenciales', {
        tipoDoc: campo('tipo-doc').value,
        numeroDoc,
        nombreEstado, nombreMunicipio, nombreParroquia, idHito,
        fechaHoraProgram: fecha.toISOString(),
        montoAbonado: campo('monto').valueAsNumber,
        cantidadBenef: campo('beneficiarios').valueAsNumber
    });
}, 'Credencial emitida.');

alEnviar('form-consulta', () => api.get(rutaCredencial()));

alEnviar('form-canje', () => {
    const numeroRtnGuia = texto('rtn');
    const codigoLicenciaGuia = texto('licencia');
    if (!numeroRtnGuia || !codigoLicenciaGuia) {
        throw new Error('Indica el RTN y el código de licencia del guía.');
    }
    return api.post(`${rutaCredencial()}/canje`, { numeroRtnGuia, codigoLicenciaGuia });
}, 'Credencial canjeada.');

cargarHitos();

const formularioReporte = campo('form-reporte');
const exportarReporte = campo('exportar-reporte');
const estadoReporte = campo('estado-reporte');
const detalleReporte = campo('detalle-reporte');
const formatoMonto = new Intl.NumberFormat('es-VE', {
    minimumFractionDigits: 2, maximumFractionDigits: 2
});
let reporteConsultado;

formularioReporte.addEventListener('input', () => {
    reporteConsultado = undefined;
    exportarReporte.disabled = true;
    detalleReporte.hidden = true;
    estadoReporte.textContent = '';
});

formularioReporte.addEventListener('submit', async (evento) => {
    evento.preventDefault();
    const filtroMes = campo('reporte-mes');
    const filtroEstado = campo('reporte-estado');
    const consultar = formularioReporte.querySelector('button[type="submit"]');
    const filtros = new URLSearchParams();
    if (filtroMes.value) filtros.set('mes', filtroMes.value);
    if (filtroEstado.value) filtros.set('estado', filtroEstado.value);

    reporteConsultado = undefined;
    detalleReporte.hidden = true;
    consultar.disabled = filtroMes.disabled = filtroEstado.disabled = exportarReporte.disabled = true;
    estadoReporte.textContent = 'Consultando…';
    try {
        const reporte = await api.get(`/reportes/uso-credenciales?${filtros}`);
        if (!reporte.filas.length) {
            estadoReporte.textContent = 'No hay credenciales para los filtros seleccionados.';
            return;
        }

        const filas = reporte.filas.map((fila) => ({
            ...fila,
            totalAbonado: formatoMonto.format(fila.totalAbonado)
        }));
        const tabla = campo('filas-reporte');
        tabla.replaceChildren();
        for (const fila of filas) {
            const renglon = tabla.insertRow();
            for (const valor of [fila.mes, fila.estado, fila.cantidadCredenciales,
                fila.totalAbonado, fila.beneficiosConsumidos]) {
                renglon.insertCell().textContent = valor;
            }
        }
        const tasa = formatoMonto.format(reporte.tasaPromedioCanjePorVisitante);
        estadoReporte.textContent = `Tasa promedio de canje por visitante en el período: ${tasa} %`;
        detalleReporte.hidden = false;
        reporteConsultado = {
            filas, tasa, mes: filtroMes.value || 'Todos', estado: filtroEstado.value || 'Todos'
        };
        exportarReporte.disabled = false;
    } catch (error) {
        estadoReporte.textContent = explicarError(error);
    } finally {
        consultar.disabled = filtroMes.disabled = filtroEstado.disabled = false;
    }
});

exportarReporte.addEventListener('click', () => {
    if (reporteConsultado) {
        api.generarReporte('reporte-uso-credenciales', reporteConsultado);
    }
});
