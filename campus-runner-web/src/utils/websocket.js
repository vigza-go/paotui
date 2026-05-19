/**
 * WebSocket聊天服务
 * 使用原生WebSocket实现，支持token认证
 */

import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

class ChatWebSocketService {
  constructor() {
    this.ws = null
    this.reconnectAttempts = 0
    this.maxReconnectAttempts = 5
    this.reconnectDelay = 3000
    this.heartbeatInterval = null
    this.listeners = new Map()
    this.isConnected = false
    this.pendingSubscriptions = []
  }

  /**
   * 连接WebSocket服务器
   */
  connect() {
    const userStore = useUserStore()
    const token = userStore.token

    if (!token) {
      console.error('[WebSocket] No token available')
      return
    }

    if (this.ws && this.ws.readyState === WebSocket.OPEN) {
      console.log('[WebSocket] Already connected')
      return
    }

    // 获取WebSocket地址
    const wsBase = this.getWebSocketUrl()
    const wsUrl = `${wsBase}/ws-raw?token=${token}`

    console.log('[WebSocket] Connecting to:', wsUrl)

    try {
      this.ws = new WebSocket(wsUrl)

      this.ws.onopen = this.handleOpen.bind(this)
      this.ws.onmessage = this.handleMessage.bind(this)
      this.ws.onclose = this.handleClose.bind(this)
      this.ws.onerror = this.handleError.bind(this)
    } catch (error) {
      console.error('[WebSocket] Connection error:', error)
      this.scheduleReconnect()
    }
  }

  /**
   * 获取WebSocket服务器地址
   */
  getWebSocketUrl() {
    const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
    const host = window.location.host
    // 后端WebSocket服务端口
    const wsPort = 8080
    return `${protocol}//${host.replace(/:\d+$/, '')}:${wsPort}`
  }

  /**
   * 处理连接打开
   */
  handleOpen(event) {
    console.log('[WebSocket] Connected')
    this.isConnected = true
    this.reconnectAttempts = 0

    // 启动心跳
    this.startHeartbeat()

    // 恢复待处理的订阅
    this.processPendingSubscriptions()

    // 通知监听器
    this.emit('connected', {})
  }

  /**
   * 处理收到消息
   */
  handleMessage(event) {
    try {
      const message = JSON.parse(event.data)
      console.log('[WebSocket] Received:', message)

      switch (message.type) {
        case 'CONNECTED':
          console.log('[WebSocket] Server acknowledged connection')
          break
        case 'MESSAGE':
          this.emit('chatMessage', message.data)
          break
        case 'SUBSCRIBED':
          console.log('[WebSocket] Subscribed to session:', message.sessionId)
          break
        case 'PONG':
          // 心跳响应
          break
        case 'ERROR':
          ElMessage.error(message.info || 'WebSocket错误')
          break
        default:
          console.log('[WebSocket] Unknown message type:', message.type)
      }

      this.emit(message.type, message.data)
    } catch (error) {
      console.error('[WebSocket] Failed to parse message:', error)
    }
  }

  /**
   * 处理连接关闭
   */
  handleClose(event) {
    console.log('[WebSocket] Closed:', event.code, event.reason)
    this.isConnected = false
    this.stopHeartbeat()
    this.emit('disconnected', { code: event.code, reason: event.reason })
    this.scheduleReconnect()
  }

  /**
   * 处理错误
   */
  handleError(error) {
    console.error('[WebSocket] Error:', error)
    this.emit('error', error)
  }

  /**
   * 调度重连
   */
  scheduleReconnect() {
    if (this.reconnectAttempts >= this.maxReconnectAttempts) {
      console.log('[WebSocket] Max reconnect attempts reached')
      ElMessage.warning('聊天连接断开，请刷新页面重新连接')
      return
    }

    this.reconnectAttempts++
    console.log(`[WebSocket] Scheduling reconnect attempt ${this.reconnectAttempts}`)

    setTimeout(() => {
      console.log(`[WebSocket] Reconnecting... (attempt ${this.reconnectAttempts})`)
      this.connect()
    }, this.reconnectDelay)
  }

  /**
   * 启动心跳
   */
  startHeartbeat() {
    this.stopHeartbeat()
    this.heartbeatInterval = setInterval(() => {
      if (this.ws && this.ws.readyState === WebSocket.OPEN) {
        this.send({ type: 'PING' })
      }
    }, 30000) // 30秒心跳
  }

  /**
   * 停止心跳
   */
  stopHeartbeat() {
    if (this.heartbeatInterval) {
      clearInterval(this.heartbeatInterval)
      this.heartbeatInterval = null
    }
  }

  /**
   * 发送消息
   */
  send(message) {
    if (this.ws && this.ws.readyState === WebSocket.OPEN) {
      this.ws.send(JSON.stringify(message))
    } else {
      console.warn('[WebSocket] Cannot send, not connected')
    }
  }

  /**
   * 订阅聊天会话
   */
  subscribeSession(sessionId) {
    if (!this.isConnected) {
      console.log('[WebSocket] Not connected, queueing subscription for session:', sessionId)
      this.pendingSubscriptions.push({ type: 'SUBSCRIBE_SESSION', sessionId })
      return
    }

    this.send({
      type: 'SUBSCRIBE_SESSION',
      sessionId: sessionId
    })
  }

  /**
   * 取消订阅聊天会话
   */
  unsubscribeSession(sessionId) {
    this.send({
      type: 'UNSUBSCRIBE_SESSION',
      sessionId: sessionId
    })
  }

  /**
   * 发送聊天消息
   */
  sendChatMessage(sessionId, content, messageType = 1) {
    this.send({
      type: 'CHAT_MESSAGE',
      sessionId: sessionId,
      content: content,
      messageType: messageType
    })
  }

  /**
   * 处理待处理的订阅
   */
  processPendingSubscriptions() {
    if (this.pendingSubscriptions.length === 0) {
      return
    }

    console.log('[WebSocket] Processing pending subscriptions:', this.pendingSubscriptions.length)

    const pending = [...this.pendingSubscriptions]
    this.pendingSubscriptions = []

    pending.forEach(sub => {
      this.send(sub)
    })
  }

  /**
   * 添加事件监听器
   */
  on(event, callback) {
    if (!this.listeners.has(event)) {
      this.listeners.set(event, [])
    }
    this.listeners.get(event).push(callback)
  }

  /**
   * 移除事件监听器
   */
  off(event, callback) {
    if (!this.listeners.has(event)) {
      return
    }
    const callbacks = this.listeners.get(event)
    const index = callbacks.indexOf(callback)
    if (index > -1) {
      callbacks.splice(index, 1)
    }
  }

  /**
   * 触发事件
   */
  emit(event, data) {
    if (!this.listeners.has(event)) {
      return
    }
    this.listeners.get(event).forEach(callback => {
      try {
        callback(data)
      } catch (error) {
        console.error('[WebSocket] Listener error:', error)
      }
    })
  }

  /**
   * 断开连接
   */
  disconnect() {
    this.stopHeartbeat()
    if (this.ws) {
      this.ws.close(1000, 'User logout')
      this.ws = null
    }
    this.isConnected = false
    this.pendingSubscriptions = []
  }
}

// 创建单例
const chatWebSocket = new ChatWebSocketService()

export default chatWebSocket
