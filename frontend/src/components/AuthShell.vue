<template>
  <div class="auth-page">
    <section class="auth-visual">
      <router-link to="/" class="auth-brand">
        <span class="brand-mark">物</span>
        <span class="brand-copy">
          <strong>社团物资驿站</strong>
          <small>CAMPUS CLUB EQUIPMENT LENDING</small>
        </span>
      </router-link>

      <div class="visual-copy">
        <span class="eyebrow">{{ kicker }}</span>
        <h1>{{ headline }}</h1>
        <p>{{ copy }}</p>
      </div>

      <div class="visual-points">
        <div>
          <span>01</span>
          <div><strong>物资集中管理</strong><small>库存、状态、借用记录一处掌握</small></div>
        </div>
        <div>
          <span>02</span>
          <div><strong>申请全程留痕</strong><small>待审核 → 待领用 → 借用中 → 已归还</small></div>
        </div>
        <div>
          <span>03</span>
          <div><strong>逾期自动标记</strong><small>到期未归还的申请会被特别提醒</small></div>
        </div>
      </div>

      <div class="visual-foot">
        <span>让闲置的物资，流动起来。</span>
        <router-link to="/">返回首页 ↗</router-link>
      </div>
    </section>

    <section class="auth-panel">
      <div class="panel-inner">
        <slot />
      </div>
    </section>
  </div>
</template>

<script setup>
defineProps({
  kicker: { type: String, default: 'WELCOME BACK' },
  headline: { type: String, default: '把物资借给真正需要的人。' },
  copy: { type: String, default: '登录后可以提交借用申请、查看审核进度，并跟踪每一次归还。' }
})
</script>

<style scoped>
.auth-page {
  display: grid;
  min-height: 100vh;
  grid-template-columns: minmax(0, 1.05fr) minmax(430px, 0.95fr);
  background: #fdfbf5;
}

.auth-visual {
  position: relative;
  display: flex;
  overflow: hidden;
  min-height: 100vh;
  flex-direction: column;
  justify-content: space-between;
  padding: 42px 56px 44px;
  color: #f7f1e2;
  background:
    radial-gradient(circle at 88% 8%, rgba(223, 166, 79, 0.26), transparent 28%),
    radial-gradient(circle at 12% 100%, rgba(125, 186, 162, 0.18), transparent 36%),
    linear-gradient(145deg, #0b3327, #154b3a 65%, #1d5542);
}

.auth-visual::after {
  position: absolute;
  inset: 0;
  opacity: 0.2;
  background-image: radial-gradient(#f2dfb0 0.7px, transparent 0.7px);
  background-size: 19px 19px;
  content: "";
  pointer-events: none;
}

.auth-brand,
.visual-copy,
.visual-points,
.visual-foot {
  position: relative;
  z-index: 1;
}

.auth-brand {
  display: flex;
  align-items: center;
  gap: 12px;
}

.brand-copy {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.brand-copy strong {
  font-size: 18px;
  letter-spacing: 0.06em;
}

.brand-copy small {
  color: #adc5ba;
  font-size: 9px;
  letter-spacing: 0.15em;
}

.visual-copy {
  max-width: 530px;
  margin: 80px 0 44px;
}

.visual-copy h1 {
  margin: 20px 0;
  font-family: "STKaiti", "KaiTi", "FangSong", serif;
  font-size: clamp(38px, 4.6vw, 60px);
  line-height: 1.3;
}

.visual-copy p {
  margin: 0;
  color: #c5d7cf;
  font-size: 14px;
  line-height: 1.9;
}

.visual-points {
  display: grid;
  max-width: 480px;
  gap: 16px;
  margin-bottom: 48px;
}

.visual-points > div {
  display: flex;
  gap: 16px;
  padding-top: 14px;
  border-top: 1px solid rgba(242, 232, 208, 0.2);
}

.visual-points span {
  color: var(--cl-gold);
  font-family: Georgia, serif;
  font-size: 17px;
}

.visual-points strong,
.visual-points small {
  display: block;
}

.visual-points strong {
  font-size: 13px;
}

.visual-points small {
  margin-top: 4px;
  color: #a9bfb4;
  font-size: 11px;
}

.visual-foot {
  display: flex;
  justify-content: space-between;
  color: #a9bdb2;
  font-size: 11px;
}

.visual-foot a {
  color: #e7d4ab;
}

.auth-panel {
  display: flex;
  min-height: 100vh;
  align-items: center;
  justify-content: center;
  padding: 42px;
}

.panel-inner {
  width: min(390px, 100%);
}

@media (max-width: 900px) {
  .auth-page {
    grid-template-columns: 1fr;
  }

  .auth-visual {
    min-height: auto;
    padding: 28px;
  }

  .visual-copy {
    margin: 38px 0 28px;
  }

  .visual-copy h1 {
    font-size: 38px;
  }

  .visual-points {
    display: none;
  }

  .visual-foot {
    margin-top: 30px;
  }

  .auth-panel {
    min-height: auto;
    padding: 34px 26px 48px;
  }
}
</style>
