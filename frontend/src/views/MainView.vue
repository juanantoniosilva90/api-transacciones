<template>
    <div class="main-view">
        <header class="navbar">
            <div class="navbar-content">
                <h1>Sistema de Transacciones</h1>
                <div class="user-info">
                    <span>Usuario: <strong>{{ usuario }}</strong></span>
                    <button class="btn-logout" @click="handleLogout">Cerrar sesión</button>
                </div>
            </div>
        </header>
        
        <div class="container">
            <div class="tabs">
                <button 
                    v-for="tab in tabs" 
                    :key="tab"
                    :class="['tab-button', { active: activeTab === tab }]"
                    @click="activeTab = tab"
                >
                    {{ getTabLabel(tab) }}
                </button>
            </div>
            
            <RegistroOperacionView 
                v-if="activeTab === 'registro'"
                @operacion-registrada="handleOperacionRegistrada"
            />
            <ConsultaTransaccionesView 
                v-if="activeTab === 'consulta'"
            />
            <ReportesView 
                v-if="activeTab === 'reportes'"
            />
        </div>
    </div>
</template>

<script>
import { ref } from 'vue'
import RegistroOperacionView from './RegistroOperacionView.vue'
import ConsultaTransaccionesView from './ConsultaTransaccionesView.vue'
import ReportesView from './ReportesView.vue'

export default {
    name: 'MainView',
    components: {
        RegistroOperacionView,
        ConsultaTransaccionesView,
        ReportesView
    },
    emits: ['logout'],
    setup(props, { emit }) {
        const activeTab = ref('registro')
        const tabs = ['registro', 'consulta', 'reportes']
        const usuario = ref(localStorage.getItem('usuario') || '')
        
        const getTabLabel = (tab) => {
            const labels = {
                'registro': 'Registrar Operación',
                'consulta': 'Consultar Transacciones',
                'reportes': 'Reportes'
            }
            return labels[tab] || tab
        }
        
        const handleLogout = () => {
            emit('logout')
        }
        
        const handleOperacionRegistrada = () => {
            activeTab.value = 'consulta'
        }
        
        return {
            activeTab,
            tabs,
            usuario,
            handleLogout,
            handleOperacionRegistrada
        }
    }
}
</script>

<style scoped>
.main-view {
    display: flex;
    flex-direction: column;
    min-height: 100vh;
    background-color: #f9fafb;
}

.navbar {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: white;
    padding: 1rem 0;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
    position: sticky;
    top: 0;
    z-index: 100;
}

.navbar-content {
    max-width: 1200px;
    margin: 0 auto;
    padding: 0 1rem;
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.navbar h1 {
    margin: 0;
    font-size: 1.5rem;
}

.user-info {
    display: flex;
    align-items: center;
    gap: 1.5rem;
}

.user-info span {
    font-size: 0.875rem;
}

.btn-logout {
    background-color: rgba(255, 255, 255, 0.2);
    color: white;
    border: 1px solid rgba(255, 255, 255, 0.3);
    padding: 0.5rem 1rem;
    border-radius: 0.375rem;
    cursor: pointer;
    font-size: 0.875rem;
    transition: all 0.3s ease;
}

.btn-logout:hover {
    background-color: rgba(255, 255, 255, 0.3);
    transform: none;
}

.container {
    flex: 1;
    max-width: 1200px;
    margin: 0 auto;
    padding: 2rem 1rem;
    width: 100%;
}

.tabs {
    display: flex;
    gap: 1rem;
    margin-bottom: 2rem;
    border-bottom: 1px solid #e5e7eb;
}

.tab-button {
    background: none;
    border: none;
    padding: 1rem 1.5rem;
    font-size: 1rem;
    font-weight: 500;
    color: #6b7280;
    cursor: pointer;
    border-bottom: 2px solid transparent;
    transition: all 0.3s ease;
}

.tab-button:hover {
    color: #667eea;
}

.tab-button.active {
    color: #667eea;
    border-bottom-color: #667eea;
}

@media (max-width: 768px) {
    .navbar-content {
        flex-direction: column;
        gap: 1rem;
    }
    
    .navbar h1 {
        font-size: 1.25rem;
    }
    
    .user-info {
        flex-direction: column;
        align-items: flex-start;
        width: 100%;
    }
    
    .btn-logout {
        width: 100%;
    }
    
    .container {
        padding: 1rem;
    }
    
    .tabs {
        flex-direction: column;
    }
    
    .tab-button {
        width: 100%;
        text-align: left;
        padding: 0.75rem;
    }
}
</style>
