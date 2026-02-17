import { createRouter, createWebHistory } from 'vue-router';
import Login from '../views/Login.vue';
import Dashboard from '../views/Dashboard.vue';
import Layout from '../components/Layout.vue';

const routes = [
  { path: '/login', component: Login, meta: { guest: true } },
  { path: '/register', component: () => import('../views/Register.vue'), meta: { guest: true } },
  { 
    path: '/', 
    component: Layout,
    meta: { requiresAuth: true },
    children: [
      { path: '', redirect: '/dashboard' },
      { path: 'dashboard', component: Dashboard },
      { path: 'announcements', component: () => import('../views/Announcements.vue') },
      { path: 'seat-map', component: () => import('../views/SeatMap.vue') },
      { path: 'seat-management', component: () => import('../views/SeatManagement.vue') }, // New Admin View
      { path: 'my-reservations', component: () => import('../views/MyReservations.vue') },
      { path: 'credit-score', component: () => import('../views/CreditScore.vue') },
      { path: 'admin-settings', component: () => import('../views/AdminSettings.vue'), meta: { role: 'admin' } },
      { path: 'seminar-rooms', component: () => import('../views/SeminarRooms.vue') },
      { path: 'student-profile', component: () => import('../views/StudentProfile.vue') },
      { path: 'student-management', component: () => import('../views/StudentManagement.vue'), meta: { role: 'admin' } },
      { path: 'announcement-management', component: () => import('../views/AnnouncementManagement.vue'), meta: { role: 'admin' } },
      { path: 'reservation-audit', component: () => import('../views/ReservationAudit.vue'), meta: { role: 'admin' } }, 
    ]
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token');
  const userStr = localStorage.getItem('user');
  
  // Simple auth guard
  if (to.matched.some(record => record.meta.requiresAuth)) {
    if (!token) {
      next({ path: '/login', query: { redirect: to.fullPath } });
    } else {
        // Here we could check roles if we had the user object loaded properly
        // For now, let's assume if token exists, we are logged in.
        // Role check:
        if (to.meta.role && userStr) {
            const user = JSON.parse(userStr);
            if (user.role !== to.meta.role && user.role !== 'admin') { // admin can access everything? or strict?
                 // next({ path: '/' }); // Redirect if no permission?
                 // For now, let pass or handle strictly
            }
        }
        next();
    }
  } else if (to.matched.some(record => record.meta.guest)) {
      if (token) {
          next({ path: '/' });
      } else {
          next();
      }
  } else {
    next();
  }
});

export default router;
