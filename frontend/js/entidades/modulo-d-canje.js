const historialCanjes = [];

document.addEventListener('DOMContentLoaded', async () => {
    document.getElementById('form-canje').addEventListener('submit', procesarCanje);
    const comercios = await api.get('/modulo-d/usuarios-juridicos/comercios') || [];
    document.getElementById('campo-comercio').innerHTML = comercios
        .map(c => `<option value="${c.rif}">${c.razonSocial} (${c.rif})</option>`)
        .join('');
});

async function procesarCanje(e) {
    e.preventDefault();
    const rif = document.getElementById('campo-comercio').value;
    const codigoVerificacion = document.getElementById('campo-codigo').value.trim();

    const res = await api.post(
        `/modulo-d/usuarios-juridicos/comercios/${encodeURIComponent(rif)}/canjear-credencial`,
        { codigoVerificacion }
    );

    if (res) {
        historialCanjes.unshift({
            codigo: codigoVerificacion,
            rif,
            fecha: res.fechaHoraCanje
        });
        renderHistorial();
        document.getElementById('campo-codigo').value = '';
    }
}

function renderHistorial() {
    document.getElementById('tabla-body').innerHTML = historialCanjes.map(item => `
        <tr>
            <td class="fw-semibold">${item.codigo}</td>
            <td>${item.rif}</td>
            <td>${item.fecha}</td>
            <td><span class="badge bg-success">CANJEADO</span></td>
        </tr>
    `).join('');
}