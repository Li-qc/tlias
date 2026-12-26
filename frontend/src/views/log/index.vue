<script setup>
import { ref, onMounted } from 'vue'
import { queryLogApi } from '@/api/log'

//钩子函数
onMounted(() => {
  searchLog()
})

// 加载日志列表
const searchLog = async () => {
  const res = await queryLogApi(currentPage.value,pageSize.value)
  if(res.code){
    logList.value = res.data.rows
    total.value = res.data.total
  }
}

// 日志列表
const logList = ref([])

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 分页
const handleSizeChange = (val) => {
  pageSize.value = val
  searchLog()
}
const handleCurrentChange = (val) => {
  currentPage.value = val
  searchLog()
}


</script>

<template>
  <h2>日志管理</h2>
  <!-- 日志列表 -->
  <div class="container">
     <el-table :data="logList" border style="width: 100%" size="small">
    <el-table-column prop="operateEmpName" label="操作人" width="100" align="center" />
    <el-table-column prop="operateTime" label="操作时间" width="180" align="center" />
    <el-table-column prop="className" label="类名" width="260" align="center" />
    <el-table-column prop="methodName" label="方法名" width="100" align="center" />
    <el-table-column prop="costTime" label="操作耗时(ms)" width="70" align="center" />
    <el-table-column prop="methodParams" label="请求参数" width="260" align="center" >
      <template #default="scope">
        <el-tooltip
        class="box-item"
        effect="light"
        :content="`参数:${scope.row.methodParams}`"
        placement="top"
      >
        <el-tag v-if="scope.row.methodParams.length <= 30">{{ scope.row.methodParams}}</el-tag>
        <el-tag v-else>{{ scope.row.methodParams.substring(0,30) + '...' }}</el-tag>
      </el-tooltip>
         
      </template>
       
    </el-table-column>
    <el-table-column prop="returnValue" label="返回值" align="center" />
  </el-table>
  </div>

  <!-- 分页 -->
   <el-pagination
      v-model:current-page="currentPage"
      v-model:page-size="pageSize"
      :page-sizes="[10, 20, 50, 100]"
      :size="small"
      :disabled="disabled"
      :background="background"
      layout="total, sizes, prev, pager, next, jumper"
      :total="total"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
    />

</template>

<style scoped>
 .container{
  margin: 20px 0;
 }
 el-table-column{
  height: 20px;
 }
</style>