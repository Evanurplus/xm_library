<template>
  <div class="space-y-6 animate-fade-in">
      <h1 class="text-2xl font-bold text-gray-800">规则设置</h1>
      
      <div class="bg-white rounded-3xl p-8 shadow-sm border border-gray-100 max-w-2xl">
          <h2 class="text-lg font-bold text-gray-800 mb-6 pb-2 border-b border-gray-100">开馆时间设置</h2>
          <div class="grid grid-cols-2 gap-6 mb-6">
              <div>
                  <label class="block text-sm font-medium text-gray-700 mb-2">开馆时间</label>
                  <input type="time" class="w-full bg-gray-50 border border-gray-200 rounded-xl px-4 py-2" value="08:00" />
              </div>
              <div>
                  <label class="block text-sm font-medium text-gray-700 mb-2">闭馆时间</label>
                  <input type="time" class="w-full bg-gray-50 border border-gray-200 rounded-xl px-4 py-2" value="22:30" />
              </div>
          </div>

          <h2 class="text-lg font-bold text-gray-800 mb-6 pb-2 border-b border-gray-100 mt-8">预约规则</h2>
          <div class="space-y-4">
              <div class="flex items-center justify-between">
                  <span class="text-gray-700">允许提前预约天数</span>
                  <select class="bg-gray-50 border-gray-200 rounded-lg p-2 text-sm">
                      <option>1 天</option>
                      <option>2 天</option>
                      <option>3 天</option>
                  </select>
              </div>
              <div class="flex items-center justify-between">
                  <span class="text-gray-700">签到保留时间 (分钟)</span>
                  <input type="number" class="w-20 bg-gray-50 border border-gray-200 rounded-lg p-2 text-sm text-right" value="30" />
              </div>
              <div class="flex items-center justify-between">
                  <span class="text-gray-700">最低信用分要求</span>
                  <input type="number" class="w-20 bg-gray-50 border border-gray-200 rounded-lg p-2 text-sm text-right" value="60" />
              </div>
          </div>

          <div class="mt-8 pt-6">
              <button class="bg-primary text-white px-6 py-2 rounded-xl hover:bg-blue-800 transition-colors">
                  保存设置
              </button>
          </div>
      </div>
  </div>
</template>
