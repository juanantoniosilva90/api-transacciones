<template>
    <div class="login-container">
        <div class="login-card">
            <h1>Sistema de Transacciones</h1>
            <p class="subtitle">Inicia sesión para continuar</p>
            
            <div v-if="notification" :class="['notification', notification.type]">
                {{ notification.message }}
            </div>
            
            <form @submit.prevent="handleLogin">
                <div class="form-group">
                    <label for="usuario">Usuario</label>
                    <input
                        id="usuario"
                        v-model="form.usuario"
                        type="text"
                        placeholder="Ingresa tu usuario"
                        required
                    />
                </div>
                
                <div class="form-group">
                    <label for="password">Contraseña</label>
                    <input
                        id="password"
                        v-model="form.password"
                        type="password"
                        placeholder="Ingresa tu contraseña"
                        required
                    />
                </div>
                
                <button 
                    type="submit" 
                    class="btn-primary"
                    :disabled="loading"
                >
                    {{ loading ? 'Iniciando sesión...' : 'Iniciar sesión' }}
                </button>
            </form>
            
            <div class="info-box">
                <p><strong>Usuarios de prueba:</strong></p>
                <p>Usuario: <code>admin</code> | Contraseña: <code>admin123</code></p>
                <p>Usuario: <code>usuario1</code> | Contraseña: <code>usuario123</code></p>
            </div>
        </div>
    </div>
</template>

<script>
import { ref } from 'vue'
import { authService } from '../services/api'

export default {
    name: 'LoginView',
    emits: ['login'],
    setup(props, { emit }) {
        const form = ref({
            usuario: '',
            password: ''
        })
        const loading = ref(false)
        const notification = ref(null)
        
        const handleLogin = async () => {
            if (!form.value.usuario || !form.value.password) {
                notification.value = {
                    type: 'error',
                    message: 'Por favor completa todos los campos'
                }
                return
            }
            
            loading.value = true
            
            try {
                const response = await authService.login(form.value.usuario, form.value.password)
                const { token, usuario } = response.data
                
                localStorage.setItem('token', token)
                localStorage.setItem('usuario', usuario)
                
                notification.value = {
                    type: 'success',
                    message: 'Login exitoso'
                }
                
                setTimeout(() => {
                    emit('login')
                }, 1000)
            } catch (error) {
                notification.value = {
                    type: 'error',
                    message: error.response?.data?.mensaje || 'Error al iniciar sesión'
                }
            } finally {
                loading.value = false
            }
        }
        
        return {
            form,
            loading,
            notification,
            handleLogin
        }
    }
}
</script>

<style scoped>
.login-container {
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 100vh;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    padding: 1rem;
}

.login-card {
    background-color: white;
    border-radius: 1rem;
    box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1);
    padding: 2rem;
    max-width: 400px;
    width: 100%;
}

h1 {
    color: #1f2937;
    margin-bottom: 0.5rem;
    text-align: center;
    font-size: 1.875rem;
}

.subtitle {
    color: #6b7280;
    text-align: center;
    margin-bottom: 1.5rem;
}

.info-box {
    background-color: #f0f4ff;
    border-left: 4px solid #667eea;
    padding: 1rem;
    border-radius: 0.5rem;
    margin-top: 1.5rem;
    font-size: 0.875rem;
    color: #374151;
}

.info-box p {
    margin-bottom: 0.5rem;
}

.info-box code {
    background-color: #e0e7ff;
    padding: 0.25rem 0.5rem;
    border-radius: 0.25rem;
    font-family: 'Monaco', 'Menlo', monospace;
    color: #4338ca;
}

@media (max-width: 640px) {
    .login-card {
        padding: 1.5rem;
    }
    
    h1 {
        font-size: 1.5rem;
    }
}
</style>
