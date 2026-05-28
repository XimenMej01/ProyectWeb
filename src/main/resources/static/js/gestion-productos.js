/**
 * Módulo Gestión de Productos – v3 (corregido para navegación y error disponibles)
 */

(function() {
    setTimeout(() => inicializarModulo(), 50);

    function inicializarModulo() {
        // Referencias al DOM
        const btnNuevoProducto = document.getElementById('btnNuevoProducto');
        const modalProductoEl = document.getElementById('productoModal');
        const modalPresentacionesEl = document.getElementById('presentacionesModal');

        let modalProducto, modalPresentaciones;
        let tablaProductos, tablaPresentaciones;
        let productoSeleccionadoId = null;

        const formProducto = document.getElementById('formProducto');
        const formPresentacion = document.getElementById('formPresentacion');

        const productoId = document.getElementById('productoId');
        const modalLabelProducto = document.getElementById('productoModalLabel');
        const contenedorEstadoProducto = document.getElementById('contenedorEstadoProducto');
        const fotoPreviewContainer = document.getElementById('fotoPreviewContainer');
        const fotoPreview = document.getElementById('fotoPreview');
        const fotoInput = document.getElementById('fotoProducto');
        const btnGuardarProducto = document.getElementById('btnGuardarProducto');

        const nombreProductoPresentaciones = document.getElementById('nombreProductoPresentaciones');
        const formPresentacionId = document.getElementById('presentacionId');
        const productoIdParaPresentacion = document.getElementById('productoIdParaPresentacion');
        const radioExistente = document.getElementById('tipoSeleccionExistente');
        const radioNuevo = document.getElementById('tipoSeleccionNuevo');
        const contenedorSelectExistente = document.getElementById('contenedorSelectExistente');
        const contenedorNombreNuevo = document.getElementById('contenedorNombreNuevo');
        const selectPresentacionExistente = document.getElementById('selectPresentacionExistente');
        const nombrePresentacionInput = document.getElementById('nombrePresentacion');
        const btnCancelarEdicionPresentacion = document.getElementById('btnCancelarEdicionPresentacion');
        const btnGuardarPresentacion = document.getElementById('btnGuardarPresentacion');
        const contenedorEstadoPresentacion = document.getElementById('contenedorEstadoPresentacion');

        if (modalProductoEl) modalProducto = new bootstrap.Modal(modalProductoEl);
        if (modalPresentacionesEl) modalPresentaciones = new bootstrap.Modal(modalPresentacionesEl);

        // ---------- Tabla de productos ----------
        function inicializarTablaProductos() {
            if ($.fn.DataTable.isDataTable('#tabla-productos')) {
                $('#tabla-productos').DataTable().destroy();
            }
            tablaProductos = $('#tabla-productos').DataTable({
                processing: true,
                serverSide: true,
                ajax: function(data, callback) {
                    const pagina = Math.floor(data.start / data.length);
                    const tamano = data.length;
                    const busqueda = data.search.value || '';
                    fetch(`/api/productos?busqueda=${encodeURIComponent(busqueda)}&pagina=${pagina}&tamano=${tamano}`, {
                        credentials: 'include'
                    })
                    .then(resp => resp.ok ? resp.json() : Promise.reject('Error de red'))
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
                        Swal.fire('Error', 'No se pudieron cargar los productos', 'error');
                        callback({ draw: data.draw, recordsTotal: 0, recordsFiltered: 0, data: [] });
                    });
                },
                columns: [
                    { data: 'id' },
                    {
                        data: 'fotoUrl',
                        render: function(fotoUrl) {
                            if (fotoUrl) return `<img src="${fotoUrl}" alt="Producto" style="width: 50px; height: 50px; object-fit: cover; border-radius: 8px;">`;
                            return `<div class="bg-secondary text-white text-center rounded" style="width: 50px; height: 50px; line-height: 50px;">Sin foto</div>`;
                        }
                    },
                    { data: 'nombre' },
                    { data: 'descripcion' },
                    {
                        data: 'estado',
                        render: function(estado) {
                            estado = Number(estado);
                            if (estado === 1) return '<span class="badge bg-success">Activo</span>';
                            if (estado === 0) return '<span class="badge bg-warning text-dark">Inactivo</span>';
                            return '<span class="badge bg-danger">Eliminado</span>';
                        }
                    },
                    {
                        data: 'fechaCreacion',
                        render: function(fecha) { return fecha ? new Date(fecha).toLocaleDateString('es-PE') : '-'; }
                    },
                    {
                        data: 'id',
                        orderable: false,
                        render: function(id, type, row) {
                            const estado = Number(row.estado);
                            const eliminado = (estado === 2);
                            let botones = '<div class="btn-group btn-group-sm">';
                            if (!eliminado) {
                                botones += `<button class="btn btn-outline-info btn-toggle-estado" data-id="${id}" data-estado="${estado}" title="Cambiar estado"><i class="fas fa-toggle-on"></i></button>`;
                                botones += `<button class="btn btn-outline-warning btn-editar-producto" data-id="${id}" title="Editar"><i class="fas fa-pen"></i></button>`;
                                botones += `<button class="btn btn-outline-danger btn-eliminar-producto" data-id="${id}" title="Eliminar"><i class="fas fa-trash"></i></button>`;
                                botones += `<button class="btn btn-outline-primary btn-presentaciones" data-id="${id}" title="Asignar presentaciones"><i class="fas fa-boxes"></i></button>`;
                            } else {
                                botones += '<button class="btn btn-outline-secondary" disabled><i class="fas fa-ban"></i></button>';
                            }
                            botones += '</div>';
                            return botones;
                        }
                    }
                ],
                order: [[0, 'desc']],
                responsive: true,
                lengthMenu: [3, 6, 9, 12],
                pageLength: 6,
                language: { url: '//cdn.datatables.net/plug-ins/1.10.25/i18n/Spanish.json' }
            });
        }

        // ---------- Categorías activas ----------
        async function cargarCategoriasActivas() {
            try {
                const resp = await fetch('/api/categorias/activas', { credentials: 'include' });
                if (!resp.ok) throw new Error('Error al cargar categorías');
                const categorias = await resp.json();
                const select = document.getElementById('idCategoria');
                select.innerHTML = '<option value="">-- Sin categoría --</option>';
                categorias.forEach(cat => {
                    const opt = document.createElement('option');
                    opt.value = cat.id;
                    opt.textContent = cat.nombre;
                    select.appendChild(opt);
                });
            } catch (e) {
                Swal.fire('Error', 'No se pudieron cargar las categorías', 'error');
            }
        }

        // ---------- CRUD productos ----------
        async function crearProducto(formData) {
            const resp = await fetch('/api/productos', { method: 'POST', body: formData, credentials: 'include' });
            if (!resp.ok) throw new Error(await resp.text());
            return resp.json();
        }
        async function actualizarProducto(id, formData) {
            const resp = await fetch(`/api/productos/${id}`, { method: 'PUT', body: formData, credentials: 'include' });
            if (!resp.ok) throw new Error(await resp.text());
            return resp.json();
        }
        async function eliminarProducto(id) {
            const resp = await fetch(`/api/productos/${id}`, { method: 'DELETE', credentials: 'include' });
            if (!resp.ok) throw new Error(await resp.text());
        }
        async function cambiarEstadoProducto(id, nuevoEstado) {
            const formData = new FormData();
            formData.append('estado', nuevoEstado);
            const resp = await fetch(`/api/productos/${id}`, { method: 'PUT', body: formData, credentials: 'include' });
            if (!resp.ok) throw new Error(await resp.text());
        }

        // ---------- Editar producto ----------
        async function cargarProductoParaEdicion(id) {
            const resp = await fetch(`/api/productos/${id}`, { credentials: 'include' });
            if (!resp.ok) throw new Error('Producto no encontrado');
            const prod = await resp.json();

            document.getElementById('nombreProducto').value = prod.nombre || '';
            document.getElementById('principioActivo').value = prod.principioActivo || '';
            document.getElementById('concentracion').value = prod.concentracion || '';
            document.getElementById('registroSanitario').value = prod.registroSanitario || '';
            document.getElementById('laboratorio').value = prod.laboratorio || '';
            document.getElementById('formaFarmaceutica').value = prod.formaFarmaceutica || '';
            document.getElementById('descripcionProducto').value = prod.descripcion || '';
            if (prod.categoria) {
                document.getElementById('idCategoria').value = prod.categoria.id;
            } else {
                document.getElementById('idCategoria').value = '';
            }
            document.getElementById('estadoProducto').value = prod.estado;
            contenedorEstadoProducto.style.display = 'block';

            if (prod.fotoUrl) {
                fotoPreview.src = prod.fotoUrl;
                fotoPreviewContainer.style.display = 'block';
            } else {
                fotoPreviewContainer.style.display = 'none';
            }
        }

        function limpiarFormularioProducto() {
            formProducto.reset();
            productoId.value = '';
            contenedorEstadoProducto.style.display = 'none';
            fotoPreviewContainer.style.display = 'none';
            fotoPreview.src = '';
            document.getElementById('idCategoria').value = '';
        }

       // ---------- Gestión de presentaciones ----------
              function inicializarTablaPresentaciones() {
                  if ($.fn.DataTable.isDataTable('#tabla-presentaciones')) {
                      $('#tabla-presentaciones').DataTable().destroy();
                  }
                  tablaPresentaciones = $('#tabla-presentaciones').DataTable({
                      data: [],
                      columns: [
                          { data: 'id' },
                          {
                              data: 'fotoUrl',
                              render: function(fotoUrl) {
                                  if (fotoUrl) return `<img src="${fotoUrl}" alt="Pres" style="width: 40px; height: 40px; object-fit: cover; border-radius: 50%;">`;
                                  return '<i class="fas fa-image text-muted"></i>';
                              }
                          },
                          { data: 'nombre' },
                          { data: 'precioCosto', render: d => d ? `S/ ${d}` : '-' },
                          { data: 'precioVenta', render: d => d ? `S/ ${d}` : '-' },
                          { data: 'peso', render: d => d ? d + ' kg' : '-' },
                          {
                              data: 'estado',
                              render: function(estado) {
                                  estado = Number(estado);
                                  if (estado === 1) return '<span class="badge bg-success">Activo</span>';
                                  if (estado === 0) return '<span class="badge bg-warning text-dark">Inactivo</span>';
                                  return '<span class="badge bg-danger">Eliminado</span>';
                              }
                          },
                          {
                              data: 'id',
                              orderable: false,
                              render: function(id, type, row) {
                                  const estado = Number(row.estado);
                                  if (estado === 2) return '<button class="btn btn-outline-secondary btn-sm" disabled><i class="fas fa-ban"></i></button>';
                                  return `<div class="btn-group btn-group-sm">
                                              <button class="btn btn-outline-info btn-toggle-estado-pres" data-id="${id}" data-estado="${estado}" title="Cambiar estado"><i class="fas fa-toggle-on"></i></button>
                                              <button class="btn btn-outline-warning btn-editar-pres" data-id="${id}" title="Editar"><i class="fas fa-pen"></i></button>
                                              <button class="btn btn-outline-danger btn-eliminar-pres" data-id="${id}" title="Eliminar"><i class="fas fa-trash"></i></button>
                                          </div>`;
                              }
                          }
                      ],
                      paging: false,
                      searching: false,
                      info: false,
                      language: { url: '//cdn.datatables.net/plug-ins/1.10.25/i18n/Spanish.json' }
                  });
              }

              async function refrescarTablaPresentaciones(productoId) {
                  try {
                      const resp = await fetch(`/api/productos/${productoId}/presentaciones`, { credentials: 'include' });
                      if (!resp.ok) throw new Error('Error al obtener presentaciones');
                      const presentaciones = await resp.json();
                      tablaPresentaciones.clear().rows.add(presentaciones).draw();
                  } catch (e) {
                      Swal.fire('Error', e.message, 'error');
                  }
              }

              async function cargarSelectorPresentacionesExistentes() {
                  try {
                      const resp = await fetch('/api/presentaciones/disponibles', { credentials: 'include' });
                      if (!resp.ok) throw new Error('Error al cargar presentaciones disponibles');
                      const disponibles = await resp.json();
                      if (!Array.isArray(disponibles)) {
                          throw new Error('La respuesta del servidor no es válida. Contacte al administrador.');
                      }
                      selectPresentacionExistente.innerHTML = '<option value="">-- Seleccione --</option>';
                      disponibles.forEach(pres => {
                          const opt = document.createElement('option');
                          opt.value = pres.id;
                          opt.textContent = `${pres.nombre} (${pres.sku})`;
                          selectPresentacionExistente.appendChild(opt);
                      });
                  } catch (e) {
                      Swal.fire('Error', e.message, 'error');
                  }
              }

              function limpiarFormularioPresentacion() {
                  formPresentacion.reset();
                  formPresentacionId.value = '';
                  contenedorEstadoPresentacion.style.display = 'none';
                  document.getElementById('esPrincipalPresentacion').value = 'false';
                  radioExistente.checked = true;
                  toggleSeleccionNombre();
                  btnCancelarEdicionPresentacion.classList.add('d-none');
                  document.querySelector('#btnGuardarPresentacion .button-text').textContent = 'Guardar';
              }

              function toggleSeleccionNombre() {
                  if (radioExistente.checked) {
                      contenedorSelectExistente.style.display = 'block';
                      contenedorNombreNuevo.style.display = 'none';
                      nombrePresentacionInput.value = '';
                  } else {
                      contenedorSelectExistente.style.display = 'none';
                      contenedorNombreNuevo.style.display = 'block';
                      selectPresentacionExistente.value = '';
                  }
              }

              async function editarPresentacion(presentacionId) {
                  const pres = tablaPresentaciones.rows().data().toArray().find(r => r.id == presentacionId);
                  if (!pres) return;

                  formPresentacionId.value = pres.id;
                  document.getElementById('nombrePresentacion').value = pres.nombre;
                  document.getElementById('skuPresentacion').value = pres.sku;
                  document.getElementById('codigoBarrasPresentacion').value = pres.codigoBarras || '';
                  document.getElementById('cantidadPresentacion').value = pres.cantidad || '';
                  document.getElementById('unidadMedidaPresentacion').value = pres.unidadMedida || '';
                  document.getElementById('pesoPresentacion').value = pres.peso || '';
                  document.getElementById('precioCostoPresentacion').value = pres.precioCosto || '';
                  document.getElementById('precioVentaPresentacion').value = pres.precioVenta || '';
                  document.getElementById('porcentajeOfertaPresentacion').value = pres.porcentajeOferta || 0;
                  document.getElementById('stockPresentacion').value = pres.stock || 0;
                  document.getElementById('stockMinimoPresentacion').value = pres.stockMinimo || 0;
                  document.getElementById('garantiaMesesPresentacion').value = pres.garantiaMeses || 0;
                  document.getElementById('esPrincipalPresentacion').value = pres.esPrincipal ? 'true' : 'false';
                  document.getElementById('estadoPresentacion').value = pres.estado;
                  contenedorEstadoPresentacion.style.display = 'block';

                  radioNuevo.checked = true;
                  toggleSeleccionNombre();
                  nombrePresentacionInput.value = pres.nombre;

                  btnCancelarEdicionPresentacion.classList.remove('d-none');
                  document.querySelector('#btnGuardarPresentacion .button-text').textContent = 'Actualizar';
              }

              // ---------- Asignación de eventos ----------
              // Botón nuevo producto
              btnNuevoProducto.addEventListener('click', async () => {
                  limpiarFormularioProducto();
                  modalLabelProducto.textContent = 'Nuevo Producto';
                  await cargarCategoriasActivas();
                  modalProducto.show();
              });

              // Envío formulario producto
              formProducto.addEventListener('submit', async (e) => {
                  e.preventDefault();
                  const campos = {
                      nombre: document.getElementById('nombreProducto').value.trim(),
                      principioActivo: document.getElementById('principioActivo').value.trim(),
                      concentracion: document.getElementById('concentracion').value.trim(),
                      registroSanitario: document.getElementById('registroSanitario').value.trim(),
                      laboratorio: document.getElementById('laboratorio').value.trim(),
                      formaFarmaceutica: document.getElementById('formaFarmaceutica').value.trim()
                  };
                  for (let key in campos) {
                      if (!campos[key]) {
                          Swal.fire('Campos incompletos', 'Todos los campos obligatorios deben ser llenados', 'warning');
                          return;
                      }
                  }
                  const id = productoId.value;
                  const esEdicion = id !== '';

                  const formData = new FormData();
                  formData.append('nombre', campos.nombre);
                  formData.append('principioActivo', campos.principioActivo);
                  formData.append('concentracion', campos.concentracion);
                  formData.append('registroSanitario', campos.registroSanitario);
                  formData.append('laboratorio', campos.laboratorio);
                  formData.append('formaFarmaceutica', campos.formaFarmaceutica);
                  formData.append('descripcion', document.getElementById('descripcionProducto').value);
                  const idCategoria = document.getElementById('idCategoria').value;
                  if (idCategoria) formData.append('idCategoria', idCategoria);
                  if (esEdicion) formData.append('estado', document.getElementById('estadoProducto').value);
                  const fotoFile = fotoInput.files[0];
                  if (fotoFile) formData.append('fotoFile', fotoFile);

                  btnGuardarProducto.disabled = true;
                  const spinner = btnGuardarProducto.querySelector('.spinner-border');
                  const buttonText = btnGuardarProducto.querySelector('.button-text');
                  spinner.classList.remove('d-none');
                  buttonText.textContent = 'Guardando...';

                  try {
                      if (esEdicion) {
                          await actualizarProducto(id, formData);
                          Swal.fire('¡Éxito!', 'Producto actualizado correctamente', 'success');
                      } else {
                          await crearProducto(formData);
                          Swal.fire('¡Éxito!', 'Producto creado correctamente', 'success');
                      }
                      modalProducto.hide();
                      tablaProductos.ajax.reload(null, false);
                  } catch (error) {
                      Swal.fire('Error', error.message, 'error');
                  } finally {
                      btnGuardarProducto.disabled = false;
                      spinner.classList.add('d-none');
                      buttonText.textContent = 'Guardar';
                  }
              });

              // Eventos delegados en la tabla de productos
              $('#tabla-productos tbody').on('click', 'button', async function () {
                  const btn = this;
                  const id = btn.getAttribute('data-id');
                  if (!id) return;

                  if (btn.classList.contains('btn-editar-producto')) {
                      await cargarCategoriasActivas();
                      await cargarProductoParaEdicion(id);
                      productoId.value = id;
                      modalLabelProducto.textContent = 'Editar Producto';
                      modalProducto.show();
                  }
                  else if (btn.classList.contains('btn-toggle-estado')) {
                      const estadoActual = parseInt(btn.getAttribute('data-estado'));
                      const nuevoEstado = estadoActual === 1 ? 0 : 1;
                      const accion = nuevoEstado === 1 ? 'activar' : 'desactivar';
                      const result = await Swal.fire({
                          title: `¿${accion.charAt(0).toUpperCase() + accion.slice(1)} producto?`,
                          text: `El producto quedará ${accion === 'activar' ? 'activo' : 'inactivo'}.`,
                          icon: 'question',
                          showCancelButton: true,
                          confirmButtonColor: '#3085d6',
                          cancelButtonColor: '#d33',
                          confirmButtonText: `Sí, ${accion}`,
                          cancelButtonText: 'Cancelar'
                      });
                      if (result.isConfirmed) {
                          await cambiarEstadoProducto(id, nuevoEstado);
                          Swal.fire('¡Éxito!', `Producto ${accion}do correctamente`, 'success');
                          tablaProductos.ajax.reload(null, false);
                      }
                  }
                  else if (btn.classList.contains('btn-eliminar-producto')) {
                      const result = await Swal.fire({
                          title: '¿Eliminar producto?',
                          text: 'Se realizará una eliminación lógica.',
                          icon: 'warning',
                          showCancelButton: true,
                          confirmButtonColor: '#d33',
                          cancelButtonColor: '#3085d6',
                          confirmButtonText: 'Sí, eliminar',
                          cancelButtonText: 'Cancelar'
                      });
                      if (result.isConfirmed) {
                          await eliminarProducto(id);
                          Swal.fire('Eliminado', 'Producto eliminado lógicamente', 'success');
                          tablaProductos.ajax.reload(null, false);
                      }
                  }
                  else if (btn.classList.contains('btn-presentaciones')) {
                      productoSeleccionadoId = id;
                      productoIdParaPresentacion.value = id;
                      try {
                          const prod = await fetch(`/api/productos/${id}`, { credentials: 'include' }).then(r => r.json());
                          nombreProductoPresentaciones.textContent = prod.nombre;
                      } catch (e) {
                          nombreProductoPresentaciones.textContent = '';
                      }
                      inicializarTablaPresentaciones();
                      await refrescarTablaPresentaciones(id);
                      await cargarSelectorPresentacionesExistentes();
                      limpiarFormularioPresentacion();
                      modalPresentaciones.show();
                  }
              });

              // Radio buttons nombre presentación
              radioExistente.addEventListener('change', toggleSeleccionNombre);
              radioNuevo.addEventListener('change', toggleSeleccionNombre);
              btnCancelarEdicionPresentacion.addEventListener('click', limpiarFormularioPresentacion);

              // Envío formulario presentación
              formPresentacion.addEventListener('submit', async (e) => {
                  e.preventDefault();
                  const productoId = productoIdParaPresentacion.value;
                  let nombre;
                  if (radioExistente.checked) {
                      const sel = selectPresentacionExistente.options[selectPresentacionExistente.selectedIndex];
                      if (!sel || !sel.value) {
                          Swal.fire('Falta nombre', 'Seleccione una presentación existente', 'warning');
                          return;
                      }
                      nombre = sel.textContent.split(' (')[0];
                  } else {
                      nombre = nombrePresentacionInput.value.trim();
                      if (!nombre) {
                          Swal.fire('Falta nombre', 'Ingrese el nombre de la presentación', 'warning');
                          return;
                      }
                  }
                  const sku = document.getElementById('skuPresentacion').value.trim();
                  if (!sku) {
                      Swal.fire('Falta SKU', 'El SKU es obligatorio', 'warning');
                      return;
                  }

                  const formData = new FormData();
                  formData.append('nombre', nombre);
                  formData.append('sku', sku);
                  const codigoBarras = document.getElementById('codigoBarrasPresentacion').value.trim();
                  if (codigoBarras) formData.append('codigoBarras', codigoBarras);
                  formData.append('cantidad', document.getElementById('cantidadPresentacion').value || '');
                  formData.append('unidadMedida', document.getElementById('unidadMedidaPresentacion').value || '');
                  formData.append('precioCosto', document.getElementById('precioCostoPresentacion').value || '');
                  formData.append('precioVenta', document.getElementById('precioVentaPresentacion').value || '');
                  formData.append('porcentajeOferta', document.getElementById('porcentajeOfertaPresentacion').value || '0');
                  formData.append('stock', document.getElementById('stockPresentacion').value || '0');
                  formData.append('stockMinimo', document.getElementById('stockMinimoPresentacion').value || '0');
                  formData.append('peso', document.getElementById('pesoPresentacion').value || '');
                  formData.append('garantiaMeses', document.getElementById('garantiaMesesPresentacion').value || '0');
                  formData.append('esPrincipal', document.getElementById('esPrincipalPresentacion').value);
                  const fotoPres = document.getElementById('fotoPresentacion').files[0];
                  if (fotoPres) formData.append('fotoFile', fotoPres);

                  const presId = formPresentacionId.value;
                  const esEdicion = presId !== '';

                  btnGuardarPresentacion.disabled = true;
                  const spinner = btnGuardarPresentacion.querySelector('.spinner-border');
                  const buttonText = btnGuardarPresentacion.querySelector('.button-text');
                  spinner.classList.remove('d-none');
                  buttonText.textContent = 'Guardando...';

                  try {
                      let resp;
                      if (esEdicion) {
                          formData.append('estado', document.getElementById('estadoPresentacion').value);
                          resp = await fetch(`/api/presentaciones/${presId}`, { method: 'PUT', body: formData, credentials: 'include' });
                      } else {
                          resp = await fetch(`/api/productos/${productoId}/presentaciones`, { method: 'POST', body: formData, credentials: 'include' });
                      }
                      if (!resp.ok) throw new Error(await resp.text());
                      Swal.fire('¡Éxito!', esEdicion ? 'Presentación actualizada correctamente' : 'Presentación agregada correctamente', 'success');
                      await refrescarTablaPresentaciones(productoId);
                      await cargarSelectorPresentacionesExistentes();
                      limpiarFormularioPresentacion();
                  } catch (error) {
                      Swal.fire('Error', error.message || 'Error al guardar presentación', 'error');
                  } finally {
                      btnGuardarPresentacion.disabled = false;
                      spinner.classList.add('d-none');
                      buttonText.textContent = 'Guardar';
                  }
              });

              // Eventos delegados en tabla de presentaciones
              $('#tabla-presentaciones tbody').on('click', 'button', async function () {
                  const btn = this;
                  const id = btn.getAttribute('data-id');
                  if (!id) return;

                  if (btn.classList.contains('btn-editar-pres')) {
                      await editarPresentacion(id);
                  }
                  else if (btn.classList.contains('btn-toggle-estado-pres')) {
                      const estadoActual = parseInt(btn.getAttribute('data-estado'));
                      const nuevoEstado = estadoActual === 1 ? 0 : 1;
                      const accion = nuevoEstado === 1 ? 'activar' : 'desactivar';
                      const result = await Swal.fire({
                          title: `¿${accion.charAt(0).toUpperCase() + accion.slice(1)} presentación?`,
                          text: `La presentación quedará ${accion === 'activar' ? 'activa' : 'inactiva'}.`,
                          icon: 'question',
                          showCancelButton: true,
                          confirmButtonColor: '#3085d6',
                          cancelButtonColor: '#d33',
                          confirmButtonText: `Sí, ${accion}`,
                          cancelButtonText: 'Cancelar'
                      });
                      if (result.isConfirmed) {
                          try {
                              const formData = new FormData();
                              formData.append('estado', nuevoEstado);
                              const resp = await fetch(`/api/presentaciones/${id}`, { method: 'PUT', body: formData, credentials: 'include' });
                              if (!resp.ok) throw new Error(await resp.text());
                              Swal.fire('¡Éxito!', `Presentación ${accion}da correctamente`, 'success');
                              await refrescarTablaPresentaciones(productoSeleccionadoId);
                          } catch (error) {
                              Swal.fire('Error', error.message, 'error');
                          }
                      }
                  }
                  else if (btn.classList.contains('btn-eliminar-pres')) {
                      const result = await Swal.fire({
                          title: '¿Eliminar presentación?',
                          text: 'Se realizará una eliminación lógica.',
                          icon: 'warning',
                          showCancelButton: true,
                          confirmButtonColor: '#d33',
                          cancelButtonColor: '#3085d6',
                          confirmButtonText: 'Sí, eliminar',
                          cancelButtonText: 'Cancelar'
                      });
                      if (result.isConfirmed) {
                          try {
                              const resp = await fetch(`/api/presentaciones/${id}`, { method: 'DELETE', credentials: 'include' });
                              if (!resp.ok) throw new Error(await resp.text());
                              Swal.fire('Eliminado', 'Presentación eliminada lógicamente', 'success');
                              await refrescarTablaPresentaciones(productoSeleccionadoId);
                              await cargarSelectorPresentacionesExistentes();
                          } catch (error) {
                              Swal.fire('Error', error.message, 'error');
                          }
                      }
                  }
              });

              // Limpieza al cerrar modales
              modalProductoEl.addEventListener('hidden.bs.modal', () => {
                  limpiarFormularioProducto();
                  modalLabelProducto.textContent = 'Nuevo Producto';
              });
              modalPresentacionesEl.addEventListener('hidden.bs.modal', () => {
                  if (tablaProductos) tablaProductos.ajax.reload(null, false);
              });

              // Previsualización de foto
              fotoInput.addEventListener('change', function() {
                  const file = this.files[0];
                  if (file) {
                      const reader = new FileReader();
                      reader.onload = (e) => {
                          fotoPreview.src = e.target.result;
                          fotoPreviewContainer.style.display = 'block';
                      };
                      reader.readAsDataURL(file);
                  } else {
                      fotoPreviewContainer.style.display = 'none';
                  }
              });

              // Inicializar
              inicializarTablaProductos();
              cargarCategoriasActivas();
          }
      })();