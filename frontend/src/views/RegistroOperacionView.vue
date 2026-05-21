<template>
    <div class="registro-view">
        <h2>Registrar Operación</h2>
        
        <div v-if="notification" :class="['notification', notification.type]">
            {{ notification.message }}
        </div>
        
        <div class="card">
            <form @submit.prevent="handleRegistrar">
                <div class="form-grid">
                    <div class="form-group">
                        <label for="operacion">Operación *</label>
                        <input
                            id="operacion"
                            v-model="form.operacion"
                            type="text"
                            placeholder="ej: venta, compra"
                            required
                        />
                        <small>Solo caracteres (a-z, A-Z)</small>
                    </div>
                    
                    <div class="form-group">
                        <label for="importe">Importe *</label>
                        <input
                            id="importe"
                            v-model="form.importe"
                            type="number"
                            step="0.01"
                            min="0.01"
                            placeholder="ej: 1000.50"
                            required
                        />
                        <small>Formato de moneda</small>
                    </div>
                    
                    <div class="form-group">
                        <label for="cliente">Cliente *</label>
                        <input
                            id="cliente"
                            v-model="form.cliente"
                            type="text"
                            placeholder="Nombre del cliente"
                            required
                        />
                        <small>Solo caracteres y espacios</small>
                    </div>
                    
                    <div class="form-group">
                        <label for="secreto">Secreto *</label>
                        <input
                            id="secreto"
                            v-model="form.secreto"
                            type="text"
                            placeholder="Ingresa una palabra secreta"
                            required
                        />
                        <small>Se encriptará automáticamente</small>
                    </div>
                </div>
                
                <button type="submit" class="btn-primary" :disabled="loading">
                    {{ loading ? 'Registrando...' : 'Registrar Operación' }}
                </button>
            </form>
        </div>
        
        <div v-if="respuestaOperacion" class="resultado-card">
            <h3>Operación Registrada Exitosamente</h3>
            <div class="resultado-grid">
                <div class="resultado-item">
                    <label>ID</label>
                    <p>{{ respuestaOperacion.id }}</p>
                </div>
                <div class="resultado-item">
                    <label>Referencia</label>
                    <p>{{ respuestaOperacion.referencia }}</p>
                </div>
                <div class="resultado-item">
                    <label>Operación</label>
                    <p>{{ respuestaOperacion.operacion }}</p>
                </div>
                <div class="resultado-item">
                    <label>Estatus</label>
                    <p class="status-aprobada">{{ respuestaOperacion.estatus }}</p>
                </div>
            </div>
            <button @click="limpiarFormulario" class="btn-secondary">
                Registrar otra operación
            </button>
        </div>
    </div>
</template>

<script>
import { ref } from 'vue'
import { transaccionService } from '../services/api'
import { encryptionService } from '../services/encryption'

export default {
    name: 'RegistroOperacionView',
    emits: ['operacion-registrada'],
    setup(props, { emit }) {
        const form = ref({
            operacion: '',
            importe: '',
            cliente: '',
            secreto: ''
        })
        const loading = ref(false)
        const notification = ref(null)
        const respuestaOperacion = ref(null)
        
        const handleRegistrar = async () => {
            if (!validarFormulario()) {
                return
            }
            
            loading.value = true
            notification.value = null
            
            try {
                // Encriptar el secreto
                const secretoEncriptado = encryptionService.encrypt(form.value.secreto)
                
                const payload = {
                    operacion: form.value.operacion,
                    importe: parseFloat(form.value.importe),
                    cliente: form.value.cliente,
                    secreto: secretoEncriptado
                }
                
                const response = await transaccionService.procesar(payload)
                respuestaOperacion.value = response.data
                
                notification.value = {
                    type: 'success',
                    message: '✓ Operación registrada exitosamente'
                }
                
                setTimeout(() => {
                    emit('operacion-registrada')
                }, 2000)
            } catch (error) {
                const mensaje = error.response?.data?.mensaje || 
                               error.response?.data?.message ||
                               'Error al registrar la operación'
                notification.value = {
                    type: 'error',
                    message: mensaje
                }
            } finally {
                loading.value = false
            }
        }
        
        const validarFormulario = () => {
            if (!form.value.operacion.match(/^[a-zA-Z]+$/)) {
                notification.value = {
                    type: 'error',
                    message: 'La operación debe contener solo caracteres (a-z, A-Z)'
                }
                return false
            }
            
            if (parseFloat(form.value.importe) <= 0) {
                notification.value = {
                    type: 'error',
                    message: 'El importe debe ser mayor a 0'
                }
                return false
            }
            
            if (!form.value.cliente.match(/^[a-zA-Z\s]+$/)) {
                notification.value = {
                    type: 'error',
                    message: 'El cliente debe contener solo caracteres y espacios'
                }
                return false
            }
            
            return true
        }
        
        const limpiarFormulario = () => {
            form.value = {
                operacion: '',
                importe: '',
                cliente: '',
                secreto: ''
            }
            respuestaOperacion.value = null
        }
        
        return {
            form,
            loading,
            notification,
            respuestaOperacion,
            handleRegistrar,
            limpiarFormulario
        }
    }
}
</script>

<style scoped>
.registro-view {
    animation: fadeIn 0.3s ease-in;
}

@keyframes fadeIn {
    from {
        opacity: 0;
    }
    to {
        opacity: 1;
    }
}

h2 {
    margin-bottom: 1.5rem;
    color: #1f2937;
    font-size: 1.5rem;
}

.form-grid {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
    gap: 1.5rem;
    margin-bottom: 1.5rem;
}

.form-group small {
    display: block;
    margin-top: 0.25rem;
    color: #9ca3af;
    font-size: 0.75rem;
}

.resultado-card {
    background: linear-gradient(135deg, #10b981 0%, #059669 100%);
    color: white;
    padding: 2rem;
    border-radius: 0.5rem;
    margin-top: 2rem;
}

.resultado-card h3 {
    margin-bottom: 1.5rem;
    font-size: 1.25rem;
}

.resultado-grid {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
    gap: 1.5rem;
    margin-bottom: 1.5rem;
}

.resultado-item label {
    display: block;
    font-size: 0.875rem;
    opacity: 0.9;
    margin-bottom: 0.5rem;
    font-weight: 600;
}

.resultado-item p {
    font-size: 1.25rem;
    font-weight: bold;
    word-break: break-all;
}

.status-aprobada {
    color: #d1fae5;
    font-weight: bold;
}

@media (max-width: 768px) {
    .form-grid {
        grid-template-columns: 1fr;
    }
    
    .resultado-grid {
        grid-template-columns: 1fr;
    }
}
</style>
