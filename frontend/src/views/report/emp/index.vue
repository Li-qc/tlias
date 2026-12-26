<script setup>
import { onMounted } from 'vue'
import * as echarts from 'echarts'
import { getPositionEmpApi, getGenderEmpApi } from '@/api/report/emp'

//钩子函数 - 加载报表
onMounted(() => {
  loadJobChart() //加载职位统计报表
  loadGenderChart() //加载性别统计报表
})

//获取职位统计报表
const loadJobChart = async () => {
  let result = await getPositionEmpApi();
  let jobList = result.data.jobList;
  let dataList = result.data.dataList;

  initJobChart(jobList, dataList)
}

//获取性别统计报表
const loadGenderChart = async () => {
  let result = await getGenderEmpApi();
  initGenderChart(result.data)
}

//初始化职位统计报表
function initJobChart(jobList, dataList) {
   // 基于准备好的dom，初始化echarts实例
      var myChart = echarts.init(document.getElementById('container1'));

      // 指定图表的配置项和数据
      var option = {
        title: {
          text: '员工职位统计'
        },
        tooltip: {},
        legend: {
          data: ['人数']
        },
        xAxis: {
          data: jobList
        },
        yAxis: {},
        series: [
          {
            name: '人数',
            type: 'bar',
            data: dataList
          }
        ]
      };

      // 使用刚指定的配置项和数据显示图表。
      myChart.setOption(option);
}

//初始化性别统计报表
function initGenderChart(genderDataList) {
  // 基于准备好的dom，初始化echarts实例
  var myChart = echarts.init(document.getElementById('container2'));

  var option = {
    title: {
      text: '员工性别统计',
      subText: '',
      textStyle: {
        fontSize: 20
      },
      left: 'center'
    },
    tooltip: {
      trigger: 'item'
    },
    legend: {
      top: '10%',
      left: 'center'
    },
    series: [
      {
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        top: '5%',
        itemStyle: {
          borderRadius: 5,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false,
          position: 'center'
        },
        labelLine: {
          show: false
        },
        emphasis: {
          label: {
            show: true,
            fontSize: '20',
            fontWeight: 'bold'
          }
        },
        data: genderDataList
      }
    ]
  };
  // 使用刚指定的配置项和数据显示图表。
  myChart.setOption(option);
}

</script>

<template>
  <div class="report_container" id="container1">
    
  </div>

  <div class="report_container" id="container2">
    
  </div>
</template>

<style scoped>
.report_container {
  width: 49%;
  height: 90%;
  float: left;
  margin-left: 5px;
}

#container1 {
  border-right: 1px dashed #ccc;
}
</style>