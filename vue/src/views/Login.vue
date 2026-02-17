<script setup lang="ts">
import { ref, watch } from 'vue';
import { useRouter } from 'vue-router';
import { BookOpen, User, Lock, ArrowRight, ShieldCheck, GraduationCap, Loader2 } from 'lucide-vue-next';
import { APP_NAME } from '@/utils/constants';
import api from '@/utils/api';

const router = useRouter();

const username = ref('');
const password = ref('');
const isLoading = ref(false);
const loginType = ref<'student' | 'admin'>('student');
const rememberMe = ref(false);

const handleLogin = async () => {
  if (!username.value || !password.value) return;

  isLoading.value = true;
  try {
    const response = await api.post('/auth/login', {
        username: username.value,
        password: password.value
    });
    
    const data = response.data;
    const user = data.user || data.data?.user;
    const token = data.token || data.data?.token;

    if (user && token) {
         // Verify Role if user selected a specific role tab
         const role = user.role ? user.role.toLowerCase() : '';
         if (loginType.value === 'admin' && role !== 'admin') {
             alert('该账号不是管理员账号');
             isLoading.value = false;
             return;
         }
         
         localStorage.setItem('token', token);
         localStorage.setItem('user', JSON.stringify(user));
         
         // Redirect
         if (role === 'admin') {
             router.push('/dashboard');
         } else {
             router.push('/announcements');
         }
    } else {
         alert('登录返回数据异常');
    }

  } catch (error: any) {
    console.error('Login failed', error);
    // Support previous error handling logic
    const msg = error.response?.data?.message || error.message || '用户名或密码错误';
    alert('登录失败: ' + msg);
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
            
            <!-- Left Side: Login Form -->
            <div class="w-full lg:w-1/2 p-8 md:p-12 flex flex-col justify-center relative">
                <div class="mb-8">
                    <div class="flex items-center gap-2 text-primary font-bold text-xl mb-6">
                        <div class="bg-primary/10 p-2 rounded-lg">
                            <BookOpen class="w-6 h-6 text-primary" />
                        </div>
                        <span>{{ APP_NAME }}</span>
                    </div>
                    <h1 class="text-3xl font-bold text-gray-800 mb-2">欢迎回来 👋</h1>
                    <p class="text-gray-500 text-sm">请输入您的账号密码进行登录</p>
                </div>

                <!-- Role Switcher -->
                <div class="bg-gray-100 p-1 rounded-xl flex mb-8">
                    <button 
                        @click="loginType = 'student'"
                        class="flex-1 flex items-center justify-center gap-2 py-2.5 rounded-lg text-sm font-medium transition-all duration-300"
                        :class="loginType === 'student' ? 'bg-white text-primary shadow-sm' : 'text-gray-500 hover:text-gray-700'"
                    >
                        <GraduationCap class="w-4 h-4" />
                        学生登录
                    </button>
                    <button 
                        @click="loginType = 'admin'"
                        class="flex-1 flex items-center justify-center gap-2 py-2.5 rounded-lg text-sm font-medium transition-all duration-300"
                        :class="loginType === 'admin' ? 'bg-white text-primary shadow-sm' : 'text-gray-500 hover:text-gray-700'"
                    >
                        <ShieldCheck class="w-4 h-4" />
                        管理员
                    </button>
                </div>

                <form @submit.prevent="handleLogin" class="space-y-5">
                    <div class="space-y-1.5">
                        <label class="text-xs font-semibold text-gray-600 ml-1">账号/学号</label>
                        <div class="relative group">
                            <div class="absolute left-4 top-1/2 -translate-y-1/2 text-gray-400 group-focus-within:text-primary transition-colors">
                                <User class="w-5 h-5" />
                            </div>
                            <input 
                                v-model="username" 
                                type="text" 
                                class="w-full bg-gray-50 border border-gray-200 rounded-xl py-3 pl-12 pr-4 text-sm focus:outline-none focus:bg-white focus:border-primary focus:ring-4 focus:ring-primary/10 transition-all"
                                :placeholder="loginType === 'admin' ? '请输入管理员账号' : '请输入学号'"
                            />
                        </div>
                    </div>

                    <div class="space-y-1.5">
                        <label class="text-xs font-semibold text-gray-600 ml-1">密码</label>
                        <div class="relative group">
                            <div class="absolute left-4 top-1/2 -translate-y-1/2 text-gray-400 group-focus-within:text-primary transition-colors">
                                <Lock class="w-5 h-5" />
                            </div>
                            <input 
                                v-model="password" 
                                type="password" 
                                class="w-full bg-gray-50 border border-gray-200 rounded-xl py-3 pl-12 pr-4 text-sm focus:outline-none focus:bg-white focus:border-primary focus:ring-4 focus:ring-primary/10 transition-all"
                                placeholder="请输入密码"
                            />
                        </div>
                    </div>

                    <div class="flex items-center justify-between text-xs text-gray-500 mt-2">
                        <label class="flex items-center gap-2 cursor-pointer hover:text-gray-700">
                            <input type="checkbox" v-model="rememberMe" class="rounded border-gray-300 text-primary focus:ring-primary" />
                            记住我
                        </label>
                        <a href="#" class="hover:text-primary transition-colors">忘记密码?</a>
                    </div>

                    <button 
                        type="submit" 
                        :disabled="isLoading"
                        class="w-full bg-gradient-to-r from-blue-600 to-blue-700 hover:from-blue-700 hover:to-blue-800 text-white font-bold py-3.5 rounded-xl shadow-lg shadow-blue-500/30 flex items-center justify-center gap-2 transition-all transform active:scale-[0.98]"
                    >
                        <Loader2 v-if="isLoading" class="w-5 h-5 animate-spin" />
                        <span v-else>立即登录</span>
                        <ArrowRight v-if="!isLoading" class="w-5 h-5" />
                    </button>
                </form>

                <div class="mt-8 text-center">
                    <p class="text-xs text-gray-400">
                        未注册? <router-link to="/register" class="text-primary font-bold hover:underline">联系管理员开通</router-link>
                    </p>
                </div>
            </div>

            <!-- Right Side: Visual -->
            <div class="hidden lg:flex w-1/2 bg-blue-600 relative overflow-hidden items-center justify-center p-12">
                <div class="absolute top-0 left-0 w-full h-full bg-[url('https://images.unsplash.com/photo-1507842217343-583bb726ccbe?q=80&w=2000&auto=format&fit=crop')] bg-cover bg-center opacity-20 mix-blend-overlay"></div>
                <div class="absolute top-0 left-0 w-full h-full bg-gradient-to-br from-blue-600/90 to-indigo-900/90"></div>
                
                <div class="relative z-10 text-white max-w-sm">
                    <div class="mb-8 inline-block p-4 rounded-2xl bg-white/10 backdrop-blur-md border border-white/20 shadow-xl">
                        <component 
                            :is="loginType === 'student' ? BookOpen : ShieldCheck" 
                            class="w-12 h-12 text-white" 
                        />
                    </div>
                    <h2 class="text-3xl font-bold mb-6 leading-tight">
                        {{ loginType === 'student' ? '开启您的智慧学习之旅' : '高效能图书馆后台管理' }}
                    </h2>
                    <p class="text-blue-100 text-sm leading-relaxed mb-8 opacity-90">
                        {{ loginType === 'student' 
                            ? '实时座位预约、研讨间预定、信用积分查询，一站式图书馆服务体验。' 
                            : '全面掌控馆内资源、实时数据监控、用户行为分析，打造现代化智慧图书馆。' 
                        }}
                    </p>
                    
                    <div class="flex gap-2">
                        <div class="h-1.5 w-12 rounded-full transition-colors duration-300" :class="loginType === 'student' ? 'bg-white' : 'bg-white/20'"></div>
                        <div class="h-1.5 w-8 rounded-full transition-colors duration-300" :class="loginType === 'student' ? 'bg-white/20' : 'bg-white'"></div>
                    </div>
                </div>

                <!-- Floating circles background effect -->
                <div class="absolute -bottom-24 -right-24 w-64 h-64 border-2 border-white/10 rounded-full"></div>
                <div class="absolute -bottom-16 -right-16 w-64 h-64 border-2 border-white/10 rounded-full"></div>
            </div>
        </div>
        
        <p class="fixed bottom-6 text-xs text-gray-400">
            © 2024 {{ APP_NAME }} Library Management System. All rights reserved.
        </p>
     </div>
  </div>
</template>
