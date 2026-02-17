<script setup>
import { ref, onMounted } from 'vue';
import { CheckCircle2, XCircle, Clock } from 'lucide-vue-next';
import api from '../utils/api';

const pendingReservations = ref([]);
const isLoading = ref(true);

const fetchPending = async () => {
  isLoading.value = true;
  try {
    const response = await api.get('/reservations/pending');
    pendingReservations.value = response.data;
  } catch (error) {
    console.error("Failed to fetch pending reservations", error);
  } finally {
    isLoading.value = false;
  }
};

const handleApprove = async (id) => {
    try {
        await api.post(`/reservations/${id}/approve`);
        alert('已审核通过');
        fetchPending();
    } catch (error) {
        alert('操作失败: ' + (error.response?.data?.message || error.message));
    }
};

const handleReject = async (id) => {
    if (confirm('确定要拒绝该预约吗？')) {
        try {
            await api.post(`/reservations/${id}/cancel`); // Re-using cancel for rejection for now
            alert('已拒绝预约');
            fetchPending();
        } catch (error) {
            alert('操作失败: ' + (error.response?.data?.message || error.message));
        }
    }
};

onMounted(() => {
    fetchPending();
});
</script>

<template>
  <div class="space-y-6 animate-fade-in max-w-5xl mx-auto">
    <div class="flex items-center justify-between">
        <h1 class="text-2xl font-bold text-gray-800">Reservation Audit</h1>
        <button @click="fetchPending" class="text-sm text-primary font-medium hover:underline">Refresh</button>
    </div>

    <div v-if="isLoading" class="text-center py-10">
        <p class="text-gray-500">Loading...</p>
    </div>

    <div v-else-if="pendingReservations.length === 0" class="text-center py-20 bg-white rounded-3xl border border-gray-100 shadow-sm">
        <p class="text-gray-400">目前没有待审核的预约</p>
    </div>

    <div v-else class="grid gap-4">
        <div v-for="res in pendingReservations" :key="res.id" class="bg-white p-6 rounded-2xl shadow-sm border border-gray-100 flex items-center gap-6">
            <div class="flex-1">
                <div class="flex items-center gap-3 mb-2">
                    <span class="bg-yellow-100 text-yellow-700 text-xs font-bold px-2 py-0.5 rounded-full uppercase">Pending Review</span>
                    <span class="text-gray-400 text-sm">#{{ res.id }}</span>
                    <span class="text-gray-900 font-bold">{{ res.userRealName }} ({{ res.studentId }})</span>
                </div>
                <div class="flex items-center gap-6 text-gray-600">
                    <div class="flex items-center gap-2">
                        <span class="font-bold text-lg text-primary">{{ res.seatLabel }}</span>
                        <span class="text-sm">{{ res.zoneName }}</span>
                    </div>
                    <div class="flex items-center gap-2 text-sm">
                        <Clock :size="16" />
                        <span>{{ res.date }} {{ res.startTime }} - {{ res.endTime }}</span>
                    </div>
                </div>
            </div>

            <div class="flex gap-3">
                <button 
                    @click="handleApprove(res.id)"
                    class="flex items-center gap-2 bg-green-50 text-green-700 px-4 py-2 rounded-xl text-sm font-bold hover:bg-green-100 transition-colors"
                >
                    <CheckCircle2 :size="16" /> 通过
                </button>
                <button 
                    @click="handleReject(res.id)"
                    class="flex items-center gap-2 bg-red-50 text-red-700 px-4 py-2 rounded-xl text-sm font-bold hover:bg-red-100 transition-colors"
                >
                    <XCircle :size="16" /> 拒绝
                </button>
            </div>
        </div>
    </div>
  </div>
</template>
