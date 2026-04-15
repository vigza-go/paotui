<template>
  <div class="chat-container">
    <div class="chat-header">
      <el-page-header @back="goBack" title="返回">
        <template #content>
          <span class="chat-title">{{ orderInfo.title }}</span>
        </template>
      </el-page-header>
    </div>
    
    <div class="chat-messages" ref="messagesContainer">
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
import { ref, onMounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getTaskDetail } from '@/api/task'
import { getOrCreateSession, getMessageHistory, sendMessage as sendChatMessage } from '@/api/chat'
import { ElMessage } from 'element-plus'
import { Picture } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()

const orderId = ref(route.params.orderId)
const sessionId = ref(null)
const orderInfo = ref({})
const messages = ref([])
const inputMessage = ref('')
const messagesContainer = ref(null)
const currentUserId = ref(1)

const loadOrderInfo = async () => {
  const res = await getTaskDetail(orderId.value)
  orderInfo.value = res.data
}

const loadSession = async () => {
  const res = await getOrCreateSession(orderId.value)
  sessionId.value = res.data.id
  loadMessages()
}

const loadMessages = async () => {
  if (!sessionId.value) return
  const res = await getMessageHistory(sessionId.value, 1, 100)
  messages.value = res.data.list || []
  scrollToBottom()
}

const sendMessage = async () => {
  if (!inputMessage.value.trim()) return
  
  const messageDTO = {
    sessionId: sessionId.value,
    orderId: orderId.value,
    type: 1,
    content: inputMessage.value
  }
  
  await sendChatMessage(messageDTO)
  inputMessage.value = ''
  loadMessages()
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
  const messageDTO = {
    sessionId: sessionId.value,
    orderId: orderId.value,
    type: 2,
    mediaUrl: URL.createObjectURL(options.file)
  }
  
  await sendChatMessage(messageDTO)
  loadMessages()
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
  router.back()
}

onMounted(() => {
  loadOrderInfo()
  loadSession()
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
}
</style>
