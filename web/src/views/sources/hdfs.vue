<template>
  <div class="app-container" style="padding:20px">

      <!-- 遍历每条路径配置 -->
      <div
        v-for="(item, idx) in paths"
        :key="idx"
        class="path-item"
        style="border:1px solid #ebeef5; padding:16px; margin-bottom:20px; position:relative;"
      >
        <!-- 删除整条路径配置 -->
        <el-button
          type="danger"
          icon="el-icon-delete"
          circle
          size="mini"
          style="position:absolute; top:12px; right:12px"
          @click="removePath(idx)"
        ></el-button>

        <!-- 第一行：HDFS 路径 + 类型 + 折叠按钮 -->
        <el-row :gutter="10" align="middle">
          <el-col :span="10">
            <el-input
              v-model="item.path"
              placeholder="请输入HDFS路径"
              style="width:100%">
              <template #prepend>path</template>
            </el-input>
          </el-col>

          <el-col :span="8">
             <el-select v-model="item.selectedType" placeholder="选择Nebula 节点或边类型"
             :loading="typesLoading"
             style="width:100%" clearable @change="onTypeChange(item)">
                <!-- Node类型分组 -->
                <el-option-group label="NODE类型" v-if="nodeTypes && nodeTypes.length">
                    <el-option
                    v-for="type in nodeTypes"
                    :key="type"
                    :label="type"
                    :value="type">
                        <span style="float: left">{{ type }}</span>
                    </el-option>
                </el-option-group>

                <!-- Edge类型分组 -->
                <el-option-group label="EDGE类型" v-if="edgeTypes && edgeTypes.length">
                   <el-option
                    v-for="type in edgeTypes"
                    :key="type"
                    :label="type"
                    :value="type">
                        <span style="float: left">{{ type }}</span>
                    </el-option>
                </el-option-group>
             </el-select>
          </el-col>
        </el-row>

        <el-button
          type="text"
          @click="toggleDetails(idx)"
          style="padding:0; color:#409EFF">
          <i
            class="el-icon-arrow-down"
            :class="{ rotated: item.expanded }"
            style="transition: transform .3s"
          ></i>
          配置映射
        </el-button>

        <!-- 折叠面板 -->
        <el-collapse-transition>
          <div v-show="item.expanded" style="margin-top:16px; padding-top:16px; border-top:1px solid #ebeef5;">
            <!-- 文件格式 -->
            <el-form label-width="80px">
              <el-form-item label="文件格式">
                <el-radio-group v-model="item.format">
                  <el-radio label="csv">CSV</el-radio>
                  <el-radio label="json">JSON</el-radio>
                </el-radio-group>
              </el-form-item>

              <!-- CSV 专属配置 -->
              <template v-if="item.format==='csv'">
                <el-row :gutter="5" align="middle" class="demo-row compact-layout">
                  <el-col :span="9">
                    <el-form-item label="Header">
                      <el-switch v-model="item.hasHeader"></el-switch>
                    </el-form-item>
                  </el-col>
                  <el-col :span="10">
                    <el-form-item label="Delimiter">
                        <el-select v-model="item.delimiter" placeholder="请选择分隔符" style="width:150px">
                            <el-option label="逗号 (,)" value=","></el-option>
                            <el-option label="制表符 (\t)" value="\t"></el-option>
                            <el-option label="分号 (;)" value=";"></el-option>
                            <el-option label="竖线 (|)" value="|"></el-option>
                            <el-option label="自定义" value="custom"></el-option>
                        </el-select>
                        <el-input
                            v-if="item.delimiter==='custom'"
                            v-model="item.customDelimiter"
                            placeholder="输入自定义分隔符"
                            style="width:120px; margin-left:10px"
                        ></el-input>
                    </el-form-item>
                  </el-col>
                </el-row>
              </template>

              <!-- 解析列信息按钮 -->
              <el-form-item>
                <el-button
                  type="primary"
                  @click="parseColumns(item)"
                  :loading="item.loadingColumns"
                  :disabled="!item.path"
                >
                  {{ item.loadingColumns ? '解析中...' : '配置映射信息' }}
                </el-button>
              </el-form-item>
            </el-form>

            <div v-if="isEdgeType(item.selectedType) && item.columns && item.columns.length" class="edge-mapping">
             <!-- 源点映射 -->
             <h5>源点类型映射</h5>
               <el-table :data="item.sourceMapping" border style="width: 100%;" stripe>
                 <el-table-column prop="name" label="源字段" min-width="50">
                    <template #default="scope">
                       <el-select v-model="scope.row.sourceField" placeholder="选择源字段" style="width:100%">
                          <el-option
                             v-for="(col,index) in item.columns"
                             :key="col"
                             :label="`${col} (${item.firstRowValues[index]})`"
                             :value="col">
                          </el-option>
                       </el-select>
                    </template>
                 </el-table-column>

                 <el-table-column label="源点类型的主键属性">
                    <template #default="scope">
                       <el-select v-model="scope.row.nebulaField" placeholder="选择主键属性" style="width:100%">
                          <el-option
                            v-for="pk in item.sourceNodePks"
                            :key="pk"
                            :label="pk"
                            :value="pk">
                          </el-option>
                       </el-select>
                    </template>
                 </el-table-column>

                 <el-table-column label="操作" width="80" align="center" v-if="item.sourceMapping.length > 1">
                   <template #default="scope">
                     <el-button
                       type="text"
                       icon="el-icon-delete"
                       @click="removeSourceMapping(item, scope.$index)"
                     ></el-button>
                   </template>
                 </el-table-column>
               </el-table>

               <el-button
                 type="text"
                 icon="el-icon-plus"
                 @click="addSourceMapping(item)"
                 style="margin-top: 10px;"
                 v-if="item.sourceMapping.length < item.sourceNodePks.length">
                 添加源点映射
               </el-button>

               <!-- 目标点映射 -->
               <h5 style="margin-top: 20px;">目标点类型映射</h5>
               <el-table :data="item.targetMapping" border style="width: 100%;" stripe>
                 <el-table-column prop="name" label="源字段" min-width="50">
                   <template #default="scope">
                     <el-select v-model="scope.row.sourceField" placeholder="选择源字段" style="width:100%">
                       <el-option
                         v-for="(col,index) in item.columns"
                         :key="col"
                         :label="`${col} (${item.firstRowValues[index]})`"
                         :value="col">
                       </el-option>
                     </el-select>
                   </template>
                 </el-table-column>

                 <el-table-column label="目标点类型的主键">
                   <template #default="scope">
                     <el-select v-model="scope.row.nebulaField" placeholder="选择主键属性" style="width:100%">
                       <el-option
                         v-for="pk in item.targetNodePks"
                         :key="pk"
                         :label="pk"
                         :value="pk">
                       </el-option>
                     </el-select>
                   </template>
                 </el-table-column>

                 <el-table-column label="操作" width="80" align="center" v-if="item.targetMapping.length > 1">
                   <template #default="scope">
                     <el-button
                       type="text"
                       icon="el-icon-delete"
                       @click="removeTargetMapping(item, scope.$index)"
                     ></el-button>
                   </template>
                 </el-table-column>
               </el-table>

               <el-button
                 type="text"
                 icon="el-icon-plus"
                 @click="addTargetMapping(item)"
                 style="margin-top: 10px;"
                 v-if="item.targetMapping.length < item.targetNodePks.length">
                 添加目标点映射
               </el-button>
             </div>

            <!-- 列映射表格 -->
            <div v-if="item.columns && item.columns.length > 0" style="margin-top:20px">
              <h5>属性映射</h5>
              <el-table :data="item.attrMapping" border style="width: 100%;" stripe>
                <el-table-column prop="name" label="源字段" min-width="50">
                  <template #default="scope">
                    <el-select
                      v-model="scope.row.sourceField"
                      placeholder="字段名"
                      style="width:100%">
                      <el-option
                        v-for="(col, index) in item.columns"
                        :key="col"
                        :label="`${col} (${item.firstRowValues[index]})`"
                        :value="col"
                      ></el-option>
                    </el-select>
                  </template>
                </el-table-column>

                <el-table-column label="映射属性">
                  <template #default="scope">
                    <el-select
                      v-model="scope.row.nebulaField"
                      placeholder="选择属性"
                      style="width:100%">
                      <el-option-group
                        :label="item.type==='node' ? '节点属性' : '边属性'"
                      >
                        <el-option
                          v-for="attr in item.type==='node' ? item.nodeAttributes : item.edgeAttributes"
                          :key="attr.name"
                          :label="`${attr.name} (${attr.dataType})`"
                          :value="attr.name"
                        ></el-option>
                      </el-option-group>
                    </el-select>
                  </template>
                </el-table-column>

                <el-table-column label="操作" width="80" align="center">
                  <template #default="scope">
                    <el-button
                      type="text"
                      icon="el-icon-delete"
                      @click="removeColumn(item, scope.$index)"
                    ></el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </div>
        </el-collapse-transition>
      </div>

      <!-- 新增文件配置 -->
      <el-button type="primary" icon="el-icon-plus" @click="addPath">
        添加新源文件
      </el-button>

      <!-- 提交/重置 -->
      <div style="margin-top:30px">
        <el-button type="success" @click="submitConfig" :disabled="!paths.length">
          提交配置
        </el-button>
        <el-button @click="resetConfig" style="margin-left:10px">重置</el-button>
      </div>
    </el-form>
  </div>
