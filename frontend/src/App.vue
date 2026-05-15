<template>
  <el-container style="height: 100vh">
    <el-aside width="200px" style="background-color: #2f4050">
      <div style="padding: 20px; color: white; font-size: 18px; font-weight: bold; text-align: center">
        设备巡检系统
      </div>
      <el-menu
        :default-active="activeMenu"
        router
        background-color="#2f4050"
        text-color="#fff"
        active-text-color="#1890ff"
      >
        <el-menu-item index="/">
          <el-icon><HomeFilled /></el-icon>
          <span>系统首页</span>
        </el-menu-item>
        <el-menu-item index="/devices">
          <el-icon><Tools /></el-icon>
          <span>设备管理</span>
        </el-menu-item>
        <el-menu-item index="/tasks">
          <el-icon><List /></el-icon>
          <span>巡检任务</span>
        </el-menu-item>
        <el-menu-item index="/workorders">
          <el-icon><Document /></el-icon>
          <span>维修工单</span>
        </el-menu-item>
        <el-menu-item index="/parts">
          <el-icon><Box /></el-icon>
          <span>备件管理</span>
        </el-menu-item>
        <el-menu-item index="/personnel">
          <el-icon><User /></el-icon>
          <span>人员管理</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header style="background-color: #fff; border-bottom: 1px solid #e6e6e6; display: flex; justify-content: space-between; align-items: center">
        <span style="font-size: 20px; font-weight: bold">{{ pageTitle }}</span>
        <el-dropdown>
          <span class="el-dropdown-link" style="cursor: pointer">
            <el-icon><UserFilled /></el-icon>
            管理员
          </span>
        </el-dropdown>
      </el-header>
      <el-main style="background-color: #f0f2f5">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const activeMenu = computed(() => route.path)

const pageTitle = computed(() => {
  const titles = {
    '/': '系统首页',
    '/devices': '设备管理',
    '/tasks': '巡检任务',
    '/workorders': '维修工单',
    '/parts': '备件管理',
    '/personnel': '人员管理'
  }
  return titles[route.path] || '设备巡检维修系统'
})
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}
body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
}
</style>