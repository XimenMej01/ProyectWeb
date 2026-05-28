/**
 * Módulo de autenticación - Login */

// 1. Si el usuario ya tiene sesión activa, redirigir al dashboard
if (sessionStorage.getItem('idUsuario') && sessionStorage.getItem('nombreUsuario')) {
    window.location.replace('/dashboard');
}

// 2. Manejo del formulario de login
document.addEventListener('DOMContentLoaded', () => {
    const form = document.getElementById('loginForm');
    if (!form) return;

    const errorDiv = document.getElementById('errorMsg');

    form.addEventListener('submit', async (e) => {
        e.preventDefault();
        errorDiv.classList.add('d-none');
        const nombreUsuario = document.getElementById('nombreUsuario').value.trim();
        const contrasena = document.getElementById('contrasena').value;

        if (!nombreUsuario || !contrasena) {
            mostrarError('Por favor, complete todos los campos');
            return;
        }

        try {
            const loginResponse = await fetch('/api/login', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ nombreUsuario, contrasena }),
                credentials: 'include'
            });

            if (!loginResponse.ok) {
                const errorData = await loginResponse.json();
                throw new Error(errorData.mensaje || 'Credenciales incorrectas');
            }

            const userData = await loginResponse.json();

            sessionStorage.setItem('idUsuario', userData.id);
            sessionStorage.setItem('nombreUsuario', userData.nombreUsuario);
            sessionStorage.setItem('idPerfil', userData.perfil.id);

            const menuResponse = await fetch('/api/me/menu', { credentials: 'include' });
            if (!menuResponse.ok) {
                throw new Error('No se pudo cargar el menú de opciones');
            }

            const menuItems = await menuResponse.json();
            sessionStorage.setItem('menuItems', JSON.stringify(menuItems));

            // Redirigir y reemplazar el historial (no permite volver atrás)
            window.location.replace('/dashboard');
        } catch (error) {
            mostrarError(error.message);
        }
    });

    function mostrarError(mensaje) {
        errorDiv.textContent = mensaje;
        errorDiv.classList.remove('d-none');
    }
});