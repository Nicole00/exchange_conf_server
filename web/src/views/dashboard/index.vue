<template>
  <div class="dashboard-container">
    <div class="dashboard-text">Exchange 可视化配置</div>
  </div>
</template>

<script>
import { mapGetters } from 'vuex'

export default {
  name: 'Exchange',
  computed: {
    ...mapGetters([
      'name'
    ])
  }
}
</script>

<style lang="scss" scoped>
.dashboard {
  &-container {
    margin: 30px;
  }
  &-text {
    font-size: 30px;
    line-height: 46px;
  }
}
</style>
