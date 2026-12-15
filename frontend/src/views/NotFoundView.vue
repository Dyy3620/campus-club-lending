<template>
  <div class="not-found">
    <div class="not-found-card">
      <span class="code">404</span>
      <span class="eyebrow">LOST IN THE STORE</span>
      <h1>这件物资好像不在货架上。</h1>
      <p>你访问的页面不存在，回到物资大厅继续看看。</p>
      <router-link to="/" class="cl-button">返回首页</router-link>
    </div>
  </div>
</template>

<style scoped>
.not-found {
  display: grid;
  min-height: 100vh;
  place-items: center;
  padding: 30px;
  background:
    radial-gradient(circle at 80% 10%, rgba(223, 166, 79, 0.2), transparent 25%),
    var(--cl-cream);
}

.not-found-card {
  max-width: 520px;
  padding: 46px;
  border: 1px solid var(--cl-line);
  border-radius: 22px;
  background: rgba(255, 255, 255, 0.8);
  box-shadow: var(--cl-shadow);
  text-align: center;
}

.code {
  display: block;
  color: var(--cl-brand);
  font-family: Georgia, serif;
  font-size: 90px;
  line-height: 1;
}

.not-found-card .eyebrow {
  margin-top: 18px;
}

.not-found-card h1 {
  margin: 14px 0 10px;
  font-family: "STKaiti", "KaiTi", serif;
  font-size: 33px;
}

.not-found-card p {
  margin: 0 0 24px;
  color: var(--cl-muted);
  font-size: 13px;
}
</style>
