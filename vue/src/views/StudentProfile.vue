<script setup>
import { ref, computed, watch, onMounted } from 'vue';
import { Mail, BookOpen, GraduationCap, Award, Clock, CalendarDays, Edit2, ShieldCheck, LogOut, X, Upload } from 'lucide-vue-next';
import api from '@/utils/api';

const props = defineProps(['user']);

// Reactive user object that syncs with props but allows local updates if needed
// Or just use props directly for display. 
// Ideally, we treat props as source of truth.
const user = computed(() => props.user || JSON.parse(localStorage.getItem('user') || '{}'));

// Mock Stats for demo (since backend doesn't provide them yet)
const studyHours = ref(128);

// Edit Mode State
const isEditing = ref(false);
const editForm = ref({
    realName: '',
    password: '',
    confirmPassword: ''
});

const startEdit = () => {
    editForm.value = {
        realName: user.value.realName || '',
        email: user.value.email || '',
        avatar: user.value.avatar || '',
        password: '',
        confirmPassword: ''
    };
    isEditing.value = true;
};

const handleFileUpload = async (event) => {
    const file = event.target.files[0];
    if (!file) return;

    const formData = new FormData();
    formData.append('file', file);

    try {
        // Use standard axios or the api wrapper if it supports formData automatically
        // Our api wrapper might set json content type by default, so we need to override or let axios handle it
        const response = await api.post('/files/upload', formData, {
            headers: {
                'Content-Type': 'multipart/form-data'
            }
        });
        
        if (response.data && response.data.url) {
            editForm.value.avatar = response.data.url;
        }
    } catch (error) {
        console.error('File upload failed', error);
        alert('图片上传失败');
    }
};

const handleSave = async () => {
    if (editForm.value.password && editForm.value.password !== editForm.value.confirmPassword) {
        alert('两次输入的密码不一致');
        return;
    }

    try {
        const payload = {
            realName: editForm.value.realName,
            email: editForm.value.email,
            avatar: editForm.value.avatar
        };
        if (editForm.value.password) {
            payload.password = editForm.value.password;
        }

        await api.put(`/users/${user.value.id}`, payload);
        
        alert('修改成功，请重新登录以应用所有更改');
        // Cleanest way to refresh app state
        localStorage.removeItem('user');
        localStorage.removeItem('token');
        window.location.href = '/login';
    } catch (error) {
        console.error('Failed to update profile', error);
        alert('修改失败: ' + (error.response?.data?.message || error.message));
    }
};

</script>

