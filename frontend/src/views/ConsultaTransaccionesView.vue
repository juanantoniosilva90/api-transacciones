<template>
    <div class="consulta-view">
        <h2>Consultar Transacciones</h2>
        
        <div v-if="notification" :class="['notification', notification.type]">
            {{ notification.message }}
        </div>
        
        <div class="card">
            <div class="filtros">
                <div class="filtro-grupo">
                    <label for="page">Página</label>
                    <input
                        id="page"
                        v-model.number="paginacion.page"
                        type="number"
                        min="0"
                        @change="obtenerTransacciones"
                    />
                </div>
                
                <div class="filtro-grupo">
                    <label for="size">Registros por página</label>
                    <select id="size" v-model.number="paginacion.size" @change="obtenerTransacciones">
                        <option value="5">5</option>
                        <option value="10">10</option>
                        <option value="20">20</option>
                        <option value="50">50</option>
                    </select>
                </div>
                
                <div class="filtro-grupo">
                    <label for="sortBy">Ordenar por</label>
                    <select id="sortBy" v-model="paginacion.sortBy" @change="obtenerTransacciones">
                        <option value="id">ID</option>
                        <option value="fechaCreacion">Fecha</option>
                        <option value="importe">Importe</option>
                        <option value="operacion">Operación</option>
                    </select>
                </div>
                
                <div class="filtro-grupo">
                    <label for="direction">Dirección</label>
                    <select id="direction" v-model="paginacion.direction" @change="obtenerTransacciones">
                        <option value="DESC">Descendente</option>
                        <option value="ASC">Ascendente</option>
                    </select>
                </div>
                
                <button @click="obtenerTransacciones" class="btn-primary">
                    {{ loading ? 'Cargando...' : 'Actualizar' }}
                </button>
            </div>
        </div>
        
        <div v-if="loading" class="spinner"></div>
        
        <div v-if="!loading && transacciones.length > 0" class="card">
            <div class="tabla-wrapper">
                <table>
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Operación</th>
                            <th>Importe</th>
                            <th>Cliente</th>
                            <th>Referencia</th>
                            <th>Estatus</th>
                            <th>Fecha</th>
                            <th>Acciones</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr v-for="transaccion in transacciones" :key="transaccion.id">
                            <td>{{ transaccion.id }}</td>
                            <td>{{ transaccion.operacion }}</td>
                            <td class="moneda">${{ formatearMoneda(transaccion.importe) }}</td>
                            <td>{{ transaccion.cliente }}</td>
                            <td class="referencia">{{ transaccion.referencia }}</td>
                            <td>
                                <span :class="['estado-badge', getEstadoClase(transaccion.estatus)]">
                                    {{ transaccion.estatus }}
                                </span>
                            </td>
                            <td class="fecha">{{ formatearFecha(transaccion.fechaCreacion) }}</td>
                            <td>
                                <button 
                                    v-if="transaccion.estatus === 'Aprobada'"
                                    @click="mostrarDialogoCancelar(transaccion)"
                                    class="btn-small btn-danger"
                                >
                                    Cancelar
                                </button>
                                <span v-else class="texto-gris">Cancelada</span>
                            </td>
                        </tr>
                    </tbody>
                </table>
            </div>
            
            <div class="paginacion-info">
                <p>
                    Mostrando registros {{ (paginacion.page * paginacion.size) + 1 }} a 
                    {{ Math.min((paginacion.page + 1) * paginacion.size, info.totalElements) }} 
                    de {{ info.totalElements }}
                </p>
                <div class="botones-paginacion">
                    <button 
                        @click="paginaAnterior"
                        class="btn-secondary"
                        :disabled="paginacion.page === 0"
                    >
                        Anterior
                    </button>
                    <button 
                        @click="paginaSiguiente"
                        class="btn-secondary"
                        :disabled="!info.hasNext"
                    >
                        Siguiente
                    </button>
                </div>
            </div>
        </div>
        
        <div v-if="!loading && transacciones.length === 0" class="card">
            <p class="mensaje-vacio">No hay transacciones para mostrar</p>
        </div>
        
        <!-- Modal para cancelar transacción -->
        <div v-if="transaccionSeleccionada" class="modal-overlay" @click="cerrarModal">
            <div class="modal-content" @click.stop>
                <h3>Cancelar Transacción</h3>
                <p>¿Estás seguro de que deseas cancelar la transacción con referencia {{ transaccionSeleccionada.referencia }}?</p>
                
                <div class="modal-actions">
                    <button @click="cerrarModal" class="btn-secondary">
                        Cancelar
                    </button>
                    <button @click="confirmarCancelar" class="btn-danger" :disabled="cancelando">
                        {{ cancelando ? 'Cancelando...' : 'Confirmar cancelación' }}
                    </button>
                </div>
            </div>
        </div>
    </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { transaccionService } from '../services/api'

