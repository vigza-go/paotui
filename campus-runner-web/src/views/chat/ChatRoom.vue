<template>
  <div class="chat-container">
    <div class="chat-header">
      <el-page-header @back="goBack" title="返回">
        <template #content>
          <span class="chat-title">{{ orderInfo.title }}</span>
        </template>
      </el-page-header>
      <div class="connection-status" :class="{ connected: wsConnected }">
        {{ wsConnected ? '在线' : '离线' }}
      </div>
    </div>

    <div class="chat-messages" ref="messagesContainer">
      <div v-if="loading" class="loading-tip">加载中...</div>
      <div v-else-if="messages.length === 0" class="empty-tip">暂无消息</div>
      <div v-for="msg in messages" :key="msg.id"
           :class="['message-item', msg.senderId === currentUserId ? 'self' : 'other']">
        <div class="avatar">
          <el-avatar :size="36" :src="msg.senderAvatar">{{ msg.senderNickname?.charAt(0) }}</el-avatar>
        </div>
        <div class="message-content">
          <div class="sender-name" v-if="msg.senderId !== currentUserId">{{ msg.senderNickname }}</div>
          <div class="bubble">
            <template v-if="msg.type === 1">
              {{ msg.content }}
            </template>
            <template v-else-if="msg.type === 2">
              <el-image :src="msg.mediaUrl" :preview-src-list="[msg.mediaUrl]" style="max-width: 200px" />
            </template>
          </div>
          <div class="time">{{ formatTime(msg.createTime) }}</div>
        </div>
      </div>
    </div>

    <div class="chat-input">
      <el-upload
        :show-file-list="false"
        :before-upload="beforeImageUpload"
        :http-request="handleImageUpload"
        accept="image/*"
      >
        <el-button :icon="Picture" circle />
      </el-upload>
      <el-input v-model="inputMessage" placeholder="输入消息..." @keyup.enter="sendMessage" style="flex: 1; margin: 0 10px" />
      <el-button type="primary" @click="sendMessage" :disabled="!inputMessage.trim()">发送</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getTaskDetail } from '@/api/task'
import { getOrCreateSession, getMessageHistory, sendMessage as sendChatMessage } from '@/api/chat'
import { uploadImage } from '@/api/file'
import { ElMessage } from 'element-plus'
import { Picture } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import chatWebSocket from '@/utils/websocket'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const orderId = ref(route.params.orderId)
const sessionId = ref(null)
const orderInfo = ref({})
const messages = ref([])
const inputMessage = ref('')
const messagesContainer = ref(null)
const loading = ref(false)
const wsConnected = ref(false)
const currentUserId = ref(null)

// 初始化用户ID
const initUserId = () => {
  const userInfo = userStore.userInfo
  if (userInfo && userInfo.userId) {
    currentUserId.value = userInfo.userId
  }
}

const loadOrderInfo = async () => {
  const res = await getTaskDetail(orderId.value)
  orderInfo.value = res.data
}

const loadSession = async () => {
  const res = await getOrCreateSession(orderId.value)
  sessionId.value = res.data.id
  // 订阅WebSocket会话
  chatWebSocket.subscribeSession(sessionId.value)
  loadMessages()
}

const loadMessages = async () => {
  if (!sessionId.value) return
  loading.value = true
  try {
    const res = await getMessageHistory(sessionId.value, 1, 100)
    messages.value = res.data.list || []
    scrollToBottom()
  } catch (error) {
    console.error('加载消息失败:', error)
  } finally {
    loading.value = false
  }
}

const sendMessage = async () => {
  if (!inputMessage.value.trim()) return

  const messageDTO = {
    sessionId: sessionId.value,
    orderId: orderId.value,
    type: 1,
    content: inputMessage.value
  }

  try {
    // 通过HTTP发送消息
    await sendChatMessage(messageDTO)
    inputMessage.value = ''
    // 立即刷新消息列表
    loadMessages()
  } catch (error) {
    ElMessage.error('发送消息失败')
  }
}

const beforeImageUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB!')
    return false
  }
  return true
}

const handleImageUpload = async (options) => {
  try {
    // 先上传图片到服务器
    const res = await uploadImage(options.file)
    const mediaUrl = res.data || res

    // 再发送消息
    const messageDTO = {
      sessionId: sessionId.value,
      orderId: orderId.value,
      type: 2,
      mediaUrl: mediaUrl
    }

    await sendChatMessage(messageDTO)
    loadMessages()
  } catch (error) {
    console.error('发送图片失败:', error)
    ElMessage.error('发送图片失败')
  }
}

const scrollToBottom = () => {
  nextTick(() => {
    if (messagesContainer.value) {
      messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
    }
  })
}

const formatTime = (time) => {
  return dayjs(time).format('MM-DD HH:mm')
}

const goBack = () => {
  if (sessionId.value) {
    chatWebSocket.unsubscribeSession(sessionId.value)
  }
  router.back()
}

// WebSocket事件处理
const handleWSConnected = () => {
  wsConnected.value = true
  // 重新订阅会话
  if (sessionId.value) {
    chatWebSocket.subscribeSession(sessionId.value)
  }
}

const handleWSDisconnected = () => {
  wsConnected.value = false
}

const handleWSMessage = (data) => {
  if (data && data.sessionId === sessionId.value) {
    // 添加新消息到列表
    const exists = messages.value.some(m => m.id === data.id)
    if (!exists) {
      messages.value.push(data)
      scrollToBottom()
    }
  }
}

onMounted(() => {
  initUserId()

  // 连接WebSocket
  chatWebSocket.connect()

  // 注册事件监听
  chatWebSocket.on('connected', handleWSConnected)
  chatWebSocket.on('disconnected', handleWSDisconnected)
  chatWebSocket.on('chatMessage', handleWSMessage)

  loadOrderInfo()
  loadSession()
})

onUnmounted(() => {
  // 取消订阅
  if (sessionId.value) {
    chatWebSocket.unsubscribeSession(sessionId.value)
  }

  // 移除事件监听
  chatWebSocket.off('connected', handleWSConnected)
  chatWebSocket.off('disconnected', handleWSDisconnected)
  chatWebSocket.off('chatMessage', handleWSMessage)
})
</script>

<style lang="scss" scoped>
.chat-container {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 140px);
  background: #f5f5f5;
  
  .chat-header {
    background: #fff;
    padding: 15px 20px;
    border-bottom: 1px solid #eee;
    
    .chat-title {
      font-size: 16px;
      font-weight: 500;
    }
  }
  
  .chat-messages {
    flex: 1;
    overflow-y: auto;
    padding: 20px;
    
    .message-item {
      display: flex;
      margin-bottom: 20px;
      
      &.self {
        flex-direction: row-reverse;
        
        .message-content {
          align-items: flex-end;
        }
        
        .bubble {
          background: #409eff;
          color: #fff;
        }
      }
      
      &.other {
        .bubble {
          background: #fff;
        }
      }
      
      .message-content {
        display: flex;
        flex-direction: column;
        max-width: 70%;
        margin: 0 10px;
        
        .sender-name {
          font-size: 12px;
          color: #999;
          margin-bottom: 4px;
        }
        
        .bubble {
          padding: 10px 15px;
          border-radius: 8px;
          word-break: break-word;
        }
        
        .time {
          font-size: 11px;
          color: #999;
          margin-top: 4px;
        }
      }
    }
  }
  
  .chat-input {
    display: flex;
    align-items: center;
    padding: 15px 20px;
    background: #fff;
    border-top: 1px solid #eee;
  }

  .connection-status {
    font-size: 12px;
    padding: 4px 8px;
    border-radius: 4px;
    background: #909399;
    color: #fff;
    &.connected {
      background: #67c23a;
    }
  }

  .loading-tip, .empty-tip {
    text-align: center;
    padding: 40px 0;
    color: #999;
  }
}
</style>
