---
layout: home
description: Documentation for HAL Foundation — the next-generation management console for WildFly and JBoss EAP.

hero:
    name: HAL Foundation
    tagline: Next-generation HAL management console for WildFly and JBoss EAP
    actions:
        - theme: brand
          text: Features
          link: /features/overview
        - theme: alt
          text: Get Started
          link: /editions/halop
        - theme: alt
          text: GitHub
          link: https://github.com/hal/foundation
---

<script setup>
import { withBase } from 'vitepress'
</script>

<div class="hero-screenshot">
  <img class="light-only" :src="withBase('/dashboard.png')" alt="HAL Dashboard">
  <img class="dark-only" :src="withBase('/dashboard-dark.png')" alt="HAL Dashboard">
</div>

<style>
.hero-screenshot {
  max-width: 1152px;
  margin: 0 auto;
}

.hero-screenshot img {
  width: 100%;
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.12);
}

.dark .hero-screenshot img {
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.4);
}

.hero-screenshot .dark-only {
  display: none;
}

.dark .hero-screenshot .light-only {
  display: none;
}

.dark .hero-screenshot .dark-only {
  display: block;
}
</style>
