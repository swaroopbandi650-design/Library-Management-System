import api from './axios'

export const getActiveIssues  = ()      => api.get('/issues/active')
export const getOverdueIssues = ()      => api.get('/issues/overdue')
export const createIssue      = (data)  => api.post('/issues', data)
export const returnBook       = (id)    => api.post(`/issues/${id}/return`)
