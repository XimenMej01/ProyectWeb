window.categoriasInicializado = false;

(function() {
    if (window.categoriasInicializado) return;
    window.categoriasInicializado = true;
    setTimeout(inicializarModuloCategorias, 0);
})();

function inicializarModuloCategorias() {
    const btnNueva = document.getElementById('btnNuevaCategoria');
    if (!btnNueva) return;

    const modal = new bootstrap.Modal(document.getElementById('categoriaModal'));
    const form = document.getElementById('formCategoria');
    const idCampo = document.getElementById('categoriaId');
    const nombre = document.getElementById('nombre');
    const descripcion = document.getElementById('descripcion');
    const contenedorEstado = document.getElementById('contenedorEstadoCategoria');
    const estadoSelect = document.getElementById('estadoCategoria');
    const modalLabel = document.getElementById('categoriaModalLabel');
    const btnGuardar = document.getElementById('btnGuardarCategoria');

    let dataTable = null;

    function notificar(msg, tipo = 'success') {
        const container = document.querySelector('.toast-container');
        if (!container) return;
        const toast = document.createElement('div');
        toast.className = `toast align-items-center text-white bg-${tipo === 'success' ? 'success' : 'danger'} border-0`;
        toast.setAttribute('role', 'alert');
        toast.innerHTML = `<div class="d-flex"><div class="toast-body"><i class="fas ${tipo === 'success' ? 'fa-check-circle' : 'fa-exclamation-circle'} me-2"></i>${msg}</div><button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast"></button></div>`;
        container.appendChild(toast);
        new bootstrap.Toast(toast, { delay: 4000 }).show();
        toast.addEventListener('hidden.bs.toast', () => toast.remove());
    }

    function refrescar() {
    dataTable?.ajax.reload(null, false);
    if (typeof Dashboard !== 'undefined') Dashboard.actualizarCategorias();
    }

    function limpiar() {
        form.reset();
        idCampo.value = '';
        contenedorEstado.style.display = 'none';
        estadoSelect.value = '1';
    }

    function inicializarTabla() {
        if (dataTable) dataTable.destroy();
        dataTable = new DataTable('#tabla-categorias', {
            processing: true,
            serverSide: true,
            ajax: (data, cb) => {
                const pag = Math.floor(data.start / data.length);
                const tam = data.length;
                const busqueda = data.search.value;
                fetch(`/api/categorias?busqueda=${encodeURIComponent(busqueda)}&pagina=${pag}&tamano=${tam}`, { credentials: 'include' })
                    .then(res => res.ok ? res.json() : Promise.reject())
                    .then(page => cb({ draw: data.draw, recordsTotal: page.totalElements, recordsFiltered: page.totalElements, data: page.content }))
                    .catch(err => { console.error(err); notificar('Error al cargar tabla', 'danger'); cb({ draw: data.draw, recordsTotal: 0, recordsFiltered: 0, data: [] }); });
            },
            columns: [
                { data: 'id' },
                { data: 'nombre' },
                { data: 'descripcion' },
                { data: 'estado', render: e => e === 1 ? '<span class="badge bg-success">Activo</span>' : (e === 0 ? '<span class="badge bg-warning text-dark">Inactivo</span>' : '<span class="badge bg-danger">Eliminado</span>') },
                { data: 'id', orderable: false, render: (id, _, row) => {
                    if (row.estado === 2) return `<div class="btn-group btn-group-sm"><button class="btn btn-outline-secondary" disabled><i class="fas fa-ban"></i></button></div>`;
                    return `<div class="btn-group btn-group-sm">
                        <button class="btn btn-outline-info btn-toggle-estado" data-id="${id}" data-estado="${row.estado}" title="${row.estado === 1 ? 'Desactivar' : 'Activar'}"><i class="fas ${row.estado === 1 ? 'fa-toggle-on' : 'fa-toggle-off'}"></i></button>
                        <button class="btn btn-outline-warning btn-editar-categoria" data-id="${id}" title="Editar"><i class="fas fa-pen"></i></button>
                        <button class="btn btn-outline-danger btn-eliminar-categoria" data-id="${id}" title="Eliminar"><i class="fas fa-trash"></i></button>
                    </div>`;
                } }
            ],
            order: [[0, 'desc']], responsive: true, lengthMenu: [1,3,4,5], pageLength: 3
        });
    }

    async function api(method, url, body = null) {
        const opts = { method, credentials: 'include', headers: body && !(body instanceof FormData) ? { 'Content-Type': 'application/json' } : undefined };
        if (body) opts.body = body instanceof FormData ? body : JSON.stringify(body);
        const res = await fetch(url, opts);
        if (!res.ok) throw new Error(await res.text() || 'Error en la petición');
        return res.status === 204 ? null : await res.json();
    }

    document.querySelector('#tabla-categorias tbody')?.addEventListener('click', async (e) => {
        const btn = e.target.closest('button');
        if (!btn) return;
        const id = parseInt(btn.dataset.id);
        if (isNaN(id)) return;

        if (btn.classList.contains('btn-editar-categoria')) {
            try {
                const cat = await api('GET', `/api/categorias/${id}`);
                idCampo.value = cat.id;
                nombre.value = cat.nombre;
                descripcion.value = cat.descripcion || '';
                estadoSelect.value = cat.estado;
                contenedorEstado.style.display = 'block';
                modalLabel.textContent = 'Editar Categoría';
                modal.show();
            } catch (err) { Swal.fire('Error', err.message, 'error'); }
        }
        else if (btn.classList.contains('btn-toggle-estado')) {
            const nuevoEstado = parseInt(btn.dataset.estado) === 1 ? 0 : 1;
            const accion = nuevoEstado === 1 ? 'activar' : 'desactivar';
            if (await Swal.fire({ title: `¿${accion === 'activar' ? 'Activar' : 'Desactivar'} categoría?`, text: `La categoría quedará ${accion === 'activar' ? 'activa' : 'inactiva'}.`, icon: 'question', showCancelButton: true, confirmButtonText: `Sí, ${accion}` }).then(res => res.isConfirmed)) {
                try { await api('PUT', `/api/categorias/${id}`, { estado: nuevoEstado }); Swal.fire('¡Éxito!', `Categoría ${accion}da`, 'success'); refrescar(); } catch (err) { Swal.fire('Error', err.message, 'error'); }
            }
        }
        else if (btn.classList.contains('btn-eliminar-categoria')) {
            if (await Swal.fire({ title: '¿Eliminar categoría?', text: 'Se marcará como eliminada (no se borrará físicamente).', icon: 'warning', showCancelButton: true, confirmButtonText: 'Sí, eliminar' }).then(res => res.isConfirmed)) {
                try { await api('DELETE', `/api/categorias/${id}`); Swal.fire('Eliminada', 'Categoría eliminada lógicamente', 'success'); refrescar(); } catch (err) { Swal.fire('Error', err.message, 'error'); }
            }
        }
    });

    form.addEventListener('submit', async (e) => {
        e.preventDefault();
        const id = idCampo.value;
        const nombreVal = nombre.value.trim();
        if (!nombreVal) return notificar('El nombre es obligatorio', 'danger');

        btnGuardar.disabled = true;
        const spinner = btnGuardar.querySelector('.spinner-border');
        const textoBtn = btnGuardar.querySelector('.button-text');
        spinner.classList.remove('d-none');
        textoBtn.textContent = 'Guardando...';

        try {
            if (id) {
                const datos = { nombre: nombreVal, descripcion: descripcion.value.trim() };
                if (contenedorEstado.style.display !== 'none') datos.estado = parseInt(estadoSelect.value);
                await api('PUT', `/api/categorias/${id}`, datos);
                Swal.fire('¡Éxito!', 'Categoría actualizada', 'success');
            } else {
                await api('POST', '/api/categorias', { nombre: nombreVal, descripcion: descripcion.value.trim() });
                Swal.fire('¡Éxito!', 'Categoría creada', 'success');
            }
            modal.hide();
            refrescar();
        } catch (err) { Swal.fire('Error', err.message, 'error'); }
        finally { btnGuardar.disabled = false; spinner.classList.add('d-none'); textoBtn.textContent = 'Guardar'; }
    });

    document.getElementById('categoriaModal').addEventListener('hidden.bs.modal', () => { limpiar(); modalLabel.textContent = 'Nueva Categoría'; });
    btnNueva.addEventListener('click', () => { limpiar(); modal.show(); });

    inicializarTabla();

}