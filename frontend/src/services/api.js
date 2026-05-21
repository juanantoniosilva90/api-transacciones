import axios from 'axios'

const API_BASE_URL = 'http://localhost:8080/api'

const apiClient = axios.create({
    baseURL: API_BASE_URL,
    headers: {
        'Content-Type': 'application/json'
    }
})

// Interceptor para agregar token JWT
apiClient.interceptors.request.use(
    config => {
        const token = localStorage.getItem('token')
        if (token) {
            config.headers.Authorization = `Bearer ${token}`
        }
        return config
    },
    error => Promise.reject(error)
)

export const authService = {
    login: (usuario, password) => {
        return apiClient.post('/auth/login', { usuario, password })
    }
}

export const transaccionService = {
    procesar: (transaccion) => {
        return apiClient.post('/transacciones/api/procesar', transaccion)
    },
    obtener: (page = 0, size = 10, sortBy = 'id', direction = 'DESC') => {
        return apiClient.get('/transacciones', {
            params: { page, size, sortBy, direction }
        })
    },
    actualizar: (id, referencia, estatus) => {
        return apiClient.patch('/transacciones/actualizar', null, {
            params: { id, referencia, estatus }
        })
    }
}

export default apiClient
