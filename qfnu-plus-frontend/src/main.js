import './assets/main.css'

import { createApp } from 'vue'
import App from './App.vue'
import router from './router/index.js'
import Placeholder from './components/Placeholder.vue'

const app = createApp(App)
app.component('Placeholder', Placeholder)
app.use(router)
app.mount('#app')
