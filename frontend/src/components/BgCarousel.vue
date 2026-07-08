<template>
  <div class="bg-carousel">
    <div
      class="bg-slide"
      :style="{ backgroundImage: `url(${images[0] || ''})` }"
    />
  </div>
</template>

<script setup>
const props = defineProps({
  images: { type: Array, default: () => [] },
})
</script>

<style>
.bg-carousel {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 0;
  pointer-events: none;
}
.bg-slide {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-size: 100% 100%;
  background-position: center;
  background-repeat: no-repeat;
  transition: opacity 1.5s ease;
}
</style>
