window.perfilesInicializado = false;

(function() {
    setTimeout(() => {
        if (window.perfilesInicializado) return;
        window.perfilesInicializado = true;
        inicializarModuloPerfiles();
    }, 0);
})();

function inicializarModuloPerfiles() {
    const btnNuevo = document.getElementById('btnNuevoPerfil');
    if (!btnNuevo) return;

    const modalPerfil = new bootstrap.Modal(document.getElementById('perfilModal'));
    const modalOpciones = new bootstrap.Modal(document.getElementById('opcionesModal'));
    let dataTable = null;

    // ID del perfil del usuario actual
    const idPerfilUsuarioActual = parseInt(sessionStorage.getItem('idPerfil'));

    let perfilIdAsignacion = null;

    //  Funciones auxiliares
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

    function refrescarTabla() {
        if (dataTable) dataTable.ajax.reload(null, false);
        if (typeof Dashboard !== 'undefined') Dashboard.actualizarPerfiles();
    }

    function limpiarFormularioPerfil() {
        document.getElementById('formPerfil').reset();
        document.getElementById('perfilId').value = '';
        document.getElementById('nombre').value = '';
        document.getElementById('descripcion').value = '';
    }

    function inicializarTabla() {
        if (dataTable) {
            dataTable.destroy();
        }
        dataTable = new DataTable('#tabla-perfiles', {
            processing: true,
            serverSide: true,
            ajax: function(data, callback) {
                const pagina = Math.floor(data.start / data.length);
                const tamano = data.length;
                const busqueda = data.search.value || '';
                fetch(`/api/perfiles?busqueda=${encodeURIComponent(busqueda)}&pagina=${pagina}&tamano=${tamano}`, {
                    credentials: 'include'
                })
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
                { data: 'nombre' },
                { data: 'descripcion' },
                {
                    data: 'estado',
                    render: function(estado) {
                        if (estado === 1) return '<span class="badge bg-success">Activo</span>';
                        if (estado === 0) return '<span class="badge bg-warning text-dark">Inactivo</span>';
                        return '<span class="badge bg-danger">Eliminado</span>';
                    }
                },
                {
                    data: 'id',
                    orderable: false,
                    render: function(id, type, row) {
                        const nombre = row.nombre;
                        const estado = row.estado;
                        const esAdministrador = (nombre === 'Administrador');
                        const esMiPerfil = (id === idPerfilUsuarioActual);
                        const eliminado = (estado === 2);

                        let botones = `<div class="btn-group btn-group-sm">`;

                        // Botón Asignar Opciones
                        let asignarDisabled = (esAdministrador || esMiPerfil || eliminado);
                        let asignarTitle = asignarDisabled ? (esAdministrador ? 'No se pueden modificar accesos del perfil Administrador' : (esMiPerfil ? 'No puede modificar sus propios accesos' : 'Perfil eliminado')) : 'Asignar accesos';
                        botones += `<button class="btn btn-outline-primary btn-asignar" data-id="${id}" ${asignarDisabled ? 'disabled' : ''} title="${asignarTitle}"><i class="fas fa-key"></i></button>`;

                        // Botón Editar
                        let editarDisabled = (esAdministrador || eliminado);
                        let editarTitle = editarDisabled ? (esAdministrador ? 'No se puede editar el perfil Administrador' : 'Perfil eliminado') : 'Editar';
                        botones += `<button class="btn btn-outline-warning btn-editar" data-id="${id}" ${editarDisabled ? 'disabled' : ''} title="${editarTitle}"><i class="fas fa-pen"></i></button>`;

                        // Botón cambiar estado (mostrar solo si no está eliminado)
                        if (!eliminado) {
                            const esActivo = estado === 1;
                            let estadoDisabled = (esAdministrador || esMiPerfil);
                            let estadoTitle = estadoDisabled ? (esAdministrador ? 'No se puede cambiar el estado del perfil Administrador' : 'No puede desactivar su propio perfil') : (esActivo ? 'Desactivar' : 'Activar');
                            botones += `<button class="btn btn-outline-info btn-toggle-estado" data-id="${id}" data-estado="${estado}" ${estadoDisabled ? 'disabled' : ''} title="${estadoTitle}">
                                            <i class="fas ${esActivo ? 'fa-toggle-on' : 'fa-toggle-off'}"></i>
                                        </button>`;
                        }

                        // Botón eliminar (mostrar solo si no está eliminado)
                        if (!eliminado) {
                            let eliminarDisabled = (esAdministrador || esMiPerfil);
                            let eliminarTitle = eliminarDisabled ? (esAdministrador ? 'No se puede eliminar el perfil Administrador' : 'No puede eliminar su propio perfil') : 'Eliminar (lógico)';
                            botones += `<button class="btn btn-outline-danger btn-eliminar" data-id="${id}" ${eliminarDisabled ? 'disabled' : ''} title="${eliminarTitle}"><i class="fas fa-trash"></i></button>`;
                        }

                        botones += `</div>`;
                        return botones;
                    }
                }
            ],
            order: [[0, 'desc']],
            responsive: true,
            lengthMenu: [1, 3, 4, 5],
            pageLength: 3
        });
    }

    //  CRUD de Perfiles
    async function crearPerfil(datos) {
        const resp = await fetch('/api/perfiles', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(datos),
            credentials: 'include'
        });
        if (!resp.ok) {
            let errorData;
            try {
                errorData = await resp.json();
            } catch(e) {
                errorData = { mensaje: 'Error al crear perfil' };
            }

            // Si es un conflicto (409) y viene información de un perfil inactivo
            if (resp.status === 409 && errorData.perfilId) {
                const error = new Error(errorData.mensaje || 'Conflicto');
                error.perfilId = errorData.perfilId;
                error.nombreExistente = errorData.nombreExistente;
                error.estadoExistente = errorData.estadoExistente || 0;
                throw error;
            }

            throw new Error(errorData.mensaje || 'Error al crear perfil');
        }
        return await resp.json();
    }

    async function actualizarPerfil(id, datos) {
        const resp = await fetch(`/api/perfiles/${id}`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(datos),
            credentials: 'include'
        });
        if (!resp.ok) {
            let errorMsg = 'Error al actualizar perfil';
            try {
                const error = await resp.json();
                errorMsg = error.mensaje || errorMsg;
            } catch(e) {}
            throw new Error(errorMsg);
        }
        return await resp.json();
    }

    async function eliminarPerfil(id) {
        const resp = await fetch(`/api/perfiles/${id}`, {
            method: 'DELETE',
            credentials: 'include'
        });
        if (!resp.ok) {
            let errorMsg = 'Error al eliminar perfil';
            try {
                const texto = await resp.text();
                if (texto) errorMsg = texto;
            } catch(e) {}
            throw new Error(errorMsg);
        }
    }

    async function cambiarEstadoPerfil(id, nuevoEstado) {
        const resp = await fetch(`/api/perfiles/${id}`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ estado: nuevoEstado }),
            credentials: 'include'
        });
        if (!resp.ok) {
            let errorMsg = 'Error al cambiar estado';
            try {
                const error = await resp.json();
                errorMsg = error.mensaje || errorMsg;
            } catch(e) {}
            throw new Error(errorMsg);
        }
    }

    //  Asignación de Opciones
    async function cargarOpcionesDisponibles() {
        const resp = await fetch('/api/opciones', { credentials: 'include' });
        if (!resp.ok) throw new Error('No se pudieron cargar las opciones');
        return await resp.json();
    }

    async function cargarOpcionesAsignadas(perfilId) {
        const resp = await fetch(`/api/perfiles/${perfilId}/opciones`, { credentials: 'include' });
        if (!resp.ok) throw new Error('No se pudieron cargar las opciones asignadas');
        return await resp.json();
    }

    async function guardarAsignacionOpciones(perfilId, idsOpcion) {
        const resp = await fetch(`/api/perfiles/${perfilId}/opciones`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ idsOpcion: idsOpcion }),
            credentials: 'include'
        });
        if (!resp.ok) {
            let errorMsg = 'Error al asignar opciones';
            try {
                const error = await resp.json();
                errorMsg = error.mensaje || errorMsg;
            } catch(e) {}
            throw new Error(errorMsg);
        }
    }

    async function abrirModalAsignarOpciones(perfilId) {
        perfilIdAsignacion = perfilId;
        const container = document.getElementById('opcionesLista');
        container.innerHTML = '<div class="text-center"><i class="fas fa-spinner fa-spin"></i> Cargando opciones...</div>';
        modalOpciones.show();

        try {
            const [todas, asignadas] = await Promise.all([
                cargarOpcionesDisponibles(),
                cargarOpcionesAsignadas(perfilId)
            ]);
            const setAsignadas = new Set(asignadas);
            container.innerHTML = '';
            if (todas.length === 0) {
                container.innerHTML = '<div class="alert alert-warning">No hay opciones disponibles.</div>';
                return;
            }
            todas.forEach(op => {
                const col = document.createElement('div');
                col.className = 'col-md-6 mb-2';
                col.innerHTML = `
                    <div class="form-check">
                        <input class="form-check-input opcion-checkbox" type="checkbox" value="${op.id}" id="opcion_${op.id}" ${setAsignadas.has(op.id) ? 'checked' : ''}>
                        <label class="form-check-label" for="opcion_${op.id}">
                            <i class="${op.icono || 'fas fa-cog'} me-2"></i> ${op.nombre}
                        </label>
                    </div>
                `;
                container.appendChild(col);
            });
        } catch (error) {
            console.error(error);
            container.innerHTML = `<div class="alert alert-danger">Error al cargar opciones: ${error.message}</div>`;
        }
    }

    //  Eventos de la tabla (solo para botones habilitados)
    document.querySelector('#tabla-perfiles tbody')?.addEventListener('click', async function(e) {
        const boton = e.target.closest('button');
        if (!boton) return;
        // Si el botón está deshabilitado, no hacer nada
        if (boton.disabled) return;

        const id = parseInt(boton.getAttribute('data-id'));
        if (!id) return;

        if (boton.classList.contains('btn-editar')) {
            try {
                const resp = await fetch(`/api/perfiles/${id}`, { credentials: 'include' });
                if (!resp.ok) throw new Error('No se pudo obtener el perfil');
                const perfil = await resp.json();
                document.getElementById('perfilId').value = perfil.id;
                document.getElementById('nombre').value = perfil.nombre;
                document.getElementById('descripcion').value = perfil.descripcion || '';
                document.getElementById('perfilModalLabel').textContent = 'Editar Perfil';
                modalPerfil.show();
            } catch (error) {
                Swal.fire('Error', error.message, 'error');
            }
        }
        else if (boton.classList.contains('btn-asignar')) {
            // Adicionalmente, validar que no sea Administrador (por seguridad)
            const fila = boton.closest('tr');
            const nombrePerfil = dataTable.row(fila).data()?.nombre;
            if (nombrePerfil === 'Administrador' || id === idPerfilUsuarioActual) {
                Swal.fire('Acción no permitida', 'No puede modificar los accesos de este perfil.', 'warning');
                return;
            }
            await abrirModalAsignarOpciones(id);
        }
        else if (boton.classList.contains('btn-toggle-estado')) {
            const estadoActual = parseInt(boton.getAttribute('data-estado'));
            const nuevoEstado = estadoActual === 1 ? 0 : 1;
            const accion = nuevoEstado === 1 ? 'activar' : 'desactivar';
            const resultado = await Swal.fire({
                title: `¿${accion === 'activar' ? 'Activar' : 'Desactivar'} perfil?`,
                text: `El perfil quedará ${accion === 'activar' ? 'activo' : 'inactivo'}.`,
                icon: 'question',
                showCancelButton: true,
                confirmButtonColor: '#3085d6',
                cancelButtonColor: '#d33',
                confirmButtonText: `Sí, ${accion}`,
                cancelButtonText: 'Cancelar'
            });
            if (resultado.isConfirmed) {
                try {
                    await cambiarEstadoPerfil(id, nuevoEstado);
                    Swal.fire('¡Éxito!', `Perfil ${accion}do correctamente`, 'success');
                    refrescarTabla();
                    if (typeof Dashboard !== 'undefined') Dashboard.actualizarPerfiles();
                } catch (error) {
                    Swal.fire('Error', error.message, 'error');
                }
            }
        }
        else if (boton.classList.contains('btn-eliminar')) {
            const resultado = await Swal.fire({
                title: '¿Eliminar perfil?',
                text: 'El perfil no se borrará físicamente, solo se marcará como eliminado. No se mostrará en el sistema.',
                icon: 'warning',
                showCancelButton: true,
                confirmButtonColor: '#d33',
                cancelButtonColor: '#3085d6',
                confirmButtonText: 'Sí, eliminar',
                cancelButtonText: 'Cancelar'
            });
            if (resultado.isConfirmed) {
                try {
                    await eliminarPerfil(id);
                    Swal.fire('Eliminado', 'El perfil ha sido eliminado lógicamente', 'success');
                    refrescarTabla();
                    if (typeof Dashboard !== 'undefined') Dashboard.actualizarPerfiles();
                } catch (error) {
                    Swal.fire('Error', error.message, 'error');
                }
            }
        }
    });

    // Modal Nuevo / Editar: submit
    const formPerfil = document.getElementById('formPerfil');
    formPerfil.addEventListener('submit', async function(e) {
        e.preventDefault();
        const id = document.getElementById('perfilId').value;
        const esEdicion = id !== '';
        const nombre = document.getElementById('nombre').value.trim();
        const descripcion = document.getElementById('descripcion').value.trim();

        if (!nombre) {
            mostrarNotificacion('El nombre es obligatorio', 'danger');
            return;
        }

        const btnGuardar = document.getElementById('btnGuardarPerfil');
        const spinner = btnGuardar.querySelector('.spinner-border');
        const buttonText = btnGuardar.querySelector('.button-text');
        btnGuardar.disabled = true;
        spinner.classList.remove('d-none');
        buttonText.textContent = 'Guardando...';

        try {
            if (esEdicion) {
                await actualizarPerfil(id, { nombre, descripcion });
                Swal.fire('¡Éxito!', 'Perfil actualizado correctamente', 'success');
            } else {
                await crearPerfil({ nombre, descripcion });
                Swal.fire('¡Éxito!', 'Perfil creado correctamente', 'success');
            }
            modalPerfil.hide();
            refrescarTabla();
            if (typeof Dashboard !== 'undefined') Dashboard.actualizarPerfiles();
        } catch (error) {
            // Manejo especial: perfil inactivo
            if (error.perfilId) {
                const { perfilId, nombreExistente, estadoExistente } = error;
                if (estadoExistente === 0) { // inactivo
                    const result = await Swal.fire({
                        title: 'Perfil inactivo encontrado',
                        html: `Ya existe un perfil con el nombre <b>${nombreExistente}</b>, pero está <b>inactivo</b>.<br>¿Desea reactivarlo y actualizarlo con los nuevos datos?`,
                        icon: 'question',
                        showCancelButton: true,
                        confirmButtonColor: '#3085d6',
                        cancelButtonColor: '#d33',
                        confirmButtonText: 'Sí, reactivar',
                        cancelButtonText: 'Cancelar'
                    });
                    if (result.isConfirmed) {
                        try {
                            // Reactivar: actualizar el perfil existente con estado=1 y los nuevos datos
                            await actualizarPerfil(perfilId, { nombre, descripcion, estado: 1 });
                            Swal.fire('¡Reactivado!', 'El perfil ha sido reactivado correctamente.', 'success');
                            modalPerfil.hide();
                            refrescarTabla();
                            if (typeof Dashboard !== 'undefined') Dashboard.actualizarPerfiles();
                            btnGuardar.disabled = false;
                            spinner.classList.add('d-none');
                            buttonText.textContent = 'Guardar';
                            return;
                        } catch (updateError) {
                            Swal.fire('Error', updateError.message, 'error');
                        }
                    }
                }
            } else {
                Swal.fire('Error', error.message, 'error');
            }
        } finally {
            btnGuardar.disabled = false;
            spinner.classList.add('d-none');
            buttonText.textContent = 'Guardar';
        }
    });

    // Limpiar modal al cerrar
    document.getElementById('perfilModal').addEventListener('hidden.bs.modal', () => {
        limpiarFormularioPerfil();
        document.getElementById('perfilModalLabel').textContent = 'Nuevo Perfil';
    });

    // Botón Nuevo Perfil
    btnNuevo.addEventListener('click', () => {
        limpiarFormularioPerfil();
        modalPerfil.show();
    });

    // Guardar asignación de opciones
    document.getElementById('btnGuardarOpciones').addEventListener('click', async function() {
        if (!perfilIdAsignacion) return;
        const checkboxes = document.querySelectorAll('#opcionesLista .opcion-checkbox:checked');
        const idsSeleccionados = Array.from(checkboxes).map(cb => parseInt(cb.value));
        const btn = this;
        const spinner = btn.querySelector('.spinner-border');
        spinner.classList.remove('d-none');
        btn.disabled = true;

        try {
            await guardarAsignacionOpciones(perfilIdAsignacion, idsSeleccionados);
            Swal.fire('¡Éxito!', 'Accesos asignados correctamente', 'success');
            modalOpciones.hide();
            if (perfilIdAsignacion === idPerfilUsuarioActual) {
                window.dispatchEvent(new Event('recargar-menu'));
            }
        } catch (error) {
            Swal.fire('Error', error.message, 'error');
        } finally {
            spinner.classList.add('d-none');
            btn.disabled = false;
        }
    });

    // Limpiar container al cerrar modal de opciones
    document.getElementById('opcionesModal').addEventListener('hidden.bs.modal', () => {
        document.getElementById('opcionesLista').innerHTML = '';
        perfilIdAsignacion = null;
    });

    inicializarTabla();
}