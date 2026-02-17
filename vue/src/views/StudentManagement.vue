<script setup>
import { ref, computed, onMounted } from 'vue';
import { Search, ShieldAlert, RotateCcw, Pencil } from 'lucide-vue-next';
import api from '../utils/api';

const searchTerm = ref('');
const students = ref([]);
const isLoading = ref(true);
const showEdit = ref(false);
const editing = ref(null);

const fetchStudents = async () => {
  isLoading.value = true;
  try {
    const response = await api.get('/users', { params: { role: 'student' } });
    // Map backend fields to frontend expected fields if necessary
    students.value = response.data.map(u => ({
        id: u.id,
                name: u.realName || u.username,
                email: u.email || '',
                department: u.department || '',
                major: u.major || '',
                studentId: u.studentId,
                creditScore: u.creditScore,
                role: u.role,
                username: u.username,
                avatar: u.avatar || `https://api.dicebear.com/7.x/avataaars/svg?seed=${u.username}`
    }));
  } catch (error) {
    console.error("Failed to fetch students", error);
  } finally {
    isLoading.value = false;
  }
};

onMounted(() => {
    fetchStudents();
});

const filteredStudents = computed(() => students.value.filter(student => 
  student.name.includes(searchTerm.value) || 
  (student.studentId && student.studentId.includes(searchTerm.value)) ||
  (student.department && student.department.includes(searchTerm.value))
));

const handleResetCredit = async (id) => {
    if(confirm('确定要重置该学生的信用积分为 100 吗？')) {
        try {
            await api.post(`/users/${id}/reset-credit`);
            students.value = students.value.map(s => s.id === id ? { ...s, creditScore: 100 } : s);
            alert("重置成功");
        } catch (error) {
            alert("重置失败");
        }
    }
};

const handleEdit = (student) => {
    editing.value = { ...student };
    showEdit.value = true;
};

const handleSave = async () => {
    if (!editing.value) return;
    try {
        const payload = {
            realName: editing.value.name,
            email: editing.value.email,
            department: editing.value.department,
            major: editing.value.major,
            studentId: editing.value.studentId,
            creditScore: editing.value.creditScore,
            role: editing.value.role,
            avatar: editing.value.avatar,
            username: editing.value.username,
        };
        await api.put(`/users/${editing.value.id}`, payload);
        students.value = students.value.map(s => s.id === editing.value.id ? { ...editing.value } : s);
        showEdit.value = false;
        alert('保存成功');
    } catch (error) {
        alert('保存失败: ' + (error.response?.data?.message || error.message));
    }
};

const getCreditColor = (score) => {
    if (score < 60) return 'text-red-500 bg-red-50 border-red-100';
    if (score < 80) return 'text-amber-500 bg-amber-50 border-amber-100';
    return 'text-green-500 bg-green-50 border-green-100';
};
</script>

