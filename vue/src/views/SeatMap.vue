<script setup>
import { ref, computed, onMounted } from 'vue';
import api from '@/utils/api';
// Status mapping used by UI and backend
const SeatStatus = {
  AVAILABLE: 'AVAILABLE',
  OCCUPIED: 'OCCUPIED',
  RESERVED: 'RESERVED', // your reservation
  MAINTENANCE: 'MAINTENANCE'
};

import { Zap, Filter, Loader2 } from 'lucide-vue-next';

const props = defineProps(['user']);
const emit = defineEmits(['reserve']);

const zones = ref([]);
const selectedZoneId = ref(null);
const selectedSeat = ref(null);
const isReserving = ref(false);
const isLoading = ref(true);
const startTimeInput = ref('');
const durationHours = ref('2');

const toLocalInputValue = (d) => {
  const pad = (n) => n.toString().padStart(2, '0');
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}`;
};

const formatLocalForApi = (d) => {
  const pad = (n) => n.toString().padStart(2, '0');
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`;
};

const currentZone = computed(() => zones.value.find(z => z.id === selectedZoneId.value));




const gridStyle = computed(() => {
    if (!currentZone.value || !currentZone.value.seats || currentZone.value.seats.length === 0) {
        return { 
            display: 'grid',
            gridTemplateColumns: 'repeat(1, minmax(40px, 1fr))' 
        };
    }
    const maxCol = Math.max(1, ...currentZone.value.seats.map(s => s.col || 0));
    return {
        display: 'grid',
        gridTemplateColumns: `repeat(${maxCol}, minmax(40px, 1fr))`
    };
});

onMounted(async () => {
  try {
    const userStr = localStorage.getItem('user');
    const user = userStr ? JSON.parse(userStr) : null;
    const response = await api.get('/resources/zones', {
      params: { userId: user?.id }
    }); 
    
    zones.value = response.data.map(zone => ({
        ...zone,
        seats: (zone.seats || []).map(seat => ({
            ...seat,
            col: seat.x,
            row: seat.y,
            status: seat.status === 'VIOLATION' ? SeatStatus.MAINTENANCE : seat.status 
        }))
    }));
    

    if (zones.value.length > 0) {
      selectedZoneId.value = zones.value[0].id;
    }
  } catch (error) {
    console.error('Failed to fetch zones:', error);
    // Remove hardcoded fallback data to ensure we rely on database
    zones.value = [];
  } finally {
    isLoading.value = false;
  }
});

const handleSeatClick = (seat) => {
    if (seat.status !== 'AVAILABLE' && seat.status !== SeatStatus.AVAILABLE) return;
  // default start time: 下一整点
  const now = new Date();
  const nextHour = new Date(now.getTime());
  nextHour.setMinutes(0, 0, 0);
  if (now.getMinutes() > 0) {
    nextHour.setHours(nextHour.getHours() + 1);
  }
  startTimeInput.value = toLocalInputValue(nextHour);
  durationHours.value = '2';
  selectedSeat.value = seat;
};

const confirmReservation = async () => {
    if (!selectedSeat.value) return;
    isReserving.value = true;
    
    const userStr = localStorage.getItem('user');
    const user = userStr ? JSON.parse(userStr) : null;
    
    if (!user || !user.id) {
        alert('请先登录');
        isReserving.value = false;
        return;
    }

    try {
      if (!startTimeInput.value) {
        alert('请选择开始时间');
        return;
      }

      const start = new Date(startTimeInput.value);
      if (isNaN(start.getTime())) {
        alert('开始时间格式不正确');
        return;
      }
      const hours = parseInt(durationHours.value || '0', 10);
      if (!hours || hours <= 0) {
        alert('请选择使用时长');
        return;
      }

      const end = new Date(start.getTime() + hours * 60 * 60 * 1000);

      await api.post('/reservations', {
        userId: user.id,
        seatId: selectedSeat.value.id,
        startTime: formatLocalForApi(start),
        endTime: formatLocalForApi(end)
      });
        
        alert('预约成功');
        selectedSeat.value.status = SeatStatus.RESERVED;
        selectedSeat.value = null;
    } catch (error) {
        console.error(error);
        const raw = error.response?.data;
        const msg = raw?.message || (typeof raw === 'string' ? raw : JSON.stringify(raw)) || error.message || '未知错误';
        alert('预约失败: ' + msg);
    } finally {
        isReserving.value = false;
    }
};
</script>

