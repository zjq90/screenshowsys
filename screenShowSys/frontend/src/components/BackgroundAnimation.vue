<template>
  <div class="bg-animation">
    <div class="grid-bg"></div>
    <div class="particles">
      <div 
        v-for="i in 20" 
        :key="i" 
        class="particle"
        :style="getParticleStyle(i)"
      ></div>
    </div>
    <div class="tech-lines">
      <div class="line line-1"></div>
      <div class="line line-2"></div>
      <div class="line line-3"></div>
    </div>
    <div class="corner-decor corner-tl"></div>
    <div class="corner-decor corner-tr"></div>
    <div class="corner-decor corner-bl"></div>
    <div class="corner-decor corner-br"></div>
  </div>
</template>

<script setup>
const getParticleStyle = (index) => {
  const left = Math.random() * 100
  const top = Math.random() * 100
  const delay = Math.random() * 15
  const size = 2 + Math.random() * 3
  
  return {
    left: `${left}%`,
    top: `${top}%`,
    width: `${size}px`,
    height: `${size}px`,
    animationDelay: `${delay}s`
  }
}
</script>

<style scoped>
.particles {
  position: absolute;
  width: 100%;
  height: 100%;
  overflow: hidden;
}

.tech-lines {
  position: absolute;
  width: 100%;
  height: 100%;
  pointer-events: none;
}

.line {
  position: absolute;
  height: 1px;
  background: linear-gradient(90deg, transparent, rgba(0, 212, 255, 0.3), transparent);
}

.line-1 {
  top: 20%;
  width: 100%;
  animation: lineMove 8s linear infinite;
}

.line-2 {
  top: 50%;
  width: 80%;
  left: 10%;
  animation: lineMove 10s linear infinite reverse;
}

.line-3 {
  top: 80%;
  width: 60%;
  left: 20%;
  animation: lineMove 12s linear infinite;
}

@keyframes lineMove {
  0% {
    transform: translateX(-100%);
    opacity: 0;
  }
  10% {
    opacity: 1;
  }
  90% {
    opacity: 1;
  }
  100% {
    transform: translateX(100%);
    opacity: 0;
  }
}

.corner-decor {
  position: absolute;
  width: 30px;
  height: 30px;
  border: 2px solid rgba(0, 212, 255, 0.5);
}

.corner-tl {
  top: 20px;
  left: 20px;
  border-right: none;
  border-bottom: none;
}

.corner-tr {
  top: 20px;
  right: 20px;
  border-left: none;
  border-bottom: none;
}

.corner-bl {
  bottom: 20px;
  left: 20px;
  border-right: none;
  border-top: none;
}

.corner-br {
  bottom: 20px;
  right: 20px;
  border-left: none;
  border-top: none;
}
</style>
