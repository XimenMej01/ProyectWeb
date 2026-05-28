/**
 * menu.js - Construye el menú lateral a partir de las opciones guardadas
 */
    document.addEventListener('DOMContentLoaded', function () {
        const menuContainer = document.getElementById('menu-items-container');
        if (!menuContainer) return;

        const menuItems = JSON.parse(sessionStorage.getItem('menuItems')) || [];
        menuContainer.innerHTML = construirMenu(menuItems);
        configurarEventosMenu();

        // Cargar el primer módulo (Dashboard) por defecto
        const primerEnlace = document.querySelector('.cargar-fragmento');
        if (primerEnlace) primerEnlace.click();
    });

    function construirMenu(items) {
        if (!items.length) return '<div class="text-center py-4 text-muted">Sin accesos disponibles</div>';

        let html = '<ul class="nav flex-column">';
        items.forEach(item => {
            const urlModulo = mapearRutaAModulo(item.rutaApi);
            html += `
                <li class="nav-item">
                    <a class="nav-link text-white cargar-fragmento" href="${urlModulo}" data-url="${urlModulo}">
                        <i class="${item.icono || 'fas fa-circle'} me-2"></i>
                        <span>${item.nombre}</span>
                    </a>
                </li>`;
        });
        html += '</ul>';
        return html;
    }

    function mapearRutaAModulo(rutaApi) {
        if (!rutaApi) return '#';
        if (rutaApi.includes('estadisticas') || rutaApi.includes('dashboard')) return '/modulos/dashboard';
        if (rutaApi.includes('redes-sociales')) return '/modulos/redes';
        const partes = rutaApi.split('/').filter(p => p);
        const modulo = partes[partes.length - 1];
        return `/modulos/${modulo}`;
    }

    function configurarEventosMenu() {
        const enlaces = document.querySelectorAll('.cargar-fragmento');
        const contenidoDinamico = document.getElementById('contenido-dinamico');

        enlaces.forEach(enlace => {
            enlace.addEventListener('click', function (e) {
                e.preventDefault();
                document.querySelectorAll('.nav-link.active').forEach(link => link.classList.remove('active'));
                this.classList.add('active');
                cargarModulo(this.getAttribute('data-url'), contenidoDinamico);
            });
        });
    }

    async function cargarModulo(url, contenedor) {
        try {
            const response = await fetch(url);
            if (!response.ok) throw new Error(`HTTP ${response.status}`);
            const html = await response.text();
            contenedor.innerHTML = html;
            ejecutarScripts(contenedor);
        } catch (error) {
            console.error(error);
            contenedor.innerHTML = `<div class="alert alert-warning m-4"><i class="fas fa-exclamation-triangle me-2"></i>El módulo solicitado aún no está implementado.</div>`;
        }
    }

    function ejecutarScripts(contenedor) {
        const scripts = contenedor.querySelectorAll('script');
        scripts.forEach(script => {
            const nuevoScript = document.createElement('script');
            if (script.src) nuevoScript.src = script.src;
            else nuevoScript.textContent = script.textContent;
            document.body.appendChild(nuevoScript);
            document.body.removeChild(nuevoScript);
        });
    }