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
    { grupo: 'Realidad Aumentada', tabla: 'punto_anclaje', titulo: 'Puntos de Anclaje AR', archivo: 'anclajes.html' },

    // Módulo C: Visitas, Credenciales y Reseñas
    { grupo: 'Experiencia', tabla: 'visita_hito', titulo: 'Visitas a Hitos', archivo: 'visitas-hito.html' },
    { grupo: 'Experiencia', tabla: 'credencial_digital', titulo: 'Credenciales Digitales', archivo: 'credenciales.html' },
    { grupo: 'Experiencia', tabla: 'evaluacion_experiencia', titulo: 'Reseñas de Experiencia', archivo: 'resenas.html' },

    // Actores de la experiencia turística
    { grupo: 'Actores', tabla: 'visitante', titulo: 'Visitantes', archivo: 'visitantes.html' },
    { grupo: 'Actores', tabla: 'guia_baquiano', titulo: 'Guías Baquianos', archivo: 'guias.html' },
    { grupo: 'Actores', tabla: 'recorrido', titulo: 'Recorridos', archivo: 'recorridos.html' }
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

    const esSoloLectura = !auth.tienePermiso('hito', 'INSERT') &&
        !auth.tienePermiso('estado', 'INSERT') &&
        !auth.tienePermiso('categoria', 'INSERT');

    sidebarContainer.innerHTML = `
        <div class="d-flex flex-column p-3 bg-light border-end" style="width: 260px; min-height: 100vh;">
            <a href="index.html" class="fs-5 fw-bold text-primary mb-2 text-decoration-none">Sistema BD</a>
            <div class="small text-muted mb-2">
                Usuario: <strong>${sesion.usuario}</strong>
            </div>
            ${esSoloLectura ? '<div class="mb-3"><span class="badge bg-info text-dark w-100 py-2">Modo Solo Lectura</span></div>' : '<div class="mb-2"></div>'}
            <div class="list-group list-group-flush flex-grow-1 overflow-auto">
                ${enlacesHtml || '<span class="text-muted small">Sin tablas asignadas</span>'}
            </div>
            <a href="index.html" class="btn btn-outline-secondary btn-sm mt-3">Inicio</a>
            <button onclick="auth.cerrarSesion()" class="btn btn-outline-danger btn-sm mt-2">
                Cerrar Sesión
            </button>
        </div>
    `;

    // Aplicar seguridad visual a los botones estáticos de la página
    auth.aplicarPermisosDOM();

    // Añadir paginado y búsqueda avanzada a todas las tablas de contenido
    inicializarTablasPaginadas();
});

/* ============================================================================
 * Paginado + búsqueda avanzada (100% cliente)
 * ----------------------------------------------------------------------------
 * Añade a cada tabla de contenido una barra con: buscador multi-término,
 * selector de filas por página y controles de paginación. Funciona con el
 * renderizado dinámico de las entidades (MutationObserver sobre el tbody).
 * ==========================================================================*/
function inicializarTablasPaginadas() {
    document.querySelectorAll('main table.table').forEach(setupTablaPaginada);
}

function setupTablaPaginada(tabla) {
    if (tabla.dataset.paginada === '1') return;
    if (tabla.closest('.modal')) return;
    const tbody = tabla.tBodies[0];
    if (!tbody) return;
    tabla.dataset.paginada = '1';

    const wrapper = tabla.closest('.table-responsive');
    const toolbar = document.createElement('div');
    toolbar.className = 'd-flex flex-wrap gap-2 justify-content-between align-items-center mb-2';
    toolbar.innerHTML = `
        <div class="input-group input-group-sm" style="max-width: 340px;">
            <span class="input-group-text">Buscar</span>
            <input type="search" class="form-control buscador-tabla"
                   placeholder="Búsqueda avanzada (varios términos)...">
        </div>
        <div class="d-flex flex-wrap align-items-center gap-2">
            <span class="small text-muted info-paginacion"></span>
            <label class="small text-muted mb-0">Filas:</label>
            <select class="form-select form-select-sm selector-tamano" style="width: auto;">
                <option value="5">5</option>
                <option value="10" selected>10</option>
                <option value="25">25</option>
                <option value="50">50</option>
            </select>
            <nav aria-label="Paginación">
                <ul class="pagination pagination-sm mb-0"></ul>
            </nav>
        </div>`;

    if (wrapper && wrapper.parentNode) {
        wrapper.parentNode.insertBefore(toolbar, wrapper);
    } else if (tabla.parentNode) {
        tabla.parentNode.insertBefore(toolbar, tabla);
    }

    const input = toolbar.querySelector('.buscador-tabla');
    const selector = toolbar.querySelector('.selector-tamano');
    const pager = toolbar.querySelector('.pagination');
    const info = toolbar.querySelector('.info-paginacion');

    let pagina = 1;
    let tamano = 10;
    let terminos = [];

    function recolectar() {
        const todas = Array.from(tbody.rows);
        const datos = todas.filter(r => !(r.cells.length === 1 && r.cells[0].colSpan > 1));
        const placeholders = todas.filter(r => !datos.includes(r));
        placeholders.forEach(r => { r.style.display = 'none'; });
        return datos;
    }

    function aplicar() {
        const filas = recolectar();
        const coincidentes = filas.filter(fila => {
            const texto = fila.textContent.toLowerCase();
            return terminos.every(t => texto.includes(t));
        });

        const totalPaginas = Math.max(1, Math.ceil(coincidentes.length / tamano));
        if (pagina > totalPaginas) pagina = totalPaginas;
        const inicio = (pagina - 1) * tamano;
        const fin = inicio + tamano;

        filas.forEach(fila => { fila.style.display = 'none'; });
        coincidentes.slice(inicio, fin).forEach(fila => { fila.style.display = ''; });

        info.textContent = coincidentes.length === 0
            ? 'Sin resultados'
            : `${inicio + 1}-${Math.min(fin, coincidentes.length)} de ${coincidentes.length}`;

        renderPager(totalPaginas);
    }

    function renderPager(totalPaginas) {
        let html = `<li class="page-item ${pagina <= 1 ? 'disabled' : ''}">
                <a class="page-link" href="#" data-page="${pagina - 1}">&laquo;</a></li>`;
        const desde = Math.max(1, pagina - 2);
        const hasta = Math.min(totalPaginas, pagina + 2);
        for (let p = desde; p <= hasta; p++) {
            html += `<li class="page-item ${p === pagina ? 'active' : ''}">
                <a class="page-link" href="#" data-page="${p}">${p}</a></li>`;
        }
        html += `<li class="page-item ${pagina >= totalPaginas ? 'disabled' : ''}">
                <a class="page-link" href="#" data-page="${pagina + 1}">&raquo;</a></li>`;
        pager.innerHTML = html;
    }

    pager.addEventListener('click', (e) => {
        const enlace = e.target.closest('a[data-page]');
        if (!enlace) return;
        e.preventDefault();
        const destino = parseInt(enlace.dataset.page, 10);
        if (!Number.isNaN(destino) && destino >= 1) {
            pagina = destino;
            aplicar();
        }
    });

    input.addEventListener('input', () => {
        terminos = input.value.toLowerCase().split(/\s+/).filter(Boolean);
        pagina = 1;
        aplicar();
    });

    selector.addEventListener('change', () => {
        tamano = parseInt(selector.value, 10) || 10;
        pagina = 1;
        aplicar();
    });

    // Recalcular cuando la entidad vuelve a renderizar el tbody.
    new MutationObserver(() => {
        pagina = 1;
        aplicar();
    }).observe(tbody, { childList: true });

    aplicar();
}
