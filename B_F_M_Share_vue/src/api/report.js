// src/api/report.js
import request from '@/services/request'

/**
 * ==================== 月度报告接口 ====================
 */

// 检查报告是否存在
export function checkReportExists(params) {
  return request({
    url: '/report/check',  // 注意：这里是 /report/check，不是 /report/monthly/check
    method: 'get',
    params: {
      year: params.year,    // 年份，必填
      month: params.month   // 月份，必填
    }
  })
}

// 生成月度报告
export function generateMonthlyReport(data) {
  return request({
    url: '/report/generate',  // 注意：这里是 /report/generate，不是 /report/monthly/generate
    method: 'post',
    data: {
      year: data.year,    // 年份，必填
      month: data.month   // 月份，必填
    }
  })
}

// 获取最新月度报告
export function getLatestReport() {
  return request({
    url: '/report/latest',  // 注意：这里是 /report/latest，不是 /report/monthly/latest
    method: 'get'
    // 接口文档显示没有请求参数
  })
}

// 获取月度报告列表
export function getReportList(params) {
  return request({
    url: '/report/list',  // 注意：这里是 /report/list，不是 /report/monthly/list
    method: 'get',
    params: {
      year: params?.year,      // 年份，可选
      month: params?.month,    // 月份，可选
      pageNum: params?.pageNum || 1,
      pageSize: params?.pageSize || 10,
      offset: params?.offset,
      ...params
    }
  })
}

// 获取报告统计数据
export function getReportStatistics(params) {
  return request({
    url: '/report/stats',  // 注意：这里是 /report/stats，不是 /report/monthly/statistics
    method: 'get',
    params: {
      year: params?.year  // 年份，可选
    }
  })
}

// 获取月度报告详情
export function getReportDetail(reportId) {
  return request({
    url: `/report/${reportId}`,  // 注意：这里是 /report/{reportId}，不是 /report/monthly/detail/{reportId}
    method: 'get'
  })
}

// 删除月度报告
export function deleteReport(reportId) {
  return request({
    url: `/report/${reportId}`,  // 注意：这里是 /report/{reportId}，不是 /report/monthly/{reportId}
    method: 'delete'
  })
}