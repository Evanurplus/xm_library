<script setup>
import { ref, computed, onMounted } from 'vue';
import api from '@/utils/api';
import { Zap, Filter, Loader2, AlertTriangle, CheckCircle } from 'lucide-vue-next';

// Constants
const SeatStatus = {
    AVAILABLE: 'AVAILABLE',
    OCCUPIED: 'OCCUPIED',
    RESERVED: 'RESERVED',
    MAINTENANCE: 'MAINTENANCE', 
    VIOLATION: 'VIOLATION'
};

const props = defineProps(['user']);
const emit = defineEmits(['reserve']);

const zones = ref([]);
const selectedZoneId = ref(null);
const selectedSeat = ref(null);
const isReserving = ref(false);
const isLoading = ref(true);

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
        gridTemplateColumns: `repeat(${maxCol}, minmax(40px, 1fr))` // Dynamic columns
    };
});

// Fetch Data
const fetchZones = async () => {
    isLoading.value = true;
    try {
        const response = await api.get('/resources/zones'); 
        zones.value = response.data.map(zone => ({
            ...zone,
            seats: (zone.seats || []).map(seat => ({
                ...seat,
                col: seat.x,
                row: seat.y,
                // Map backend 0 to MAINTENANCE
                status: (seat.status === 'VIOLATION' || seat.status === 'MAINTENANCE') ? SeatStatus.MAINTENANCE : (seat.status === 'OCCUPIED' ? SeatStatus.OCCUPIED : SeatStatus.AVAILABLE)
            }))
        }));

        if (zones.value.length > 0 && !selectedZoneId.value) {
            selectedZoneId.value = zones.value[0].id; // Default to first zone
        }
    } catch (error) {
        console.error('Failed to fetch zones:', error);
        alert('无法加载座位数据，请稍后重试');
    } finally {
        isLoading.value = false;
    }
};

onMounted(() => {
    fetchZones();
});

const handleSeatClick = (seat) => {
    selectedSeat.value = seat;
};

const updateSeatStatus = async (newStatus) => {
    if (!selectedSeat.value) return;
    isReserving.value = true;

    try {
        // Backend logic maps 'MAINTENANCE' -> 0, 'AVAILABLE' -> 1
        await api.put(`/resources/seats/${selectedSeat.value.id}/status`, { status: newStatus });
        
        // Optimistic update
        const seatId = selectedSeat.value.id;
        
        // Update local state
        zones.value.forEach(zone => {
            const s = zone.seats.find(s => s.id === seatId);
            if (s) {
                s.status = newStatus;
            }
        });

        alert(`座位状态已更新`);
        selectedSeat.value = null;

    } catch (error) {
        console.error('Update failed:', error);
        alert('更新状态失败');
    } finally {
        isReserving.value = false;
    }
};

const getStatusColor = (status) => {
    switch (status) {
        case SeatStatus.AVAILABLE: return 'bg-emerald-100 border-emerald-300 hover:bg-emerald-200 text-emerald-700'; // Green
        case SeatStatus.OCCUPIED: return 'bg-red-100 border-red-300 text-red-700 cursor-not-allowed'; // Red
        case SeatStatus.RESERVED: return 'bg-amber-100 border-amber-300 text-amber-700 cursor-not-allowed'; // Yellow
        case SeatStatus.MAINTENANCE: return 'bg-gray-200 border-gray-400 text-gray-500 hover:bg-gray-300'; // Gray
        default: return 'bg-gray-50 border-gray-200 text-gray-400';
    }
};

</script>

