<template>
  <!-- 用户提供的任意门哆啦A梦图片（已去除棋盘格背景处理为透明 PNG，仅用于学习/演示） -->
  <img class="dora-mascot" :src="doraAvatar" alt="哆啦A梦从任意门里走出来" draggable="false" />
</template>

<script setup>
import doraAvatar from '@/assets/dora-avatar.png'
</script>

<style scoped>
.dora-mascot {
  display: block;
  width: 100%;
  height: auto;
  pointer-events: none;
  user-select: none;
}
</style>
