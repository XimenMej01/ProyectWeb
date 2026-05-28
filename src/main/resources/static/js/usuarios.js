/**
 * usuarios.js - Módulo Gestión de Usuarios (con cache-busting para fotos)
 */

window.usuariosInicializado = false;

window.fotoCacheBuster = Date.now();

(function() {
    setTimeout(() => {
        if (window.usuariosInicializado) return;
        window.usuariosInicializado = true;
        inicializarModuloUsuarios();
    }, 0);
})();

function inicializarModuloUsuarios() {
    const btnNuevoUsuario = document.getElementById('btnNuevoUsuario');
    const formUsuario = document.getElementById('formUsuario');
    const usuarioId = document.getElementById('usuarioId');
    const nombreUsuario = document.getElementById('nombreUsuario');
    const correoElectronico = document.getElementById('correoElectronico');
    const contrasena = document.getElementById('contrasena');
    const perfilSelect = document.getElementById('perfilSelect');
    const fotoFile = document.getElementById('fotoFile');
    const fotoPreview = document.getElementById('fotoPreview');
    const contenedorEstado = document.getElementById('contenedorEstado');
    const estadoCheck = document.getElementById('estadoCheck');
    const modalLabel = document.getElementById('usuarioModalLabel');
    const btnGuardar = document.getElementById('btnGuardar');

    if (!btnNuevoUsuario) return;

    const usuarioModal = new bootstrap.Modal(document.getElementById('usuarioModal'));
    const defaultFoto = 'https://via.placeholder.com/150';
    let dataTable = null;
    let perfilUsuarioEditando = '';   // almacenará el perfil del usuario en edición

    // Toast rápido para notificaciones menores
    function mostrarNotificacion(mensaje, tipo = 'success') {
        const container = document.querySelector('.toast-container');
        if (!container) return;
        const toastId = 'toast-' + Date.now();
        const icono = tipo === 'success' ? 'fa-check-circle' : 'fa-exclamation-circle';
        const bgClass = tipo === 'success' ? 'bg-success' : (tipo === 'danger' ? 'bg-danger' : 'bg-warning');
        const html = `
            <div id="${toastId}" class="toast align-items-center text-white ${bgClass} border-0" role="alert">
                <div class="d-flex">
                    <div class="toast-body"><i class="fas ${icono} me-2"></i>${mensaje}</div>
                    <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast"></button>
                </div>
            </div>`;
        container.insertAdjacentHTML('beforeend', html);
        const toastEl = document.getElementById(toastId);
        const toast = new bootstrap.Toast(toastEl, { delay: 4000 });
        toastEl.addEventListener('hidden.bs.toast', () => toastEl.remove());
        toast.show();
    }

    // Cargar perfiles desde el backend
    async function cargarPerfiles() {
        try {
            const resp = await fetch('/api/perfiles?pagina=0&tamano=100', { credentials: 'include' });
            if (!resp.ok) throw new Error('Error al cargar perfiles');
            const data = await resp.json();
            const perfiles = data.content || data;
            const select = document.getElementById('perfilSelect');
            select.innerHTML = '<option value="">-- Seleccione un perfil --</option>';
            perfiles.forEach(perfil => {
                if (perfil.estado === 1) {
                    const option = document.createElement('option');
                    option.value = perfil.id;
                    option.textContent = perfil.nombre;
                    select.appendChild(option);
                }
            });
        } catch (error) {
            console.error(error);
            mostrarNotificacion('No se pudieron cargar los perfiles', 'danger');
        }
    }

    // Inicializar DataTable (server-side) excluyendo eliminados
    function inicializarTabla() {
        if (dataTable) {
            dataTable.destroy();
            dataTable = null;
        }
        dataTable = new DataTable('#tabla-usuarios', {
            processing: true,
            serverSide: true,
            ajax: function (data, callback) {
                const pagina = Math.floor(data.start / data.length);
                const tamano = data.length;
                const busqueda = data.search.value || '';
                fetch(`/api/usuarios?busqueda=${encodeURIComponent(busqueda)}&pagina=${pagina}&tamano=${tamano}`, { credentials: 'include' })
                    .then(resp => resp.ok ? resp.json() : Promise.reject())
                    .then(page => {
                        callback({
                            draw: data.draw,
                            recordsTotal: page.totalElements,
                            recordsFiltered: page.totalElements,
                            data: page.content
                        });
                    })
                    .catch(err => {
                        console.error(err);
                        mostrarNotificacion('Error al cargar la tabla', 'danger');
                        callback({ draw: data.draw, recordsTotal: 0, recordsFiltered: 0, data: [] });
                    });
            },
            columns: [
                { data: 'id' },
                {
                    data: 'foto',
                    render: (foto) => {
                        const cacheBuster = window.fotoCacheBuster ? `?v=${window.fotoCacheBuster}` : '';
                        const src = foto ? `/fotos/${foto}${cacheBuster}` : defaultFoto;
                        return `<img src="${src}" width="40" height="40" class="rounded-circle" style="object-fit:cover;"
                                     onerror="this.onerror=null; this.src='${defaultFoto}';">`;
                    }
                },
                { data: 'nombreUsuario' },
                { data: 'correoElectronico' },
                { data: 'nombrePerfil' },
                { data: 'estado', render: (estado) => {
                    if (estado === 1) return '<span class="badge bg-success">Activo</span>';
                    if (estado === 0) return '<span class="badge bg-warning text-dark">Inactivo</span>';
                    return '<span class="badge bg-danger">Eliminado</span>';
                }},
                { data: 'id', orderable: false, render: (id, type, row) => {
                    const estado = row.estado;
                    let botones = `<div class="btn-group btn-group-sm">`;
                    botones += `<button class="btn btn-outline-info btn-toggle-estado" data-id="${id}" data-estado="${estado}" title="Cambiar estado"><i class="fas ${estado === 1 ? 'fa-toggle-on' : 'fa-toggle-off'}"></i></button>`;
                    botones += `<button class="btn btn-outline-warning btn-editar" data-id="${id}" title="Editar"><i class="fas fa-pen"></i></button>`;
                    if (estado !== 2) botones += `<button class="btn btn-outline-danger btn-eliminar" data-id="${id}" title="Eliminar"><i class="fas fa-trash"></i></button>`;
                    else botones += `<button class="btn btn-outline-success btn-restaurar" data-id="${id}" title="Restaurar"><i class="fas fa-trash-restore"></i></button>`;
                    botones += `</div>`;
                    return botones;
                }}
            ],
            order: [[0, 'desc']],
            responsive: true,
            lengthMenu: [1, 3, 4, 5],
            pageLength: 3
        });
    }

    function refrescarTabla() {
        window.fotoCacheBuster = Date.now();
        if (dataTable) dataTable.ajax.reload(null, false);
        if (typeof Dashboard !== 'undefined') Dashboard.actualizarCategorias();
    }

    function limpiarFormulario() {
        formUsuario.reset();
        usuarioId.value = '';
        fotoPreview.src = defaultFoto;
        contenedorEstado.style.display = 'none';
        estadoCheck.checked = false;
        contrasena.required = true;
        fotoFile.value = '';
        perfilUsuarioEditando = '';
    }

    function prepararModalCrear() {
        limpiarFormulario();
        modalLabel.textContent = 'Nuevo Usuario';
        cargarPerfiles().then(() => usuarioModal.show());
    }

    async function abrirModalEditar(id) {
        limpiarFormulario();
        contenedorEstado.style.display = 'block';
        contrasena.required = false;
        modalLabel.textContent = 'Editar Usuario';
        try {
            await cargarPerfiles();
            const resp = await fetch(`/api/usuarios/${id}`, { credentials: 'include' });
            if (!resp.ok) throw new Error('No se pudo obtener el usuario');
            const usuario = await resp.json();
            usuarioId.value = usuario.id;
            nombreUsuario.value = usuario.nombreUsuario;
            correoElectronico.value = usuario.correoElectronico;
            contrasena.value = '';
            const option = [...perfilSelect.options].find(opt => opt.textContent === usuario.nombrePerfil);
            if (option) perfilSelect.value = option.value;
            estadoCheck.checked = usuario.estado === 1;
            fotoPreview.src = usuario.foto ? `/fotos/${usuario.foto}?v=${Date.now()}` : defaultFoto;
            // Guardar el perfil del usuario que se está editando
            perfilUsuarioEditando = usuario.nombrePerfil;
            usuarioModal.show();
        } catch (error) {
            console.error(error);
            Swal.fire('Error', error.message, 'error');
        }
    }

    // Cambiar estado (Activo/Inactivo)
    async function cambiarEstado(id, nuevoEstado) {
        // Si se intenta desactivar y el perfil es Administrador, bloqueamos la acción
        if (nuevoEstado === 0) {
            // Obtener datos de la fila correspondiente
            const fila = document.querySelector(`#tabla-usuarios tbody button[data-id="${id}"]`);
            if (fila) {
                const rowData = dataTable.row(fila.closest('tr')).data();
                if (rowData && rowData.nombrePerfil === 'Administrador') {
                    Swal.fire({
                        icon: 'warning',
                        title: 'Acción no permitida',
                        text: 'No se puede desactivar un usuario con perfil Administrador.',
                        confirmButtonColor: '#3085d6'
                    });
                    return;
                }
            }
        }

        const accion = nuevoEstado === 1 ? 'activar' : 'desactivar';
        const resultado = await Swal.fire({
            title: `¿${accion === 'activar' ? 'Activar' : 'Desactivar'} usuario?`,
            text: `El usuario quedará ${accion === 'activar' ? 'activo' : 'inactivo'}.`,
            icon: 'question',
            showCancelButton: true,
            confirmButtonColor: '#3085d6',
            cancelButtonColor: '#d33',
            confirmButtonText: `Sí, ${accion}`,
            cancelButtonText: 'Cancelar'
        });
        if (!resultado.isConfirmed) return;

        try {
            const formData = new FormData();
            formData.append('estado', nuevoEstado);
            const resp = await fetch(`/api/usuarios/${id}`, { method: 'PUT', body: formData, credentials: 'include' });
            if (!resp.ok) {
                let msg = 'No se pudo cambiar el estado';
                try {
                    const texto = await resp.text();
                    if (texto.includes("No tiene permisos")) msg = "No tiene permisos para modificar un administrador";
                    else if (texto.includes("No puede eliminar su propio usuario")) msg = " No puede eliminarse a sí mismo";
                    else msg = texto;
                } catch(e) {}
                throw new Error(msg);
            }
            Swal.fire('¡Éxito!', `Usuario ${accion}do correctamente`, 'success');
            refrescarTabla();
            if (typeof Dashboard !== 'undefined') Dashboard.actualizarUsuarios();
        } catch (error) {
            Swal.fire('Error', error.message, 'error');
        }
    }

    // Eliminación lógica con validaciones personalizadas
    async function eliminarUsuario(id) {
        const resultado = await Swal.fire({
            title: '¿Eliminar usuario?',
            text: 'El usuario no se borrará físicamente, solo cambiará su estado a "Eliminado".',
            icon: 'warning',
            showCancelButton: true,
            confirmButtonColor: '#d33',
            cancelButtonColor: '#3085d6',
            confirmButtonText: 'Sí, eliminar',
            cancelButtonText: 'Cancelar'
        });
        if (!resultado.isConfirmed) return;

        try {
            const resp = await fetch(`/api/usuarios/${id}`, { method: 'DELETE', credentials: 'include' });
            if (!resp.ok) {
                let mensajeError = 'Error al eliminar';
                try {
                    const errorText = await resp.text();
                    if (errorText.includes("No puede eliminar su propio usuario")) mensajeError = " No puede eliminar su propia cuenta";
                    else if (errorText.includes("No tiene permisos para eliminar a un administrador")) mensajeError = " Solo un administrador puede eliminar a otro administrador";
                    else mensajeError = errorText;
                } catch(e) {}
                throw new Error(mensajeError);
            }
            Swal.fire('Eliminado', 'El usuario ha sido eliminado lógicamente', 'success');
            refrescarTabla();
            if (typeof Dashboard !== 'undefined') Dashboard.actualizarUsuarios();
        } catch (error) {
            Swal.fire('Error', error.message, 'error');
        }
    }

    // Restaurar usuario
    async function restaurarUsuario(id) {
        const resultado = await Swal.fire({
            title: '¿Restaurar usuario?',
            text: 'El usuario volverá a estar activo.',
            icon: 'question',
            showCancelButton: true,
            confirmButtonColor: '#3085d6',
            cancelButtonColor: '#d33',
            confirmButtonText: 'Sí, restaurar',
            cancelButtonText: 'Cancelar'
        });
        if (!resultado.isConfirmed) return;

        try {
            const resp = await fetch(`/api/usuarios/${id}/restaurar`, { method: 'PATCH', credentials: 'include' });
            if (!resp.ok) throw new Error('Error al restaurar');
            Swal.fire('Restaurado', 'El usuario ha sido restaurado', 'success');
            refrescarTabla();
            if (typeof Dashboard !== 'undefined') Dashboard.actualizarUsuarios();
        } catch (error) {
            Swal.fire('Error', error.message, 'error');
        }
    }

    // Eventos de la tabla (delegación)
    document.querySelector('#tabla-usuarios tbody')?.addEventListener('click', function (e) {
        const boton = e.target.closest('button');
        if (!boton) return;
        const id = boton.getAttribute('data-id');
        if (boton.classList.contains('btn-editar')) abrirModalEditar(id);
        else if (boton.classList.contains('btn-eliminar')) eliminarUsuario(id);
        else if (boton.classList.contains('btn-restaurar')) restaurarUsuario(id);
        else if (boton.classList.contains('btn-toggle-estado')) {
            const estadoActual = parseInt(boton.getAttribute('data-estado'));
            cambiarEstado(id, estadoActual === 1 ? 0 : 1);
        }
    });

    btnNuevoUsuario.addEventListener('click', prepararModalCrear);

    formUsuario.addEventListener('submit', async function (e) {
        e.preventDefault();
        const id = usuarioId.value;
        const esEdicion = id !== '';

        // --- Validación extra para no desactivar administradores ---
        if (esEdicion && perfilUsuarioEditando === 'Administrador' && !estadoCheck.checked) {
            Swal.fire({
                icon: 'warning',
                title: 'Acción no permitida',
                text: 'No se puede desactivar un usuario con perfil Administrador.',
                confirmButtonColor: '#3085d6'
            });
            return;
        }

        if (!nombreUsuario.value.trim() || !correoElectronico.value.trim() || !perfilSelect.value) {
            mostrarNotificacion('Complete los campos obligatorios', 'danger');
            return;
        }
        if (!esEdicion && !contrasena.value.trim()) {
            mostrarNotificacion('La contraseña es obligatoria', 'danger');
            return;
        }

        btnGuardar.disabled = true;
        const spinner = btnGuardar.querySelector('.spinner-border');
        const buttonText = btnGuardar.querySelector('.button-text');
        spinner.classList.remove('d-none');
        buttonText.textContent = 'Guardando...';

        const formData = new FormData();
        formData.append('nombreUsuario', nombreUsuario.value.trim());
        formData.append('correoElectronico', correoElectronico.value.trim());
        if (contrasena.value.trim()) formData.append('contrasena', contrasena.value.trim());
        formData.append('idPerfil', perfilSelect.value);
        if (esEdicion) formData.append('estado', estadoCheck.checked ? '1' : '0');
        if (fotoFile.files[0]) formData.append('fotoFile', fotoFile.files[0]);

        const url = esEdicion ? `/api/usuarios/${id}` : '/api/usuarios';
        const method = esEdicion ? 'PUT' : 'POST';

        try {
            const resp = await fetch(url, { method, body: formData, credentials: 'include' });
            if (!resp.ok) {
                let errorMsg = 'Error al guardar';
                try {
                    errorMsg = await resp.text();
                    if (errorMsg.includes("No tiene permisos")) errorMsg = "No tiene permisos para editar un administrador";
                } catch(e) {}
                throw new Error(errorMsg);
            }
            Swal.fire('¡Éxito!', `Usuario ${esEdicion ? 'actualizado' : 'creado'} correctamente`, 'success');
            usuarioModal.hide();
            refrescarTabla();
            if (typeof Dashboard !== 'undefined') Dashboard.actualizarUsuarios();
        } catch (error) {
            Swal.fire('Error', error.message, 'error');
        } finally {
            btnGuardar.disabled = false;
            spinner.classList.add('d-none');
            buttonText.textContent = 'Guardar';
        }
    });

    fotoFile.addEventListener('change', function () {
        const file = this.files[0];
        if (file) {
            const reader = new FileReader();
            reader.onload = (e) => fotoPreview.src = e.target.result;
            reader.readAsDataURL(file);
        }
    });

    document.getElementById('usuarioModal').addEventListener('hidden.bs.modal', () => {
        fotoFile.value = '';
    });

    inicializarTabla();
    cargarPerfiles();
}