<template>
  <router-view />
</template>

<script setup>
</script>

<style>
/* ====== 全局样式重置 ====== */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body, #app {
  width: 100%;
  height: 100%;
  font-family: 'Inter', 'PingFang SC', 'Microsoft YaHei', sans-serif;
  background: #0d1117;
  color: #e8eaf6;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

/* ====== 滚动条美化 ====== */
::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}

::-webkit-scrollbar-track {
  background: rgba(13, 17, 23, 0.5);
}

::-webkit-scrollbar-thumb {
  background: rgba(64, 158, 255, 0.2);
  border-radius: 3px;
}

::-webkit-scrollbar-thumb:hover {
  background: rgba(64, 158, 255, 0.4);
}

/* ====== Element Plus 全局深色覆盖 ====== */
.el-message-box {
  background: #1a1f2e !important;
  border: 1px solid rgba(64, 158, 255, 0.15) !important;
}

.el-message-box__title {
  color: #e8eaf6 !important;
}

.el-message-box__message {
  color: rgba(144, 164, 210, 0.8) !important;
}

.el-message-box__btns .el-button--primary {
  background: linear-gradient(135deg, #409eff, #337ecc) !important;
  border: none !important;
}

.el-overlay-dialog {
  backdrop-filter: blur(4px);
}

/* ====== 下拉菜单深色 ====== */
.el-dropdown-menu {
  background: #1a1f2e !important;
  border: 1px solid rgba(64, 158, 255, 0.15) !important;
}

.el-dropdown-menu__item {
  color: rgba(144, 164, 210, 0.8) !important;
}

.el-dropdown-menu__item:hover {
  background: rgba(64, 158, 255, 0.1) !important;
  color: #409eff !important;
}

/* ====== MessageBox 按钮 ====== */
.el-message-box__btns .el-button {
  background: rgba(20, 30, 70, 0.6) !important;
  border: 1px solid rgba(64, 158, 255, 0.15) !important;
  color: rgba(144, 164, 210, 0.8) !important;
}

/* ====== 分页深色 ====== */
.el-pagination button,
.el-pagination .el-pager li {
  background: rgba(20, 30, 70, 0.6) !important;
  color: rgba(144, 164, 210, 0.7) !important;
}

.el-pagination .el-pager li:hover {
  color: #409eff !important;
}

.el-pagination .el-pager li.is-active {
  background: #409eff !important;
  color: #fff !important;
}

.el-pagination .el-pagination__total,
.el-pagination .el-pagination__jump {
  color: rgba(144, 164, 210, 0.7) !important;
}

.el-pagination .el-pagination__sizes .el-input__wrapper {
  background: rgba(20, 30, 70, 0.6) !important;
  border-color: rgba(64, 158, 255, 0.15) !important;
  box-shadow: none !important;
}

.el-pagination .el-pagination__sizes .el-input__inner {
  color: rgba(144, 164, 210, 0.8) !important;
}
</style>
