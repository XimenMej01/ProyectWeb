/**
 * dashboard.js - Panel de control con estadísticas bajo demanda, se actualiza constantemente
 */
    window.Dashboard = (function() {
        let elementos = {
            usuarios: null,
            perfiles: null,
            productos: null,
            categorias: null
        };

        // Obtener referencias a los elementos del DOM
        function buscarElementos() {
            elementos.usuarios = document.getElementById('totalUsuarios');
            elementos.perfiles = document.getElementById('totalPerfilesActivos');
            elementos.productos = document.getElementById('totalProductos');
            elementos.categorias = document.getElementById('totalCategorias');
        }

        // Función auxiliar para peticiones
        async function fetchTotal(url, errorMsg) {
            try {
                const resp = await fetch(url, { credentials: 'include' });
                if (!resp.ok) throw new Error(`${errorMsg}: ${resp.status}`);
                const data = await resp.json();
                return data.totalElements !== undefined ? data.totalElements : data;
            } catch (error) {
                console.error(error);
                return '?';
            }
        }

        // Actualizadores individuales
        async function actualizarUsuarios() {
            if (!elementos.usuarios) {
                buscarElementos();
                if (!elementos.usuarios) return;
            }
            elementos.usuarios.innerHTML = '<span class="spinner-border spinner-border-sm"></span>';
            const total = await fetchTotal('/api/usuarios?pagina=0&tamano=1', 'Error usuarios');
            elementos.usuarios.textContent = total;
        }

    async function actualizarPerfiles() {
        if (!elementos.perfiles) {
            buscarElementos();
            if (!elementos.perfiles) return;
        }
        elementos.perfiles.innerHTML = '<span class="spinner-border spinner-border-sm"></span>';
        try {
            const resp = await fetch('/api/perfiles?pagina=0&tamano=1000', { credentials: 'include' });
            if (!resp.ok) throw new Error('Error perfiles');
            const data = await resp.json();

            let perfilesArray;
            if (data.content && Array.isArray(data.content)) {
                perfilesArray = data.content;
            } else if (Array.isArray(data)) {
                perfilesArray = data;
            } else {
                perfilesArray = [];
            }

            const totalActivos = perfilesArray.filter(p => p.estado === 1).length;
            elementos.perfiles.textContent = totalActivos;
        } catch (error) {
            console.error(error);
            elementos.perfiles.textContent = '?';
        }
    }

    async function actualizarProductos() {
        if (!elementos.productos) {
            buscarElementos();
            if (!elementos.productos) return;
        }
        elementos.productos.innerHTML = '<span class="spinner-border spinner-border-sm"></span>';
        try {
            const resp = await fetch('/api/productos?pagina=0&tamano=1000', { credentials: 'include' });
            if (!resp.ok) throw new Error('Error productos');
            const data = await resp.json();

            let productosArray;
            if (data.content && Array.isArray(data.content)) {
                productosArray = data.content;
            } else if (Array.isArray(data)) {
                productosArray = data;
            } else {
                productosArray = [];
            }
            const totalNoEliminados = productosArray.filter(p => Number(p.estado) !== 2).length;
            elementos.productos.textContent = totalNoEliminados;
        } catch (error) {
            console.error(error);
            elementos.productos.textContent = '?';
        }
    }

        async function actualizarCategorias() {
            if (!elementos.categorias) {
                buscarElementos();
                if (!elementos.categorias) return;
            }
            elementos.categorias.innerHTML = '<span class="spinner-border spinner-border-sm"></span>';
            const total = await fetchTotal('/api/categorias?pagina=0&tamano=1', 'Error categorías');
            elementos.categorias.textContent = total;
        }

        // Exponer métodos públicos
        return {
            iniciar: function() {
                buscarElementos();
                // Si los elementos no existen aún, reintentar después de un breve delay
                if (!elementos.usuarios || !elementos.perfiles || !elementos.productos || !elementos.categorias) {
                    console.warn('Elementos del dashboard no encontrados, reintentando en 500ms...');
                    setTimeout(() => this.iniciar(), 500);
                    return;
                }
                console.log('Dashboard inicializado correctamente');
                this.actualizarTodo();
            },
            actualizarTodo: function() {
                actualizarUsuarios();
                actualizarPerfiles();
                actualizarProductos();
                actualizarCategorias();
            },
            actualizarUsuarios: actualizarUsuarios,
            actualizarPerfiles: actualizarPerfiles,
            actualizarProductos: actualizarProductos,
            actualizarCategorias: actualizarCategorias
        };
    })();

        setTimeout(() => {
            if (typeof Dashboard !== 'undefined') {
                Dashboard.iniciar();
            }
        }, 100

    );