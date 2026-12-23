<template>
  <!-- 哆啦A梦风格吉祥物（纯 SVG，无外部图片依赖） -->
  <svg class="dora-mascot" viewBox="0 0 220 220" role="img" aria-label="任意门吉祥物">
    <defs>
      <linearGradient id="doraHeadGrad" x1="0%" y1="0%" x2="100%" y2="100%">
        <stop offset="0%" stop-color="#4fc3ff" />
        <stop offset="100%" stop-color="#0a7bd8" />
      </linearGradient>
    </defs>
    <!-- 蓝色圆脑袋 -->
    <circle cx="110" cy="106" r="94" fill="url(#doraHeadGrad)" stroke="#075e9f" stroke-width="4" />
    <!-- 白色脸颊 -->
    <ellipse cx="110" cy="119" rx="76" ry="70" fill="#ffffff" stroke="#075e9f" stroke-width="3" />
    <!-- 眼睛 -->
    <ellipse cx="86" cy="82" rx="20" ry="27" fill="#ffffff" stroke="#123c5a" stroke-width="3" />
    <ellipse cx="134" cy="82" rx="20" ry="27" fill="#ffffff" stroke="#123c5a" stroke-width="3" />
    <circle cx="93" cy="88" r="6.5" fill="#123c5a" />
    <circle cx="127" cy="88" r="6.5" fill="#123c5a" />
    <circle cx="95" cy="85" r="2.2" fill="#ffffff" />
    <circle cx="129" cy="85" r="2.2" fill="#ffffff" />
    <!-- 红鼻子 -->
    <circle cx="110" cy="108" r="9" fill="#e63946" stroke="#123c5a" stroke-width="2" />
    <circle cx="107" cy="105" r="2.4" fill="#ffffff" opacity="0.8" />
    <!-- 嘴巴 -->
    <path
      d="M110 118 V133 M110 133 Q91 148 73 130 M110 133 Q129 148 147 130"
      fill="none"
      stroke="#123c5a"
      stroke-width="3"
      stroke-linecap="round"
    />
    <!-- 胡须 -->
    <path
      d="M70 104 L44 98 M70 114 L42 114 M72 124 L46 132"
      fill="none"
      stroke="#123c5a"
      stroke-width="2.5"
      stroke-linecap="round"
    />
    <path
      d="M150 104 L176 98 M150 114 L178 114 M148 124 L174 132"
      fill="none"
      stroke="#123c5a"
      stroke-width="2.5"
      stroke-linecap="round"
    />
    <!-- 红色项圈 + 黄色铃铛 -->
    <rect x="42" y="168" width="136" height="16" rx="8" fill="#e63946" />
    <circle cx="110" cy="186" r="15" fill="#ffc93c" stroke="#123c5a" stroke-width="2.5" />
    <path d="M98 184 H122 M110 184 V196" fill="none" stroke="#123c5a" stroke-width="2.2" stroke-linecap="round" />
  </svg>
</template>

<script setup></script>

<style scoped>
.dora-mascot {
  display: block;
  width: 100%;
  height: auto;
}
</style>