<template>
  <div class="space-y-8 animate-fade-in max-w-5xl mx-auto pb-10">
      <!-- Profile Header Card -->
      <div class="bg-white rounded-3xl p-8 shadow-sm border border-gray-100 relative overflow-hidden group">
           <div class="absolute top-0 left-0 right-0 h-32 bg-gradient-to-r from-primary to-blue-600 transition-all duration-500 group-hover:h-36"></div>
           
           <div class="relative flex flex-col md:flex-row items-end md:items-center gap-8 pt-12 md:pt-16 px-4">
               <div class="relative shrink-0">
                  <div class="w-32 h-32 rounded-full border-4 border-white shadow-xl overflow-hidden bg-white">
                      <img 
                          :src="user.avatar || `https://api.dicebear.com/7.x/avataaars/svg?seed=${user.username || 'user'}`" 
                          :alt="user.realName" 
                          class="w-full h-full object-cover"
                      />
                  </div>
                  <button 
                    @click="startEdit"
                    class="absolute bottom-1 right-1 bg-white p-2.5 rounded-full shadow-lg text-gray-600 hover:text-primary hover:scale-110 transition-all border border-gray-100 cursor-pointer"
                    title="编辑资料"
                  >
                      <Edit2 :size="18" />
                  </button>
               </div>
               
               <div class="flex-1 mb-2 text-center md:text-left w-full">
                   <h1 class="text-3xl font-bold text-gray-900 mb-2">{{ user.realName || user.username }}</h1>
                   <div class="flex flex-wrap gap-3 justify-center md:justify-start text-gray-500">
                       <span class="flex items-center gap-1.5 bg-gray-50 px-3 py-1 rounded-full border border-gray-100 text-sm">
                           <GraduationCap :size="14" /> 
                           {{ user.role === 'admin' ? '系统管理员' : (user.department || '计算机学院') + ' · ' + (user.major || '软件工程') }}
                       </span>
                       <span class="flex items-center gap-1.5 bg-gray-50 px-3 py-1 rounded-full border border-gray-100 text-sm">
                           <Award :size="14" /> 学号: {{ user.studentId || 'N/A' }}
                       </span>
                   </div>
               </div>

               <div v-if="user.role !== 'admin'" class="flex gap-4 mb-2 shrink-0">
                   <div class="text-center px-5 py-3 bg-white rounded-2xl border border-gray-100 shadow-sm hover:shadow-md transition-shadow">
                       <div class="text-2xl font-black text-emerald-500">{{ user.creditScore }}</div>
                       <div class="text-xs text-gray-400 font-bold uppercase tracking-wide mt-1">信用积分</div>
                   </div>
                   <div class="text-center px-5 py-3 bg-white rounded-2xl border border-gray-100 shadow-sm hover:shadow-md transition-shadow">
                       <div class="text-2xl font-black text-blue-500">{{ studyHours }}</div>
                       <div class="text-xs text-gray-400 font-bold uppercase tracking-wide mt-1">学习时长(h)</div>
                   </div>
               </div>
           </div>
      </div>

      <!-- Content Grid -->
      <div class="grid grid-cols-1 md:grid-cols-3 gap-8 px-4 md:px-0">
          <!-- Left Column: Info -->
          <div class="md:col-span-1 space-y-6">
              <div class="bg-white rounded-3xl p-6 shadow-sm border border-gray-100">
                  <h3 class="font-bold text-gray-900 mb-6 text-lg flex items-center gap-2">
                      <BookOpen :size="20" class="text-primary" /> 基本信息
                  </h3>
                  <div class="space-y-4">
                      <div class="group flex items-center gap-4 p-4 rounded-2xl hover:bg-gray-50 transition-colors border border-transparent hover:border-gray-100">
                          <div class="w-10 h-10 rounded-xl bg-blue-50 text-blue-600 flex items-center justify-center group-hover:scale-110 transition-transform">
                              <Mail :size="20" />
                          </div>
                          <div class="overflow-hidden">
                              <p class="text-xs text-gray-400 font-bold uppercase tracking-wider mb-0.5">电子邮箱</p>
                              <p class="text-sm text-gray-700 font-semibold truncate">{{ user.email || (user.username + '@library.edu.cn') }}</p>
                          </div>
                      </div>

                      <div class="group flex items-center gap-4 p-4 rounded-2xl hover:bg-gray-50 transition-colors border border-transparent hover:border-gray-100">
                          <div class="w-10 h-10 rounded-xl bg-purple-50 text-purple-600 flex items-center justify-center group-hover:scale-110 transition-transform">
                              <CalendarDays :size="20" />
                          </div>
                          <div>
                              <p class="text-xs text-gray-400 font-bold uppercase tracking-wider mb-0.5">注册时间</p>
                              <p class="text-sm text-gray-700 font-semibold">{{ user.createTime ? new Date(user.createTime).toLocaleDateString() : '2023-09-01' }}</p>
                          </div>
                      </div>
                  </div>
              </div>
          </div>
          
          <!-- Right Column: Activity Placeholder -->
          <div class="md:col-span-2 space-y-6">
              <div class="bg-white rounded-3xl p-8 shadow-sm border border-gray-100 min-h-[300px] flex flex-col items-center justify-center text-center">
                  <div class="w-20 h-20 bg-gray-50 rounded-full flex items-center justify-center mb-4 text-gray-300">
                      <Clock :size="32" />
                  </div>
                  <h3 class="text-lg font-bold text-gray-800 mb-2">暂无近期动态</h3>
                  <p class="text-gray-400 max-w-xs">您还没有产生任何活动记录。开始您的图书馆之旅吧！</p>
              </div>
          </div>
      </div>

      <!-- Edit Modal -->
      <div v-if="isEditing" class="fixed inset-0 bg-black/60 backdrop-blur-sm z-50 flex items-center justify-center p-4 animate-fade-in">
          <div class="bg-white rounded-3xl w-full max-w-md p-8 shadow-2xl scale-100 animate-slide-up relative">
              <button @click="isEditing = false" class="absolute top-4 right-4 p-2 text-gray-400 hover:text-gray-600 hover:bg-gray-100 rounded-full transition-colors">
                  <X :size="20" />
              </button>

              <h2 class="text-2xl font-bold text-gray-900 mb-6 flex items-center gap-2">
                  <Edit2 :size="24" class="text-primary" />
                  编辑个人资料
              </h2>

              <form @submit.prevent="handleSave" class="space-y-5">
                  <div class="space-y-1">
                      <label class="text-sm font-bold text-gray-700 ml-1">真实姓名</label>
                      <input 
                          v-model="editForm.realName"
                          type="text" 
                          class="w-full px-4 py-3 rounded-xl bg-gray-50 border-2 border-gray-100 focus:border-primary focus:bg-white transition-all outline-none"
                          placeholder="请输入您的真实姓名"
                          required
                      />
                  </div>

                  <div class="space-y-1">
                      <label class="text-sm font-bold text-gray-700 ml-1">电子邮箱</label>
                      <input 
                          v-model="editForm.email"
                          type="email" 
                          class="w-full px-4 py-3 rounded-xl bg-gray-50 border-2 border-gray-100 focus:border-primary focus:bg-white transition-all outline-none"
                          placeholder="请输入您的电子邮箱"
                      />
                  </div>

                  <div class="space-y-3">
                      <label class="text-sm font-bold text-gray-700 ml-1">头像</label>
                      
                      <div class="flex items-center gap-4 p-4 bg-gray-50 rounded-xl border-2 border-dashed border-gray-200 hover:border-primary/50 hover:bg-blue-50/50 transition-colors">
                          <div class="w-16 h-16 rounded-full border border-gray-200 overflow-hidden bg-white shrink-0 shadow-sm">
                              <img 
                                  v-if="editForm.avatar" 
                                  :src="editForm.avatar" 
                                  class="w-full h-full object-cover" 
                                  alt="Preview"
                              />
                              <!-- Fallback for no avatar during edit -->
                              <div v-else class="w-full h-full flex items-center justify-center bg-gray-100 text-gray-400">
                                  <span class="text-xs">无头像</span>
                              </div>
                          </div>
                          
                          <div class="flex-1">
                              <p class="text-sm text-gray-500 mb-2">支持 JPG, PNG 格式图片</p>
                              <div class="flex gap-2">
                                  <label class="cursor-pointer bg-white border border-gray-200 hover:border-primary hover:text-primary text-gray-600 px-4 py-2 rounded-lg text-sm font-medium transition-all shadow-sm flex items-center gap-2">
                                      <Upload :size="16" />
                                      <span>选择图片</span>
                                      <input 
                                          type="file" 
                                          @change="handleFileUpload" 
                                          accept="image/*" 
                                          class="hidden" 
                                      />
                                  </label>
                                  <button 
                                    v-if="editForm.avatar"
                                    type="button"
                                    @click="editForm.avatar = ''"
                                    class="text-sm text-red-500 hover:text-red-600 px-2 py-2"
                                  >
                                    清除
                                  </button>
                              </div>
                          </div>
                      </div>

                      <!-- Hidden input to store value -->
                      <input type="hidden" v-model="editForm.avatar" />

                      />
                  </div>

                  <div class="pt-2 border-t border-gray-100">
                      <p class="text-xs text-gray-400 mb-4 font-medium flex items-center gap-1">
                          <ShieldCheck :size="12" /> 安全设置 (若不修改请留空)
                      </p>
                      <div class="space-y-4">
                          <div class="space-y-1">
                              <label class="text-sm font-bold text-gray-700 ml-1">新密码</label>
                              <input 
                                  v-model="editForm.password"
                                  type="password" 
                                  class="w-full px-4 py-3 rounded-xl bg-gray-50 border-2 border-gray-100 focus:border-primary focus:bg-white transition-all outline-none"
                                  placeholder="输入新密码"
                              />
                          </div>
                          <div class="space-y-1" v-if="editForm.password">
                              <label class="text-sm font-bold text-gray-700 ml-1">确认新密码</label>
                              <input 
                                  v-model="editForm.confirmPassword"
                                  type="password" 
                                  class="w-full px-4 py-3 rounded-xl bg-gray-50 border-2 border-gray-100 focus:border-primary focus:bg-white transition-all outline-none"
                                  placeholder="再次输入新密码"
                                  required
                              />
                          </div>
                      </div>
                  </div>

                  <div class="flex gap-3 pt-4">
                      <button 
                          type="button" 
                          @click="isEditing = false"
                          class="flex-1 py-3 rounded-xl border-2 border-gray-100 text-gray-600 font-bold hover:bg-gray-50 transition-colors"
                      >
                          取消
                      </button>
                      <button 
                          type="submit" 
                          class="flex-1 py-3 rounded-xl bg-primary text-white font-bold shadow-lg shadow-primary/30 hover:bg-blue-600 transition-all hover:scale-[1.02] active:scale-[0.98]"
                      >
                          保存更改
                      </button>
                  </div>
              </form>
          </div>
      </div>
  </div>
</template>

