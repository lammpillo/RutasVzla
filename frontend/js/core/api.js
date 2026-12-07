/*Maneja todas las peticiones HTTP, envía la sesión/credenciales 
del usuario y captura automáticamente los errores 403 Forbidden 
si alguien intenta ejecutar una 
acción sin privilegios en PostgreSQL. */

const API_BASE_URL = 'http://localhost:8080/api';
const JSREPORT_URL = 'http://localhost:5488/api/report'; // Ajusta el puerto de tu servidor jsreport

const api = {
    async request(endpoint, options = {}) {
        const sesion = JSON.parse(localStorage.getItem('sesion_bd') || 'null');
        if (!sesion && !endpoint.includes('/auth/login')) {
            window.location.href = 'index.html';
            return;
        }

        const headers = {
            'Content-Type': 'application/json',
            ...(sesion?.token ? { 'Authorization': `Bearer ${sesion.token}` } : {}),
            ...(sesion?.usuario ? { 'X-DB-User': sesion.usuario } : {}),
            ...options.headers
        };

        const response = await fetch(`${API_BASE_URL}${endpoint}`, {
            ...options,
            headers
        });

        if (response.status === 401) {
            localStorage.removeItem('sesion_bd');
            window.location.href = 'index.html';
            throw new Error('Sesión expirada');
        }

        if (response.status === 403) {
            alert('Acceso denegado por PostgreSQL: No tienes privilegios suficientes para esta operación.');
            throw new Error('Forbidden');
        }

        if (!response.ok) {
            const errorText = await response.text();
            throw new Error(errorText || `Error HTTP ${response.status}`);
        }

        return response.status === 204 ? null : response.json();
    },

    get: (endpoint) => api.request(endpoint, { method: 'GET' }),
    post: (endpoint, body) => api.request(endpoint, { method: 'POST', body: JSON.stringify(body) }),
    put: (endpoint, body) => api.request(endpoint, { method: 'PUT', body: JSON.stringify(body) }),
    delete: (endpoint) => api.request(endpoint, { method: 'DELETE' }),

    // Generador universal de reportes con jsreport
    async generarReporte(nombrePlantilla, payloadData) {
        try {
            // Mantiene compatibilidad si algún CRUD antiguo envía solo un arreglo
            const dataFinal = Array.isArray(payloadData) ? { items: payloadData } : payloadData;

            const response = await fetch(JSREPORT_URL, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    template: { name: nombrePlantilla },
                    data: dataFinal
                })
            });
            if (!response.ok) throw new Error('Error generando reporte en jsreport');
            const blob = await response.blob();
            const url = window.URL.createObjectURL(blob);
            window.open(url, '_blank');
        } catch (error) {
            console.error(error);
            alert('No se pudo generar el reporte. Verifica que jsreport esté corriendo en el puerto 5488.');
        }
    }
};