</template>

<script>
import { getColumns, saveConfig } from '@/api/source'
import { getNodeTypes, getEdgeTypes, getNodeSchema, getEdgeSchema } from '@/api/graph'

export default {
  computed: {
    graphName() {
        return this.$store.state.graphName
    },
    isEdgeType(){
      return (type) => this.edgeTypes.includes(type)
    },
    isNodeType(){
      return (type) => this.nodeTypes.includes(type)
    },
  },
  name: 'FileConfig',
  data() {
    return {
      paths: [],
      nodeTypes: [],
      edgeTypes: [],
      typesLoading: false,
      typesLoaded: false
    }
  },
  watch: {
    graphName: {
        immediate: true,
        handler(newVal) {
            if (newVal) {
                this.fetchTypes()
            }
        }
    }
  },
  created() {
    // 初始一条
    this.addPath()
    console.info('current graph name:', this.graphName)
    if(this.graphName) {
        this.fetchTypes()
    }
  },
  methods: {
    addPath() {
      this.paths.push({
        sourceType: 'HDFS',
        type: '',
        path: '',
        selectedType: '',
        expanded: false,
        format: 'csv',
        hasHeader: false,
        delimiter: ',',
        customDelimiter: '',
        columns: [],
        firstRowValues: [],
        attrMapping: [],
        sourceMapping: [],
        targetMapping: [],
        nodeAttributes: [],
        edgeAttributes: [],
        sourceNodeType:'',
        targetNodeType:'',
        sourceNodePks:[],
        targetNodePks:[],
        nodeAttrMapping:[],
        edgeAttrMapping:[],
        loadingColumns: false
      })
    },
    removePath(idx) {
      this.paths.splice(idx, 1)
    },
    toggleDetails(idx) {
      this.paths[idx].expanded = !this.paths[idx].expanded
    },

    onTypeChange(item) {
      this.fetchTypes()

      if(this.nodeTypes.includes(item.selectedType)) {
        item.type = 'node'
      } else if (this.edgeTypes.includes(item.selectedType)) {
        item.type = 'edge'
      } else {
        item.type = ''
      }
      this.parseSchema(item)
    },

   // 调用后端getNodeTypes和getEdgeTypes，封装 nodeTypes和edgeTypes
    fetchTypes() {
        this.typesLoading = true
        getNodeTypes({graphName: this.graphName})
            .then(res => {
                this.nodeTypes = res.types || []
            })
            .catch(err => {
                console.error('fetch node types error:', err)
            })

        getEdgeTypes({graphName: this.graphName})
            .then(res => {
                this.edgeTypes = res.types || []
                this.typesLoaded = true
            })
            .catch(err => {
                console.error('fetch edge types error:', err)
            })
            .finally(() => {
                this.typesLoading = false
            })
    },

    // 调用后端API解析列信息
    async parseColumns(item) {
      if (!item.path) {
        this.$message.warning('请先输入HDFS路径')
        return
      }
      item.loadingColumns = true
      try {
        // 构建请求 源数据列信息的 参数
        const requestData = {
          type: 'HDFS', // 根据实际情况设置数据源类型
          connectionParam: {
            path: item.path,
            format: item.format,
            header: item.hasHeader,
            delimiter: item.delimiter === 'custom' ? item.customDelimiter : item.delimiter
          }
        }

        const response = await getColumns(requestData)

        if (response.code === 0) {
          item.columns = response.columns[0] || []
          if(response.columns.length >= 2) {
            item.firstRowValues = response.columns[1]
          }
          // 自动化列映射数据
          this.autoMapAttributes(item)

          console.log('初始化后的attrMapping:', item.attrMapping)
          this.$message.success('列信息解析成功')
          this.$forceUpdate()
        } else {
          this.$message.error(response.msg || '解析列信息失败')
        }
      } catch (error) {
        console.error('解析列信息出错:', error)
        this.$message.error('解析列信息失败: ' + (error.message || '未知错误'))
      } finally {
        item.loadingColumns = false
      }
    },

    autoMapAttributes(item) {
        const sourceColumns = item.columns || []
        let targetAttributes = []
        if (item.type === 'node') {
            targetAttributes = item.nodeAttributes || []
        } else if(item.type === 'edge') {
            targetAttributes = item.edgeAttributes || []
        }

        // 创建自动映射
        const len = targetAttributes.length
        item.attrMapping = []
        for(let i=0; i<len; i++) {
            item.attrMapping.push({
                sourceField: sourceColumns[i] || '',
                nebulaField: targetAttributes[i]?.name || ''
            })
        }
    },


    async parseSchema(item) {
      // 获取nodetype 或者edge 的schema信息，封装nodeAttributes，edgeAttributes，sourceNodeType，targetNodeType，sourceNodePks，targetNodePks
      if(this.isNodeType(item.selectedType)) {
        const nodeSchemaRes = await getNodeSchema({
            graphName: this.graphName,
            nodeType: item.selectedType
        })
        if (nodeSchemaRes.code != 0) {
            console.error('get node schema error:', nodeSchemaRes.msg)
            return
        }
        item.nodeAttributes = []
        nodeSchemaRes.properties.forEach(prop => {
            item.nodeAttributes.push({
                name: prop.name,
                dataType: prop.dataType,
                isPk: prop.isPk
            })
        })
      } else {
        const edgeSchemaRes = await getEdgeSchema({
            graphName: this.graphName,
            edgeType: item.selectedType
        })
        if (edgeSchemaRes.code != 0) {
            console.error('get edge schema error:', edgeSchemaRes.msg)
            return
        }
        item.edgeAttributes = []
        edgeSchemaRes.properties.forEach(prop => {
            item.edgeAttributes.push({
                name: prop.name,
                dataType: prop.dataType,
                isPk: prop.isPk
            })
        })
        item.sourceNodeType = edgeSchemaRes.srcNodeType
        item.targetNodeType = edgeSchemaRes.dstNodeType
        item.sourceNodePks = []
        edgeSchemaRes.srcPks.forEach(prop => {
            item.sourceNodePks.push(prop.name)
        })
        item.targetNodePks = []
        edgeSchemaRes.dstPks.forEach(prop => {
            item.targetNodePks.push(prop.name)
        })
        this.initEdgeMappings(item);
      }
      if (item.columns && item.columns.length > 0){
        this.autoMapAttributes(item)
      }
    },

    removeColumn(item, colIdx) {
      item.attrMapping.splice(colIdx, 1)
    },

    // 添加源点映射
    addSourceMapping(item) {
      if (item.sourceMapping.length < item.sourceNodePks.length) {
        const nextPkIndex = item.sourceMapping.length;
        item.sourceMapping.push({
          sourceField: '',
          nebulaField: item.sourceNodePks[nextPkIndex] || ''
        });
      }
    },

    // 删除源点映射
    removeSourceMapping(item, index) {
      if (item.sourceMapping.length > 1) {
        item.sourceMapping.splice(index, 1);
      }
    },

    // 添加目标点映射
    addTargetMapping(item) {
      if (item.targetMapping.length < item.targetNodePks.length) {
        const nextPkIndex = item.targetMapping.length;
        item.targetMapping.push({
          sourceField: '',
          nebulaField: item.targetNodePks[nextPkIndex] || ''
        });
      }
    },

    // 删除目标点映射
    removeTargetMapping(item, index) {
      if (item.targetMapping.length > 1) {
        item.targetMapping.splice(index, 1);
      }
    },


    // 初始化边映射
    initEdgeMappings(item) {
      // 清空现有映射
      item.sourceMapping = [];
      item.targetMapping = [];

      // 初始化源点映射
      item.sourceNodePks.forEach((pk, index) => {
          item.sourceMapping.push({
            sourceField: '',
            nebulaField: pk
          });
      });

      // 初始化目标点映射
      item.targetNodePks.forEach((pk, index) => {
          item.targetMapping.push({
            sourceField: '',
            nebulaField: pk
          });
      });
    },

    async submitConfig() {
        try{
            const invalidPaths = this.paths.filter(item => {
                !item.path || !item.selectedType || !item.type
            })
            if(invalidPaths.length > 0){
                this.$message.error('请完善所有必填字段')
                return
            }

            // 转换前端数据到后端接口请求数据
            const configRequest = this.transformToConfigRequest()
            console.log('提交的配置请求：', JSON.stringify(configRequest, null, 2))

            // 调用后端接口
            const response = await saveConfig(configRequest)
            if(response.code === 0) {
                this.$message.success('配置提交成功')
            }else{
                this.$message.error(response.msg || '配置提交失败')
            }
        } catch(error){
            console.error('提交配置错误：', error)
            this.$message.error('提交配置失败:' + (error.message || '未知错误'))
        }
    },

    transformToConfigRequest() {
        const configRequest = {
            sourceConfigs: []
        }
        this.paths.forEach(item => {
            const sourceConfig = {
                sourceType: item.sourceType || 'HDFS',
                params: {
                    path: item.path,
                    format: item.format,
                    header: item.hasHeader,
                    delimiter: item.delimiter === 'custom' ? item.customDelimiter: item.delimiter
                },
                edgeConfigs: [],
                nodeConfigs: []
            }
            if (item.type === 'node') {
            //处理点配置
                const nodeConfig = {
                    nodeType: item.selectedType,
                    nodeProps: [],
                    sourceProps: []
                }
                // 添加属性映射
                if (item.attrMapping && item.attrMapping.length > 0) {
                    item.attrMapping.forEach(mapping => {
                        if(mapping.sourceField && mapping.nebulaField) {
                            nodeConfig.nodeProps.push(mapping.nebulaField)
                            nodeConfig.sourceProps.push(mapping.sourceField)
                        }
                    })
                }
                sourceConfig.nodeConfigs.push(nodeConfig)
            } else if (item.type === 'edge') {
            // 处理边配置
                const edgeConfig = {
                    edgeType: item.selectedType,
                    srcNodeType: item.sourceNodeType,
                    dstNodeType: item.targetNodeType,
                    srcNodePks: [],
                    sourceSrcPks: [],
                    dstNodePks: [],
                    sourceDstPks: []
                }
                // 添加源点主键映射
                if(item.sourceMapping && item.sourceMapping.length > 0) {
                    item.sourceMapping.forEach(mapping => {
                        if(mapping.sourceField && mapping.nebulaField) {
                            edgeConfig.sourceSrcPks.push(mapping.sourceField)
                            edgeConfig.srcNodePks.push(mapping.nebulaField)
                        }
                    })
                }
                // 添加目标点主键映射
                if(item.targetMapping && item.targetMapping.length > 0) {
                    item.targetMapping.forEach(mapping => {
                        if(mapping.sourceField && mapping.nebulaField) {
                            edgeConfig.sourceDstPks.push(mapping.sourceField)
                            edgeConfig.dstNodePks.push(mapping.nebulaField)
                        }
                    })
                }
                // 添加属性映射
                if(item.attrMapping && item.attrMapping.length > 0) {
                    edgeConfig.nodeProps = []
                    edgeConfig.sourceProps = []
                    item.attrMapping.forEach(mapping => {
                        if(mapping.sourceField && mapping.nebulaField) {
                            edgeConfig.nodeProps.push(mapping.nebulaField)
                            edgeConfig.sourceProps.push(mapping.sourceField)
                        }
                    })
                }
                sourceConfig.edgeConfigs.push(edgeConfig)
            }
            configRequest.sourceConfigs.push(sourceConfig)
        })
        return configRequest
    },


    resetConfig() {
      this.paths = []
      this.addPath()
    }
  }
}
</script>

<style scoped>
.line{
  text-align: center;
}
.rotated {
  transform: rotate(180deg);
}
</style>
