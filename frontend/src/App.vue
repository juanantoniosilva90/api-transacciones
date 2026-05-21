<template>
    <div class="app">
        <LoginView v-if="!isLoggedIn" @login="handleLogin" />
        <MainView v-else @logout="handleLogout" />
    </div>
</template>

<script>
import { ref } from 'vue'
import LoginView from './views/LoginView.vue'
import MainView from './views/MainView.vue'

export default {
    name: 'App',
    components: {
        LoginView,
        MainView
    },
    setup() {
        const isLoggedIn = ref(!!localStorage.getItem('token'))
        
        const handleLogin = () => {
            isLoggedIn.value = true
        }
        
        const handleLogout = () => {
            isLoggedIn.value = false
            localStorage.removeItem('token')
            localStorage.removeItem('usuario')
        }
        
        return {
            isLoggedIn,
            handleLogin,
            handleLogout
        }
    }
}
</script>

<style scoped>
.app {
    width: 100%;
    height: 100vh;
}
</style>
