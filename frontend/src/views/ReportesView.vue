<template>
    <div class="reportes-view">
        <h2>Reportes y Estadísticas</h2>
        
        <div v-if="notification" :class="['notification', notification.type]">
            {{ notification.message }}
        </div>
        
        <!-- Estadísticas Generales -->
        <div class="estadisticas-grid">
            <div class="card-estadistica">
                <h3>Total Transacciones</h3>
                <p class="numero">{{ estadisticas.totalTransacciones }}</p>
            </div>
            
            <div class="card-estadistica success">
                <h3>Aprobadas</h3>
                <p class="numero">{{ estadisticas.transaccionesAprobadas }}</p>
            </div>
            
            <div class="card-estadistica danger">
                <h3>Canceladas</h3>
                <p class="numero">{{ estadisticas.transaccionesCanceladas }}</p>
            </div>
            
            <div class="card-estadistica info">
                <h3>Importe Total</h3>
                <p class="numero">${{ formatearMoneda(estadisticas.importeTotal) }}</p>
            </div>
            
            <div class="card-estadistica">
                <h3>Importe Promedio</h3>
                <p class="numero">${{ formatearMoneda(estadisticas.importePromedio) }}</p>
            </div>
            
            <div class="card-estadistica">
                <h3>Importe Máximo</h3>
                <p class="numero">${{ formatearMoneda(estadisticas.importeMaximo) }}</p>
            </div>
        </div>
        
        <!-- Gráficos -->
        <div class="graficos-container">
            <div class="card">
                <h3>Distribución por Estatus</h3>
                <canvas id="chartEstatus"></canvas>
            </div>
            
            <div class="card">
                <h3>Distribución por Operación</h3>
                <canvas id="chartOperacion"></canvas>
            </div>
        </div>
    </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import axios from 'axios'

export default {
    name: 'ReportesView',
    setup() {
        const estadisticas = ref({
            totalTransacciones: 0,
            transaccionesAprobadas: 0,
            transaccionesCanceladas: 0,
            importeTotal: 0,
            importePromedio: 0,
            importeMaximo: 0,
            importeMinimo: 0
        })
        
        const notification = ref(null)
        const token = localStorage.getItem('token')
        
        const API_URL = 'http://localhost:8080/api'
        
        const formatearMoneda = (valor) => {
            return parseFloat(valor || 0).toFixed(2).replace(/\B(?=(\d{3})+(?!\d))/g, ',')
        }
        
        const obtenerEstadisticas = async () => {
            try {
                const response = await axios.get(`${API_URL}/reportes/estadisticas`, {
                    headers: { Authorization: `Bearer ${token}` }
                })
                estadisticas.value = response.data
            } catch (error) {
                notification.value = {
                    type: 'error',
                    message: 'Error al cargar estadísticas'
                }
            }
        }
        
        const obtenerEstadisticasEstatus = async () => {
            try {
                const response = await axios.get(`${API_URL}/reportes/por-estatus`, {
                    headers: { Authorization: `Bearer ${token}` }
                })
                renderizarChartEstatus(response.data)
            } catch (error) {
                console.error('Error:', error)
            }
        }
        
        const obtenerEstadisticasOperacion = async () => {
            try {
                const response = await axios.get(`${API_URL}/reportes/por-operacion`, {
                    headers: { Authorization: `Bearer ${token}` }
                })
                renderizarChartOperacion(response.data)
            } catch (error) {
                console.error('Error:', error)
            }
        }
        
        const renderizarChartEstatus = (datos) => {
            const ctx = document.getElementById('chartEstatus')
            if (!ctx) return
            
            const labels = Object.keys(datos)
            const values = Object.values(datos)
            const colores = ['#10b981', '#ef4444']
            
            new Chart(ctx, {
                type: 'pie',
                data: {
                    labels: labels,
                    datasets: [{
                        data: values,
                        backgroundColor: colores
                    }]
                },
                options: {
                    responsive: true,
                    plugins: {
                        legend: { position: 'bottom' }
                    }
                }
            })
        }
        
        const renderizarChartOperacion = (datos) => {
            const ctx = document.getElementById('chartOperacion')
            if (!ctx) return
            
            const labels = Object.keys(datos)
            const values = Object.values(datos)
            const colores = ['#2563eb', '#f59e0b', '#8b5cf6', '#ec4899']
            
            new Chart(ctx, {
                type: 'bar',
                data: {
                    labels: labels,
                    datasets: [{
                        label: 'Cantidad',
                        data: values,
                        backgroundColor: colores.slice(0, labels.length)
                    }]
                },
                options: {
                    responsive: true,
                    scales: {
                        y: { beginAtZero: true }
                    }
                }
            })
        }
        
        onMounted(async () => {
            await obtenerEstadisticas()
            await obtenerEstadisticasEstatus()
            await obtenerEstadisticasOperacion()
        })
        
        return {
            estadisticas,
            notification,
            formatearMoneda
        }
    }
}
</script>

<style scoped>
.reportes-view {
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
    margin-bottom: 2rem;
    color: #1f2937;
    font-size: 1.5rem;
}

.estadisticas-grid {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
    gap: 1.5rem;
    margin-bottom: 2rem;
}

.card-estadistica {
    background: white;
    border-radius: 0.5rem;
    padding: 1.5rem;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
    border-left: 4px solid #2563eb;
}

.card-estadistica.success {
    border-left-color: #10b981;
}

.card-estadistica.danger {
    border-left-color: #ef4444;
}

.card-estadistica.info {
    border-left-color: #06b6d4;
}

.card-estadistica h3 {
    color: #6b7280;
    font-size: 0.875rem;
    text-transform: uppercase;
    letter-spacing: 0.05em;
    margin-bottom: 0.5rem;
    font-weight: 600;
}

.card-estadistica .numero {
    font-size: 1.875rem;
    font-weight: bold;
    color: #1f2937;
}

.graficos-container {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
    gap: 2rem;
}

.card {
    background: white;
    border-radius: 0.5rem;
    padding: 1.5rem;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.card h3 {
    margin-bottom: 1rem;
    color: #1f2937;
    font-size: 1.125rem;
}

@media (max-width: 768px) {
    .estadisticas-grid {
        grid-template-columns: repeat(2, 1fr);
    }
    
    .graficos-container {
        grid-template-columns: 1fr;
    }
}
</style>
