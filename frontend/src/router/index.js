import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'
import Devices from '../views/Devices.vue'
import Tasks from '../views/Tasks.vue'
import WorkOrders from '../views/WorkOrders.vue'
import Parts from '../views/Parts.vue'
import Personnel from '../views/Personnel.vue'

const routes = [
  { path: '/', component: Home },
  { path: '/devices', component: Devices },
  { path: '/tasks', component: Tasks },
  { path: '/workorders', component: WorkOrders },
  { path: '/parts', component: Parts },
  { path: '/personnel', component: Personnel }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router