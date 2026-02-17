<script setup lang="ts">
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { BookOpen, User, Lock, ArrowRight, ShieldCheck, GraduationCap, Loader2, BadgeCheck, UserPlus } from 'lucide-vue-next';
import { APP_NAME } from '@/utils/constants';
import api from '@/utils/api';

const router = useRouter();

const form = ref({
    username: '',
    password: '',
    confirmPassword: '',
    realName: '',
    studentId: ''
});

const isLoading = ref(false);

const handleRegister = async () => {
  if (!form.value.username || !form.value.password) {
      alert('请填写必填项');
      return;
  }
  if (form.value.password !== form.value.confirmPassword) {
      alert('两次输入的密码不一致');
      return;
  }

  isLoading.value = true;
  try {
    const response = await api.post('/auth/register', {
        username: form.value.username,
        password: form.value.password,
        realName: form.value.realName,
        studentId: form.value.studentId
    });
    
    // AuthController returns a Map. Verify 'code' or just success.
    // If it throws exception, it goes to catch.
    const res = response.data;
    if (res.code === 200 || res.message === '注册成功') {
        alert('注册成功，请登录');
        router.push('/login');
    } else {
        alert(res.message || '注册成功');
        router.push('/login');
    }

  } catch (error: any) {
    console.error('Registration failed', error);
    const msg = error.response?.data?.message || error.message || '注册失败';
    alert('注册失败: ' + msg);
  } finally {
    isLoading.value = false;
  }
};
</script>

