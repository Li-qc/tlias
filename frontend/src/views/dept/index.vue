<script setup>
import { ref, onMounted } from 'vue'
import {queryAllApi, addApi, queryByIdApi, updateApi, deleteApi} from '@/api/depts'
import { ElMessage, ElMessageBox } from 'element-plus'

//钩子函数
onMounted(() => {
  search()
})

//查询
const search = async () => {
  // const res = await axios.get('https://apifoxmock.com/m1/3128855-1224313-default/depts')
  // if(res.data.code){
  //   deptList.value = res.data.data
  // }

  const res = await queryAllApi()
  if(res.code){
    deptList.value = res.data
  }
}

const deptList = ref([])

// Dialog对话框
const dialogFormVisible = ref(false)
const dept = ref({name: ''})
const formTitle = ref('')
const deptFormRef = ref()

//编辑部门（根据id查询部门）
const editDept = async (id) => {
  dialogFormVisible.value = true
  formTitle.value = '编辑部门'
  //根据id查询部门
  const res = await queryByIdApi(id)
  if(res.code){
    dept.value = res.data
  }
  //重置表单
  if(deptFormRef.value){
    deptFormRef.value.resetFields()
  }
}


//新增部门
const addDept = () => {
  dialogFormVisible.value = true
  formTitle.value = '新增部门'
  dept.value = {name: ''}
  //重置表单
  if(deptFormRef.value){
    deptFormRef.value.resetFields()
  }
}

const save = async () => {
  //表单验证
  if(!deptFormRef.value){return}
  //验证表单
  await deptFormRef.value.validate(async (valid, fields) => {
    if (valid) {  //表单校验通过
      let res 
      if(dept.value.id){
        //编辑部门
        res = await updateApi(dept.value)
      }
      else{
        //新增部门
        res = await addApi(dept.value)
      }
      if(res.code){ //新增成功
        //提示信息
        ElMessage.success('操作成功')
        //关闭对话框
        dialogFormVisible.value = false
        //刷新部门列表
        search()
      }else{  //新增失败
        ElMessage.error(res.msg)
      }
    } else {  //表单校验不通过
      ElMessage.error('表单校验不通过')
    }
  })
  
}

//表单验证规则
const rules = ref({
  name: [
    { required: true, message: '部门名称是必填项', trigger: 'blur' },
    { min: 2, max: 10, message: '部门名称长度必须在2-10个字符之间', trigger: 'blur' },
  ]
})

//删除部门
const deleteDept = async (id) => {
   ElMessageBox.confirm(
    '您确定要删除该部门吗', '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  )
    .then(async () => { //确定
      const res = await deleteApi(id)
      if(res.code){
        ElMessage.success('删除成功')
        //刷新部门列表
        search()
      }
      else{
        ElMessage.error(res.msg)
      }
    })
    .catch(() => { //取消
      ElMessage.info('您已取消删除操作')
    })
}

</script>

<template>
  <h2>部门管理</h2>
  <div id="container">
    <el-button type="primary" @click="addDept">+ 新增部门</el-button>
  </div>

  <!-- 部门列表表格 -->
  <div id="container">
    <el-table :data="deptList" border style="width: 100%">
    <el-table-column type="index" label="序号" width="100" align="center" />
    <el-table-column prop="name" label="部门名称" width="260" align="center" />
    <el-table-column prop="updateTime" label="最后操作时间" width="300" align="center" />
    <el-table-column label="操作" align="center">
      <template #default="scope">
        <el-button type="primary" size="small" @click="editDept(scope.row.id)"><el-icon><Edit /></el-icon>编辑</el-button>
        <el-button type="danger" size="small" @click="deleteDept(scope.row.id)"><el-icon><Delete /></el-icon>删除</el-button>
      </template>
    </el-table-column>
  </el-table>
  </div>

  <!-- 新增部门对话框 -->
   <el-dialog v-model="dialogFormVisible" :title="formTitle" width="500">
    <el-form :model="dept" :rules="rules" ref="deptFormRef">
      <el-form-item label="部门名称 " :label-width="formLabelWidth" prop="name">
        <el-input v-model="dept.name" />
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="dialogFormVisible = false">取消</el-button>
        <el-button type="primary" @click="save">确认</el-button>
      </div>
    </template>
  </el-dialog>


</template>

<style scoped>
  #container {
    margin: 10px 0px;
  }
</style>