<template>
  <div class='h-full flex gap-6 animate-fade-in relative'>
    <!-- Zone Selector Sidebar -->
    <div class='w-72 bg-white rounded-3xl shadow-sm border border-gray-100 flex flex-col overflow-hidden flex-shrink-0'>
      <div class='p-6 border-b border-gray-100'>
        <h3 class='font-bold text-gray-800 text-lg flex items-center gap-2'>
           <Filter :size='18' class='text-primary' />
           阅览室列表
        </h3>
      </div>
      
      <div class='p-4 overflow-y-auto flex-1'>
        <div v-if='isLoading' class='flex justify-center p-8'>
           <Loader2 class='animate-spin text-primary' />
        </div>
        <div v-else class='space-y-3'>
          <button
            v-for='zone in zones'
            :key='zone.id'
            @click='selectedZoneId = zone.id'
            :class='[
              "w-full text-left px-4 py-3 rounded-xl transition-all border-2 group relative",
              selectedZoneId === zone.id 
                ? "border-primary bg-blue-50/50 shadow-sm" 
                : "border-transparent hover:bg-gray-50"
            ]'
          >
            <div class='flex justify-between items-center mb-1'>
              <span :class='["font-bold", selectedZoneId === zone.id ? "text-primary" : "text-gray-700"]'>
                {{ zone.name }}
              </span>
              <div v-if='selectedZoneId === zone.id' class='w-2 h-2 rounded-full bg-primary' />
            </div>
            <div class='flex justify-between text-xs text-gray-500'>
              <span>{{ zone.floor }} 楼</span>
              <span>{{ zone.seats ? zone.seats.filter(s => s.status === SeatStatus.AVAILABLE).length : 0 }} 个空位</span>
            </div>
          </button>
        </div>

        <div class='mt-6 pt-6 border-t border-gray-100 space-y-3'>
           <h4 class='text-xs font-semibold text-gray-400 uppercase tracking-wider mb-2'>图例</h4>
           <div class='grid grid-cols-2 gap-3 text-xs text-gray-600'>
             <div class='flex items-center gap-2'>
               <div class='w-3 h-3 rounded-full bg-emerald-400'></div> 可预约
             </div>
             <div class='flex items-center gap-2'>
               <div class='w-3 h-3 rounded-full bg-red-400'></div> 已占用
             </div>
             <div class='flex items-center gap-2'>
               <div class='w-3 h-3 rounded-full bg-amber-400'></div> 您的预约
             </div>
             <div class='flex items-center gap-2'>
               <div class='w-3 h-3 rounded-full bg-gray-300'></div> 维修中
             </div>
           </div>
        </div>
      </div>
    </div>

    <!-- Main Map Area -->
    <div class='flex-1 flex flex-col gap-6'>
      <div class='bg-white rounded-3xl shadow-sm border border-gray-100 flex-1 relative overflow-hidden flex flex-col'>
        <div class='p-6 border-b border-gray-100 flex justify-between items-center bg-white/80 backdrop-blur z-10'>
           <h2 class='text-xl font-bold text-gray-800'>{{ currentZone?.name }}</h2>
           <div class='flex gap-4'>
              <span class='px-3 py-1 rounded-full bg-gray-100 text-xs font-medium text-gray-600 flex items-center gap-1'>
                <Zap :size='12' /> 快速预约模式
              </span>
           </div>
        </div>
        
        <div class='flex-1 overflow-auto p-10 bg-gray-50/50 flex items-center justify-center'>
          <div 
            v-if='currentZone'
            class='transition-all duration-300 gap-4'
            :style='gridStyle'
          >
             <button
               v-for='seat in currentZone.seats'
               :key='seat.id'
               @click='handleSeatClick(seat)'
               :disabled='seat.status !== SeatStatus.AVAILABLE'
               :class='[
                  "w-10 h-10 rounded-lg flex items-center justify-center text-xs font-medium transition-all shadow-sm",
                  seat.status === SeatStatus.AVAILABLE ? "bg-emerald-100 text-emerald-700 hover:bg-emerald-500 hover:text-white hover:scale-110 hover:shadow-lg cursor-pointer" : "",
                  seat.status === SeatStatus.OCCUPIED ? "bg-red-100 text-red-300 cursor-not-allowed" : "",
                  seat.status === SeatStatus.RESERVED ? "bg-amber-100 text-amber-600 cursor-not-allowed" : "",
                  selectedSeat?.id === seat.id ? "ring-4 ring-primary/30 z-10 scale-110 !bg-primary !text-white" : ""
               ]'
               :style='{ gridColumn: seat.col, gridRow: seat.row }'
             >
                {{ seat.label }}
             </button>
             <div v-if='!currentZone.seats || currentZone.seats.length === 0' class='col-span-full text-center text-gray-400 py-10'>
                当前区域暂无座位数据
             </div>
          </div>
          <div v-else class='text-gray-400'>请选择一个阅览室查看座位分布</div>
        </div>
      </div>
    </div>
    
    <!-- Reservation Modal/Overlay (Simplified) -->
    <div v-if='selectedSeat' class='absolute bottom-6 right-6 p-6 bg-white rounded-2xl shadow-2xl border border-gray-100 w-80 animate-slide-up z-20'>
       <h3 class='font-bold text-lg mb-1'>确认预约</h3>
       <p class='text-sm text-gray-500 mb-4'>您选择了 <span class='text-primary font-bold'>{{ selectedSeat.label }}</span> 号座位</p>

       <div class='space-y-3 mb-4'>
         <div>
           <label class='block text-xs text-gray-500 mb-1'>开始时间</label>
           <input type='datetime-local' v-model='startTimeInput' class='w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-primary/30'>
         </div>
         <div>
           <label class='block text-xs text-gray-500 mb-1'>使用时长</label>
           <select v-model='durationHours' class='w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-primary/30'>
             <option value='1'>1 小时</option>
             <option value='2'>2 小时</option>
             <option value='3'>3 小时</option>
             <option value='4'>4 小时</option>
           </select>
         </div>
       </div>
       
       <div class='flex gap-3'>
          <button @click='selectedSeat = null' class='flex-1 py-2 rounded-xl bg-gray-100 text-gray-600 text-sm font-medium hover:bg-gray-200'>取消</button>
          <button @click='confirmReservation' :disabled='isReserving' class='flex-1 py-2 rounded-xl bg-primary text-white text-sm font-medium hover:bg-blue-700 disabled:opacity-50'>
             {{ isReserving ? '预约中...' : '确认预约' }}
          </button>
       </div>
    </div>
  </div>
</template>
