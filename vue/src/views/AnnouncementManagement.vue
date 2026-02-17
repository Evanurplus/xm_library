<script setup>
import { ref, onMounted } from 'vue';
import { Plus, Trash2, Megaphone, Info, AlertCircle, Calendar } from 'lucide-vue-next';
import api from '../utils/api';

const announcements = ref([]);
const isCreating = ref(false);
const newTitle = ref('');
const newContent = ref('');
const newType = ref('notice');

const fetchAnnouncements = async () => {
    try {
        const res = await api.get('/announcement/page');
        console.log('Announcement Response:', res.data); // Debug log
        if (res.data.code === 200) {
            announcements.value = res.data.data.records.map(item => ({
                ...item,
                date: item.createTime ? new Date(item.createTime).toLocaleDateString() : ''
            }));
        }
    } catch (error) {
        console.error('Failed to fetch announcements', error);
        alert('??????: ' + error.message);
    }
};

const handleCreate = async () => {
    try {
        const newAnnouncement = {
            title: newTitle.value,
            content: newContent.value,
            type: newType.value,
            status: 1
        };
        const res = await api.post('/announcement', newAnnouncement);
        if (res.data.code === 200) {
            await fetchAnnouncements();
            isCreating.value = false;
            newTitle.value = '';
            newContent.value = '';
            newType.value = 'notice';
        } else {
             alert(res.data.msg || '发布失败');
        }
    } catch (error) {
        console.error('Failed to create announcement', error);
        alert('发布失败，请检查网络或联系管理员');
    }
};

const handleDelete = async (id) => {
    if(confirm('???????????')) {
        try {
            const res = await api.delete(`/announcement/${id}`);
            if (res.data.code === 200) {
                await fetchAnnouncements();
            } else {
                alert(res.data.msg || '????');
            }
        } catch (error) {
            console.error('Failed to delete announcement', error);
             alert('????');
        }
    }
};

onMounted(() => {
    fetchAnnouncements();
});
</script>

