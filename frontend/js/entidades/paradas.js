const TABLA = 'parada_transporte';
const ENDPOINT = '/paradas';
const PLANTILLA_REPORTE = 'reporte-paradas';

let registrosCache = [];
let modalBootstrap;

document.addEventListener('DOMContentLoaded', async () => {
    modalBootstrap = new bootstrap.Modal(document.getElementById('modal-formulario'));
    await cargarViasAdyacentesCheckboxes();
    await cargarTabla();

    document.getElementById('btn-nuevo')?.addEventListener('click', abrirModalCrear);
    document.getElementById('btn-reporte')?.addEventListener('click', () => {
        api.generarReporte(PLANTILLA_REPORTE, registrosCache);
    });
    document.getElementById('form-entidad').addEventListener('submit', guardarRegistro);
});

async function cargarViasAdyacentesCheckboxes() {
    try {
        const vias = await api.get('/vias');
        const contenedor = document.getElementById('contenedor-vias-adyacentes');
        contenedor.innerHTML = vias.map(v => `
            <div class="form-check">
                <input class="form-check-input chk-via-ady" type="checkbox" value="${v.idVia}" id="via-ady-${v.idVia}">
                <label class="form-check-label" for="via-ady-${v.idVia}">
                    #${v.idVia} - ${v.nombreVia} <small class="text-muted">(${v.estadoVia})</small>
                </label>
            </div>
        `).join('') || '<span class="text-danger small">No hay vías registradas. Crea una vía primero.</span>';
    } catch (error) {
        console.error('Error cargando vías:', error);
    }
}

async function cargarTabla() {
    try {
        registrosCache = await api.get(ENDPOINT);
        const tbody = document.getElementById('tabla-body');

        tbody.innerHTML = registrosCache.map(item => `
            <tr>
                <td><strong>${item.codigoTerminal}</strong></td>
                <td>${item.nombreDescriptivo}</td>
                <td>${item.modalidadTransporte}</td>
                <td>$${Number(item.tarifaBasica).toFixed(2)}</td>
                <td>${item.capacidadAforo} pers. / ${item.frecuenciaPasoMin} min</td>
                <td>${item.horaApertura} - ${item.horaCierre}</td>
                <td>${item.nivelAccesibilidad}</td>
                <td><span class="badge bg-info text-dark">${item.estadoDisponibilidad}</span></td>
                <td class="text-end">
                    <button class="btn btn-sm btn-outline-warning"
                            data-tabla="${TABLA}" data-accion="UPDATE"
                            onclick="abrirModalEditar('${item.codigoTerminal}')">Editar</button>
                    <button class="btn btn-sm btn-outline-danger"
                            data-tabla="${TABLA}" data-accion="DELETE"
                            onclick="eliminarRegistro('${item.codigoTerminal}')">Eliminar</button>
                </td>
            </tr>
        `).join('');

        auth.aplicarPermisosDOM(tbody);
    } catch (error) {
        console.error('Error cargando paradas:', error);
    }
}

function abrirModalCrear() {
    document.getElementById('form-entidad').reset();
    document.getElementById('modo-edicion').value = 'false';
    document.getElementById('campo-codigo').readOnly = false;
    document.getElementById('modal-titulo').textContent = 'Nueva Parada de Transporte';
    modalBootstrap.show();
}

function abrirModalEditar(codigo) {
    const item = registrosCache.find(r => r.codigoTerminal === codigo);
    if (!item) return;

    document.getElementById('modo-edicion').value = 'true';
    const inpCodigo = document.getElementById('campo-codigo');
    inpCodigo.value = item.codigoTerminal;
    inpCodigo.readOnly = true;

    document.getElementById('campo-nombre').value = item.nombreDescriptivo;
    document.getElementById('campo-modalidad').value = item.modalidadTransporte;
    document.getElementById('campo-accesibilidad').value = item.nivelAccesibilidad;
    document.getElementById('campo-estado').value = item.estadoDisponibilidad;
    document.getElementById('campo-tarifa').value = item.tarifaBasica;
    document.getElementById('campo-aforo').value = item.capacidadAforo;
    document.getElementById('campo-frecuencia').value = item.frecuenciaPasoMin;
    document.getElementById('campo-apertura').value = item.horaApertura;
    document.getElementById('campo-cierre').value = item.horaCierre;
    document.getElementById('campo-latitud').value = item.latitudParada;
    document.getElementById('campo-longitud').value = item.longitudParada;
    document.getElementById('campo-elevacion').value = item.elevacionParada;

    const equips = item.equipamientos || [];
    document.querySelectorAll('.chk-equip').forEach(chk => {
        chk.checked = equips.includes(chk.value);
    });

    const idsVias = (item.viasAdyacentes || []).map(v => v.idVia);
    document.querySelectorAll('.chk-via-ady').forEach(chk => {
        chk.checked = idsVias.includes(parseInt(chk.value, 10));
    });

    document.getElementById('modal-titulo').textContent = `Editar Parada ${codigo}`;
    modalBootstrap.show();
}

async function guardarRegistro(e) {
    e.preventDefault();
    const viasSeleccionadas = Array.from(document.querySelectorAll('.chk-via-ady:checked'))
        .map(chk => ({ idVia: parseInt(chk.value, 10) }));

    if (viasSeleccionadas.length === 0) {
        alert('Regla R14: Debes seleccionar al menos una vía adyacente.');
        return;
    }

    const esEdicion = document.getElementById('modo-edicion').value === 'true';
    const codigo = document.getElementById('campo-codigo').value.trim();

    const payload = {
        codigoTerminal: codigo,
        nombreDescriptivo: document.getElementById('campo-nombre').value,
        modalidadTransporte: document.getElementById('campo-modalidad').value,
        tarifaBasica: parseFloat(document.getElementById('campo-tarifa').value),
        capacidadAforo: parseInt(document.getElementById('campo-aforo').value, 10),
        frecuenciaPasoMin: parseInt(document.getElementById('campo-frecuencia').value, 10),
        horaApertura: document.getElementById('campo-apertura').value,
        horaCierre: document.getElementById('campo-cierre').value,
        latitudParada: parseFloat(document.getElementById('campo-latitud').value),
        longitudParada: parseFloat(document.getElementById('campo-longitud').value),
        elevacionParada: parseFloat(document.getElementById('campo-elevacion').value),
        nivelAccesibilidad: document.getElementById('campo-accesibilidad').value,
        estadoDisponibilidad: document.getElementById('campo-estado').value,
        equipamientos: Array.from(document.querySelectorAll('.chk-equip:checked')).map(c => c.value),
        viasAdyacentes: viasSeleccionadas
    };

    try {
        if (esEdicion) {
            await api.put(`${ENDPOINT}/${encodeURIComponent(codigo)}`, payload);
        } else {
            await api.post(ENDPOINT, payload);
        }
        modalBootstrap.hide();
        cargarTabla();
    } catch (error) {
        alert(error.message);
    }
}

async function eliminarRegistro(codigo) {
    if (!confirm(`¿Eliminar la parada ${codigo}?`)) return;
    try {
        await api.delete(`${ENDPOINT}/${encodeURIComponent(codigo)}`);
        cargarTabla();
    } catch (error) {
        alert(error.message);
    }
}