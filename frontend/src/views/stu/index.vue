<script setup>
import { ref, onMounted } from 'vue'
import { queryAllClazzApi, queryStuApi, addStuApi, queryStuByIdApi, updateStuApi, deleteStuApi, handleViolationApi } from '@/api/stu'
import { ElMessage, ElMessageBox } from 'element-plus'

//元数据
//所有学历
const degrees = ref([{name:'初中', value:1},{name:'高中', value:2},{name:'大专', value:3},{name:'本科', value:4},{name:'硕士', value:5},{name:'博士', value:6}])
//所有性别
const genders = ref([{name:'男', value:1},{name:'女', value:2}])
//是否院校
const isColleges = ref([{name:'是', value:1},{name:'否', value:0}])

// 钩子函数
onMounted(() => {
  search()
  searchAllClazz()
})

// 查询所有班级
const clazzList = ref([])
const searchAllClazz = async () => {
  const res = await queryAllClazzApi()
  if(res.code){
    clazzList.value = res.data
  }
}

// 搜索学员表单
const searchStu = ref({name: '', degree: '', clazzId: ''})

// 搜索学员
const search = async () => {
  const res = await queryStuApi(searchStu.value.name, searchStu.value.degree, searchStu.value.clazzId, currentPage.value, pageSize.value)
  if(res.code){
    stuList.value = res.data.rows
    total.value = res.data.total
  }
}

// 清空搜索表单
const clear = () => {
  searchStu.value = {name: '', degree: '', clazzId: ''}
  search()
}

// 学员列表
const stuList = ref([])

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

const dialogVisible = ref(false)
const dialogTitle = ref('新增学员')

//新增/修改学员表单
const stu = ref({"name": '',
    "no": '',
    "gender": '',
    "phone": '',
    "idCard": '',
    "isCollege": '',
    "address": '',
    "degree": '',
    "graduationDate": '',
    "clazzId": ''
  })


//新增学员
const addStu = () => {
  dialogVisible.value = true
  dialogTitle.value = '新增学员'
  //清空表单数据
  stu.value = {"name": '',
    "no": '',
    "gender": '',
    "phone": '',
    "idCard": '',
    "isCollege": '',
    "address": '',
    "degree": '',
    "graduationDate": '',
    "clazzId": ''
  }
  //重置表单
  if(stuFormRef.value){
    stuFormRef.value.resetFields()
  }
}

// 修改学员
const editStu = async (id) => {
  dialogVisible.value = true
  dialogTitle.value = '修改学员'
  //根据id查询学员
  const res = await queryStuByIdApi(id)
  if(res.code){
    stu.value = res.data
  }
}

// 新增/修改学员表单验证规则
const rules = ref({
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }
        ,{ min: 2, max: 10, message: '姓名长度必须在2到10个字符之间', trigger: 'blur' }],
  no: [{ required: true, message: '请输入学号', trigger: 'blur' }
      ,{ min: 10, max: 10, message: '学号长度必须为10位', trigger: 'blur' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }
         ,{ pattern: /^1[3456789]\d{9}$/, message: '手机号格式错误', trigger: 'blur' }],
  idCard: [{ required: true, message: '请输入身份证号', trigger: 'blur' }
          ,{ pattern: /^(^\d{15}$)|(^\d{17}(\d|X|x)$)$/, message: '身份证号格式错误', trigger: 'blur' }],
  isCollege: [{ required: true, message: '请选择是否是学院生', trigger: 'change' }],
  clazzId: [{ required: true, message: '请选择所属班级', trigger: 'change' }],
})

// 新增/修改学员表单引用
const stuFormRef = ref()

//保存学员表单
const save = async () => {
  //表单验证
  if(!stuFormRef.value){return}
  //验证表单
  await stuFormRef.value.validate(async (valid, fields) => {
    if (valid) {  //表单校验通过

      let res
      //判断是否是新增学员
      if(!stu.value.id){
        //新增学员
        res = await addStuApi(stu.value)
      }else{
        //编辑学员
        res = await updateStuApi(stu.value)
      }

      if(res.code){
        ElMessage.success('保存成功')
        dialogVisible.value = false
        search()
      }else{
        ElMessage.error(res.msg)
      }
    } else {  //表单校验不通过
      ElMessage.error('表单校验不通过')
    }
  })
}

