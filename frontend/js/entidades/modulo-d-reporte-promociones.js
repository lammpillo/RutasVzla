const PLANTILLA_REPORTE = 'reporte-rendimiento-promociones';
let datosReporte = null;

document.addEventListener('DOMContentLoaded', async () => {
    document.getElementById('btn-consultar').addEventListener('click', cargarReporte);
    document.getElementById('filtro-comercio').addEventListener('change', cargarReporte);
    document.getElementById('btn-reporte')?.addEventListener('click', () => {
        if (datosReporte) api.generarReporte(PLANTILLA_REPORTE, datosReporte);
    });

    await cargarComerciosSelect();
    await cargarReporte();
});

async function cargarComerciosSelect() {
    const comercios = await api.get('/modulo-d/usuarios-juridicos/comercios') || [];
    const sel = document.getElementById('filtro-comercio');
    sel.innerHTML = '<option value="">Todos los Comercios Aliados</option>' +
        comercios.map(c => `<option value="${c.rif}">${c.razonSocial} (${c.rif})</option>`).join('');
}

async function cargarReporte() {
    const rif = document.getElementById('filtro-comercio').value;
    const query = rif ? `?rifComercio=${encodeURIComponent(rif)}` : '';
    datosReporte = await api.get(`/reportes/rendimiento-promociones${query}`);
    if (!datosReporte) return;

    document.getElementById('meta-info').textContent =
        `${datosReporte.meta.codigo} | Emitido: ${datosReporte.meta.fechaEmision} | ${datosReporte.meta.filtroAplicado}`;

    document.getElementById('kpi-promociones').textContent = datosReporte.kpis.totalPromociones;
    document.getElementById('kpi-ofertados').textContent = datosReporte.kpis.totalCuposOfertados;
    document.getElementById('kpi-canjeados').textContent = datosReporte.kpis.totalCuposCanjeados;
    document.getElementById('kpi-tasa').textContent = datosReporte.kpis.porcentajeGlobalCanje;

    const contenedor = document.getElementById('contenedor-grupos');
    if (!datosReporte.comercios.length) {
        contenedor.innerHTML = '<div class="alert alert-secondary">No se encontraron experiencias promocionales para el filtro seleccionado.</div>';
        return;
    }

    contenedor.innerHTML = datosReporte.comercios.map(com => `
        <div class="card shadow-sm mb-3">
            <div class="card-header bg-dark text-white d-flex justify-content-between align-items-center">
                <span class="fw-bold">${com.razonSocial} (${com.rifComercio})</span>
                <span class="badge bg-warning text-dark">
                    Canje: ${com.porcentajeCanjeComercio} (${com.totalCuposCanjeados} / ${com.totalCuposOfertados} cupos)
                </span>
            </div>
            <div class="table-responsive">
                <table class="table table-hover align-middle mb-0">
                    <thead class="table-light">
                        <tr>
                            <th>Promoción</th>
                            <th>Código</th>
                            <th>Hito Asociado</th>
                            <th>Vigencia</th>
                            <th class="text-end">Oferta</th>
                            <th class="text-center">Canjes</th>
                            <th class="text-center">% Uso</th>
                        </tr>
                    </thead>
                    <tbody>
                        ${com.promociones.map(p => {
                            const badge = p.badgeClase === 'badge-rojo'
                                ? 'bg-danger'
                                : (p.badgeClase === 'badge-ambar' ? 'bg-warning text-dark' : 'bg-primary');
                            return `
                            <tr>
                                <td class="fw-semibold">${p.titulo}</td>
                                <td>${p.codigoPromocional}</td>
                                <td>${p.hitoAsociado}</td>
                                <td class="text-nowrap"><small>${p.vigencia}</small></td>
                                <td class="text-end">${p.precioOferta}</td>
                                <td class="text-center">${p.cuposCanjeados} / ${p.cupoMaximo}</td>
                                <td class="text-center"><span class="badge ${badge}">${p.porcentajeAgotamiento}</span></td>
                            </tr>`;
                        }).join('')}
                    </tbody>
                </table>
            </div>
        </div>
    `).join('');
}