


      <el-form-item label="write mode">
        <el-radio-group v-model="form.writeMode">
          <el-radio label="INSERT" />
          <el-radio label="INSERT IGNORE" />
          <el-radio label="INSERT REPLACE" />
          <el-radio label="INSERT UPDATE" />
          <el-radio label="UPDATE" />
          <el-radio label="DELETE" />
        </el-radio-group>
      </el-form-item>
