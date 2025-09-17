<template>
  <div class="app-container">
    <el-form ref="form" :model="form" label-width="120px">

      <el-form-item label="写入模式">
        <el-select v-model="form.writeMode" placeholder="请选择写入模式" style="width: 100%">
          <el-option label="INSERT" value="INSERT"/>
          <el-option label="INSERT IGNORE" value="INSERT IGNORE"/>
          <el-option label="INSERT REPLACE" value="INSERT REPLACE"/>
          <el-option label="INSERT UPDATE" value="INSERT UPDATE"/>
          <el-option label="UPDATE" value="UPDATE"/>
          <el-option label="DELETE" value="DELETE"/>
        </el-select>
      </el-form-item>

      <el-form-item label="batchSize">
        <el-input v-model="form.batchSize" placeholder="2000"/>
      </el-form-item>

      <el-form-item label="忽略悬挂边">
          <el-switch v-model="form.ignoreHangingEdge"></el-switch>
      </el-form-item>

      <el-row :gutter="0" align="middle">
        <el-col :span="3">
          <el-form-item>
            <el-button type="primary" @click="onSubmit">生成配置</el-button>
          </el-form-item>
        </el-col>
        <el-col :span="5">
          <el-form-item>
            <el-button type="primary" @click="onCancel">清空配置</el-button>
          </el-form-item>
        </el-col>
      </el-row>

      <!-- 配置内容显示框 -->
      <el-form-item v-if="form.configString" label="生成的配置">
        <el-input
          type="textarea"
          :rows="20"
          v-model="form.configString"
          placeholder="配置内容将在这里显示"
          readonly
          class="config-textarea"
        >
        </el-input>
        <div style="margin-top: 10px; font-size: 12px; color: #666;">
          共 {{ form.configString.length }} 个字符
        </div>
      </el-form-item>

    </el-form>
  </div>
</template>

<script>
import { generateConfig, cancelConfigs } from '@/api/source'

export default {
  data() {
    return {
      form: {
        batchSize: 2000,
        writeMode: 'INSERT REPLACE',
        ignoreHangingEdge: 'false',
        configString: ''
      },
      loading: false
    }
  },
  methods: {
    onSubmit() {
      generateConfig({
        batchSize: this.form.batchSize,
        writeMode: this.form.writeMode,
        ignoreHangingEdge: this.form.ignoreHangingEdge
        })
        .then(response => {
            if(response.code === 0){
                this.$message.success('配置生成成功!')
                this.form.configString = response.config
            } else {
                this.$message.error(response.msg || '生成配置失败')
            }
        }).catch(error => {
            this.$message({
              message: error.message || '未知错误',
              type: 'error'
            })
        })
        .finally(() => {
            this.loading = false
        })
    },

    onCancel() {
        cancelConfigs().then(response => {
                this.$message.success('清空配置成功')
                this.form.configString = ''
        }).catch(error => {
            this.$message.error(error.message || '未知错误')
        })
    },
    async copyToClipboard() {
      if (!this.form.configString) return

      try {
        await navigator.clipboard.writeText(this.form.configString)
        this.$message.success('已复制到剪贴板')
      } catch (err) {
        // 降级到传统方法
        this.copyToClipboard()
      }
    }
  }
}
</script>

<style scoped>
.line{
  text-align: center;
}
</style>

