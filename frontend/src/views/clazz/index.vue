<script setup>
import { ElButton } from 'element-plus';
import { ref, watch, onMounted } from 'vue'
import { queryPageClazzApi, queryAllEmpApi, addClazzApi, queryByIdClazzApi, updateClazzApi, deleteClazzApi } from '@/api/clazz'
import { ElMessage, ElMessageBox } from 'element-plus'

//元数据
//学科列表
const subjectList = ref([{name:'java', value: 1 },{name:'前端', value: 2 },{name:'大数据', value: 3 },{name:'Python', value: 4 },{name:'Go', value: 5 },{name:'嵌入式', value: 6 }])


//钩子函数
onMounted(() => {
  search()
  searchEmp()
})

//  班主任列表
const empList = ref([])
const searchEmp = async () => {
  const res = await queryAllEmpApi()
  if(res.code){
    empList.value = res.data
  }
}

// 班级列表数据
const clazzList = ref([])

// 搜索栏表单数据
const searchClazz = ref({ name: '', date: [], begin:'',end:''})

//watch监听日期范围变化
watch(() => searchClazz.value.date, (newValue) => {
  if (newValue.length == 2) {
    searchClazz.value.begin = newValue[0];
    searchClazz.value.end = newValue[1];
  }else{
    searchClazz.value.begin = '';
    searchClazz.value.end = '';
  }
})

// 搜索班级
const search = async () => {
  const res = await queryPageClazzApi(searchClazz.value.name, searchClazz.value.begin, searchClazz.value.end, currentPage.value, pageSize.value)
  if(res.code){
    clazzList.value = res.data.rows
    total.value = res.data.total
  }
}

// 清空搜索栏
const clearForm = () => {
  searchClazz.value = { name: '', date: [], begin:'',end:''}
  search()
}

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 分页大小改变时触发
const handleSizeChange = (val) => {
  pageSize.value = val
  search()
}
// 页码改变时触发
const handleCurrentChange = (val) => {
  currentPage.value = val
  search()
}

// 新增/修改班级表单
const clazz = ref({ name: '', room: '',  beginDate: '', endDate: '', masterId: '', subject:''})

// 新增班级
const addClazz = () => {
  dialogFormVisible.value = true
  clazzTitle.value = '新增班级'
  clazz.value = { name: '', room: '',  beginDate: '', endDate: '', masterId: '', subject:''}
  if(clazzFormRef.value){
    clazzFormRef.value.resetFields()
  }
}

// 新增/编辑班级对话框
const dialogFormVisible = ref(false)
const clazzTitle = ref('新增班级')
const formLabelWidth = '20%'

//表单引用
const clazzFormRef = ref()

//表单校验规则
const rules = ref({
  name: [
    { required: true, message: '班级名称为必填项', trigger: 'blur' },
    { min: 4, max: 30, message: '班级名称长度应在4到30个字符之间', trigger: 'blur' }
  ],
  room: [
    { required: true, message: '班级教室为必填项', trigger: 'blur' },
    { min: 2, max: 10, message: '班级教室长度应在2到10个字符之间', trigger: 'blur' }
  ],
  beginDate: [
    { required: true, message: '开课时间为必填项', trigger: 'change' }
  ],
  endDate: [
    { required: true, message: '结课时间为必填项', trigger: 'change' }
  ],
  subject: [
    { required: true, message: '学科为必填项', trigger: 'change' }
  ]
  
});

// 保存班级
const save = async () => {
   //表单验证
  if(!clazzFormRef.value){return}
  //验证表单
  await clazzFormRef.value.validate(async (valid, fields) => {
    if (valid) {  //表单校验通过

      let res
      //判断是否是新增班级
      if(!clazz.value.id){
        //新增班级
        res = await addClazzApi(clazz.value)
      }else{
        //编辑班级
        res = await updateClazzApi(clazz.value)
      }

      if(res.code){
        ElMessage.success('保存成功')
        dialogFormVisible.value = false
        search()
      }else{
        ElMessage.error(res.msg)
      }
    } else {  //表单校验不通过
      ElMessage.error('表单校验不通过')
    }
  })
}


