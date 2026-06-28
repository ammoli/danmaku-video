<template>
  <div class="min-h-screen bg-background">
    <Sidebar :collapsed="collapsed" @toggle="collapsed = !collapsed" />
    <Header :sidebar-collapsed="collapsed" />
    <main
      class="pt-16 min-h-screen transition-all duration-300"
      :class="collapsed ? 'ml-16' : 'ml-60'"
    >
      <div class="p-6">
        <router-view v-slot="{ Component }">
          <transition name="router-view" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import Sidebar from './Sidebar.vue'
import Header from './Header.vue'

const collapsed = ref(false)
</script>
