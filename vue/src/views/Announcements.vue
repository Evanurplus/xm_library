<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { Megaphone, Calendar, Info, AlertCircle } from 'lucide-vue-next';
import api from '../utils/api';

const router = useRouter();
const announcements = ref([]);

const fetchAnnouncements = async () => {
    try {
        const res = await api.get('/announcement/published');
        if (res.data.code === 200) {
            announcements.value = res.data.data.records.map(item => ({
                ...item,
                date: item.createTime ? new Date(item.createTime).toLocaleDateString() : ''
            }));
        }
    } catch (error) {
        console.error('Failed to fetch announcements', error);
    }
};

onMounted(() => {
    fetchAnnouncements();
});
</script>

<template>
  <div class='space-y-8 animate-fade-in'>
    <div class='bg-gradient-to-r from-primary to-blue-600 rounded-3xl p-8 md:p-12 text-white shadow-xl relative overflow-hidden'>
      <div class='relative z-10 max-w-2xl'>
        <div class='inline-flex items-center gap-2 bg-white/20 backdrop-blur-sm px-3 py-1 rounded-full text-xs font-medium mb-4'>
           <Megaphone :size='14' /> 图书馆最新动态
        </div>
        <h1 class='text-3xl md:text-4xl font-bold mb-4 leading-tight'>
          书山有路勤为径，<br />学海无涯苦作舟。
        </h1>
        <p class='text-blue-100 text-lg mb-8 opacity-90'>
          欢迎来到高校图书馆。请遵守阅览室规则，保持安静，文明阅读。
        </p>
        <button @click="router.push('/seat-map')" class='bg-white text-primary px-6 py-3 rounded-xl font-bold hover:bg-blue-50 transition-colors shadow-lg cursor-pointer transform active:scale-95'>
          立即预约座位
        </button>
      </div>
      <div class='absolute top-0 right-0 -mt-20 -mr-20 w-80 h-80 bg-white/10 rounded-full blur-3xl'></div>
      <div class='absolute bottom-0 right-20 -mb-20 w-60 h-60 bg-secondary/20 rounded-full blur-2xl'></div>
    </div>

    <div>
      <h2 class='text-xl font-bold text-gray-800 mb-6 flex items-center gap-2'>
          <Info class='text-primary' :size='24' /> 通知公告
      </h2>
      <div class='grid gap-4'>
        <div v-for='item in announcements' :key='item.id' class='bg-white p-6 rounded-2xl border border-gray-100 shadow-sm hover:shadow-md transition-shadow flex gap-4 items-start group'>
            <div :class='[
                "w-12 h-12 rounded-xl flex items-center justify-center shrink-0",
                item.type === "alert" ? "bg-red-100 text-red-500" : 
                item.type === "notice" ? "bg-blue-100 text-blue-500" : "bg-green-100 text-green-500"
            ]'>
                <AlertCircle v-if='item.type === "alert"' :size='24' />
                <Info v-else :size='24' />
            </div>
            <div class='flex-1'>
                <div class='flex justify-between items-start mb-1'>
                    <h3 class='font-bold text-gray-800 group-hover:text-primary transition-colors'>{{ item.title }}</h3>
                    <span class='text-xs text-gray-400 flex items-center gap-1 bg-gray-50 px-2 py-1 rounded'>
                        <Calendar :size='12' /> {{ item.date }}
                    </span>
                </div>
                <p class='text-gray-600 text-sm leading-relaxed'>{{ item.content }}</p>
            </div>
        </div>
        <div v-if='announcements.length === 0' class='text-center py-10 text-gray-400 bg-white rounded-2xl border border-gray-100'>
            暂无通知公告
        </div>
      </div>
    </div>
  </div>
</template>