<template>
<div class="h-full flex flex-col space-y-6">
    <!-- Header -->
    <div class="flex items-center justify-between">
        <div>
            <h2 class="text-2xl font-bold text-gray-800">座位维护管理</h2>
            <p class="text-gray-500 mt-1">点击座位将其标记为"维护中"或"可用"</p>
        </div>
        
        <!-- Zone Selector -->
        <div class="flex bg-white rounded-lg p-1 shadow-sm border border-gray-200">
            <button
                v-for="zone in zones"
                :key="zone.id"
                @click="selectedZoneId = zone.id"
                class="px-4 py-2 rounded-md text-sm font-medium transition-all"
                :class="selectedZoneId === zone.id ? 'bg-emerald-500 text-white shadow-sm' : 'text-gray-600 hover:bg-gray-50'"
            >
                {{ zone.name }}
            </button>
        </div>
    </div>

    <!-- Main Content Area -->
    <div class="flex-1 bg-white rounded-2xl shadow-sm border border-gray-100 p-6 relative overflow-hidden flex flex-col">
        
        <!-- Loading State -->
        <div v-if="isLoading" class="absolute inset-0 bg-white/80 z-10 flex items-center justify-center">
            <Loader2 class="animate-spin text-emerald-500" :size="40" />
        </div>

        <!-- Scrollable Grid Container -->
        <div class="flex-1 overflow-auto flex items-center justify-center bg-gray-50/50 rounded-xl border border-dashed border-gray-200 p-8">
            <div v-if="currentZone" class="relative bg-white shadow-xl rounded-2xl p-8 border border-gray-100" style="min-width: 600px;">
                
                <!-- Screen/Front Indicator -->
                <div class="w-full flex justify-center mb-8">
                    <div class="w-2/3 h-2 bg-gray-200 rounded-full dark:bg-gray-700 relative overflow-hidden">
                        <div class="absolute inset-0 bg-gradient-to-r from-transparent via-gray-300 to-transparent opacity-50"></div>
                    </div>
                </div>

                <!-- Seat Grid -->
                <div :style="gridStyle" class="gap-3 justify-items-center">
                    <button
                        v-for="seat in currentZone.seats" 
                        :key="seat.id"
                        @click="handleSeatClick(seat)"
                        class="w-10 h-10 rounded-lg flex items-center justify-center text-xs font-bold transition-all duration-200 border-2 relative group"
                        :class="[
                            getStatusColor(seat.status),
                            selectedSeat?.id === seat.id ? 'ring-2 ring-blue-500 ring-offset-2 scale-110 z-10' : ''
                        ]"
                        :style="{ gridColumn: seat.x, gridRow: seat.y }"
                    >
                        {{ seat.label }}
                        
                        <!-- Tooltip -->
                        <div class="absolute bottom-full mb-2 bg-slate-800 text-white text-xs py-1 px-2 rounded opacity-0 group-hover:opacity-100 transition-opacity whitespace-nowrap pointer-events-none z-20">
                           {{ seat.label }} ({{ seat.status === 'MAINTENANCE' ? '维护中' : (seat.status === 'AVAILABLE' ? '可用' : '占用') }})
                        </div>
                    </button>
                </div>
            </div>
            
            <div v-else class="text-center text-gray-400 py-12">
                请选择一个区域查看座位
            </div>
        </div>
        
        <!-- Legend -->
        <div class="mt-6 flex items-center justify-center gap-6 text-sm bg-gray-50 px-6 py-3 rounded-xl border border-gray-200 w-fit mx-auto">
             <div class="flex items-center gap-2">
                 <div class="w-4 h-4 rounded bg-emerald-100 border border-emerald-300"></div>
                 <span class="text-gray-600">正常可用</span>
             </div>
             <div class="flex items-center gap-2">
                 <div class="w-4 h-4 rounded bg-gray-200 border border-gray-400"></div>
                 <span class="text-gray-600">维护/停用</span>
             </div>
             <div class="flex items-center gap-2">
                 <div class="w-4 h-4 rounded bg-red-100 border border-red-300"></div>
                 <span class="text-gray-600">已预订</span>
             </div>
        </div>
    </div>

    <!-- Action Modal -->
    <div v-if="selectedSeat" class="fixed inset-0 bg-black/50 z-50 flex items-center justify-center backdrop-blur-sm" @click.self="selectedSeat = null">
        <div class="bg-white rounded-2xl shadow-2xl p-8 w-96 transform transition-all scale-100 opacity-100">
            <h3 class="text-xl font-bold text-gray-900 mb-2">管理座位: {{ selectedSeat.label }}</h3>
            <p class="text-gray-500 mb-6 flex items-center gap-2">
                当前状态: 
                <span class="font-bold px-2 py-0.5 rounded text-xs" :class="getStatusColor(selectedSeat.status)">
                    {{ selectedSeat.status }}
                </span>
            </p>
            
            <div class="space-y-3">
                <button 
                    @click="updateSeatStatus('AVAILABLE')"
                    class="w-full py-3 px-4 rounded-xl flex items-center justify-between border-2 transition-all group hover:border-emerald-500 hover:bg-emerald-50"
                    :class="selectedSeat.status === 'AVAILABLE' ? 'border-emerald-500 bg-emerald-50' : 'border-gray-200'"
                >
                    <span class="font-bold text-gray-700 group-hover:text-emerald-700">设为可用 (Available)</span>
                    <CheckCircle :size="18" class="text-emerald-500" />
                </button>

                <button 
                    @click="updateSeatStatus('MAINTENANCE')"
                    class="w-full py-3 px-4 rounded-xl flex items-center justify-between border-2 transition-all group hover:border-orange-500 hover:bg-orange-50"
                    :class="selectedSeat.status === 'MAINTENANCE' ? 'border-orange-500 bg-orange-50' : 'border-gray-200'"
                >
                    <span class="font-bold text-gray-700 group-hover:text-orange-700">设为维护 (Maintenance)</span>
                    <AlertTriangle :size="18" class="text-orange-500" />
                </button>
            </div>

            <button @click="selectedSeat = null" class="mt-6 w-full py-2 text-gray-500 hover:text-gray-800 font-medium">
                取消
            </button>
        </div>
    </div>
</div>
</template>

<style scoped>
/* No extra styles needed with Tailwind */
</style>