// 编辑班级
const editClazz = async (id) => {
  const res = await queryByIdClazzApi(id)
  if(res.code){
    clazz.value = res.data
    dialogFormVisible.value = true
    clazzTitle.value = '编辑班级'
  }
}

// 删除班级
const deleteClazz = async (id) => {
  ElMessageBox.confirm(
    '您确定要删除该班级吗', '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  )
    .then(async () => { //确定
      const res = await deleteClazzApi(id)
      if(res.code){
        ElMessage.success('删除成功')
        search()
      }else{
        ElMessage.error(res.msg)
      }
    })
    .catch(() => { //取消
      ElMessage.info('您已取消删除操作')
    })  
  
}



</script>

<template>
  <h2>班级管理</h2>

  <!-- 班级搜索栏 -->
  <div class="container">
    <el-form :inline="true" :model="clazzForm" class="demo-form-inline">
      <el-form-item label="班级名称">
        <el-input v-model="searchClazz.name" placeholder="请输入班级名称" clearable />
      </el-form-item>
      <el-form-item>
        <el-date-picker
          v-model="searchClazz.date"
          type="daterange"
          range-separator="至"
          start-placeholder="开始时间"
          end-placeholder="结束时间"
          value-format="YYYY-MM-DD"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="search">查询</el-button>
        <el-button type="info" @click="clearForm">清空</el-button>
      </el-form-item>
    </el-form>
  </div>

  <!-- 功能按钮 -->
  <div class="container">
    <el-button type="primary" @click="addClazz">+ 新增班级</el-button>
  </div>

  <!-- 班级列表 -->
   <div class="container">
      <el-table :data="clazzList" border style="width: 100%">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="name" label="班级名称" width="160" align="center" />
        <el-table-column prop="room" label="班级教室" width="120" align="center" />
        <el-table-column prop="masterName" label="班主任" width="120" align="center" />
        <el-table-column prop="beginDate" label="开课时间" width="160" align="center" />
        <el-table-column prop="endDate" label="结课时间" width="160" align="center" />
        <el-table-column prop="status" label="状态" width="120" align="center" />
        <el-table-column prop="updateTime" label="最后修改时间" width="160" align="center" />
        <el-table-column label="操作" align="center">
          <template #default="scope">
            <el-button type="primary" size="mini" @click="editClazz(scope.row.id)">编辑</el-button>
            <el-button type="danger" size="mini" @click="deleteClazz(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
   </div>

   <!-- 分页 -->
   <div class="container">
     <el-pagination
       @size-change="handleSizeChange"
       @current-change="handleCurrentChange"
       :current-page="currentPage"
       :page-sizes="[5, 10, 20, 50]"
       :page-size="pageSize"
       layout="total, sizes, prev, pager, next, jumper"
       :total="total"
     />
   </div>

   <!-- 新增/编辑班级对话框 -->
    <el-dialog v-model="dialogFormVisible" v-model:title="clazzTitle" width="500">
      <el-form :model="clazz" ref="clazzFormRef" :rules="rules">
        <el-form-item label="班级名称" :label-width="formLabelWidth" prop="name">
          <el-input v-model="clazz.name" placeholder="请输入班级名称" />
        </el-form-item>
        <el-form-item label="班级教室" :label-width="formLabelWidth" prop="room">
          <el-input v-model="clazz.room" placeholder="请输入班级教室" />
        </el-form-item>
        <el-form-item label="开课时间" :label-width="formLabelWidth" prop="beginDate">
          <el-date-picker
            v-model="clazz.beginDate"
            type="date"
            placeholder="请选择开课时间"
            :size="size"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="结课时间" :label-width="formLabelWidth" prop="endDate">
          <el-date-picker
            v-model="clazz.endDate"
            type="date"
            placeholder="请选择结课时间"
            :size="size"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="班主任" :label-width="formLabelWidth" >
          <el-select v-model="clazz.masterId" placeholder="请选择班主任">
            <el-option v-for="item in empList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="学科" :label-width="formLabelWidth" prop="subject">
          <el-select v-model="clazz.subject" placeholder="请选择学科">
            <el-option v-for="item in subjectList" :label="item.name" :value="item.value"/>
          </el-select>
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
  .container {
    margin: 10px 0;
  }
</style>