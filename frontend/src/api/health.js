import request from '@/utils/request'

export function getMyArchive() {
  return request({
    url: '/archive/my',
    method: 'get'
  })
}

export function saveArchive(data) {
  return request({
    url: '/archive/save',
    method: 'post',
    data
  })
}

export function getLatestVitals() {
  return request({
    url: '/vitals/latest',
    method: 'get'
  })
}

export function getVitalsList(params) {
  return request({
    url: '/vitals/list',
    method: 'get',
    params
  })
}

export function getVitalsPage(params) {
  return request({
    url: '/vitals/page',
    method: 'get',
    params
  })
}

export function getVitalsTrend(params) {
  return request({
    url: '/vitals/trend',
    method: 'get',
    params
  })
}

export function addVitals(data) {
  return request({
    url: '/vitals/add',
    method: 'post',
    data
  })
}

export function exportHealthData(params) {
  return request({
    url: '/vitals/export/pdf',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

export function exportExcel(params) {
  return request({
    url: '/vitals/export/excel',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

export function generateShareLink(recordId, expireMinutes) {
  return request({
    url: `/vitals/share/${recordId}`,
    method: 'post',
    params: { expireMinutes }
  })
}

export function getAlertList(params) {
  return request({
    url: '/alerts/list',
    method: 'get',
    params
  })
}

export function getAlertConfig() {
  return request({
    url: '/alerts/config',
    method: 'get'
  })
}

export function updateAlertStatus(alertId, status, remark) {
  return request({
    url: `/alerts/${alertId}/status`,
    method: 'put',
    params: { status, remark }
  })
}
