const PLANTILLA_REPORTE = 'reporte-incidencias-activas';
let datosReporte = null;

document.addEventListener('DOMContentLoaded', async () => {
    document.getElementById('btn-consultar').addEventListener('click', cargarReporte);
    document.getElementById('filtro-severidad').addEventListener('change', cargarReporte);
    document.getElementById('btn-reporte')?.addEventListener('click', () => {
        if (datosReporte) api.generarReporte(PLANTILLA_REPORTE, datosReporte);
    });

    await cargarReporte();
});

async function cargarReporte() {
    const sev = document.getElementById('filtro-severidad').value;
    const query = sev ? `?severidad=${encodeURIComponent(sev)}` : '';
    datosReporte = await api.get(`/reportes/incidencias-activas${query}`);
    if (!datosReporte) return;

    document.getElementById('meta-info').textContent =
        `${datosReporte.meta.codigo} | Emitido: ${datosReporte.meta.fechaEmision} | ${datosReporte.meta.filtroAplicado}`;

    document.getElementById('kpi-total').textContent = datosReporte.kpis.totalActivas;
    document.getElementById('kpi-criticas').textContent = datosReporte.kpis.totalCriticas;
    document.getElementById('kpi-medias').textContent = datosReporte.kpis.totalMedias;
    document.getElementById('kpi-bajas').textContent = datosReporte.kpis.totalBajas;

    const contenedor = document.getElementById('contenedor-grupos');
    if (!datosReporte.grupos.length) {
        contenedor.innerHTML = '<div class="alert alert-secondary">No se registran incidencias activas vigentes para la severidad seleccionada.</div>';
        return;
    }

    contenedor.innerHTML = datosReporte.grupos.map(g => `
        <div class="card shadow-sm mb-3">
            <div class="card-header bg-dark text-white d-flex justify-content-between align-items-center">
                <span class="fw-bold">NIVEL DE SEVERIDAD: ${g.severidad}</span>
                <span class="badge bg-warning text-dark">
                    ${g.totalSeveridad} reporte(s) — ${g.porcentajeDelTotal} del total activo
                </span>
            </div>
            <div class="table-responsive">
                <table class="table table-hover align-middle mb-0">
                    <thead class="table-light">
                        <tr>
                            <th>Reporte</th>
                            <th>Elemento</th>
                            <th>Ubicación Afectada</th>
                            <th>Narrativa</th>
                            <th>Detección</th>
                            <th>Est. Solución</th>
                            <th>Prórroga</th>
                        </tr>
                    </thead>
                    <tbody>
                        ${g.incidencias.map(i => {
                            const badge = i.badgeClase === 'badge-rojo'
                                ? 'bg-danger'
                                : (i.badgeClase === 'badge-ambar' ? 'bg-warning text-dark' : 'bg-primary');
                            return `
                            <tr>
                                <td class="fw-semibold">REP-${i.numeroReporte}</td>
                                <td><span class="badge ${badge}">${i.tipoAfectacion}</span></td>
                                <td>${i.ubicacionAfectada}</td>
                                <td><small>${i.narrativaEvento}</small></td>
                                <td class="text-nowrap"><small>${i.fechaDeteccion}</small></td>
                                <td class="text-nowrap"><small>${i.fechaEstimadaSolucion}</small></td>
                                <td><small>${i.motivoProrroga}</small></td>
                            </tr>`;
                        }).join('')}
                    </tbody>
                </table>
            </div>
        </div>
    `).join('');
}