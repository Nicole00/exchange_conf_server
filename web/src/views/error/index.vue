<template>
  <div class="app-container">
    <el-form ref="form" :model="form" label-width="120px">
      <el-form-item label="error path">
        <el-input v-model="form.path" placeholder="/tmp/errors"/>
      </el-form-item>
      <el-form-item label="max error records">
      <el-input v-model="form.records" placeholder="1000" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="onSubmit">确定</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script>
import { saveErrors } from '@/api/error'

export default {
  data() {
    return {
      form: {
        path: '/tmp/errors',
        records: '1000'
      }
    }
  },
  methods: {
    onSubmit() {
      saveErrors({path: this.form.path, records:this.form.records}).then(response => {
        this.$message.success('save success!')
        this.$router.push({ path: '/checkpoint' })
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

