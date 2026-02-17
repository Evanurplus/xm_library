import os

file_path = r'e:\take_order\xm_library\vue\src\components\Layout.vue'
content = r"""<script setup lang="ts">
import { ref, onMounted, onUnmounted, computed } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { 
  LayoutDashboard, MapPin, CalendarDays, Settings, LogOut, Bell, Megaphone, ShieldCheck, Users, User as UserIcon, FileText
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

onMounted(() => {
  document.addEventListener('mousedown', handleClickOutside);
});

onUnmounted(() => {
  document.removeEventListener('mousedown', handleClickOutside);
});

// Student Menu (Top-Bottom Layout)
const studentMenu = [
  { id: 'announcements', label: '通知公告', icon: Megaphone, path: '/announcements' },
  { id: 'seat-map', label: '座位预约', icon: MapPin, path: '/seat-map' },
  { id: 'seminar-rooms', label: '研讨间预约', icon: Users, path: '/seminar-rooms' },
  { id: 'my-reservations', label: '我的预约', icon: CalendarDays, path: '/my-reservations' },
  { id: 'credit-score', label: '信用积分', icon: ShieldCheck, path: '/credit-score' },
  { id: 'student-profile', label: '个人中心', icon: UserIcon, path: '/student-profile' },
];

// Admin Menu (Left-Right Layout)
const adminMenu = [
  { id: 'dashboard', label: '数据看板', icon: LayoutDashboard, path: '/dashboard' },
  { id: 'user-management', label: '用户管理', icon: Users, path: '/student-management' },
  { id: 'announcement-management', label: '公告管理', icon: FileText, path: '/announcement-management' },
  { id: 'seat-map-admin', label: '座位管理', icon: MapPin, path: '/seat-map' }, // Added Seat Management for Admin
  { id: 'admin-settings', label: '规则设置', icon: Settings, path: '/admin-settings' },
  { id: 'admin-profile', label: '个人中心', icon: UserIcon, path: '/student-profile' },
];

const isAdmin = computed(() => (user.value.role || '').toLowerCase() === 'admin');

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

// Helper to get active label
const activePageLabel = computed(() => {
    const list = isAdmin.value ? adminMenu : studentMenu;
    const item = list.find(i => route.path.startsWith(i.path));
    return item ? item.label : '首页';
});
</script>

<template>
  <div class="h-screen bg-gray-50 overflow-hidden text-gray-800 font-sans">
    
    <!-- ======================================================================= -->
    <!--  ADMIN LAYOUT: SIDEBAR (Left) + CONTENT (Right)                         -->
    <!-- ======================================================================= -->
    <div v-if="isAdmin" class="flex h-full w-full">
      
      <!-- SIDEBAR -->
      <aside class="w-64 bg-slate-900 text-white flex flex-col shadow-2xl z-20 transition-all duration-300">
        <!-- Brand -->
        <div class="h-16 flex items-center gap-3 px-6 border-b border-white/10">
           <div class="w-8 h-8 rounded-lg bg-emerald-500 flex items-center justify-center font-bold text-white shadow-lg shadow-emerald-500/30">
              <layout-dashboard class="w-4 h-4"/>
           </div>
           <h1 class="text-lg font-bold tracking-tight truncate">{{ APP_NAME }}</h1>
        </div>

        <!-- User Info Small -->
        <div class="px-4 py-6">
            <div class="flex items-center gap-3 bg-white/5 p-3 rounded-xl border border-white/5 hover:border-white/20 transition-colors">
                <img :src="user.avatar || 'https://api.dicebear.com/7.x/avataaars/svg?seed=Admin'" class="w-10 h-10 rounded-full border-2 border-emerald-500/50 object-cover bg-slate-800" alt="avatar" />
                <div class="overflow-hidden">
                    <p class="text-sm font-bold truncate text-white">{{ user.name || 'Administrator' }}</p>
                    <p class="text-xs text-emerald-400 font-medium">系统管理员</p>
                </div>
            </div>
        </div>

        <!-- Navigation -->
        <nav class="flex-1 overflow-y-auto px-4 space-y-1">
          <p class="px-2 text-xs font-semibold text-slate-500 uppercase tracking-wider mb-2">Menu</p>
          <button
            v-for="item in adminMenu"
            :key="item.id"
            @click="handleNavigate(item.path)"
            class="w-full flex items-center gap-3 px-3 py-2.5 rounded-lg transition-all duration-200 group text-sm font-medium"
            :class="route.path.startsWith(item.path) 
              ? 'bg-emerald-600 text-white shadow-lg shadow-emerald-900/20' 
              : 'text-slate-400 hover:bg-white/5 hover:text-white'"
          >
            <component :is="item.icon" :size="18" :class="route.path.startsWith(item.path) ? 'text-white' : 'text-slate-500 group-hover:text-emerald-400'" />
            <span class="flex-1 text-left">{{ item.label }}</span>
            <div v-if="route.path.startsWith(item.path)" class="w-1.5 h-1.5 rounded-full bg-white ml-auto"></div>
          </button>
        </nav>

        <!-- Logout Footer -->
        <div class="p-4 border-t border-white/10">
          <button 
            @click="handleLogout"
            class="w-full flex items-center gap-3 px-3 py-2.5 rounded-lg text-slate-400 hover:bg-red-500/10 hover:text-red-400 transition-colors group text-sm font-medium"
          >
            <LogOut :size="18" class="group-hover:text-red-400"/>
            <span>退出登录</span>
          </button>
        </div>
      </aside>

      <!-- MAIN CONTENT AREA -->
      <main class="flex-1 flex flex-col min-w-0 bg-gray-100/50">
         <!-- Header -->
        <header class="h-16 bg-white border-b border-gray-200 flex items-center justify-between px-6 z-10 sticky top-0">
           <div class="flex items-center gap-4">
               <h2 class="text-xl font-bold text-gray-800 tracking-tight">{{ activePageLabel }}</h2>
           </div>
           
           <div class="flex items-center gap-4">
              <span class="text-sm text-gray-500">{{ currentDate }}</span>
               <button class="p-2 text-gray-400 hover:text-gray-600 relative rounded-full hover:bg-gray-100 transition-colors">
                  <Bell :size="20" />
                  <span class="absolute top-2 right-2 w-2 h-2 bg-red-500 rounded-full border-2 border-white"></span>
               </button>
           </div>
        </header>

        <!-- Viewport -->
        <div class="flex-1 overflow-auto p-6 scroll-smooth">
           <router-view />
        </div>
      </main>
    </div>


    <!-- ======================================================================= -->
    <!--  STUDENT LAYOUT: NAVBAR (Top) + CONTENT (Bottom)                        -->
    <!-- ======================================================================= -->
    <div v-else class="flex flex-col h-full w-full bg-gray-50">
        
        <!-- TOP NAVBAR -->
        <header class="h-16 bg-white shadow-sm border-b border-gray-100 flex items-center justify-between px-4 sm:px-8 z-30 sticky top-0 w-full">
           
           <!-- Left: Logo & Nav -->
           <div class="flex items-center gap-8">
              <!-- Logo -->
              <div class="flex items-center gap-2.5">
                <div class="w-8 h-8 rounded-lg bg-emerald-600 flex items-center justify-center text-white shadow-md shadow-emerald-200">
                   <MapPin class="w-5 h-5" />
                </div>
                <h1 class="text-lg font-bold tracking-tight text-gray-900 hidden sm:block">{{ APP_NAME }}</h1>
              </div>

              <!-- Desktop Navigation -->
              <nav class="hidden md:flex items-center space-x-1">
                 <button
                    v-for="item in studentMenu"
                    :key="item.id"
                    @click="handleNavigate(item.path)"
                    class="px-3 py-2 rounded-md text-sm font-medium transition-all duration-200 flex items-center gap-2 group relative"
                    :class="route.path.startsWith(item.path) 
                       ? 'text-emerald-700 bg-emerald-50' 
                       : 'text-gray-600 hover:bg-gray-50 hover:text-gray-900'"
                 >
                    <component :is="item.icon" :size="16" :class="route.path.startsWith(item.path) ? 'text-emerald-600' : 'text-gray-400 group-hover:text-gray-600'" />
                    {{ item.label }}
                    <!-- Active Indicator Line -->
                    <span v-if="route.path.startsWith(item.path)" class="absolute bottom-0 left-0 w-full h-[2px] bg-emerald-600 rounded-t-full"></span>
                 </button>
              </nav>
           </div>

           <!-- Right: User Profile & Actions -->
           <div class="flex items-center gap-5">
              <div class="text-right hidden sm:block leading-tight">
                  <p class="text-sm font-bold text-gray-800">{{ user.name || 'Student' }}</p>
                  <p class="text-xs text-emerald-600 font-medium bg-emerald-50 px-2 py-0.5 rounded-full inline-block mt-0.5">积分: {{ user.creditScore || 0 }}</p>
              </div>

              <div class="flex items-center gap-3">
                  <img :src="user.avatar || 'https://api.dicebear.com/7.x/avataaars/svg?seed=Student'" class="w-9 h-9 rounded-full border border-gray-200 object-cover shadow-sm bg-white" alt="avatar" />
                  
                  <div class="h-8 w-px bg-gray-200 mx-1"></div>
                  
                  <button @click="handleLogout" class="p-2 text-gray-400 hover:text-red-500 hover:bg-red-50 rounded-lg transition-all" title="退出">
                     <LogOut :size="18" />
                  </button>
              </div>
           </div>
        </header>
        
        <!-- Mobile Navigation (Horizontal Scroll) -->
        <div class="md:hidden bg-white border-b border-gray-100 px-4 py-2 overflow-x-auto flex gap-2 no-scrollbar">
             <button
                v-for="item in studentMenu"
                :key="item.id"
                @click="handleNavigate(item.path)"
                class="px-3 py-1.5 rounded-full text-xs font-medium whitespace-nowrap flex items-center gap-1.5 flex-shrink-0 transition-colors border"
                :class="route.path.startsWith(item.path) 
                  ? 'bg-emerald-600 text-white border-emerald-600 shadow-sm' 
                  : 'text-gray-600 bg-white border-gray-200'"
             >
                <component :is="item.icon" :size="14" />
                {{ item.label }}
             </button>
        </div>

        <!-- MAIN CONTENT -->
        <main class="flex-1 overflow-y-auto bg-gray-50 p-4 sm:p-6 lg:px-8 lg:py-8 scroll-smooth w-full">
           <div class="max-w-7xl mx-auto min-h-full flex flex-col">
              <!-- Breadcrumb Area -->
              <div class="mb-6 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
                 <div>
                    <h2 class="text-2xl font-bold text-gray-900 tracking-tight">{{ activePageLabel }}</h2>
                    <p class="text-sm text-gray-500 mt-1">欢迎回来，开始今天的学习吧</p>
                 </div>
                 <div class="inline-flex items-center px-4 py-2 bg-white rounded-lg border border-gray-200 shadow-sm text-sm text-gray-600">
                    <CalendarDays class="w-4 h-4 mr-2 text-emerald-500"/>
                    {{ currentDate }}
                 </div>
              </div>

              <!-- Router View with fade transition -->
              <div class="flex-1">
                 <router-view v-slot="{ Component }">
                    <transition name="fade" mode="out-in">
                      <component :is="Component" />
                    </transition>
                  </router-view>
              </div>
           </div>
        </main>
    </div>
  </div>
</template>

<style scoped>
/* Custom Scrollbar for Sidebar */
aside ::-webkit-scrollbar {
  width: 4px;
}
aside ::-webkit-scrollbar-track {
  background: transparent;
}
aside ::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.1);
  border-radius: 4px;
}
aside:hover ::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.2);
}

/* Hide scrollbar for mobile nav but allow scroll */
.no-scrollbar::-webkit-scrollbar {
    display: none;
}
.no-scrollbar {
    -ms-overflow-style: none;
    scrollbar-width: none;
}

/* Page Transition */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
""", encoding='utf-8') as f:
    f.write(content)
