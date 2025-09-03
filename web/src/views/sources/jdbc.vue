<template>
  <div class="app-container">
    <el-form ref="form" :model="form" label-width="120px">

    <el-button type="primary class="add-path-btn" @click="addPath">
        <i class="el-icon-plus"></i>添加文件
    </el-button>

    <div v-for="(path, index) in paths" :key="index" class="path-container">
        <div class="path-header">
            <el-input v-model="path.path" placeholder="请输入HDFS路径" style="width: 300px; margin-right: 15px;">
                <template slot="prepend">hdfs://</template>
            </el-input>

            <el-radio-group v-model="path.type" @change="loadSampleData(path)">
                <el-radio-button label="node">Node</el-radio-button>
                <el-radio-button label="edge">Edge</el-radio-button>
            </el-radio-group>

            <el-select v-model="path.selectedTypes" multiple placeholder="选择类型" style="width: 250px; margin-left: 15px;"
            v-if="path.type && types[path.type]">
                 <el-option
                    v-for="item in types[path.type]"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value">
                 </el-option>
            </el-select>

            <el-button type="text" style="margin-left: auto;" @click="togglePathDetails(index)">
                <i class="el-icon-arrow-down expand-icon" :class="{rotated: path.expanded}"></i>
            </el-button>

            <el-button type="danger" icon="el-icon-delete" circle style="margin-left: 10px;"
                 @click="removePath(index)"></el-button>
            </div>

                <el-collapse-transition>
                    <div class="path-details" v-show="path.expanded">
                        <el-form label-width="100px">
                            <el-form-item label="Header">
                                <el-switch v-model="path.hasHeader" active-text="有表头" inactive-text="无表头"></el-switch>
                            </el-form-item>
                            <el-form-item label="Delimiter">
                                <el-select v-model="path.delimiter" placeholder="请选择分隔符" style="width: 120px;">
                                    <el-option label="逗号 (,)" value=","></el-option>
                                    <el-option label="制表符 (\\t)" value="\t"></el-option>
                                    <el-option label="分号 (;)" value=";"></el-option>
                                    <el-option label="竖线 (|)" value="|"></el-option>
                                    <el-option label="自定义" value="custom"></el-option>
                                </el-select>
                                <el-input v-model="path.customDelimiter" placeholder="输入自定义分隔符"
                                          style="width: 150px; margin-left: 10px;"
                                          v-if="path.delimiter === 'custom'"></el-input>
                            </el-form-item>
                            <el-form-item>
                                <el-button type="primary" @click="loadColumns(path)">解析列信息</el-button>
                            </el-form-item>
                        </el-form>
                        <div class="column-mapping" v-if="path.columns && path.columns.length > 0">
                            <h4>列映射配置</h4>
                            <table class="mapping-table">
                                <thead>
                                    <tr>
                                        <th width="40%">CSV文件列名</th>
                                        <th width="60%">映射到{{path.type === 'node' ? '节点' : '边'}}属性</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <tr v-for="(column, colIndex) in path.columns" :key="colIndex">
                                        <td>{{ column.name }} <span v-if="column.sample">(示例: {{ column.sample }})</span></td>
                                        <td>
                                            <el-select v-model="column.mappedTo" placeholder="选择映射属性" style="width: 100%;">
                                                <el-option-group :label="path.type === 'node' ? '节点属性' : '边属性'">
                                                    <el-option
                                                        v-for="attr in (path.type === 'node' ? nodeAttributes : edgeAttributes)"
                                                        :key="attr.value"
                                                        :label="attr.label"
                                                        :value="attr.value">
                                                    </el-option>
                                                </el-option-group>
                                                <el-option-group label="特殊字段">
                                                    <el-option value="ignore">忽略此列</el-option>
                                                    <el-option value="vertexId" v-if="path.type === 'node'">顶点ID</el-option>
                                                    <el-option value="sourceVertexId" v-if="path.type === 'edge'">源顶点ID</el-option>
                                                    <el-option value="targetVertexId" v-if="path.type === 'edge'">目标顶点ID</el-option>
                                                                                      <el-option value="edgeId" v-if="path.type === 'edge'">边ID</el-option>
                                                                                  </el-option-group>
                                                                              </el-select>
                                                                          </td>
                                                                      </tr>
                                                                  </tbody>
                                                              </table>
                                                          </div>
                                                      </div>
                                                  </el-collapse-transition>
                                              </div>

                                              <div class="footer-buttons">
                                                  <el-button type="primary" @click="submitConfig" :disabled="paths.length === 0">提交配置</el-button>
                                                  <el-button @click="resetConfig">重置</el-button>
                                              </div>
                                          </div>
                                      </div>


    </el-form>
  </div>
</template>

<script>

import { getNodeTypes } from '@/api/graph'
import { getEdgeTypes } from '@/api/graph'
import { saveNebulaConfig } from '@/api/graph'

export default {
  data() {
    return {
      form: {
        type: 'hdfs',
        path: '',
        format: '',
        header: false,
        delimiter: ','
      }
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

    addGql(){
        this.form.preHooks.push({gql: ''});
    },

    deleteGql(index) {
        if(this.form.preHooks.length > 1) {
            this.form.preHooks.slice(index, 1);
        }
    },

    onSubmit() {
        saveNebulaConfig(this.form)
            .then(res => {
                this.$message('save success')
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
</style>

