<template>
  <div class="app-container">
    <el-form ref="form" :model="form" label-width="120px">
      <el-form-item label="checkpointPath">
        <el-input v-model="form.path" placeholder="/tmp/checkpoint"/>
      </el-form-item>
      <el-form-item label="resume">
      <el-switch v-model="form.resume" active-text="" inactive-text=""/>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="onSubmit">确定</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script>
import { saveCheckpoint } from '@/api/checkpoint'

export default {
  data() {
    return {
      form: {
        path: '/tmp/checkpoint',
        resume: false
      }
    }
  },
  methods: {
    onSubmit() {
      saveCheckpoint({path:this.form.path, resume:this.form.resume}).then(response => {
        this.$message.success('save success!')
        this.$router.push({ path: '/sources/hdfs' })
      }).catch(
        error => {
            this.$message(
                {
                  message: error.message,
                  type: 'error'
                }
            )
        }
      )
    }
  }
}
</script>

<style scoped>
.line{
  text-align: center;
}
</style>

