<script setup lang="ts">
import { ref, onMounted, onUnmounted, computed } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import api from '@/utils/api';
import { 
  LayoutDashboard, MapPin, CalendarDays, Settings, LogOut, Bell, Search, Megaphone, ShieldCheck, Clock, Info, Users, User as UserIcon, FileText
} from 'lucide-vue-next';
import { APP_NAME } from '@/utils/constants';

const props = defineProps(['user']); 
const user = ref(props.user || JSON.parse(localStorage.getItem('user') || '{}'));

const emit = defineEmits(['logout']);
const router = useRouter();
const route = useRoute();

const isNotificationsOpen = ref(false);
const notificationRef = ref(null);

const handleClickOutside = (event: MouseEvent) => {
  if (notificationRef.value && !(notificationRef.value as any).contains(event.target)) {
    isNotificationsOpen.value = false;
  }
};

const fetchUser = async () => {
  if (user.value?.id) {
    try {
      const res = await api.get(`/users/${user.value.id}`);
      if (res.data) {
        user.value = { ...user.value, ...res.data };
        localStorage.setItem('user', JSON.stringify(user.value));
      }
    } catch (e) {
      console.error('Failed to update user info', e);
    }
  }
}

onMounted(() => {
  document.addEventListener('mousedown', handleClickOutside);
  fetchUser();
});

onUnmounted(() => {
  document.removeEventListener('mousedown', handleClickOutside);
});

// Menus
const studentMenu = [
  { id: 'announcements', label: '通知公告', icon: Megaphone, path: '/announcements' },
  { id: 'seat-map', label: '座位预约', icon: MapPin, path: '/seat-map' },
  { id: 'seminar-rooms', label: '研讨间预约', icon: Users, path: '/seminar-rooms' },
  { id: 'my-reservations', label: '我的预约', icon: CalendarDays, path: '/my-reservations' },
  { id: 'credit-score', label: '信用积分', icon: ShieldCheck, path: '/credit-score' },
  { id: 'student-profile', label: '个人中心', icon: UserIcon, path: '/student-profile' },
];

const adminMenu = [
  { id: 'dashboard', label: '数据看板', icon: LayoutDashboard, path: '/dashboard' },
  { id: 'reservation-audit', label: '预约审核', icon: CalendarDays, path: '/reservation-audit' }, // Added Audit
  { id: 'seat-management', label: '座位管理', icon: MapPin, path: '/seat-management' }, // Added Seat Management
  { id: 'user-management', label: '用户管理', icon: Users, path: '/student-management' }, // Renamed from Student to User
  { id: 'announcement-management', label: '公告管理', icon: FileText, path: '/announcement-management' },
  { id: 'admin-settings', label: '规则设置', icon: Settings, path: '/admin-settings' },
  { id: 'admin-profile', label: '个人中心', icon: UserIcon, path: '/student-profile' }, // Reusing student profile for now
];

const isAdmin = computed(() => (user.value.role || '').toLowerCase() === 'admin');

const navItems = computed(() => isAdmin.value ? adminMenu : studentMenu);

const activePageLabel = computed(() => {
  const currentPath = route.path;
  const item = navItems.value.find(i => currentPath.startsWith(i.path));
  return item ? item.label : (isAdmin.value ? '数据看板' : '通知公告');
});

const currentDate = ref(new Date().toLocaleDateString('zh-CN', { 
  year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' 
}));

const handleNavigate = (path: string) => {
    router.push(path);
}

const handleLogout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    router.push('/login');
}
</script>

