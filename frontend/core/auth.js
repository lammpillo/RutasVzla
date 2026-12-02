/*Lee el mapa de permisos devuelto
por Spring Boot desde information_schema.role_table_grants 
y elimina del DOM cualquier botón o enlace para el cual el rol actual no tenga privilegio.*/

const auth = {
    getSesion() {
        return JSON.parse(localStorage.getItem('sesion_bd') || 'null');
    },

    tienePermiso(tabla, accion) {
        const sesion = this.getSesion();
        if (!sesion || !sesion.permisos) return false;
        if (sesion.esSuperusuario) return true; // Ej. rol postgres o admin

        const permisosTabla = sesion.permisos[tabla.toLowerCase()] || [];
        return permisosTabla.includes(accion.toUpperCase());
    },

    // Recorre el HTML y elimina botones/opciones sin permiso
    aplicarPermisosDOM(contenedor = document) {
        const elementos = contenedor.querySelectorAll('[data-tabla][data-accion]');
        elementos.forEach(el => {
            const tabla = el.getAttribute('data-tabla');
            const accion = el.getAttribute('data-accion');
            if (!this.tienePermiso(tabla, accion)) {
                el.remove();
            }
        });
    },

    cerrarSesion() {
        localStorage.removeItem('sesion_bd');
        window.location.href = 'index.html';
    }
};