<script setup>
import { ref, onMounted, computed } from 'vue';
import { ShieldCheck, HelpCircle } from 'lucide-vue-next';
import api from '../utils/api';

const props = defineProps(['user']); // Receive user from App.vue
const logs = ref([]);

const score = computed(() => props.user?.creditScore || 100);

const colorClass = computed(() => {
    if (score.value < 60) return 'text-red-500';
    if (score.value < 80) return 'text-yellow-500';
    return 'text-green-500';
});

const strokeColor = computed(() => {
    if (score.value < 60) return '#ef4444';
    if (score.value < 80) return '#f59e0b';
    return '#10b981';
});

const statusText = computed(() => {
    if (score.value < 60) return '需注意';
    if (score.value < 80) return '良好';
    return '极好';
});

const radius = 80;
const circumference = 2 * Math.PI * radius;
const offset = computed(() => circumference - (score.value / 100) * circumference);

onMounted(async () => {
    if (props.user?.id) {
        try {
            const response = await api.get('/credit/logs', { params: { userId: props.user.id } });
            logs.value = response.data;
        } catch (e) {
            console.error("Failed to fetch credit logs", e);
        }
    }
});
</script>

<template>
  <div class="space-y-8 animate-fade-in">
      <h1 class="text-2xl font-bold text-gray-800">信用积分中心</h1>

      <div class="grid grid-cols-1 md:grid-cols-3 gap-8">
          <div class="bg-white rounded-3xl p-8 shadow-sm border border-gray-100 flex flex-col items-center justify-center relative overflow-hidden">
              <div class="relative w-48 h-48 mb-4">
                  <svg class="w-full h-full transform -rotate-90">
                      <circle cx="96" cy="96" :r="radius" stroke="#f3f4f6" stroke-width="12" fill="transparent" />
                      <circle cx="96" cy="96" :r="radius" :stroke="strokeColor" stroke-width="12" fill="transparent"
                          :stroke-dasharray="circumference" :stroke-dashoffset="offset" stroke-linecap="round"
                          class="transition-all duration-1000 ease-out"
                      />
                  </svg>
                  <div class="absolute inset-0 flex flex-col items-center justify-center">
                      <span :class="['text-5xl font-bold', colorClass]">{{ score }}</span>
                      <span class="text-gray-400 text-sm mt-1">当前积分</span>
                  </div>
              </div>
              <div :class="['px-4 py-1.5 rounded-full bg-gray-100 text-sm font-bold', colorClass]">
                  {{ statusText }}
              </div>
              <p class="text-center text-gray-500 text-sm mt-6 px-4">
                  您的信用状况良好，享有优先预约权。继续保持！
              </p>
          </div>

          <div class="md:col-span-2 flex flex-col gap-6">
              <div class="bg-gradient-to-br from-gray-800 to-gray-900 rounded-3xl p-8 text-white shadow-lg">
                  <div class="flex items-center gap-3 mb-6">
                      <ShieldCheck :size="28" class="text-yellow-400" />
                      <h2 class="text-xl font-bold">积分规则说明</h2>
                  </div>
                  <div class="grid grid-cols-1 sm:grid-cols-2 gap-4 text-sm text-gray-300">
                      <div class="flex items-start gap-3">
                          <div class="w-6 h-6 rounded-full bg-green-500/20 text-green-400 flex items-center justify-center shrink-0 font-bold">+1</div>
                          <p>每次按时履约并签到退座，积分 +1。</p>
                      </div>
                      <div class="flex items-start gap-3">
                          <div class="w-6 h-6 rounded-full bg-green-500/20 text-green-400 flex items-center justify-center shrink-0 font-bold">+2</div>
                          <p>举报违规占座行为并核实，积分 +2。</p>
                      </div>
                      <div class="flex items-start gap-3">
                          <div class="w-6 h-6 rounded-full bg-red-500/20 text-red-400 flex items-center justify-center shrink-0 font-bold">-5</div>
                          <p>预约后未签到且未取消（违约），积分 -5。</p>
                      </div>
                      <div class="flex items-start gap-3">
                          <div class="w-6 h-6 rounded-full bg-red-500/20 text-red-400 flex items-center justify-center shrink-0 font-bold">-10</div>
                          <p>严重扰乱图书馆秩序，积分 -10 并封号7天。</p>
                      </div>
                  </div>
                  <div class="mt-6 pt-6 border-t border-gray-700 flex items-center gap-2 text-xs text-gray-400">
                      <HelpCircle :size="14" /> 积分低于 60 分将暂停预约权限 7 天。
                  </div>
              </div>

              <div class="bg-white rounded-3xl p-6 shadow-sm border border-gray-100 flex-1">
                   <h3 class="font-bold text-gray-800 mb-4">积分变动记录</h3>
                   <div class="space-y-4">
                       <div v-if="logs.length === 0" class="text-center text-gray-400 py-10">暂无记录</div>
                       <div v-for="log in logs" :key="log.id" class="flex justify-between items-center py-2 border-b border-gray-50 last:border-0">
                           <div>
                               <p class="font-medium text-gray-800">{{ log.action }}</p>
                               <p class="text-xs text-gray-400">{{ log.date }}</p>
                           </div>
                           <div :class="['font-bold', log.change.startsWith('+') ? 'text-green-500' : 'text-red-500']">
                               {{ log.change }}
                           </div>
                       </div>
                   </div>
              </div>
          </div>
      </div>
  </div>
</template>