// 删除学员(根据id进行删除)
const deleteById = async (id) => {
   ElMessageBox.confirm(
    '您确定要删除该学员吗', '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  )
    .then(async () => { //确定
      const res = await deleteStuApi(id)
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

//  记录勾选的学员id
const selectedIds = ref([])

// 处理勾选事件
const handleSelectionChange = (selection) => {
  selectedIds.value = selection.map(item => item.id)
}

// 批量删除学员(根据ids删除学员)
const deleteByIds = async () => {
 ElMessageBox.confirm(
    '您确定要删除该学员吗', '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  )
    .then(async () => { //确定
      if(selectedIds.value.length === 0){
        ElMessage.warning('请先勾选要删除的学员')
        return
      }
      const res = await deleteStuApi(selectedIds.value)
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

// 违纪处理
const violationForm = ref({id: '', score: ''})
const dialogFormVisible = ref(false)

// 违纪处理对话框
const violationStu = async (id) => {
  dialogFormVisible.value = true
  violationForm.value.id = id
  // 重置表单
  if(violationFormRef.value){
    violationFormRef.value.resetFields()
  }
  // 清空表单数据
  violationForm.value.score = ''
}


// 违纪记录保存
const handleViolation = async () => {
  //表单验证
  if(!violationFormRef.value){return}
  //验证表单
  await violationFormRef.value.validate(async (valid, fields) => {
    if (valid) {  //表单校验通过
      let res = await handleViolationApi(violationForm.value.id, violationForm.value.score)
      if(res.code){
        ElMessage.success('违纪处理记录成功')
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

// 违纪处理表单校验规则
const violationFormRules = ref({
  score: [{ required: true, message: '请输入违纪分', trigger: 'blur' }],
})

// 违纪处理表单引用
const violationFormRef = ref()

</script>

<template>
  <h2>学员管理</h2>

  <!-- 搜索栏 -->
   <div class="container">
     <el-form :inline="true" :model="searchStu" class="demo-form-inline">
      <el-form-item label="姓名">
        <el-input v-model="searchStu.name" placeholder="请输入学生姓名" clearable />
      </el-form-item>
      <el-form-item label="最高学历">
        <el-select
          v-model="searchStu.degree"
          placeholder="请选择"
          clearable
        >
          <el-option v-for="item in degrees" :key="item.value" :label="item.name" :value="item.value" />
        </el-select>
      </el-form-item>
     <el-form-item label="所属班级">
        <el-select
          v-model="searchStu.clazzId"
          placeholder="请选择"
          clearable
        >
          <el-option v-for="item in clazzList" :key="item.id" :label="item.name" :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="search">查询</el-button>
        <el-button type="info" @click="clear">清空</el-button>
      </el-form-item>
    </el-form>
   </div>

   <!-- 功能按钮 -->
   <div class="container">
    <el-button type="primary" @click="addStu">+ 新增学员</el-button>
    <el-button type="danger" @click="deleteByIds">- 批量删除</el-button>
   </div>

   <!-- 学员列表 -->
   <div class="container">
      <el-table :data="stuList"  border style="width: 100%" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="40" align="center" />
        <el-table-column prop="name" label="姓名" width="120" align="center" />
        <el-table-column prop="no" label="学号" width="130" align="center" />
        <el-table-column prop="clazzName" label="班级" width="140" align="center" />
        <el-table-column prop="gender" label="性别" width="100" align="center" >
          <template #default="scope">
            {{ scope.row.gender == 1 ? '男' : '女' }}
          </template>
        </el-table-column>
        <el-table-column prop="degree" label="最高学历" width="130" align="center" >
          <template #default="scope">
            <template v-for="item in degrees" :key="item.value">
              <span v-if="item.value == scope.row.degree">{{item.name}}</span>
            </template>
          </template>
        </el-table-column>
        <el-table-column prop="violationCount" label="违纪次数" width="100" align="center" />
        <el-table-column prop="violationScore" label="违纪扣分" width="110" align="center" />
        <el-table-column prop="updateTime" label="最后修改时间" width="180" align="center" />
        <el-table-column label="操作" align="center">
          <template #default="scope">
            <el-button type="primary" size="small" @click="editStu(scope.row.id)">编辑</el-button>
            <el-button type="warning" size="small" @click="violationStu(scope.row.id)">违纪</el-button>
            <el-button type="danger" size="small" @click="deleteById(scope.row.id)">删除</el-button>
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
        :page-sizes="[5, 10, 20, 50, 100]"
        :page-size.sync="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
      />
    </div>

    <!-- 新增/修改学员表单 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle">
      <el-form :model="stu" :rules="rules" ref="stuFormRef" label-width="80px">
        <!-- 第一行 -->
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="姓名" prop="name">
              <el-input v-model="stu.name" placeholder="请输入学员姓名"></el-input>
            </el-form-item>
          </el-col>
          
          <el-col :span="12">
            <el-form-item label="学号" prop="no">
              <el-input v-model="stu.no" placeholder="请输入学员学号"></el-input>
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 第二行 -->
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="性别" prop="gender">
              <el-select v-model="stu.gender" placeholder="请选择性别" style="width: 100%;">
                <el-option v-for="gender in genders" :key="gender.value" :label="gender.name" :value="gender.value"></el-option>
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="stu.phone" placeholder="请输入学员手机号"></el-input>
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 第三行 -->
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="身份证号" prop="idCard">
              <el-input v-model="stu.idCard" placeholder="请输入学员身份证号"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="是否院校" prop="isCollege">
              <el-select v-model="stu.isCollege" placeholder="请选择是否院校" style="width: 100%;">
                <el-option v-for="item in isColleges" :label="item.name" :value="item.value"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 第四行 -->
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="联系地址" >
              <el-input v-model="stu.address" placeholder="请输入学员联系地址"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="最高学历" >
              <el-select v-model="stu.degree" placeholder="请选择最高学历" style="width: 100%;">
                <el-option v-for="degree in degrees" :key="degree.value" :label="degree.name" :value="degree.value"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

         <!-- 第五行 -->
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="毕业时间">
              <el-date-picker v-model="stu.graduationDate" placeholder="请选择毕业时间" type="date" value-format="YYYY-MM-DD" style="width: 100%;"></el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所属班级" prop="clazzId">
              <el-select v-model="stu.clazzId" placeholder="请选择所属班级" style="width: 100%;">
                <el-option v-for="clazz in clazzList" :key="clazz.id" :label="clazz.name" :value="clazz.id"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      
      <!-- 底部按钮 -->
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="save">保存</el-button>
        </span>
      </template>
  </el-dialog>

  <!-- 违纪记录对话框 -->
  <el-dialog v-model="dialogFormVisible" title="提示" width="500">
    <el-form :model="violationForm" ref="violationFormRef" :rules="violationFormRules" >
      <el-form-item label="请输入违纪扣分" :label-width="formLabelWidth" prop="score">
        <el-input v-model="violationForm.score" />
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="dialogFormVisible = false">取消</el-button>
        <el-button type="primary" @click="handleViolation">确认</el-button>
      </div>
    </template>
  </el-dialog> 

</template>

<style scoped>
  .container{
    margin: 20px 0;
  }


</style>