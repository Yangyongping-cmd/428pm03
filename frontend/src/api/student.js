import request from '@/utils/request'

export function getStudentPage(params) {
  return request({
    url: '/student/page',
    method: 'get',
    params
  })
}

export function getStudent(id) {
  return request({
    url: `/student/${id}`,
    method: 'get'
  })
}

export function addStudent(data) {
  return request({
    url: '/student',
    method: 'post',
    data
  })
}

export function updateStudent(data) {
  return request({
    url: '/student',
    method: 'put',
    data
  })
}

export function deleteStudent(id) {
  return request({
    url: `/student/${id}`,
    method: 'delete'
  })
}

export function deleteStudents(ids) {
  return request({
    url: '/student/batch',
    method: 'delete',
    data: ids
  })
}

export function exportTemplate() {
  return request({
    url: '/student/export/template',
    method: 'get',
    responseType: 'blob'
  })
}

export function exportList(params) {
  return request({
    url: '/student/export/list',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

export function importStudent(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/student/import',
    method: 'post',
    headers: {
      'Content-Type': 'multipart/form-data'
    },
    data: formData
  })
}
