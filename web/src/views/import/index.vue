<template>
  <div class="app-container">
    <el-form ref="form" :model="form" label-width="120px">

      <el-form-item label="导入进程数">
        <el-input v-model="form.executorNum" placeholder="指定导入进程数" style="width: 100%">
        </el-input>
      </el-form-item>

      <el-form-item label="导入线程数">
        <el-input v-model="form.executorCore" placeholder="每个进程的线程数"/>
      </el-form-item>

      <el-form-item>
        <el-button type="primary" @click="onSubmit">提交导入</el-button>
      </el-form-item>

      <!-- 配置内容显示框 -->
      <el-form-item v-if="form.configString" label="导入结果">
        <el-input
          type="textarea"
          :rows="20"
          v-model="form.importRes"
          placeholder="导入结果将在这里显示"
          readonly
          class="config-textarea"
        >
        </el-input>

      </el-form-item>

    </el-form>
  </div>
</template>

<script>
import { importData } from '@/api/source'

export default {
  data() {
    return {
      form: {
        executorNum: 10,
        executorCore: 10,
        importRes: ''
      },
      submit: false
    }
  },
  methods: {
    onSubmit() {
      if(this.submit){
        this.$message.info('请勿重复提交')
        return
      }
      this.submit = true
      importData({
        executorNum: this.form.executorNum,
        executorCore: this.form.executorCore
        })
        .then(response => {
            importRes = response.res
        }).catch(error => {
            this.$message({
              message: error.message || '未知错误',
              type: 'error',
              duration: 2000
            })
        })
        .finally(() => {
            this.submit = false
        })
    }
  }
}
</script>

<style scoped>
.line{
  text-align: center;
}
</style>