<template>
  <!-- Root Container -->
  <div class="h-screen bg-gray-50 overflow-hidden">
    
    <!-- ADMIN LAYER: Sidebar (Left) + Content (Right) -->
    <div v-if="(user.role || '').toLowerCase() === 'admin'" class="flex h-full">
      <!-- Sidebar -->
      <aside class="w-64 bg-slate-900 text-white flex flex-col shadow-2xl z-20 transition-all duration-300">
        <div class="p-6 flex items-center gap-3 border-b border-white/10">
          <div class="w-8 h-8 rounded-lg bg-emerald-500 flex items-center justify-center font-bold text-white shadow-lg shadow-emerald-500/30">
            图
          </div>
          <h1 class="text-xl font-bold tracking-tight">{{ APP_NAME }}</h1>
        </div>

        <div class="px-6 py-4 flex items-center gap-3 bg-white/5 mx-4 mt-4 rounded-xl border border-white/10">
            <img :src="user.avatar || 'https://api.dicebear.com/7.x/avataaars/svg?seed=Felix'" class="w-10 h-10 rounded-full border border-white/20 object-cover" alt="avatar" />
            <div class="overflow-hidden">
                <p class="text-sm font-bold truncate">{{ user.name || 'User' }}</p>
                <p class="text-xs text-blue-200 flex items-center gap-1">
                    管理员
                </p>
            </div>
        </div>

        <!-- Admin Nav -->
        <nav class="flex-1 overflow-y-auto py-4 px-3 space-y-1">
          <button
            v-for="item in adminMenu"
            :key="item.id"
            @click="handleNavigate(item.path)"
            class="w-full flex items-center gap-3 px-4 py-3 rounded-xl transition-all duration-200 group text-left"
            :class="route.path.startsWith(item.path) ? 'bg-white/15 text-white shadow-inner font-medium' : 'text-slate-300 hover:bg-white/10 hover:text-white'"
          >
            <div :class="route.path.startsWith(item.path) ? 'text-emerald-400' : 'text-slate-400 group-hover:text-white'">
              <component :is="item.icon" :size="20" />
            </div>
            <span>{{ item.label }}</span>
            <div v-if="route.path.startsWith(item.path)" class="ml-auto w-1.5 h-1.5 rounded-full bg-emerald-400 shadow-[0_0_8px_rgba(16,185,129,0.8)]" />
          </button>
        </nav>

        <div class="p-4 border-t border-white/10">
          <button 
            @click="handleLogout"
            class="w-full flex items-center gap-3 px-4 py-3 rounded-xl text-slate-300 hover:bg-red-500/10 hover:text-red-300 transition-colors"
          >
            <LogOut :size="20" />
            <span>退出登录</span>
          </button>
        </div>
      </aside>

      <!-- Admin Main Content -->
      <main class="flex-1 flex flex-col min-w-0 bg-gray-100">
        <!-- Admin Header -->
        <header class="h-16 bg-white shadow-sm flex items-center justify-between px-6 z-10">
           <h2 class="text-xl font-bold text-gray-800">{{ activePageLabel }}</h2>
           <div class="flex items-center gap-4">
               <button class="p-2 text-gray-400 hover:text-gray-600 relative">
                  <Bell :size="20" />
                  <span class="absolute top-1.5 right-1.5 w-2 h-2 bg-red-500 rounded-full border border-white"></span>
               </button>
           </div>
        </header>

        <!-- Admin Viewport -->
        <div class="flex-1 overflow-auto p-6">
           <router-view :user="user" />
        </div>
      </main>
    </div>

    <!-- STUDENT LAYER: Top Navbar (Up) + Content (Down) -->
    <div v-else class="flex flex-col h-full w-full">
        <!-- Top Navbar -->
        <header class="h-16 bg-white shadow-sm border-b border-gray-100 flex items-center justify-between px-4 sm:px-8 z-30 sticky top-0">
           <div class="flex items-center gap-8">
              <div class="flex items-center gap-2">
                <div class="w-8 h-8 rounded-lg bg-emerald-500 flex items-center justify-center font-bold text-white shadow-md">
                   图
                </div>
                <h1 class="text-lg font-bold tracking-tight text-gray-800 hidden sm:block">{{ APP_NAME }}</h1>
              </div>

              <!-- Desktop Nav -->
              <nav class="hidden md:flex items-center space-x-1">
                 <button
                    v-for="item in studentMenu"
                    :key="item.id"
                    @click="handleNavigate(item.path)"
                    :class="[
                       'px-4 py-2 rounded-lg text-sm font-medium transition-all duration-200 flex items-center gap-2',
                       route.path.startsWith(item.path)
                         ? 'bg-emerald-50 text-emerald-600'
                         : 'text-gray-600 hover:bg-gray-50 hover:text-gray-900'
                    ]"
                 >
                    <component :is="item.icon" :size="16" />
                    {{ item.label }}
                 </button>
              </nav>
           </div>

           <div class="flex items-center gap-4">
              <div class="flex items-center gap-3">
                  <div class="text-right hidden sm:block">
                      <p class="text-sm font-bold text-gray-800">{{ user.name || 'Student' }}</p>
                      <p class="text-xs text-primary font-medium">积分: {{ user.creditScore || 0 }}</p>
                  </div>
                  <img :src="user.avatar || 'https://api.dicebear.com/7.x/avataaars/svg?seed=Felix'" class="w-9 h-9 rounded-full border border-gray-200 object-cover" alt="avatar" />
              </div>
              <div class="h-6 w-px bg-gray-200 mx-1"></div>
              <button @click="handleLogout" class="text-gray-400 hover:text-red-500 transition-colors" title="退出">
                 <LogOut :size="18" />
              </button>
           </div>
        </header>
        
        <!-- Mobile Nav (Visible on small screens) -->
        <div class="md:hidden bg-white border-b border-gray-100 px-4 py-2 overflow-x-auto flex gap-2">
             <button
                v-for="item in studentMenu"
                :key="item.id"
                @click="handleNavigate(item.path)"
                class="px-3 py-1.5 rounded-lg text-xs font-medium whitespace-nowrap flex items-center gap-1.5 flex-shrink-0"
                :class="route.path.startsWith(item.path) ? 'bg-emerald-50 text-emerald-600' : 'text-gray-600 bg-gray-50'"
             >
                <component :is="item.icon" :size="14" />
                {{ item.label }}
             </button>
        </div>

        <!-- Student Content -->
        <main class="flex-1 overflow-auto bg-gray-50/50 p-4 sm:p-6 lg:p-8 scroll-smooth">
           <div class="max-w-6xl mx-auto h-full flex flex-col animate-fade-in-up">
              <!-- Breadcrumb / Header -->
              <div class="mb-6 flex items-center justify-between">
                 <h2 class="text-2xl font-bold text-gray-800">{{ activePageLabel }}</h2>
                 <span class="text-sm text-gray-500 bg-white px-3 py-1 rounded-full border border-gray-100 shadow-sm">{{ currentDate }}</span>
              </div>
              <router-view :user="user" />
           </div>
        </main>
    </div>
  </div>
</template>

<style scoped>
</style>
