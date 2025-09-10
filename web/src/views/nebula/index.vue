<template>
  <div class="app-container">
    <el-form ref="form" :model="form" label-width="120px">

      <el-form-item label="schema">
        <el-select v-model="form.schema" placeholder="please select your schema"
        filterable
        :loading="loadingSchemas"
        @visible-change="onSchemaVisibleChange">
         <el-option
                v-for="item in schemas"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
        </el-select>
      </el-form-item>

      <el-form-item label="graphName" required>
         <el-select v-model="form.graphName" placeholder="please select your graph"
         filterable
         allow-create
         :loading="loadingGraphs"
         @visible-change="onGraphVisibleChange"
         @change="onGraphNameChange"
         class="required-field">
         <el-option
                 v-for="item in graphs"
                 :key="item.value"
                 :label="item.label"
                 :value="item.value"
         />
         </el-select>
      </el-form-item>


      <el-form-item label="preHooks">
        <div v-for="(gql, index) of form.ddl" :key="'gql'+index">
          <el-row>
            <el-form-item>
              <el-col :span="4">
                <el-input v-model="form.ddl[index]" placeholder="gql">
                </el-input>
              </el-col>
              <el-col :span="1">
                <el-button icon="el-icon-plus" @click="addGql">
                </el-button>
              </el-col>
              <el-col :span="1">
                <el-button icon="el-icon-minus" @click="deleteGql(index)">
                </el-button>
              </el-col>
            </el-form-item>
          </el-row>
        </div>
      </el-form-item>

      <el-form-item label="retry times">
          <el-input v-model="form.retryTimes" placeholder="写入失败时重试次数，重试时会拆分单条重试">
          </el-input>
      </el-form-item>

      <el-form-item label="retry interval time">
           <el-input v-model="form.intervalTime" placeholder="重试时的间隔时间">
           </el-input>
      </el-form-item>

      <el-form-item label="data check">
        <el-switch v-model="form.enableDataCheck" />
      </el-form-item>

      <div class="session-config-container">
          <div class="session-header" @click="toggleSessionConfig">
            <i :class="showSessionConfig ? 'el-icon-caret-bottom icon-rotate' : 'el-icon-caret-right icon-normal'"></i>
            <span style="margin-left: 10px; font-weight: bold;">Session配置</span>
          </div>
          <el-collapse-transition>
             <div class="session-content" v-show="showSessionConfig">
             <el-form-item label="connectTimeout">
                <el-input v-model="form.connectTimeout" placeholder="连接建立的超时时间">
                </el-input>
             </el-form-item>

             <el-form-item label="requestTimeout">
                <el-input v-model="form.requestTimeout" placeholder="请求的超时时间">
                </el-input>
             </el-form-item>

             <el-form-item label="timeZone">
                <el-input v-model="form.timeZone" placeholder="UTC">
                </el-input>
             </el-form-item>

             <el-form-item label="dateFormat">
                <el-input v-model="form.dateFormat" placeholder="%Y-%m-%d">
                </el-input>
             </el-form-item>
             <el-form-item label="localDatetimeFormat">
                <el-input v-model="form.localDatetimeFormat" placeholder="%Y-%m-%dT%H:%M:%S">
                </el-input>
             </el-form-item>

             <el-form-item label="zonedDatetimeFormat">
                <el-input v-model="form.zonedDatetimeFormat" placeholder="%Y-%m-%dT%H:%M:%S %z">
                </el-input>
             </el-form-item>

             <el-form-item label="localTimeFormat">
                <el-input v-model="form.localTimeFormat" placeholder="%H:%M:%S">
                </el-input>
             </el-form-item>
             <el-form-item label="zonedTimeFormat">
                <el-input v-model="form.zonedTimeFormat" placeholder="%H:%M:%S %z">
                </el-input>
             </el-form-item>
          </div>
        </el-collapse-transition>
      </div>


      <el-form-item>
        <el-button type="primary" @click="onSubmit" :disabled="!form.graphName">确定</el-button>
        <el-button @click="onCancel">取消</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script>

import { getSchemas } from '@/api/graph'
import { getGraphs } from '@/api/graph'
import { saveNebulaConfig } from '@/api/graph'

export default {
  data() {
    return {
      form: {
        schema: '',
        graphName: '',
        ddl: [''],
        connectTimeout: 6000,
        requestTimeout: 6000,
        retryTimes: 1,
        intervalTime: 0,
        timeZone: '',
        dateFormat: '',
        localDatetimeFormat: '',
        zonedDatetimeFormat: '',
        localTimeFormat: '',
        zonedTimeFormat: '',
        enableDataCheck: false
      },
      schemas: [],
      graphs: [],
      loadingSchemas: false,
      schemaLoaded: false,
      loadingGraphs: false,
      graphLoaded: false,
      showSessionConfig: false
    }
  },
  methods: {
    toggleSessionConfig(){
        this.showSessionConfig = !this.showSessionConfig;
    },
    onSchemaVisibleChange(open){
        if (open && !this.schemaLoaded) {
            this.fetchSchemas()
        }
    },
    onGraphVisibleChange(open){
        if (open) {
            this.fetchGraphs()
        }
    },

    fetchSchemas() {
        this.loadingSchemas = true
        getSchemas({})
            .then(res => {
                const arr = res.schema || []
                this.schemas = arr.map(item => ({
                    label: item,
                    value: item
                }))
                this.schemaLoaded = true
            })
            .catch(err => {
                console.error('fetch schemas error:', err)
            })
            .finally(()=>{
                this.loadingSchemas = false
            })
    },

    fetchGraphs() {
        this.loadingGraphs = true
        getGraphs({schema: this.form.schema})
            .then(res => {
                const arr = res.graph || []
                this.graphs = arr.map(item => ({
                    label: item,
                    value: item
                }))
                this.graphLoaded = true
            })
            .catch(err => {
                console.error('fetch graphs error:', err)
            })
            .finally(()=>{
                this.loadingGraphs = false
            })
    },
    onGraphNameChange(newVal) {
        if(newVal && !this.graphs.find(item => item.value === newVal)) {
            this.graphs.push({label: newVal, value: newVal})
        }
    },

    addGql(){
        this.form.ddl.push('');
    },

    deleteGql(index) {
        if(this.form.ddl.length > 1) {
            this.form.ddl.splice(index, 1);
        }
    },

    saveGraphName() {
        this.$store.commit('setGraphName', this.form.graphName)
    },
    onSubmit() {
        if(!this.form.graphName) {
            this.$message.warning('请配置graphName')
            return
        }
        saveNebulaConfig(this.form)
            .then(res => {
                this.$message.success('Nebula配置提交成功')
                this.saveGraphName()
                this.$router.push({ path: '/error' })
            })
            .catch(err => {
                console.error('save nebula configs error:', err)
            })
    },

    onCancel() {
      this.$message({
        message: 'cancel!',
        type: 'warning'
      })
    }
  }
}
</script>

<style scoped>
.line{
  text-align: center;
}

/* 添加必填字段的红色星号样式 */
:deep(.el-form-item.is-required .el-form-item__label::before) {
  content: '*';
  color: #F56C6C;
  margin-right: 4px;
}

/* 为必填字段添加特殊样式 */
.required-field :deep(.el-input__inner) {
  border-color: #F56C6C;
}

/* 当graphName为空时的高亮提示 */
:deep(.el-form-item.is-required .el-input__inner:placeholder-shown) {
  border-color: #F56C6C;
}
</style>

