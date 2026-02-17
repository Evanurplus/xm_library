<script setup>
import { ref, computed, onMounted } from 'vue';
import { CalendarDays, MapPin, Clock, CheckCircle2 } from 'lucide-vue-next';
import api from '../utils/api';

const props = defineProps(['user']);
const reservations = ref([]);
const isLoading = ref(true);

const fetchReservations = async () => {
  if (!props.user || !props.user.id) return;
  isLoading.value = true;
  try {
    const response = await api.get('/reservations/my', {
      params: { userId: props.user.id }
    });
    reservations.value = response.data;
  } catch (error) {
    console.error('Failed to fetch reservations', error);
  } finally {
    isLoading.value = false;
  }
};

onMounted(() => {
  fetchReservations();
});

const handleCheckIn = async (id) => {
  try {
    await api.post(`/reservations/${id}/checkin`);
    alert('签到成功！');
    fetchReservations();
  } catch (error) {
    alert('签到失败: ' + (error.response?.data?.message || error.message));
  }
};

const handleCancelClick = async (id) => {
  if (confirm('确定要取消预约吗？频繁撤销可能会扣除信用分。')) {
    try {
      await api.post(`/reservations/${id}/cancel`);
      alert('取消成功');
      fetchReservations();
    } catch (error) {
      alert('取消失败: ' + (error.response?.data?.message || error.message));
    }
  }
};

const handleDeleteClick = async (id) => {
  if (confirm('删除后不可恢复，确定要删除该记录吗？')) {
    try {
      await api.delete(`/reservations/${id}`);
      alert('删除成功');
      fetchReservations();
    } catch (error) {
      alert('删除失败: ' + (error.response?.data?.message || error.message));
    }
  }
};

const statusMap = {
  active: '待签到',
  pending_review: '待审核',
  completed: '已完成',
  cancelled: '已取消',
  violation: '违约',
};

const typeMap = {
  seat: '座位',
  room: '研讨间',
};

const sortedReservations = computed(() => {
  return [...reservations.value].sort((a, b) => {
    const isPriority = (s) => s === 'active' || s === 'pending_review';
    if (isPriority(a.status) && !isPriority(b.status)) return -1;
    if (!isPriority(a.status) && isPriority(b.status)) return 1;
    return new Date(b.startTime).getTime() - new Date(a.startTime).getTime();
  });
});
</script>

<template>
  <div class="space-y-6 animate-fade-in">
    <div class="flex justify-between items-center mb-2">
      <h1 class="text-2xl font-bold text-gray-800">我的预约</h1>
      <button class="text-sm text-primary font-medium hover:underline">查看历史记录</button>
    </div>

    <div class="grid gap-6">
      <div v-if="sortedReservations.length === 0" class="text-center py-20 bg-white rounded-3xl border border-gray-100">
        <p class="text-gray-400">暂无预约记录</p>
      </div>
      <div
        v-for="res in sortedReservations"
        :key="res.id"
        :class="[
          'relative bg-white rounded-2xl p-6 border shadow-sm overflow-hidden flex flex-col md:flex-row gap-6 md:items-center transition-all',
          res.status === 'active' ? 'border-primary/20 ring-1 ring-primary/5' : 'border-gray-100 opacity-80'
        ]"
      >
        <div :class="[
          'absolute left-0 top-0 bottom-0 w-1.5',
          res.status === 'active' ? 'bg-primary' :
          res.status === 'completed' ? 'bg-secondary' :
          res.status === 'cancelled' ? 'bg-gray-300' : 'bg-red-500'
        ]"></div>

        <div class="flex-1 space-y-3">
          <div class="flex items-center gap-3">
            <span :class="[
              'px-3 py-1 rounded-full text-xs font-bold uppercase tracking-wider',
              res.status === 'active' ? 'bg-blue-100 text-blue-700' :
              res.status === 'pending_review' ? 'bg-yellow-100 text-yellow-700' :
              res.status === 'completed' ? 'bg-green-100 text-green-700' :
              res.status === 'cancelled' ? 'bg-gray-100 text-gray-500' : 'bg-red-100 text-red-700'
            ]">
              {{ statusMap[res.status] || res.status || '未知状态' }}
            </span>
            <span class="text-gray-400 text-sm font-mono">#{{ res.id }}</span>
              <span class="text-xs px-2 py-0.5 rounded border border-gray-200 text-gray-500">
              {{ typeMap[res.type] || res.type || '类型' }}
            </span>
          </div>

          <div class="flex flex-col gap-1">
            <h3 class="text-xl font-bold text-gray-800 flex items-center gap-2">
              <span class="text-3xl text-primary">{{ res.seatLabel }}</span>
            </h3>
            <p class="text-gray-600 flex items-center gap-2">
              <MapPin :size="16" /> {{ res.zoneName }}
            </p>
          </div>
        </div>

        <div class="md:border-l md:pl-6 border-gray-100 space-y-2 min-w-[200px]">
          <div class="text-gray-500 text-sm flex items-center gap-2">
            <CalendarDays :size="16" /> {{ res.date }}
          </div>
          <div class="text-gray-800 text-lg font-bold flex items-center gap-2">
            <Clock :size="18" class="text-secondary" /> {{ res.startTime }} - {{ res.endTime }}
          </div>
        </div>

        <div class="flex flex-row md:flex-col gap-3 min-w-[140px] justify-end">
          <template v-if="res.status === 'active'">
            <div v-if="res.isCheckedIn" class="bg-green-50 text-green-700 px-4 py-3 rounded-xl flex items-center justify-center gap-2 font-bold border border-green-100">
              <CheckCircle2 :size="18" /> 已签到
            </div>
            <template v-else>
              <button
                @click="handleCheckIn(res.id)"
                class="bg-primary hover:bg-blue-800 text-white px-4 py-3 rounded-xl flex items-center justify-center gap-2 font-bold transition-colors shadow-lg shadow-primary/20"
              >
                <CheckCircle2 :size="18" /> 立即签到
              </button>

              <button
                @click="handleCancelClick(res.id)"
                class="bg-gray-50 hover:bg-gray-100 text-gray-600 px-4 py-2 rounded-xl text-sm font-medium transition-colors"
              >
                取消预约
              </button>
            </template>
          </template>
          <template v-else-if="res.status === 'pending_review'">
            <div class="text-center text-sm text-yellow-600 font-medium bg-yellow-50 px-3 py-2 rounded-lg">
              等待管理员审核
            </div>
            <button
              @click="handleCancelClick(res.id)"
              class="bg-gray-50 hover:bg-gray-100 text-gray-600 px-4 py-2 rounded-xl text-sm font-medium transition-colors"
            >
              取消预约
            </button>
          </template>
          <button
            v-else
            @click="handleDeleteClick(res.id)"
            class="text-gray-400 text-sm hover:text-gray-600"
          >
            删除记录
          </button>
        </div>
      </div>
    </div>
  </div>
</template>
