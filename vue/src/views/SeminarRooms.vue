<script setup>
import { ref, onMounted } from 'vue';
import api from '@/utils/api';
import { SeatStatus } from '../types.ts';
import { Users, Monitor, Wifi, Clock, ArrowRight, X, Loader2 } from 'lucide-vue-next';

const emit = defineEmits(['reserve']);

const rooms = ref([]);
const isLoading = ref(true);
const selectedRoom = ref(null);
const bookingTime = ref('14:00');
const duration = ref('2');
const isProcessing = ref(false);

const loadRooms = async () => {
    isLoading.value = true;
    try {
        // Reuse zones API, filter type === 'room'
        const res = await api.get('/resources/zones');
        const allSeats = res.data.flatMap(z => (z.seats || []).map(s => ({ ...s, zoneName: z.name })));
        rooms.value = allSeats.filter(s => (s.type || '').toLowerCase() === 'room');
    } catch (err) {
        console.error('Failed to load rooms', err);
        rooms.value = [];
    } finally {
        isLoading.value = false;
    }
};

onMounted(() => {
    loadRooms();
});

const formatLocalForApi = (d) => {
    const pad = (n) => n.toString().padStart(2, '0');
    return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`;
};

const handleConfirmBooking = async () => {
    if (!selectedRoom.value) return;
    const userStr = localStorage.getItem('user');
    const user = userStr ? JSON.parse(userStr) : null;
    if (!user?.id) {
        alert('请先登录');
        return;
    }

    const [hh, mm] = bookingTime.value.split(':').map(Number);
    const start = new Date();
    start.setHours(hh, mm, 0, 0);
    const end = new Date(start.getTime() + parseInt(duration.value) * 60 * 60 * 1000);

    isProcessing.value = true;
    try {
        await api.post('/reservations', {
            userId: user.id,
            seatId: selectedRoom.value.id,
            startTime: formatLocalForApi(start),
            endTime: formatLocalForApi(end)
        });
        alert('预约成功，等待审核');
        // Update local state to reflect reservation
        rooms.value = rooms.value.map(r => r.id === selectedRoom.value.id ? { ...r, status: SeatStatus.RESERVED } : r);
        selectedRoom.value = null;
        emit('reserve');
    } catch (error) {
        const raw = error.response?.data;
        const msg = raw?.message || (typeof raw === 'string' ? raw : JSON.stringify(raw)) || error.message || '未知错误';
        alert('预约失败: ' + msg);
    } finally {
        isProcessing.value = false;
    }
};
</script>

<template>
  <div class="space-y-6 animate-fade-in relative">
      <div class="flex justify-between items-end mb-4">
          <div>
              <h1 class="text-2xl font-bold text-gray-800">研讨间预约</h1>
              <p class="text-gray-500 mt-1">
                  提供安静、私密的团队协作空间。请至少提前 2 小时预约。
              </p>
          </div>
          <div class="flex gap-2">
              <select class="bg-white border border-gray-200 rounded-xl px-4 py-2 text-sm text-gray-700 outline-none focus:ring-2 focus:ring-primary/20">
                  <option>今天 (11月22日)</option>
                  <option>明天 (11月23日)</option>
                  <option>后天 (11月24日)</option>
              </select>
          </div>
      </div>

      <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-2 xl:grid-cols-2 gap-8">
             <div v-if="isLoading" class="col-span-full flex justify-center py-12 text-gray-500 text-sm">
                 <Loader2 class="animate-spin mr-2" /> 加载中...
             </div>
             <div v-else-if="rooms.length === 0" class="col-span-full text-center text-gray-400 py-12">
                 暂无研讨间数据
             </div>
             <div v-else v-for="room in rooms" :key="room.id" class="bg-white rounded-3xl overflow-hidden border border-gray-100 shadow-sm hover:shadow-xl transition-all duration-300 group flex flex-col sm:flex-row h-full sm:h-64">
              <div class="w-full sm:w-2/5 h-48 sm:h-full relative overflow-hidden">
                  <img 
                      :src="room.image" 
                      :alt="room.name" 
                      class="w-full h-full object-cover transform group-hover:scale-110 transition-transform duration-700"
                  />
                  <div class="absolute inset-0 bg-gradient-to-t from-black/60 to-transparent sm:bg-gradient-to-r"></div>
                  <div class="absolute top-4 left-4">
                       <span :class="[
                          'px-3 py-1 rounded-full text-xs font-bold backdrop-blur-md',
                          room.status === SeatStatus.AVAILABLE ? 'bg-emerald-500/80 text-white' : 
                          room.status === SeatStatus.OCCUPIED ? 'bg-red-500/80 text-white' : 'bg-amber-500/80 text-white'
                       ]">
                           {{ room.status === SeatStatus.AVAILABLE ? '空闲中' : 
                            room.status === SeatStatus.OCCUPIED ? '使用中' : '已预约' }}
                       </span>
                  </div>
              </div>

              <div class="flex-1 p-6 flex flex-col justify-between">
                  <div>
                      <div class="flex justify-between items-start">
                          <h3 class="text-xl font-bold text-gray-800 mb-2">{{ room.name }}</h3>
                      </div>
                      
                      <div class="flex items-center gap-4 text-sm text-gray-500 mb-4">
                          <div class="flex items-center gap-1.5">
                              <Users :size="16" class="text-primary" />
                              <span>{{ room.capacity }} 人</span>
                          </div>
                          <div v-if="room.status !== SeatStatus.AVAILABLE" class="flex items-center gap-1.5 text-amber-600">
                              <Clock :size="16" />
                              <span>预计 {{ room.nextAvailable }} 释放</span>
                          </div>
                      </div>

                      <div class="flex flex-wrap gap-2 mb-4">
                          <span v-for="(fac, idx) in room.facilities" :key="idx" class="px-2.5 py-1 rounded-lg bg-gray-50 text-xs text-gray-600 border border-gray-100 flex items-center gap-1">
                              <Monitor v-if="fac.includes('显示') || fac.includes('投影')" :size="10" />
                              <Wifi v-else-if="fac.includes('网')" :size="10" />
                              <div v-else class="w-1.5 h-1.5 rounded-full bg-gray-400" />
                              {{ fac }}
                          </span>
                      </div>
                  </div>

                  <div class="mt-2 pt-4 border-t border-gray-50 flex items-center justify-between">
                       <div class="text-xs text-gray-400">
                           需 3 人以上同时签到
                       </div>
                       <button 
                          @click="selectedRoom = room"
                          :disabled="room.status !== SeatStatus.AVAILABLE"
                          :class="[
                              'px-5 py-2.5 rounded-xl font-bold text-sm flex items-center gap-2 transition-all',
                              room.status === SeatStatus.AVAILABLE 
                                  ? 'bg-primary text-white hover:bg-blue-800 shadow-lg shadow-primary/20 hover:gap-3' 
                                  : 'bg-gray-100 text-gray-400 cursor-not-allowed'
                          ]"
                       >
                           {{ room.status === SeatStatus.AVAILABLE ? '立即预约' : '不可用' }}
                           <ArrowRight v-if="room.status === SeatStatus.AVAILABLE" :size="16" />
                       </button>
                  </div>
              </div>
          </div>
      </div>

      <div v-if="selectedRoom" class="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/40 backdrop-blur-sm animate-in fade-in duration-200">
          <div class="bg-white rounded-3xl shadow-2xl w-full max-w-md overflow-hidden animate-in zoom-in-95 duration-200">
              <div class="p-6 border-b border-gray-100 flex justify-between items-center bg-gray-50">
                  <h3 class="font-bold text-lg text-gray-800">预约 {{ selectedRoom.name }}</h3>
                  <button @click="selectedRoom = null" class="text-gray-400 hover:text-gray-600">
                      <X :size="20" />
                  </button>
              </div>
              <div class="p-6 space-y-4">
                   <div>
                      <label class="block text-sm font-medium text-gray-700 mb-2">预约日期</label>
                      <input type="text" value="2026-02-16 (今天)" disabled class="w-full bg-gray-100 border-none rounded-xl px-4 py-2.5 text-gray-500" />
                   </div>
                   <div class="grid grid-cols-2 gap-4">
                       <div>
                          <label class="block text-sm font-medium text-gray-700 mb-2">开始时间</label>
                          <select 
                              v-model="bookingTime"
                              class="w-full bg-gray-50 border border-gray-200 rounded-xl px-4 py-2.5 focus:ring-2 focus:ring-primary/20 outline-none"
                          >
                              <option value="08:00">08:00</option>
                              <option value="10:00">10:00</option>
                              <option value="14:00">14:00</option>
                              <option value="16:00">16:00</option>
                          </select>
                       </div>
                       <div>
                          <label class="block text-sm font-medium text-gray-700 mb-2">使用时长</label>
                          <select 
                              v-model="duration"
                              class="w-full bg-gray-50 border border-gray-200 rounded-xl px-4 py-2.5 focus:ring-2 focus:ring-primary/20 outline-none"
                          >
                              <option value="1">1 小时</option>
                              <option value="2">2 小时</option>
                              <option value="3">3 小时</option>
                              <option value="4">4 小时</option>
                          </select>
                       </div>
                   </div>
                   <div class="bg-blue-50 p-4 rounded-xl border border-blue-100 text-xs text-blue-700 leading-relaxed">
                      <p class="font-bold mb-1">注意事项：</p>
                      研讨间至少需 3 人同时签到才能激活使用。预约成功后请在开始时间前 15 分钟内完成签到，否则将计入违约。
                   </div>
              </div>
              <div class="p-6 pt-2 flex gap-3">
                  <button 
                      @click="selectedRoom = null"
                      class="flex-1 py-3 rounded-xl border border-gray-200 text-gray-600 font-medium hover:bg-gray-50"
                  >
                      取消
                  </button>
                  <button 
                      @click="handleConfirmBooking"
                      :disabled="isProcessing"
                      class="flex-1 py-3 rounded-xl bg-primary text-white font-bold hover:bg-blue-800 shadow-lg shadow-primary/20 flex items-center justify-center gap-2"
                  >
                      <Loader2 v-if="isProcessing" class="animate-spin" :size="20" />
                      <span v-else>确认提交</span>
                  </button>
              </div>
          </div>
      </div>
  </div>
</template>
