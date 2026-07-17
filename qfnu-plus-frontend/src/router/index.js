import { createRouter, createWebHashHistory } from 'vue-router'
import { hasToken } from '../api/index.js'
import LoginView from '../views/LoginView.vue'
import HomeLayout from '../views/HomeLayout.vue'
import HomeView from '../views/HomeView.vue'
import NotificationView from '../views/NotificationView.vue'
import CourseView from '../views/CourseView.vue'
import ExamView from '../views/ExamView.vue'
import GradeView from '../views/GradeView.vue'
import EvaluationView from '../views/EvaluationView.vue'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: LoginView,
  },
  {
    path: '/home',
    component: HomeLayout,
    meta: { requiresAuth: true },
    children: [
      {
        path: '',
        name: 'Home',
        component: HomeView,
      },
      {
        path: 'notifications',
        name: 'Notifications',
        component: NotificationView,
      },
      {
        path: 'courses',
        name: 'Courses',
        component: CourseView,
      },
      {
        path: 'exams',
        name: 'Exams',
        component: ExamView,
      },
      {
        path: 'grades',
        name: 'Grades',
        component: GradeView,
      },
      {
        path: 'evaluations',
        name: 'Evaluations',
        component: EvaluationView,
      },
    ],
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/home',
  },
]

const router = createRouter({
  history: createWebHashHistory(),
  routes,
})

router.beforeEach((to) => {
  if (to.meta.requiresAuth && !hasToken()) {
    return '/login'
  }
})

export default router
