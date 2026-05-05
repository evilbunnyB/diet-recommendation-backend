import axios from 'axios'

export const recordVisit = (pagePath) => {
  return axios.post('/visits/record', { pagePath })
}