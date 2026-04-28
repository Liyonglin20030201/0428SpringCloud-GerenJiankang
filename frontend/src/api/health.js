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
