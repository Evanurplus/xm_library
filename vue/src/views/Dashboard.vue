<script setup>
import { ref, onMounted } from 'vue';
import api from '@/utils/api';
import { Users, Clock, AlertTriangle, Armchair } from 'lucide-vue-next';
import { CHART_DATA, ADMIN_USER } from '@/utils/constants';

const stats = ref({
  todayReservations: 0,
  todayViolations: 0,
  occupancyRate: 0,
  availableSeats: 0
});

onMounted(async () => {
  try {
    const response = await api.get('/stats/dashboard');
    stats.value = { ...stats.value, ...response.data };
  } catch (e) {
    console.error("Failed to fetch dashboard stats", e);
  }
});

const colorStyles = {
  blue: 'bg-gradient-to-br from-blue-500 to-blue-600 shadow-blue-500/20',
  green: 'bg-gradient-to-br from-emerald-500 to-emerald-600 shadow-emerald-500/20',
  red: 'bg-gradient-to-br from-red-500 to-red-600 shadow-red-500/20',
  purple: 'bg-gradient-to-br from-violet-500 to-violet-600 shadow-violet-500/20',
};

const width = 100;
const height = 100;
const maxVal = Math.max(...CHART_DATA.map(d => d.value));
const points = CHART_DATA.map((d, i) => {
  const x = (i / (CHART_DATA.length - 1)) * width;
  const y = height - (d.value / maxVal) * height * 0.8;
  return `${x},${y}`;
}).join(' ');

const areaPath = `M0,${height} ${points} ${width},${height} Z`;
</script>

