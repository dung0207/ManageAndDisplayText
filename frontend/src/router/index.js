import Layout from '../components/layout.vue'
import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../user/display.vue'
import Manage from '../user/manage.vue';
import SlideShow from '../user/slideShow.vue';

const routers = [
  {
    path: '/',
    component: Layout,
    children: [
      { path: 'display',name: 'home', component: HomeView },
      { path: 'manage', name:'manage', component: Manage},
      { path: ' ', name:'slideshow', component: SlideShow}
    ]
  }
]
const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: routers,
})

export default router