<template>
  <div class="min-h-screen w-full flex bg-[#f0f2f5] relative overflow-hidden">
     <!-- Background Decor -->
     <div class="absolute top-0 left-0 w-full h-full bg-gradient-to-br from-blue-50 to-indigo-50 z-0"></div>
     <div class="absolute -top-[20%] -right-[10%] w-[600px] h-[600px] bg-blue-200/20 rounded-full blur-3xl animate-pulse delay-700"></div>
     <div class="absolute -bottom-[20%] -left-[10%] w-[500px] h-[500px] bg-emerald-200/20 rounded-full blur-3xl animate-pulse"></div>

     <!-- Main Container -->
     <div class="z-10 w-full max-w-5xl mx-auto flex items-center justify-center p-4">
        <div class="bg-white rounded-[2rem] shadow-2xl w-full flex overflow-hidden border border-white/50 backdrop-blur-sm min-h-[600px]">
            
            <!-- Left Side: Register Form -->
            <div class="w-full lg:w-1/2 p-8 md:p-12 flex flex-col justify-center relative">
                <div class="mb-6">
                    <div class="flex items-center gap-2 text-primary font-bold text-xl mb-4">
                        <div class="bg-primary/10 p-2 rounded-lg">
                            <BookOpen class="w-6 h-6 text-primary" />
                        </div>
                        <span>{{ APP_NAME }}</span>
                    </div>
                    <h1 class="text-3xl font-bold text-gray-800 mb-2">创建新账号 🚀</h1>
                    <p class="text-gray-500 text-sm">填写以下信息完成注册</p>
                </div>

                <form @submit.prevent="handleRegister" class="space-y-4">
                    <div class="grid grid-cols-2 gap-4">
                        <div class="space-y-1.5">
                            <label class="text-xs font-semibold text-gray-600 ml-1">用户名 *</label>
                            <input 
                                v-model="form.username" 
                                type="text" 
                                required
                                class="w-full bg-gray-50 border border-gray-200 rounded-xl py-3 px-4 text-sm focus:outline-none focus:bg-white focus:border-primary focus:ring-4 focus:ring-primary/10 transition-all"
                                placeholder="设置用户名"
                            />
                        </div>
                        <div class="space-y-1.5">
                            <label class="text-xs font-semibold text-gray-600 ml-1">学号</label>
                            <input 
                                v-model="form.studentId" 
                                type="text" 
                                class="w-full bg-gray-50 border border-gray-200 rounded-xl py-3 px-4 text-sm focus:outline-none focus:bg-white focus:border-primary focus:ring-4 focus:ring-primary/10 transition-all"
                                placeholder="请输入学号"
                            />
                        </div>
                    </div>

                    <div class="space-y-1.5">
                        <label class="text-xs font-semibold text-gray-600 ml-1">真实姓名</label>
                        <input 
                            v-model="form.realName" 
                            type="text" 
                            class="w-full bg-gray-50 border border-gray-200 rounded-xl py-3 px-4 text-sm focus:outline-none focus:bg-white focus:border-primary focus:ring-4 focus:ring-primary/10 transition-all"
                            placeholder="请输入您的真实姓名"
                        />
                    </div>

                    <div class="space-y-1.5">
                        <label class="text-xs font-semibold text-gray-600 ml-1">密码 *</label>
                        <input 
                            v-model="form.password" 
                            type="password" 
                            required
                            class="w-full bg-gray-50 border border-gray-200 rounded-xl py-3 px-4 text-sm focus:outline-none focus:bg-white focus:border-primary focus:ring-4 focus:ring-primary/10 transition-all"
                            placeholder="设置密码"
                        />
                    </div>

                     <div class="space-y-1.5">
                        <label class="text-xs font-semibold text-gray-600 ml-1">确认密码 *</label>
                        <input 
                            v-model="form.confirmPassword" 
                            type="password" 
                            required
                            class="w-full bg-gray-50 border border-gray-200 rounded-xl py-3 px-4 text-sm focus:outline-none focus:bg-white focus:border-primary focus:ring-4 focus:ring-primary/10 transition-all"
                            placeholder="再次输入密码"
                        />
                    </div>

                    <button 
                        type="submit" 
                        :disabled="isLoading"
                        class="w-full bg-gradient-to-r from-emerald-600 to-emerald-700 hover:from-emerald-700 hover:to-emerald-800 text-white font-bold py-3.5 rounded-xl shadow-lg shadow-emerald-500/30 flex items-center justify-center gap-2 transition-all transform active:scale-[0.98] mt-2"
                    >
                        <Loader2 v-if="isLoading" class="w-5 h-5 animate-spin" />
                        <span v-else>立即注册</span>
                        <UserPlus v-if="!isLoading" class="w-5 h-5" />
                    </button>
                </form>

                <div class="mt-8 text-center">
                    <p class="text-xs text-gray-400">
                        已有账号? <router-link to="/login" class="text-primary font-bold hover:underline">直接登录</router-link>
                    </p>
                </div>
            </div>

            <!-- Right Side: Visual -->
            <div class="hidden lg:flex w-1/2 bg-emerald-600 relative overflow-hidden items-center justify-center p-12">
                <div class="absolute top-0 left-0 w-full h-full bg-[url('https://images.unsplash.com/photo-1521587760476-6c12a4b040da?q=80&w=2000&auto=format&fit=crop')] bg-cover bg-center opacity-20 mix-blend-overlay"></div>
                <div class="absolute top-0 left-0 w-full h-full bg-gradient-to-br from-emerald-600/90 to-teal-900/90"></div>
                
                <div class="relative z-10 text-white max-w-sm">
                    <div class="mb-8 inline-block p-4 rounded-2xl bg-white/10 backdrop-blur-md border border-white/20 shadow-xl">
                        <GraduationCap class="w-12 h-12 text-white" />
                    </div>
                    <h2 class="text-3xl font-bold mb-6 leading-tight">
                        加入我们的学习社区
                    </h2>
                    <ul class="space-y-4 text-emerald-50 text-sm mb-8">
                        <li class="flex items-center gap-3">
                            <BadgeCheck class="w-5 h-5 text-emerald-300" />
                            <span>便捷的在线选座系统</span>
                        </li>
                        <li class="flex items-center gap-3">
                            <BadgeCheck class="w-5 h-5 text-emerald-300" />
                            <span>智能研讨间预约管理</span>
                        </li>
                        <li class="flex items-center gap-3">
                            <BadgeCheck class="w-5 h-5 text-emerald-300" />
                            <span>个人信用积分记录</span>
                        </li>
                    </ul>
                </div>
            </div>
        </div>
     </div>
  </div>
</template>
