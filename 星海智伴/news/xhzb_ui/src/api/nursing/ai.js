import { getToken } from '@/utils/auth'

export function sendChatMessage({ prompt, chatId }) {
  const baseURL = import.meta.env.VITE_APP_BASE_API || ''
  return fetch(baseURL + '/ai/chat?prompt=' + prompt + '&chatId=' + chatId, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': getToken() ? 'Bearer ' + getToken() : undefined
    }
  })
}

// 检索引用来源（混合检索命中的片段，用于回答下方的参考资料展示）
export function retrieveSources(query) {
  const baseURL = import.meta.env.VITE_APP_BASE_API || ''
  return fetch(baseURL + '/ai/retrieve?query=' + encodeURIComponent(query), {
    method: 'GET',
    headers: {
      'Authorization': getToken() ? 'Bearer ' + getToken() : undefined
    }
  })
    .then(res => res.json())
    .then(res => {
      if (res.code === 200) {
        return res.data || []
      }
      throw new Error(res.msg || '获取参考资料失败')
    })
}

export function getChatHistoryIds() {
  const baseURL = import.meta.env.VITE_APP_BASE_API || ''
  return fetch(baseURL + '/ai/history', {
    method: 'GET',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': getToken() ? 'Bearer ' + getToken() : undefined
    }
  })
    .then(res => res.json())
    .then(res => {
      if (res.code === 200) {
        return { data: res.data || [] }
      } else {
        throw new Error(res.msg || '获取历史记录失败')
      }
    })
}

export function getChatHistoryDetail(chatId) {
  const baseURL = import.meta.env.VITE_APP_BASE_API || ''
  return fetch(baseURL + '/ai/history/' + chatId, {
    method: 'GET',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': getToken() ? 'Bearer ' + getToken() : undefined
    }
  })
    .then(res => res.json())
    .then(res => {
      if (res.code === 200) {
        return res.data || []
      } else {
        throw new Error(res.msg || '获取历史对话详情失败')
      }
    })
}

export function deleteChatHistory(chatId) {
  const baseURL = import.meta.env.VITE_APP_BASE_API || ''
  return fetch(baseURL + '/ai/history/' + chatId, {
    method: 'DELETE',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': getToken() ? 'Bearer ' + getToken() : undefined
    }
  }).then(res => res.json())
}