export default {
    name: 'ConsultaTransaccionesView',
    setup() {
        const transacciones = ref([])
        const loading = ref(false)
        const cancelando = ref(false)
        const notification = ref(null)
        const transaccionSeleccionada = ref(null)
        const paginacion = ref({
            page: 0,
            size: 10,
            sortBy: 'id',
            direction: 'DESC'
        })
        const info = ref({
            totalElements: 0,
            totalPages: 0,
            hasNext: false
        })
        
        const obtenerTransacciones = async () => {
            loading.value = true
            
            try {
                const response = await transaccionService.obtener(
                    paginacion.value.page,
                    paginacion.value.size,
                    paginacion.value.sortBy,
                    paginacion.value.direction
                )
                
                transacciones.value = response.data.content || []
                info.value = {
                    totalElements: response.data.totalElements || 0,
                    totalPages: response.data.totalPages || 0,
                    hasNext: !response.data.last
                }
            } catch (error) {
                notification.value = {
                    type: 'error',
                    message: 'Error al obtener transacciones'
                }
            } finally {
                loading.value = false
            }
        }
        
        const paginaAnterior = () => {
            if (paginacion.value.page > 0) {
                paginacion.value.page--
                obtenerTransacciones()
            }
        }
        
        const paginaSiguiente = () => {
            if (info.value.hasNext) {
                paginacion.value.page++
                obtenerTransacciones()
            }
        }
        
        const formatearMoneda = (valor) => {
            return parseFloat(valor).toFixed(2).replace(/\B(?=(\d{3})+(?!\d))/g, ',')
        }
        
        const formatearFecha = (fecha) => {
            const date = new Date(fecha)
            return date.toLocaleDateString('es-MX') + ' ' + date.toLocaleTimeString('es-MX', { hour: '2-digit', minute: '2-digit' })
        }
        
        const getEstadoClase = (estatus) => {
            return estatus === 'Aprobada' ? 'aprobada' : 'cancelada'
        }
        
        const mostrarDialogoCancelar = (transaccion) => {
            transaccionSeleccionada.value = transaccion
        }
        
        const cerrarModal = () => {
            transaccionSeleccionada.value = null
        }
        
        const confirmarCancelar = async () => {
            if (!transaccionSeleccionada.value) return
            
            cancelando.value = true
            
            try {
                await transaccionService.actualizar(
                    transaccionSeleccionada.value.id,
                    transaccionSeleccionada.value.referencia,
                    'cancelar'
                )
                
                notification.value = {
                    type: 'success',
                    message: 'Transacción cancelada exitosamente'
                }
                
                cerrarModal()
                obtenerTransacciones()
            } catch (error) {
                notification.value = {
                    type: 'error',
                    message: 'Error al cancelar la transacción'
                }
            } finally {
                cancelando.value = false
            }
        }
        
        onMounted(() => {
            obtenerTransacciones()
        })
        
        return {
            transacciones,
            loading,
            cancelando,
            notification,
            transaccionSeleccionada,
            paginacion,
            info,
            obtenerTransacciones,
            paginaAnterior,
            paginaSiguiente,
            formatearMoneda,
            formatearFecha,
            getEstadoClase,
            mostrarDialogoCancelar,
            cerrarModal,
            confirmarCancelar
        }
    }
}
</script>

<style scoped>
.consulta-view {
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

.filtros {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
    gap: 1rem;
    margin-bottom: 1.5rem;
}

.filtro-grupo {
    display: flex;
    flex-direction: column;
}

.filtro-grupo label {
    margin-bottom: 0.5rem;
    font-weight: 500;
    color: #374151;
    font-size: 0.875rem;
}

.tabla-wrapper {
    overflow-x: auto;
}

table {
    width: 100%;
    border-collapse: collapse;
}

th {
    background-color: #f3f4f6;
    padding: 1rem;
    text-align: left;
    font-weight: 600;
    color: #374151;
    border-bottom: 2px solid #e5e7eb;
}

td {
    padding: 1rem;
    border-bottom: 1px solid #e5e7eb;
}

tr:hover {
    background-color: #f9fafb;
}

.moneda {
    font-weight: 600;
    color: #059669;
}

.referencia {
    font-family: 'Monaco', 'Menlo', monospace;
    background-color: #f0f4ff;
    padding: 0.5rem;
    border-radius: 0.375rem;
    font-size: 0.875rem;
}

.fecha {
    font-size: 0.875rem;
    color: #6b7280;
}

.estado-badge {
    display: inline-block;
    padding: 0.5rem 1rem;
    border-radius: 0.375rem;
    font-size: 0.875rem;
    font-weight: 600;
}

.estado-badge.aprobada {
    background-color: #d1fae5;
    color: #065f46;
}

.estado-badge.cancelada {
    background-color: #fee2e2;
    color: #7f1d1d;
}

.btn-small {
    padding: 0.375rem 0.75rem;
    font-size: 0.75rem;
}

.texto-gris {
    color: #9ca3af;
}

.paginacion-info {
    margin-top: 1.5rem;
    padding-top: 1.5rem;
    border-top: 1px solid #e5e7eb;
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.paginacion-info p {
    color: #6b7280;
    font-size: 0.875rem;
}

.botones-paginacion {
    display: flex;
    gap: 1rem;
}

.mensaje-vacio {
    text-align: center;
    color: #9ca3af;
    padding: 2rem;
}

/* Modal */
.modal-overlay {
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background-color: rgba(0, 0, 0, 0.5);
    display: flex;
    justify-content: center;
    align-items: center;
    z-index: 1000;
}

.modal-content {
    background-color: white;
    padding: 2rem;
    border-radius: 0.5rem;
    max-width: 400px;
    box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1);
}

.modal-content h3 {
    margin-bottom: 1rem;
    color: #1f2937;
}

.modal-content p {
    color: #6b7280;
    margin-bottom: 1.5rem;
}

.modal-actions {
    display: flex;
    gap: 1rem;
}

.modal-actions button {
    flex: 1;
}

@media (max-width: 768px) {
    .filtros {
        grid-template-columns: 1fr;
    }
    
    .tabla-wrapper {
        font-size: 0.875rem;
    }
    
    th, td {
        padding: 0.75rem;
    }
    
    .paginacion-info {
        flex-direction: column;
        gap: 1rem;
        align-items: flex-start;
    }
    
    .botones-paginacion {
        width: 100%;
    }
    
    .botones-paginacion button {
        flex: 1;
    }
}
</style>