<template>
  <div class="space-y-8 animate-fade-in">
    <div class="bg-white rounded-3xl p-8 shadow-sm border border-gray-100 flex items-center justify-center relative overflow-hidden">
      <div class="absolute top-0 right-0 w-64 h-full bg-gradient-to-l from-primary/5 to-transparent skew-x-12 transform translate-x-10"></div>
      <div class="relative z-10">
        <h1 class="text-3xl font-bold text-gray-800 mb-2">
          你好, {{ ADMIN_USER.name }}! 👋
        </h1>
        <p class="text-gray-500">
          今日图书馆动态一览。
        </p>
      </div>
      <div class="hidden md:block text-right relative z-10">
        <p class="text-sm font-semibold text-primary uppercase tracking-wider">当前时间</p>
        <p class="text-3xl font-bold text-gray-800 font-mono">
          {{ new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' }) }}
        </p>
      </div>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
      <div :class="`rounded-2xl p-6 text-white shadow-xl ${colorStyles.blue} relative overflow-hidden group`">
        <div class="absolute top-0 right-0 p-4 opacity-10 transform translate-x-2 -translate-y-2 group-hover:scale-110 transition-transform duration-500">
           <Clock :size="100" />
        </div>
        <div class="relative z-10">
          <div class="flex justify-between items-start mb-4">
            <div class="p-3 bg-white/20 backdrop-blur-sm rounded-xl"><Clock :size="24" /></div>
            <span class="text-xs font-medium bg-white/20 px-2 py-1 rounded-full backdrop-blur-sm">较昨日 +12%</span>
          </div>
          <h3 class="text-3xl font-bold mb-1">{{ stats.todayReservations }}</h3>
          <p class="text-blue-50 font-medium text-sm opacity-90">今日预约总数</p>
        </div>
      </div>

      <div :class="`rounded-2xl p-6 text-white shadow-xl ${colorStyles.purple} relative overflow-hidden group`">
        <div class="absolute top-0 right-0 p-4 opacity-10 transform translate-x-2 -translate-y-2 group-hover:scale-110 transition-transform duration-500">
           <Users :size="100" />
        </div>
        <div class="relative z-10">
          <div class="flex justify-between items-start mb-4">
            <div class="p-3 bg-white/20 backdrop-blur-sm rounded-xl"><Users :size="24" /></div>
            <span class="text-xs font-medium bg-white/20 px-2 py-1 rounded-full backdrop-blur-sm">实时监控</span>
          </div>
          <h3 class="text-3xl font-bold mb-1">{{ stats.occupancyRate }}</h3>
          <p class="text-blue-50 font-medium text-sm opacity-90">当前入馆人数</p>
        </div>
      </div>

      <div :class="`rounded-2xl p-6 text-white shadow-xl ${colorStyles.green} relative overflow-hidden group`">
        <div class="absolute top-0 right-0 p-4 opacity-10 transform translate-x-2 -translate-y-2 group-hover:scale-110 transition-transform duration-500">
           <Armchair :size="100" />
        </div>
        <div class="relative z-10">
          <div class="flex justify-between items-start mb-4">
            <div class="p-3 bg-white/20 backdrop-blur-sm rounded-xl"><Armchair :size="24" /></div>
          </div>
          <h3 class="text-3xl font-bold mb-1">{{ stats.availableSeats }}</h3>
          <p class="text-blue-50 font-medium text-sm opacity-90">空闲座位</p>
        </div>
      </div>

      <div :class="`rounded-2xl p-6 text-white shadow-xl ${colorStyles.red} relative overflow-hidden group`">
        <div class="absolute top-0 right-0 p-4 opacity-10 transform translate-x-2 -translate-y-2 group-hover:scale-110 transition-transform duration-500">
           <AlertTriangle :size="100" />
        </div>
        <div class="relative z-10">
          <div class="flex justify-between items-start mb-4">
            <div class="p-3 bg-white/20 backdrop-blur-sm rounded-xl"><AlertTriangle :size="24" /></div>
            <span class="text-xs font-medium bg-white/20 px-2 py-1 rounded-full backdrop-blur-sm">较平日 -2%</span>
          </div>
          <h3 class="text-3xl font-bold mb-1">{{ stats.todayViolations }}</h3>
          <p class="text-blue-50 font-medium text-sm opacity-90">今日违约人次</p>
        </div>
      </div>
    </div>

    <!-- Charts Section -->
    <div class="grid grid-cols-1 lg:grid-cols-3 gap-8">
      <div class="lg:col-span-2 bg-white p-6 rounded-3xl shadow-sm border border-gray-100">
        <div class="flex justify-between items-center mb-6">
          <h3 class="text-lg font-bold text-gray-800">24小时座位热度趋势</h3>
          <select class="bg-gray-50 border-none text-sm text-gray-600 rounded-lg px-3 py-2 focus:ring-2 focus:ring-primary/20">
            <option>所有区域</option>
            <option>1 楼</option>
            <option>2 楼</option>
            <option>3 楼</option>
          </select>
        </div>
        <div class="h-80 w-full relative">
          <svg viewBox="0 0 100 100" preserveAspectRatio="none" class="w-full h-full overflow-visible">
            <line v-for="i in 5" :key="i" x1="0" :y1="i*20" x2="100" :y2="i*20" stroke="#f0f0f0" stroke-width="0.5" />
            <defs>
              <linearGradient id="gradient" x1="0" x2="0" y1="0" y2="1">
                <stop offset="0%" stop-color="#1e3a8a" stop-opacity="0.3" />
                <stop offset="100%" stop-color="#1e3a8a" stop-opacity="0" />
              </linearGradient>
            </defs>
            <path :d="areaPath" fill="url(#gradient)" stroke="#1e3a8a" stroke-width="0.5" />
          </svg>
          <div class="flex justify-between text-xs text-gray-400 mt-2">
             <span>08:00</span>
             <span>12:00</span>
             <span>16:00</span>
             <span>20:00</span>
          </div>
        </div>
      </div>

      <div class="bg-white p-6 rounded-3xl shadow-sm border border-gray-100">
        <h3 class="text-lg font-bold text-gray-800 mb-6">热门区域</h3>
        <div class="space-y-6">
          <div v-for="(zone, idx) in [
            { name: '社会科学阅览室 (1F)', val: 92 },
            { name: '文学艺术阅览室 (2F)', val: 78 },
            { name: '自然科学阅览室 (3F)', val: 64 },
            { name: '静修自习区 (2F)', val: 45 },
          ]" :key="idx">
            <div class="flex justify-between text-sm mb-2">
              <span class="font-medium text-gray-700">{{ zone.name }}</span>
              <span :class="['font-bold', zone.val > 90 ? 'text-red-500' : 'text-primary']">{{ zone.val }}%</span>
            </div>
            <div class="h-2.5 w-full bg-gray-100 rounded-full overflow-hidden">
              <div 
                :class="['h-full rounded-full transition-all duration-1000', 
                  zone.val > 90 ? 'bg-red-500' : zone.val > 70 ? 'bg-primary' : 'bg-secondary'
                ]" 
                :style="{ width: zone.val + '%' }"
              ></div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