<template>
  <div class="space-y-6 animate-fade-in">
      <div class="flex justify-between items-center">
          <h1 class="text-2xl font-bold text-gray-800">学生管理</h1>
          <div class="relative">
              <input 
                  type="text" 
                  placeholder="搜索姓名、学号或院系..." 
                  v-model="searchTerm"
                  class="pl-10 pr-4 py-2.5 bg-white border border-gray-200 rounded-full text-sm w-72 focus:ring-2 focus:ring-primary/20 focus:border-primary transition-all outline-none shadow-sm"
              />
              <Search class="absolute left-3.5 top-2.5 text-gray-400" :size="18" />
          </div>
      </div>

      <div class="bg-white rounded-3xl shadow-sm border border-gray-100 overflow-hidden">
          <div class="overflow-x-auto">
              <table class="w-full">
                  <thead>
                      <tr class="bg-gray-50/50 border-b border-gray-100">
                          <th class="px-6 py-4 text-left text-xs font-semibold text-gray-500 uppercase tracking-wider">学生信息</th>
                          <th class="px-6 py-4 text-left text-xs font-semibold text-gray-500 uppercase tracking-wider">院系 / 专业</th>
                          <th class="px-6 py-4 text-left text-xs font-semibold text-gray-500 uppercase tracking-wider">学号</th>
                          <th class="px-6 py-4 text-left text-xs font-semibold text-gray-500 uppercase tracking-wider">信用积分</th>
                          <th class="px-6 py-4 text-right text-xs font-semibold text-gray-500 uppercase tracking-wider">操作</th>
                      </tr>
                  </thead>
                  <tbody class="divide-y divide-gray-50">
                      <tr v-for="student in filteredStudents" :key="student.id" class="hover:bg-blue-50/30 transition-colors group">
                          <td class="px-6 py-4 whitespace-nowrap">
                              <div class="flex items-center gap-4">
                                  <img class="h-10 w-10 rounded-full object-cover border border-gray-100" :src="student.avatar" alt="" />
                                  <div>
                                      <div class="text-sm font-bold text-gray-900">{{ student.name }}</div>
                                      <div class="text-xs text-gray-500">{{ student.email }}</div>
                                  </div>
                              </div>
                          </td>
                          <td class="px-6 py-4 whitespace-nowrap">
                              <div class="text-sm text-gray-900">{{ student.department }}</div>
                              <div class="text-xs text-gray-500">{{ student.major }}</div>
                          </td>
                          <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500 font-mono">
                              {{ student.studentId }}
                          </td>
                          <td class="px-6 py-4 whitespace-nowrap">
                              <span :class="['px-3 py-1 inline-flex text-xs leading-5 font-bold rounded-full border', getCreditColor(student.creditScore)]">
                                  {{ student.creditScore }}
                              </span>
                          </td>
                          <td class="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                              <div class="flex items-center justify-end gap-2 opacity-0 group-hover:opacity-100 transition-opacity">
                                  <button 
                                      @click="handleEdit(student)"
                                      class="p-2 text-gray-400 hover:text-blue-600 hover:bg-blue-50 rounded-lg transition-colors"
                                      title="编辑信息"
                                  >
                                      <Pencil :size="16" />
                                  </button>
                                  <button 
                                      @click="handleResetCredit(student.id)"
                                      class="p-2 text-gray-400 hover:text-primary hover:bg-blue-50 rounded-lg transition-colors"
                                      title="重置积分"
                                  >
                                      <RotateCcw :size="16" />
                                  </button>
                                  <button 
                                      class="p-2 text-gray-400 hover:text-red-500 hover:bg-red-50 rounded-lg transition-colors"
                                      title="暂停预约权限"
                                  >
                                      <ShieldAlert :size="16" />
                                  </button>
                              </div>
                          </td>
                      </tr>
                  </tbody>
              </table>
          </div>
          <div v-if="filteredStudents.length === 0" class="p-12 text-center text-gray-400">
              未找到匹配的学生信息
          </div>
      </div>
  </div>

    <!-- Edit Modal -->
    <div v-if="showEdit" class="fixed inset-0 z-50 flex items-center justify-center bg-black/40 p-4">
        <div class="bg-white rounded-2xl shadow-2xl w-full max-w-xl p-6 space-y-4">
            <div class="flex justify-between items-center">
                <h3 class="text-lg font-bold text-gray-800">编辑学生信息</h3>
                <button @click="showEdit = false" class="text-gray-400 hover:text-gray-600">✕</button>
            </div>

            <div class="grid grid-cols-2 gap-4">
                <div>
                    <label class="block text-xs text-gray-500 mb-1">姓名</label>
                    <input v-model="editing.name" class="w-full border rounded-lg px-3 py-2 text-sm focus:ring-2 focus:ring-primary/30" />
                </div>
                <div>
                    <label class="block text-xs text-gray-500 mb-1">用户名</label>
                    <input v-model="editing.username" class="w-full border rounded-lg px-3 py-2 text-sm focus:ring-2 focus:ring-primary/30" />
                </div>
                <div>
                    <label class="block text-xs text-gray-500 mb-1">学号</label>
                    <input v-model="editing.studentId" class="w-full border rounded-lg px-3 py-2 text-sm focus:ring-2 focus:ring-primary/30" />
                </div>
                <div>
                    <label class="block text-xs text-gray-500 mb-1">邮箱</label>
                    <input v-model="editing.email" class="w-full border rounded-lg px-3 py-2 text-sm focus:ring-2 focus:ring-primary/30" />
                </div>
                <div>
                    <label class="block text-xs text-gray-500 mb-1">院系</label>
                    <input v-model="editing.department" class="w-full border rounded-lg px-3 py-2 text-sm focus:ring-2 focus:ring-primary/30" />
                </div>
                <div>
                    <label class="block text-xs text-gray-500 mb-1">专业</label>
                    <input v-model="editing.major" class="w-full border rounded-lg px-3 py-2 text-sm focus:ring-2 focus:ring-primary/30" />
                </div>
                <div>
                    <label class="block text-xs text-gray-500 mb-1">角色</label>
                    <input v-model="editing.role" class="w-full border rounded-lg px-3 py-2 text-sm focus:ring-2 focus:ring-primary/30" />
                </div>
                <div>
                    <label class="block text-xs text-gray-500 mb-1">信用分</label>
                    <input type="number" v-model.number="editing.creditScore" min="0" max="100" class="w-full border rounded-lg px-3 py-2 text-sm focus:ring-2 focus:ring-primary/30" />
                </div>
                <div class="col-span-2">
                    <label class="block text-xs text-gray-500 mb-1">头像 URL</label>
                    <input v-model="editing.avatar" class="w-full border rounded-lg px-3 py-2 text-sm focus:ring-2 focus:ring-primary/30" />
                </div>
            </div>

            <div class="flex justify-end gap-3 pt-2">
                <button @click="showEdit = false" class="px-4 py-2 rounded-lg border text-gray-600 hover:bg-gray-50">取消</button>
                <button @click="handleSave" class="px-4 py-2 rounded-lg bg-primary text-white hover:bg-blue-800">保存</button>
            </div>
        </div>
    </div>
</template>
