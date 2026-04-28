import request from '@/utils/request'

export function getClassList() {
  return request({
    url: '/class/list',
    method: 'get'
  })
}

export function getClassPage(params) {
  return request({
    url: '/class/page',
    method: 'get',
    params
  })
}

export function getClass(id) {
  return request({
    url: `/class/${id}`,
    method: 'get'
  })
}

export function addClass(data) {
  return request({
    url: '/class',
    method: 'post',
    data
  })
}

export function updateClass(data) {
  return request({
    url: '/class',
    method: 'put',
    data
  })
}

export function deleteClass(id) {
  return request({
    url: `/class/${id}`,
    method: 'delete'
  })
}

export function getCourseList() {
  return request({
    url: '/course/list',
    method: 'get'
  })
}

export function getCoursePage(params) {
  return request({
    url: '/course/page',
    method: 'get',
    params
  })
}

export function getCourse(id) {
  return request({
    url: `/course/${id}`,
    method: 'get'
  })
}

export function addCourse(data) {
  return request({
    url: '/course',
    method: 'post',
    data
  })
}

export function updateCourse(data) {
  return request({
    url: '/course',
    method: 'put',
    data
  })
}

export function deleteCourse(id) {
  return request({
    url: `/course/${id}`,
    method: 'delete'
  })
}

export function getScorePage(params) {
  return request({
    url: '/score/page',
    method: 'get',
    params
  })
}

export function getScoreByStudentId(studentId) {
  return request({
    url: `/score/student/${studentId}`,
    method: 'get'
  })
}

export function getScore(id) {
  return request({
    url: `/score/${id}`,
    method: 'get'
  })
}

export function addScore(data) {
  return request({
    url: '/score',
    method: 'post',
    data
  })
}

export function updateScore(data) {
  return request({
    url: '/score',
    method: 'put',
    data
  })
}

export function deleteScore(id) {
  return request({
    url: `/score/${id}`,
    method: 'delete'
  })
}

export function getAttendancePage(params) {
  return request({
    url: '/attendance/page',
    method: 'get',
    params
  })
}

export function getAttendanceByStudentId(studentId) {
  return request({
    url: `/attendance/student/${studentId}`,
    method: 'get'
  })
}

export function getAttendance(id) {
  return request({
    url: `/attendance/${id}`,
    method: 'get'
  })
}

export function addAttendance(data) {
  return request({
    url: '/attendance',
    method: 'post',
    data
  })
}

export function updateAttendance(data) {
  return request({
    url: '/attendance',
    method: 'put',
    data
  })
}

export function deleteAttendance(id) {
  return request({
    url: `/attendance/${id}`,
    method: 'delete'
  })
}

export function getRewardPage(params) {
  return request({
    url: '/reward-punishment/page',
    method: 'get',
    params
  })
}

export function getRewardByStudentId(studentId) {
  return request({
    url: `/reward-punishment/student/${studentId}`,
    method: 'get'
  })
}

export function getReward(id) {
  return request({
    url: `/reward-punishment/${id}`,
    method: 'get'
  })
}

export function addReward(data) {
  return request({
    url: '/reward-punishment',
    method: 'post',
    data
  })
}

export function updateReward(data) {
  return request({
    url: '/reward-punishment',
    method: 'put',
    data
  })
}

export function deleteReward(id) {
  return request({
    url: `/reward-punishment/${id}`,
    method: 'delete'
  })
}