<template>
    <div class='space-y-6 animate-fade-in'>
        <div class='flex justify-between items-center'>
            <h1 class='text-2xl font-bold text-gray-800'>公告管理</h1>
            <button 
                @click='isCreating = true'
                class='bg-primary text-white px-5 py-2.5 rounded-xl font-medium flex items-center gap-2 shadow-lg shadow-primary/20 hover:bg-blue-800 transition-colors'
            >
                <Plus :size='18' /> 发布新公告
            </button>
        </div>

        <div class='grid grid-cols-1 lg:grid-cols-3 gap-8'>
            <div class='lg:col-span-2 space-y-4'>
                <div v-for='item in announcements' :key='item.id' class='bg-white p-6 rounded-2xl border border-gray-100 shadow-sm flex gap-4 items-start group relative overflow-hidden'>
                    <div :class='[
                        "w-10 h-10 rounded-xl flex items-center justify-center shrink-0",
                        item.type === "alert" ? "bg-red-100 text-red-500" : 
                        item.type === "notice" ? "bg-blue-100 text-blue-500" : "bg-green-100 text-green-500"
                    ]'>
                        <AlertCircle v-if='item.type === "alert"' :size='20' />
                        <Info v-else :size='20' />
                    </div>
                    <div class='flex-1'>
                        <div class='flex justify-between items-start mb-1'>
                            <h3 class='font-bold text-gray-800'>{{ item.title }}</h3>
                            <span class='text-xs text-gray-400 flex items-center gap-1 bg-gray-50 px-2 py-1 rounded'>
                                <Calendar :size='12' /> {{ item.date }}
                            </span>
                        </div>
                        <p class='text-gray-600 text-sm leading-relaxed mb-2'>{{ item.content }}</p>
                        <span class='text-xs text-gray-400 bg-gray-100 px-2 py-0.5 rounded capitalize'>{{ item.type }}</span>
                    </div>
                    
                    <div class='absolute right-4 bottom-4 opacity-0 group-hover:opacity-100 transition-opacity'>
                        <button 
                            @click='handleDelete(item.id)'
                            class='p-2 bg-red-50 text-red-500 rounded-lg hover:bg-red-100 transition-colors'
                        >
                            <Trash2 :size='16' />
                        </button>
                    </div>
                </div>
                <div v-if='announcements.length === 0' class='text-center py-20 bg-white rounded-3xl border border-gray-100 text-gray-400'>
                    暂无公告，请点击上方按钮发布。
                </div>
            </div>

            <div class='lg:col-span-1'>
                 <div v-if='isCreating' class='bg-white rounded-3xl p-6 shadow-lg border border-gray-100 sticky top-24 animate-in slide-in-from-right duration-300'>
                     <h3 class='font-bold text-gray-800 mb-6 flex items-center gap-2'>
                        <div class='w-2 h-6 bg-primary rounded-full' />
                        发布新公告
                     </h3>
                     <form @submit.prevent='handleCreate' class='space-y-4'>
                        <div>
                            <label class='block text-sm font-medium text-gray-700 mb-2'>公告标题</label>
                            <input 
                                type='text' 
                                v-model='newTitle'
                                class='w-full bg-gray-50 border border-gray-200 rounded-xl px-4 py-2.5 focus:ring-2 focus:ring-primary/20 outline-none'
                                placeholder='请输入标题'
                                required
                            />
                        </div>
                        <div>
                            <label class='block text-sm font-medium text-gray-700 mb-2'>公告类型</label>
                            <div class='flex gap-2'>
                                <button 
                                    type='button'
                                    @click='newType = "notice"'
                                    :class='["flex-1 py-2 text-sm rounded-xl border transition-all", newType === "notice" ? "bg-blue-50 border-blue-200 text-blue-700 font-bold" : "border-gray-100 text-gray-600"]'
                                >
                                    通知
                                </button>
                                <button 
                                    type='button'
                                    @click='newType = "alert"'
                                    :class='["flex-1 py-2 text-sm rounded-xl border transition-all", newType === "alert" ? "bg-red-50 border-red-200 text-red-700 font-bold" : "border-gray-100 text-gray-600"]'
                                >
                                    警告
                                </button>
                                <button 
                                    type='button'
                                    @click='newType = "news"'
                                    :class='["flex-1 py-2 text-sm rounded-xl border transition-all", newType === "news" ? "bg-green-50 border-green-200 text-green-700 font-bold" : "border-gray-100 text-gray-600"]'
                                >
                                    新闻
                                </button>
                            </div>
                        </div>
                        <div>
                            <label class='block text-sm font-medium text-gray-700 mb-2'>详细内容</label>
                            <textarea 
                                v-model='newContent'
                                class='w-full bg-gray-50 border border-gray-200 rounded-xl px-4 py-3 h-32 resize-none focus:ring-2 focus:ring-primary/20 outline-none'
                                placeholder='请输入公告正文..'
                                required
                            />
                        </div>
                        <div class='flex gap-3 pt-2'>
                            <button 
                                type='button' 
                                @click='isCreating = false'
                                class='flex-1 py-2.5 rounded-xl border border-gray-200 text-gray-600 font-medium hover:bg-gray-50'
                            >
                                取消
                            </button>
                            <button 
                                type='submit' 
                                class='flex-1 py-2.5 rounded-xl bg-primary text-white font-bold hover:bg-blue-800 shadow-md'
                            >
                                立即发布
                            </button>
                        </div>
                     </form>
                 </div>
                 <div v-else class='bg-gradient-to-br from-indigo-500 to-purple-600 rounded-3xl p-8 text-white text-center shadow-lg sticky top-24'>
                     <Megaphone :size='48' class='mx-auto mb-4 text-white/80' />
                     <h3 class='text-xl font-bold mb-2'>管理公告</h3>
                     <p class='text-blue-100 text-sm mb-6'>
                         及时发布图书馆的最新动态、开闭馆时间调整以及重要通知。
                     </p>
                     <button 
                        @click='isCreating = true'
                        class='w-full py-3 bg-white/20 backdrop-blur-md rounded-xl font-bold hover:bg-white/30 transition-colors border border-white/30'
                     >
                         开始发布
                     </button>
                 </div>
            </div>
        </div>
    </div>
</template>
