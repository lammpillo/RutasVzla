// Agreguen aquí las entidades a medida que las vayan creando
const MENU_ENTIDADES = [
    { grupo: 'Red Vial', tabla: 'via', titulo: 'Vías', archivo: 'vias.html' },
    { grupo: 'Red Vial', tabla: 'tramo', titulo: 'Tramos', archivo: 'tramos.html' },
    { grupo: 'Transporte', tabla: 'parada_transporte', titulo: 'Paradas de Transporte', archivo: 'paradas.html' },
    { grupo: 'Turismo', tabla: 'ruta_turistica', titulo: 'Rutas Turísticas', archivo: 'rutas.html' },
    { grupo: 'Turismo', tabla: 'detalle_ruta_parada', titulo: 'Detalle Ruta-Parada', archivo: 'detalles-ruta.html' },
    
    // Módulo A: Territorio, Hitos Turísticos y AR
    { grupo: 'Territorio', tabla: 'estado', titulo: 'División Territorial', archivo: 'territorio.html' },
    { grupo: 'Turismo', tabla: 'categoria', titulo: 'Categorías', archivo: 'categorias.html' },
    { grupo: 'Turismo', tabla: 'hito', titulo: 'Hitos Turísticos', archivo: 'hitos.html' },
    { grupo: 'Turismo', tabla: 'actividad_cultural', titulo: 'Actividades Culturales', archivo: 'actividades.html' },
    { grupo: 'Realidad Aumentada', tabla: 'punto_anclaje', titulo: 'Puntos de Anclaje AR', archivo: 'anclajes.html' }
];

document.addEventListener('DOMContentLoaded', () => {
    const sesion = auth.getSesion();
    if (!sesion && !window.location.pathname.endsWith('index.html')) {
        window.location.href = 'index.html';
        return;
    }

    const sidebarContainer = document.getElementById('sidebar-container');
    if (!sidebarContainer) return;

    const paginaActual = window.location.pathname.split('/').pop();

    // Filtrar solo las entidades donde el rol tiene permiso SELECT en PostgreSQL
    const enlacesHtml = MENU_ENTIDADES
        .filter(item => auth.tienePermiso(item.tabla, 'SELECT'))
        .map(item => `
            <a href="${item.archivo}" 
               class="list-group-item list-group-item-action ${paginaActual === item.archivo ? 'active' : ''}">
               ${item.titulo}
            </a>
        `).join('');

    sidebarContainer.innerHTML = `
        <div class="d-flex flex-column p-3 bg-light border-end" style="width: 260px; min-height: 100vh;">
            <span class="fs-5 fw-bold text-primary mb-2">Sistema BD</span>
            <div class="small text-muted mb-3">
                Usuario: <strong>${sesion.usuario}</strong>
            </div>
            <div class="list-group list-group-flush flex-grow-1 overflow-auto">
                ${enlacesHtml || '<span class="text-muted small">Sin tablas asignadas</span>'}
            </div>
            <button onclick="auth.cerrarSesion()" class="btn btn-outline-danger btn-sm mt-3">
                Cerrar Sesión
            </button>
        </div>
    `;

    // Aplicar seguridad visual a los botones estáticos de la página
    auth.aplicarPermisosDOM();
});